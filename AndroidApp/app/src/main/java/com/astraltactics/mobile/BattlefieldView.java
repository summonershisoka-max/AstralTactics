package com.astraltactics.mobile;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

public final class BattlefieldView extends View {
    private static final int SKY_TOP = 0xff101b37;
    private static final int SKY_BOTTOM = 0xff263a5a;
    private static final int HERO_GLOW = 0x6658a6ff;
    private static final int ENEMY_GLOW = 0x66ff6a62;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean[] heroesAlive = {true, true, true};
    private final int[] enemyHealth = {100, 135, 85, 95};
    private final int[] enemyMaxHealth = {100, 135, 85, 95};
    private int supportSlot = -1;
    private boolean supportWaiting = true;

    public BattlefieldView(Context context) {
        super(context);
        setContentDescription("Illustrated battlefield with three active heroes, a reserve support, and four enemies.");
    }

    public void setHeroFormation(boolean[] aliveSlots, int activeSupportSlot, boolean supportInReserve) {
        if (aliveSlots == null || aliveSlots.length != heroesAlive.length)
            throw new IllegalArgumentException("The battlefield needs exactly three hero slots.");
        if (activeSupportSlot < -1 || activeSupportSlot >= heroesAlive.length)
            throw new IndexOutOfBoundsException("Unknown support formation slot: " + activeSupportSlot);

        boolean changed = supportSlot != activeSupportSlot || supportWaiting != supportInReserve;
        for (int i = 0; i < heroesAlive.length; i++) {
            if (heroesAlive[i] != aliveSlots[i])
                changed = true;
            heroesAlive[i] = aliveSlots[i];
        }
        supportSlot = activeSupportSlot;
        supportWaiting = supportInReserve;
        if (changed)
            invalidate();
    }

    public void setEnemyState(int index, int health, int maxHealth) {
        if (index < 0 || index >= enemyHealth.length)
            throw new IndexOutOfBoundsException("Unknown battlefield enemy: " + index);
        if (maxHealth <= 0 || health < 0 || health > maxHealth)
            throw new IllegalArgumentException("Enemy health must be within its maximum.");
        if (enemyHealth[index] == health && enemyMaxHealth[index] == maxHealth)
            return;

        enemyHealth[index] = health;
        enemyMaxHealth[index] = maxHealth;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.save();
        canvas.scale(getWidth() / 360f, getHeight() / 190f);

        paint.setShader(new LinearGradient(0, 0, 0, 190, SKY_TOP, SKY_BOTTOM, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, 360, 190, paint);
        paint.setShader(null);

        drawAtmosphere(canvas);
        drawCastle(canvas);
        drawTerrain(canvas);
        drawMagicRing(canvas);

        float[] enemyX = {40, 132, 228, 320};
        for (int i = 0; i < enemyHealth.length; i++) {
            if (enemyHealth[i] <= 0)
                continue;
            float x = enemyX[i];
            switch (i) {
                case 0:
                    drawWolf(canvas, x, 147, 0.52f);
                    break;
                case 1:
                    drawSentry(canvas, x, 147, 0.53f);
                    break;
                case 2:
                    drawWisp(canvas, x, 147, 0.54f);
                    break;
                default:
                    drawEnemyGuard(canvas, x, 147, 0.53f);
                    break;
            }
            drawEnemyHealthBar(canvas, x, 91, (float) enemyHealth[i] / enemyMaxHealth[i]);
        }

        if (supportWaiting)
            drawBackHero(canvas, 180, 155, 0.52f, 0xff675e88, 0xffc7c1dc, 0xff91d8ff);

        float[] heroX = {82, 180, 278};
        int[] robeColors = {0xff3769ac, 0xff9b6335, 0xffa64c38};
        int[] hairColors = {0xff91d5e8, 0xff3d3040, 0xffffbf70};
        int[] accentColors = {0xff8ed7ff, 0xffffd477, 0xffffac58};
        for (int i = 0; i < heroesAlive.length; i++) {
            if (heroesAlive[i])
                drawBackHero(canvas, heroX[i], 188, 0.82f, robeColors[i], hairColors[i], accentColors[i]);
            else if (supportSlot == i)
                drawBackHero(canvas, heroX[i], 188, 0.82f, 0xff675e88, 0xffc7c1dc, 0xff91d8ff);
        }

        canvas.restore();
    }

    private void drawAtmosphere(Canvas canvas) {
        paint.setShader(new RadialGradient(180, 103, 105,
                new int[]{0x886ca8ff, 0x226ca8ff, 0x006ca8ff}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(180, 103, 105, paint);
        paint.setShader(null);

        float[] stars = {18, 30, 52, 50, 84, 23, 116, 41, 148, 18, 211, 31, 250, 22,
                284, 47, 326, 26, 344, 61, 34, 86, 305, 82, 192, 55};
        paint.setColor(0xffd9e8ff);
        for (int i = 0; i < stars.length; i += 2)
            canvas.drawCircle(stars[i], stars[i + 1], i % 4 == 0 ? 1.4f : 0.8f, paint);

        paint.setShader(new RadialGradient(180, 70, 32,
                new int[]{0x88d1e8ff, 0x2285aaff, 0x0085aaff}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(180, 70, 32, paint);
        paint.setShader(null);
        paint.setColor(0xffc7e2ff);
        canvas.drawCircle(180, 70, 9, paint);
    }

    private void drawTerrain(Canvas canvas) {
        Path hills = new Path();
        hills.moveTo(0, 128);
        hills.cubicTo(53, 105, 88, 130, 136, 117);
        hills.cubicTo(196, 99, 222, 129, 271, 111);
        hills.cubicTo(311, 97, 338, 117, 360, 106);
        hills.lineTo(360, 190);
        hills.lineTo(0, 190);
        hills.close();
        paint.setColor(0xff182846);
        canvas.drawPath(hills, paint);

        paint.setShader(new LinearGradient(0, 129, 0, 190,
                new int[]{0xff253b5b, 0xff111c32}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 129, 360, 190, paint);
        paint.setShader(null);

        paint.setColor(0x337bbcff);
        canvas.drawOval(new RectF(6, 154, 168, 179), paint);
        paint.setColor(0x33ff746b);
        canvas.drawOval(new RectF(194, 154, 354, 179), paint);
    }

    private void drawCastle(Canvas canvas) {
        paint.setColor(0xff34445f);
        canvas.drawRect(0, 94, 360, 130, paint);
        canvas.drawRoundRect(new RectF(120, 56, 240, 126), 10, 10, paint);
        canvas.drawRoundRect(new RectF(22, 72, 81, 128), 9, 9, paint);
        canvas.drawRoundRect(new RectF(280, 68, 338, 128), 9, 9, paint);

        paint.setColor(0xff475b77);
        canvas.drawRect(0, 91, 360, 98, paint);
        canvas.drawRect(128, 52, 232, 60, paint);
        canvas.drawRect(28, 68, 75, 76, paint);
        canvas.drawRect(286, 64, 332, 72, paint);

        paint.setColor(0xff62728b);
        for (int x = 4; x < 360; x += 20)
            canvas.drawRect(x, 86, x + 10, 95, paint);
        for (int x = 132; x < 232; x += 20)
            canvas.drawRect(x, 47, x + 10, 57, paint);
        for (int x = 30; x < 76; x += 18)
            canvas.drawRect(x, 63, x + 9, 72, paint);
        for (int x = 289; x < 334; x += 18)
            canvas.drawRect(x, 59, x + 9, 68, paint);

        paint.setColor(0xff192742);
        canvas.drawRoundRect(new RectF(170, 81, 190, 126), 10, 10, paint);
        canvas.drawRoundRect(new RectF(43, 91, 54, 117), 5, 5, paint);
        canvas.drawRoundRect(new RectF(304, 87, 315, 116), 5, 5, paint);
    }

    private void drawEnemyHealthBar(Canvas canvas, float centerX, float top, float ratio) {
        float left = centerX - 18;
        paint.setColor(0xcc101827);
        canvas.drawRoundRect(new RectF(left, top, left + 36, top + 5), 2.5f, 2.5f, paint);
        paint.setColor(ratio > 0.5f ? 0xffe6ba59 : 0xffe87868);
        canvas.drawRoundRect(new RectF(left + 1, top + 1, left + 1 + 34 * ratio, top + 4), 1.5f, 1.5f, paint);
    }

    private void drawBackHero(Canvas canvas, float x, float baseline, float scale,
                              int robeColor, int hairColor, int accentColor) {
        canvas.save();
        canvas.translate(x, baseline);
        canvas.scale(scale, scale);

        paint.setColor(0x66050c18);
        canvas.drawOval(new RectF(-22, -3, 22, 4), paint);

        paint.setColor(0xffc2a184);
        canvas.drawRoundRect(new RectF(-10, -27, -4, -5), 2, 2, paint);
        canvas.drawRoundRect(new RectF(4, -27, 10, -5), 2, 2, paint);

        Path cloak = new Path();
        cloak.moveTo(-14, -69);
        cloak.lineTo(14, -69);
        cloak.lineTo(23, -29);
        cloak.lineTo(0, -18);
        cloak.lineTo(-23, -29);
        cloak.close();
        paint.setColor(robeColor);
        canvas.drawPath(cloak, paint);

        paint.setColor(accentColor);
        canvas.drawRoundRect(new RectF(-2, -63, 2, -23), 2, 2, paint);
        canvas.drawRoundRect(new RectF(-18, -67, -11, -40), 3, 3, paint);
        canvas.drawRoundRect(new RectF(11, -67, 18, -40), 3, 3, paint);

        paint.setColor(0xffe2bd9c);
        canvas.drawCircle(0, -78, 12, paint);
        Path hair = new Path();
        hair.moveTo(-12, -79);
        hair.quadTo(-12, -96, 0, -94);
        hair.quadTo(13, -92, 12, -76);
        hair.lineTo(7, -69);
        hair.lineTo(1, -75);
        hair.lineTo(-5, -68);
        hair.lineTo(-10, -74);
        hair.close();
        paint.setColor(hairColor);
        canvas.drawPath(hair, paint);

        paint.setColor(0xffd3b373);
        canvas.drawRoundRect(new RectF(17, -76, 20, -14), 1.5f, 1.5f, paint);
        paint.setShader(new RadialGradient(18.5f, -80, 9,
                new int[]{0xfffff1bd, accentColor, 0x00ffffff}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(18.5f, -82, 9, paint);
        paint.setShader(null);

        canvas.restore();
    }

    private void drawEnemyGuard(Canvas canvas, float x, float baseline, float scale) {
        canvas.save();
        canvas.translate(x, baseline);
        canvas.scale(scale, scale);

        paint.setShader(new RadialGradient(0, -49, 31,
                new int[]{ENEMY_GLOW, 0x00ff625c}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, -49, 31, paint);
        paint.setShader(null);

        paint.setColor(0x55050c18);
        canvas.drawOval(new RectF(-20, -3, 20, 4), paint);
        paint.setColor(0xff263347);
        canvas.drawRoundRect(new RectF(-15, -47, 15, -18), 6, 6, paint);
        canvas.drawRoundRect(new RectF(-10, -20, -4, -4), 2, 2, paint);
        canvas.drawRoundRect(new RectF(4, -20, 10, -4), 2, 2, paint);

        Path cloak = new Path();
        cloak.moveTo(-14, -58);
        cloak.lineTo(14, -58);
        cloak.lineTo(22, -27);
        cloak.lineTo(0, -20);
        cloak.lineTo(-21, -27);
        cloak.close();
        paint.setColor(0xff42546a);
        canvas.drawPath(cloak, paint);

        paint.setColor(0xff66788c);
        canvas.drawCircle(0, -68, 11, paint);
        paint.setColor(0xff263347);
        canvas.drawRoundRect(new RectF(-13, -71, 13, -66), 2, 2, paint);
        paint.setColor(0xffff806f);
        canvas.drawCircle(-4, -68, 1.8f, paint);
        canvas.drawCircle(4, -68, 1.8f, paint);

        paint.setColor(0xffaeb9c4);
        paint.setStrokeWidth(2.2f);
        canvas.drawLine(18, -57, 25, -24, paint);
        paint.setStrokeWidth(1);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawOval(new RectF(19, -67, 34, -53), paint);
        paint.setStyle(Paint.Style.FILL);

        canvas.restore();
    }

    private void drawMagicRing(Canvas canvas) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.2f);
        paint.setColor(0x557ecaff);
        canvas.drawOval(new RectF(146, 144, 214, 174), paint);
        paint.setColor(0x447ecaff);
        canvas.drawOval(new RectF(155, 150, 205, 169), paint);
        canvas.drawLine(152, 159, 208, 159, paint);
        canvas.drawLine(180, 145, 180, 173, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawMage(Canvas canvas, float x, float baseline, float scale,
                          int robeColor, int accentColor, int glowColor) {
        canvas.save();
        canvas.translate(x, baseline);
        canvas.scale(scale, scale);

        paint.setShader(new RadialGradient(0, -72, 39,
                new int[]{glowColor, 0x007bbcff}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, -72, 39, paint);
        paint.setShader(null);

        paint.setColor(0x55050c18);
        canvas.drawOval(new RectF(-22, -3, 22, 4), paint);

        Path cape = new Path();
        cape.moveTo(-14, -66);
        cape.lineTo(-25, -34);
        cape.lineTo(-8, -20);
        cape.lineTo(4, -33);
        cape.lineTo(20, -23);
        cape.lineTo(16, -66);
        cape.close();
        paint.setColor(robeColor);
        canvas.drawPath(cape, paint);

        Path robe = new Path();
        robe.moveTo(-11, -66);
        robe.lineTo(11, -66);
        robe.lineTo(20, -25);
        robe.lineTo(0, -17);
        robe.lineTo(-19, -25);
        robe.close();
        paint.setColor(robeColor);
        canvas.drawPath(robe, paint);

        paint.setColor(accentColor);
        canvas.drawRoundRect(new RectF(-2, -62, 3, -23), 2, 2, paint);
        canvas.drawCircle(0, -48, 4, paint);

        paint.setColor(0xffe6bd9b);
        canvas.drawCircle(0, -78, 12, paint);
        Path hood = new Path();
        hood.moveTo(-13, -78);
        hood.quadTo(-10, -98, 1, -94);
        hood.quadTo(13, -91, 13, -77);
        hood.lineTo(7, -82);
        hood.lineTo(1, -88);
        hood.lineTo(-6, -81);
        hood.close();
        paint.setColor(accentColor);
        canvas.drawPath(hood, paint);

        paint.setColor(0xff253044);
        canvas.drawCircle(-4, -77, 1.1f, paint);
        canvas.drawCircle(4, -77, 1.1f, paint);

        paint.setColor(0xffd7b676);
        canvas.drawRoundRect(new RectF(13, -80, 16, -14), 1.5f, 1.5f, paint);
        paint.setShader(new RadialGradient(14.5f, -84, 11,
                new int[]{0xfff9f2c5, accentColor, 0x00ffffff}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(14.5f, -86, 11, paint);
        paint.setShader(null);

        canvas.restore();
    }

    private void drawWolf(Canvas canvas, float x, float baseline, float scale) {
        canvas.save();
        canvas.translate(x, baseline);
        canvas.scale(scale, scale);

        paint.setShader(new RadialGradient(0, -45, 37,
                new int[]{ENEMY_GLOW, 0x00ff625c}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, -45, 37, paint);
        paint.setShader(null);

        paint.setColor(0x55050c18);
        canvas.drawOval(new RectF(-24, -3, 23, 4), paint);
        paint.setColor(0xff554b61);
        canvas.drawOval(new RectF(-21, -48, 20, -17), paint);
        canvas.drawRoundRect(new RectF(-17, -34, -9, -5), 4, 4, paint);
        canvas.drawRoundRect(new RectF(8, -34, 16, -5), 4, 4, paint);

        Path ears = new Path();
        ears.moveTo(-9, -54);
        ears.lineTo(-13, -76);
        ears.lineTo(0, -64);
        ears.lineTo(10, -78);
        ears.lineTo(13, -52);
        ears.close();
        paint.setColor(0xff6d5d72);
        canvas.drawPath(ears, paint);
        paint.setColor(0xff75677a);
        canvas.drawCircle(1, -54, 17, paint);
        paint.setColor(0xffc1a8a0);
        canvas.drawOval(new RectF(1, -51, 20, -43), paint);
        paint.setColor(0xffffb16d);
        canvas.drawCircle(5, -57, 2, paint);
        canvas.drawCircle(15, -57, 2, paint);
        paint.setColor(0xff251f30);
        canvas.drawCircle(15, -46, 2.5f, paint);

        canvas.restore();
    }

    private void drawSentry(Canvas canvas, float x, float baseline, float scale) {
        canvas.save();
        canvas.translate(x, baseline);
        canvas.scale(scale, scale);

        paint.setShader(new RadialGradient(0, -55, 37,
                new int[]{ENEMY_GLOW, 0x00ff625c}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, -55, 37, paint);
        paint.setShader(null);

        paint.setColor(0x55050c18);
        canvas.drawOval(new RectF(-22, -3, 22, 4), paint);
        paint.setColor(0xff56556a);
        canvas.drawRoundRect(new RectF(-17, -63, 17, -20), 7, 7, paint);
        paint.setColor(0xff77768c);
        canvas.drawRoundRect(new RectF(-14, -83, 14, -59), 8, 8, paint);
        paint.setColor(0xff34364b);
        canvas.drawRect(-14, -72, 14, -68, paint);
        paint.setColor(0xffff796f);
        canvas.drawCircle(-6, -70, 2, paint);
        canvas.drawCircle(6, -70, 2, paint);
        paint.setColor(0xff8f91a7);
        canvas.drawRoundRect(new RectF(-23, -61, -16, -32), 3, 3, paint);
        canvas.drawRoundRect(new RectF(16, -61, 23, -32), 3, 3, paint);
        paint.setColor(0xffaaa5b7);
        canvas.drawRoundRect(new RectF(-14, -24, -7, -5), 3, 3, paint);
        canvas.drawRoundRect(new RectF(7, -24, 14, -5), 3, 3, paint);

        canvas.restore();
    }

    private void drawWisp(Canvas canvas, float x, float baseline, float scale) {
        canvas.save();
        canvas.translate(x, baseline - 48);
        canvas.scale(scale, scale);

        paint.setShader(new RadialGradient(0, 0, 33,
                new int[]{0x99ff876c, 0x44ff615e, 0x00ff615e}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, 0, 33, paint);
        paint.setShader(null);

        Path tail = new Path();
        tail.moveTo(-12, 12);
        tail.quadTo(-17, 34, -4, 46);
        tail.quadTo(0, 34, 12, 15);
        tail.close();
        paint.setColor(0xffda685f);
        canvas.drawPath(tail, paint);
        paint.setColor(0xffffb383);
        canvas.drawCircle(0, 0, 18, paint);
        paint.setColor(0xffffe4b6);
        canvas.drawCircle(-6, -4, 4, paint);
        canvas.drawCircle(7, -4, 4, paint);
        paint.setColor(0xff6e3a52);
        canvas.drawCircle(-6, -3, 1.8f, paint);
        canvas.drawCircle(7, -3, 1.8f, paint);

        canvas.restore();
    }
}
