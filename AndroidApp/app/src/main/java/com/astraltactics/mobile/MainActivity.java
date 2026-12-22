package com.astraltactics.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class MainActivity extends Activity {
    private enum Side { HEROES, ENEMIES }
    private enum Move { STRIKE, ARCANE_BURST }

    private static final int BACKGROUND = Color.rgb(15, 23, 42);
    private static final int SURFACE = Color.rgb(30, 41, 59);
    private static final int ACCENT = Color.rgb(96, 165, 250);
    private static final int TEXT = Color.rgb(241, 245, 249);
    private static final int MUTED = Color.rgb(148, 163, 184);
    private static final int MANA_COST = 3;

    private static final class Fighter {
        final String name;
        final Side side;
        final int maxHealth;
        final int maxMana;
        final int attack;
        final int speed;
        final boolean reserveUnit;
        int health;
        int mana;
        int formationSlot = -1;
        boolean active;

        Fighter(String name, Side side, int health, int mana, int attack, int speed) {
            this(name, side, health, mana, attack, speed, false);
        }

        Fighter(String name, Side side, int health, int mana, int attack, int speed, boolean reserveUnit) {
            this.name = name;
            this.side = side;
            this.maxHealth = health;
            this.health = health;
            this.maxMana = mana;
            this.mana = mana;
            this.attack = attack;
            this.speed = speed;
            this.reserveUnit = reserveUnit;
            this.active = !reserveUnit;
        }

        boolean alive() {
            return health > 0;
        }
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<Fighter> fighters = new ArrayList<>();
    private final List<Fighter> turnOrder = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();
    private Fighter[] heroes;
    private Fighter[] enemies;
    private Fighter support;
    private int turnCursor;
    private int round = 1;
    private boolean enemyTurnScheduled;
    private Move selectedMove;
    private TextView headline;
    private TextView roster;
    private LinearLayout actionArea;
    private LinearLayout targetArea;
    private Button strikeButton;
    private Button arcaneButton;
    private Button reportButton;
    private BattlefieldView battlefield;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        createBattle();
        buildInterface();
        addMessage("Une escouade astrale explore les ruines.");
        refreshInterface();
        runEnemyTurns();
    }

    private void createBattle() {
        heroes = new Fighter[]{
                new Fighter("Lyra · gardienne des astres", Side.HEROES, 110, 9, 21, 12),
                new Fighter("Doran · forgeur de braises", Side.HEROES, 145, 6, 25, 8),
                new Fighter("Mira · veilleuse des vents", Side.HEROES, 95, 12, 18, 15)
        };
        for (int i = 0; i < heroes.length; i++) {
            heroes[i].formationSlot = i;
            fighters.add(heroes[i]);
        }

        support = new Fighter("Neris · soutien astral", Side.HEROES, 100, 12, 19, 10, true);
        fighters.add(support);

        enemies = new Fighter[]{
                new Fighter("Loup de cendre", Side.ENEMIES, 100, 6, 17, 11),
                new Fighter("Sentinelle fêlée", Side.ENEMIES, 135, 3, 21, 7),
                new Fighter("Éclat errant", Side.ENEMIES, 85, 9, 16, 13),
                new Fighter("Archer des brumes", Side.ENEMIES, 95, 6, 18, 10)
        };
        fighters.addAll(Arrays.asList(enemies));

        for (Fighter fighter : fighters) {
            if (fighter.active)
                turnOrder.add(fighter);
        }
        Collections.sort(turnOrder, (first, second) -> {
            int speedOrder = Integer.compare(second.speed, first.speed);
            if (speedOrder != 0)
                return speedOrder;
            if (first.side == second.side)
                return 0;
            return first.side == Side.HEROES ? -1 : 1;
        });
    }

    private void buildInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(10), dp(16), dp(12));
        root.setBackgroundColor(BACKGROUND);

        TextView title = makeText("ASTRAL TACTICS", 22, TEXT, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(38)));

        TextView subtitle = makeText("RUINES D’ORION  ·  ESCARMOUCHE", 11, MUTED, true);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(22)));

        headline = makeText("", 14, ACCENT, true);
        headline.setGravity(Gravity.CENTER);
        root.addView(headline, new LinearLayout.LayoutParams(-1, dp(38)));

        battlefield = new BattlefieldView(this);
        battlefield.setBackground(makeSurface(0xff14233d, dp(18)));
        battlefield.setClipToOutline(true);
        LinearLayout.LayoutParams battlefieldParams = new LinearLayout.LayoutParams(-1, dp(176));
        battlefieldParams.bottomMargin = dp(10);
        root.addView(battlefield, battlefieldParams);

        reportButton = makeButton("Rapport de combat");
        reportButton.setTextColor(ACCENT);
        reportButton.setBackground(makeSurface(0xff22324d, dp(13)));
        LinearLayout.LayoutParams reportParams = new LinearLayout.LayoutParams(-1, dp(42));
        reportParams.bottomMargin = dp(8);
        root.addView(reportButton, reportParams);
        reportButton.setOnClickListener(view -> showCombatReport());

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(12), dp(14), dp(12));
        content.setBackground(makeSurface(SURFACE, dp(16)));
        content.setClipToOutline(true);

        roster = makeText("", 13, TEXT, false);
        content.addView(roster, new LinearLayout.LayoutParams(-1, -2));

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        actionArea = new LinearLayout(this);
        actionArea.setOrientation(LinearLayout.HORIZONTAL);
        actionArea.setPadding(0, dp(12), 0, dp(8));
        strikeButton = makeButton("Frappe");
        arcaneButton = makeButton("Rafale mystique · 3 mana");
        actionArea.addView(strikeButton, new LinearLayout.LayoutParams(0, dp(54), 1));
        LinearLayout.LayoutParams arcaneParams = new LinearLayout.LayoutParams(0, dp(54), 1);
        arcaneParams.leftMargin = dp(10);
        actionArea.addView(arcaneButton, arcaneParams);
        root.addView(actionArea, new LinearLayout.LayoutParams(-1, -2));

        targetArea = new LinearLayout(this);
        targetArea.setOrientation(LinearLayout.VERTICAL);
        root.addView(targetArea, new LinearLayout.LayoutParams(-1, -2));

        strikeButton.setOnClickListener(view -> selectMove(Move.STRIKE));
        arcaneButton.setOnClickListener(view -> selectMove(Move.ARCANE_BURST));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            final int baseLeft = dp(16);
            final int baseTop = dp(10);
            final int baseRight = dp(16);
            final int baseBottom = dp(12);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                view.setPadding(baseLeft + bars.left, baseTop + bars.top,
                        baseRight + bars.right, baseBottom + bars.bottom);
                return insets;
            });
        }
        setContentView(root);
    }

    private GradientDrawable makeSurface(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(radius);
        background.setStroke(dp(1), 0x334a6b99);
        return background;
    }

    private TextView makeText(String value, int size, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setGravity(Gravity.CENTER_VERTICAL);
        text.setLineSpacing(dp(3), 1.0f);
        if (bold)
            text.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return text;
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setTextColor(TEXT);
        button.setMaxLines(2);
        button.setPadding(dp(6), 0, dp(6), 0);
        button.setBackground(makeSurface(ACCENT, dp(14)));
        return button;
    }

    private void selectMove(Move move) {
        Fighter actor = currentActor();
        if (actor == null || actor.side != Side.HEROES || enemyTurnScheduled)
            return;
        if (move == Move.ARCANE_BURST && actor.mana < MANA_COST)
            return;
        selectedMove = move;
        addMessage("Choisis une cible pour " + moveName(move) + ".");
        refreshInterface();
    }

    private void selectTarget(Fighter target) {
        Fighter actor = currentActor();
        if (selectedMove == null || actor == null || actor.side != Side.HEROES || !target.alive())
            return;

        executeMove(actor, target, selectedMove);
        selectedMove = null;
        advanceTurn();
        refreshInterface();
        runEnemyTurns();
    }

    private void runEnemyTurns() {
        Fighter actor = currentActor();
        if (isFinished() || actor == null || actor.side != Side.ENEMIES || enemyTurnScheduled)
            return;

        enemyTurnScheduled = true;
        refreshInterface();
        handler.postDelayed(() -> {
            enemyTurnScheduled = false;
            Fighter enemy = currentActor();
            if (isFinished() || enemy == null || enemy.side != Side.ENEMIES)
                return;

            Fighter target = null;
            for (Fighter fighter : fighters) {
                if (fighter.side != Side.HEROES || !fighter.active || !fighter.alive())
                    continue;
                if (target == null || (double) fighter.health / fighter.maxHealth <
                        (double) target.health / target.maxHealth)
                    target = fighter;
            }
            if (target != null) {
                Move move = enemy.mana >= MANA_COST ? Move.ARCANE_BURST : Move.STRIKE;
                executeMove(enemy, target, move);
                advanceTurn();
            }
            refreshInterface();
            runEnemyTurns();
        }, 650);
    }

    private void executeMove(Fighter actor, Fighter target, Move move) {
        int damage = Math.max(1, Math.round(actor.attack * (move == Move.ARCANE_BURST ? 1.8f : 1.0f)));
        if (move == Move.ARCANE_BURST)
            actor.mana -= MANA_COST;
        target.health = Math.max(0, target.health - damage);
        String message = actor.name + " utilise " + moveName(move) + " sur " + target.name +
                " : " + damage + " dégâts.";
        if (!target.alive())
            message += " " + target.name + " est vaincu.";
        addMessage(message);
        if (!target.alive() && target.side == Side.HEROES && !target.reserveUnit)
            activateSupport(target);
    }

    private void activateSupport(Fighter fallenHero) {
        if (support.active || !support.alive())
            return;

        int turnPosition = turnOrder.indexOf(fallenHero);
        if (turnPosition < 0)
            throw new IllegalStateException("The defeated hero is missing from the turn order.");

        support.active = true;
        support.formationSlot = fallenHero.formationSlot;
        turnOrder.set(turnPosition, support);
        addMessage(support.name + " entre au combat et remplace " + fallenHero.name + ".");
    }

    private void advanceTurn() {
        turnCursor++;
        prepareTurn();
    }

    private void prepareTurn() {
        if (isFinished())
            return;
        while (turnCursor < turnOrder.size() && !turnOrder.get(turnCursor).alive())
            turnCursor++;
        if (turnCursor >= turnOrder.size()) {
            round++;
            turnCursor = 0;
            for (Fighter fighter : fighters) {
                if (fighter.alive())
                    fighter.mana = Math.min(fighter.maxMana, fighter.mana + 1);
            }
            while (turnCursor < turnOrder.size() && !turnOrder.get(turnCursor).alive())
                turnCursor++;
        }
    }

    private Fighter currentActor() {
        prepareTurn();
        return isFinished() ? null : turnOrder.get(turnCursor);
    }

    private boolean isFinished() {
        boolean heroesAlive = false;
        boolean enemiesAlive = false;
        for (Fighter fighter : fighters) {
            if (!fighter.active || !fighter.alive())
                continue;
            if (fighter.side == Side.HEROES)
                heroesAlive = true;
            else
                enemiesAlive = true;
        }
        return !heroesAlive || !enemiesAlive;
    }

    private boolean hasLivingHeroes() {
        for (Fighter fighter : fighters) {
            if (fighter.side == Side.HEROES && fighter.active && fighter.alive())
                return true;
        }
        return false;
    }

    private void refreshInterface() {
        Fighter actor = currentActor();
        if (isFinished()) {
            headline.setText(hasLivingHeroes() ? "VICTOIRE · l’escouade a gagné" : "DÉFAITE · l’escouade est tombée");
            actionArea.setVisibility(View.GONE);
            targetArea.setVisibility(View.GONE);
        } else {
            headline.setText("Manche " + round + " · " +
                    (enemyTurnScheduled ? "tour adverse" : "tour de " + actor.name));
            boolean playerTurn = actor.side == Side.HEROES && !enemyTurnScheduled;
            actionArea.setVisibility(playerTurn && selectedMove == null ? View.VISIBLE : View.GONE);
            targetArea.setVisibility(playerTurn && selectedMove != null ? View.VISIBLE : View.GONE);
            arcaneButton.setEnabled(playerTurn && selectedMove == null && actor.mana >= MANA_COST);
            strikeButton.setEnabled(playerTurn && selectedMove == null);
            refreshTargets(playerTurn && selectedMove != null);
        }

        String enemyRoster = formatSide(Side.ENEMIES);
        roster.setText("ÉQUIPE\n" + formatSide(Side.HEROES) +
                "\n\nADVERSAIRES\n" + (enemyRoster.isEmpty() ? "Tous vaincus." : enemyRoster));

        boolean[] activeHeroSlots = new boolean[heroes.length];
        for (int i = 0; i < heroes.length; i++)
            activeHeroSlots[i] = heroes[i].active && heroes[i].alive();
        int supportSlot = support.active && support.alive() ? support.formationSlot : -1;
        battlefield.setHeroFormation(activeHeroSlots, supportSlot, !support.active && support.alive());

        for (int i = 0; i < enemies.length; i++) {
            battlefield.setEnemyState(i, enemies[i].health, enemies[i].maxHealth);
        }
    }

    private void refreshTargets(boolean visible) {
        targetArea.removeAllViews();
        if (!visible)
            return;

        TextView prompt = makeText("CHOISIS UNE CIBLE", 12, ACCENT, true);
        targetArea.addView(prompt, new LinearLayout.LayoutParams(-1, dp(30)));
        for (Fighter enemy : fighters) {
            if (enemy.side != Side.ENEMIES || !enemy.alive())
                continue;
            Button targetButton = makeButton(enemy.name + " · " + enemy.health + "/" + enemy.maxHealth + " PV");
            targetButton.setOnClickListener(view -> selectTarget(enemy));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(50));
            params.topMargin = dp(5);
            targetArea.addView(targetButton, params);
        }
    }

    private String formatSide(Side side) {
        StringBuilder text = new StringBuilder();
        for (Fighter fighter : fighters) {
            if (fighter.side != side)
                continue;
            if (fighter.reserveUnit && !fighter.active && fighter.alive()) {
                if (text.length() > 0)
                    text.append('\n');
                text.append("✦ ").append(fighter.name).append(" · en réserve");
                continue;
            }
            if (!fighter.active || !fighter.alive())
                continue;
            if (text.length() > 0)
                text.append('\n');
            text.append(fighter.alive() ? "● " : "× ")
                    .append(fighter.name)
                    .append("\n   ").append(fighter.health).append('/').append(fighter.maxHealth).append(" PV")
                    .append("     ").append(fighter.mana).append('/').append(fighter.maxMana).append(" mana");
        }
        return text.toString();
    }

    private void showCombatReport() {
        String outcome = isFinished()
                ? (hasLivingHeroes() ? "Victoire" : "Défaite")
                : "Combat en cours";
        String report = outcome + " · manche " + round + "\n\n" + TextUtils.join("\n\n", messages);
        new AlertDialog.Builder(this)
                .setTitle("Rapport de combat")
                .setMessage(report)
                .setPositiveButton("Fermer", null)
                .show();
    }

    private void addMessage(String message) {
        messages.add(message);
    }

    private static String moveName(Move move) {
        return move == Move.ARCANE_BURST ? "Rafale mystique" : "Frappe";
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
