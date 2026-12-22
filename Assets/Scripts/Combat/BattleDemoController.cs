using System.Collections;
using System.Collections.Generic;
using System.Linq;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace AstralTactics.Combat
{
    public sealed class BattleDemoController : MonoBehaviour
    {
        private BattleEngine _battle;
        private Text _headline;
        private Text _roster;
        private Text _battleLog;
        private Button _strikeButton;
        private Button _arcaneButton;
        private readonly List<Button> _targetButtons = new List<Button>();
        private readonly Queue<string> _messages = new Queue<string>();
        private BattleAction? _selectedAction;
        private bool _resolvingEnemyTurns;

        private void Start()
        {
            _battle = new BattleEngine(
                new[]
                {
                    new Combatant("Lyra, gardienne des astres", CombatSide.Heroes, 110, 9, 21, 12),
                    new Combatant("Doran, forgeur de braises", CombatSide.Heroes, 145, 6, 25, 8),
                    new Combatant("Mira, veilleuse des vents", CombatSide.Heroes, 95, 12, 18, 15)
                },
                new[]
                {
                    new Combatant("Loup de cendre", CombatSide.Enemies, 100, 6, 17, 11),
                    new Combatant("Sentinelle fêlée", CombatSide.Enemies, 135, 3, 21, 7),
                    new Combatant("Éclat errant", CombatSide.Enemies, 85, 9, 16, 13)
                });

            BuildInterface();
            AddMessage("Une escouade astrale affronte les créatures des ruines.");
            RefreshInterface();
            StartCoroutine(ResolveEnemyTurns());
        }

        private void BuildInterface()
        {
            var canvasObject = new GameObject("Battle Canvas", typeof(Canvas), typeof(CanvasScaler), typeof(GraphicRaycaster));
            var canvas = canvasObject.GetComponent<Canvas>();
            canvas.renderMode = RenderMode.ScreenSpaceOverlay;
            var scaler = canvasObject.GetComponent<CanvasScaler>();
            scaler.uiScaleMode = CanvasScaler.ScaleMode.ScaleWithScreenSize;
            scaler.referenceResolution = new Vector2(1080, 1920);
            scaler.matchWidthOrHeight = 0.5f;

            if (FindObjectOfType<EventSystem>() == null)
                new GameObject("Event System", typeof(EventSystem), typeof(StandaloneInputModule));

            _headline = CreateText(canvas.transform, "Round", new Vector2(0.05f, 0.90f), new Vector2(0.95f, 0.98f), 38, TextAnchor.MiddleCenter);
            _roster = CreateText(canvas.transform, "Roster", new Vector2(0.06f, 0.63f), new Vector2(0.94f, 0.89f), 30, TextAnchor.UpperLeft);
            _battleLog = CreateText(canvas.transform, "Battle Log", new Vector2(0.06f, 0.31f), new Vector2(0.94f, 0.60f), 26, TextAnchor.UpperLeft);

            _strikeButton = CreateButton(canvas.transform, "Strike", new Vector2(0.08f, 0.20f), new Vector2(0.47f, 0.28f), () => SelectAction(BattleAction.Strike));
            _arcaneButton = CreateButton(canvas.transform, "Arcane Burst (3 mana)", new Vector2(0.53f, 0.20f), new Vector2(0.92f, 0.28f), () => SelectAction(BattleAction.ArcaneBurst));

            var opponents = _battle.Combatants.Where(unit => unit.Side == CombatSide.Enemies).ToList();
            for (var i = 0; i < opponents.Count; i++)
            {
                var target = opponents[i];
                var left = 0.05f + i * 0.30f;
                _targetButtons.Add(CreateButton(
                    canvas.transform,
                    target.Name,
                    new Vector2(left, 0.06f),
                    new Vector2(left + 0.27f, 0.15f),
                    () => SelectTarget(target)));
            }
        }

        private static Text CreateText(Transform parent, string name, Vector2 anchorMin, Vector2 anchorMax, int fontSize, TextAnchor alignment)
        {
            var gameObject = new GameObject(name, typeof(RectTransform), typeof(Text));
            gameObject.transform.SetParent(parent, false);
            var rect = gameObject.GetComponent<RectTransform>();
            rect.anchorMin = anchorMin;
            rect.anchorMax = anchorMax;
            rect.offsetMin = Vector2.zero;
            rect.offsetMax = Vector2.zero;

            var text = gameObject.GetComponent<Text>();
            text.font = Resources.GetBuiltinResource<Font>("Arial.ttf");
            text.fontSize = fontSize;
            text.color = Color.white;
            text.alignment = alignment;
            text.horizontalOverflow = HorizontalWrapMode.Wrap;
            text.verticalOverflow = VerticalWrapMode.Overflow;
            return text;
        }

        private static Button CreateButton(Transform parent, string label, Vector2 anchorMin, Vector2 anchorMax, UnityEngine.Events.UnityAction onClick)
        {
            var buttonObject = new GameObject(label + " Button", typeof(RectTransform), typeof(Image), typeof(Button));
            buttonObject.transform.SetParent(parent, false);
            var rect = buttonObject.GetComponent<RectTransform>();
            rect.anchorMin = anchorMin;
            rect.anchorMax = anchorMax;
            rect.offsetMin = Vector2.zero;
            rect.offsetMax = Vector2.zero;

            var image = buttonObject.GetComponent<Image>();
            image.color = new Color(0.16f, 0.25f, 0.43f, 0.96f);
            var button = buttonObject.GetComponent<Button>();
            button.onClick.AddListener(onClick);

            var labelText = CreateText(buttonObject.transform, "Label", Vector2.zero, Vector2.one, 22, TextAnchor.MiddleCenter);
            labelText.text = label;
            return button;
        }

        private void SelectAction(BattleAction action)
        {
            if (!IsPlayersTurn() || _resolvingEnemyTurns)
                return;

            _selectedAction = action;
            AddMessage("Choisis une cible pour " + ActionName(action) + ".");
            RefreshInterface();
        }

        private void SelectTarget(Combatant target)
        {
            if (!_selectedAction.HasValue || !IsPlayersTurn() || _resolvingEnemyTurns)
                return;

            if (_battle.TryExecuteAction(_battle.CurrentActor, target, _selectedAction.Value, out var result))
            {
                AddMessage(result);
                _selectedAction = null;
                RefreshInterface();
                StartCoroutine(ResolveEnemyTurns());
            }
            else
            {
                AddMessage(result);
                RefreshInterface();
            }
        }

        private IEnumerator ResolveEnemyTurns()
        {
            if (_resolvingEnemyTurns)
                yield break;

            _resolvingEnemyTurns = true;
            while (!_battle.IsFinished && _battle.CurrentActor.Side == CombatSide.Enemies)
            {
                yield return new WaitForSeconds(0.65f);

                var actor = _battle.CurrentActor;
                var target = _battle.LivingOpponentsOf(actor.Side)
                    .OrderBy(unit => (float)unit.Health / unit.MaxHealth)
                    .First();
                var action = actor.Mana >= BattleEngine.ArcaneBurstManaCost
                    ? BattleAction.ArcaneBurst
                    : BattleAction.Strike;

                if (_battle.TryExecuteAction(actor, target, action, out var result))
                    AddMessage(result);

                RefreshInterface();
            }

            _resolvingEnemyTurns = false;
            RefreshInterface();
        }

        private void RefreshInterface()
        {
            if (_battle == null)
                return;

            if (_battle.IsFinished)
            {
                _headline.text = _battle.WinningSide == CombatSide.Heroes ? "Victoire !" : "Défaite";
                _strikeButton.interactable = false;
                _arcaneButton.interactable = false;
                foreach (var button in _targetButtons)
                    button.gameObject.SetActive(false);
                _battleLog.text = string.Join("\n", _messages.ToArray());
                return;
            }

            var actor = _battle.CurrentActor;
            _headline.text = "Manche " + _battle.Round + " — Tour de " + actor.Name;

            _roster.text = "ÉQUIPE\n" + FormatSide(CombatSide.Heroes) +
                "\n\nADVERSAIRES\n" + FormatSide(CombatSide.Enemies);
            _battleLog.text = string.Join("\n", _messages.ToArray());

            var canAct = !_battle.IsFinished && !_resolvingEnemyTurns && IsPlayersTurn();
            _strikeButton.interactable = canAct && !_selectedAction.HasValue;
            _arcaneButton.interactable = canAct && !_selectedAction.HasValue && actor.Mana >= BattleEngine.ArcaneBurstManaCost;

            var canChooseTarget = canAct && _selectedAction.HasValue;
            var livingOpponents = _battle.LivingOpponentsOf(CombatSide.Heroes);
            for (var i = 0; i < _targetButtons.Count; i++)
            {
                var target = _battle.Combatants.Where(unit => unit.Side == CombatSide.Enemies).ElementAt(i);
                _targetButtons[i].gameObject.SetActive(canChooseTarget);
                _targetButtons[i].interactable = target.IsAlive && livingOpponents.Contains(target);
            }
        }

        private bool IsPlayersTurn()
        {
            return !_battle.IsFinished && _battle.CurrentActor.Side == CombatSide.Heroes;
        }

        private string FormatSide(CombatSide side)
        {
            return string.Join("\n", _battle.Combatants
                .Where(unit => unit.Side == side)
                .Select(unit => unit.Name + "  " + unit.Health + "/" + unit.MaxHealth + " PV  " + unit.Mana + "/" + unit.MaxMana + " mana" + (unit.IsAlive ? "" : " — vaincu")));
        }

        private static string ActionName(BattleAction action)
        {
            return action == BattleAction.ArcaneBurst ? "Arcane Burst" : "Strike";
        }

        private void AddMessage(string message)
        {
            _messages.Enqueue(message);
            while (_messages.Count > 6)
                _messages.Dequeue();
        }
    }
}
