using System;
using System.Collections.Generic;
using System.Linq;

namespace AstralTactics.Combat
{
    public sealed class BattleEngine
    {
        public const int ArcaneBurstManaCost = 3;

        private readonly List<Combatant> _combatants;
        private readonly List<Combatant> _turnOrder;
        private int _turnCursor;

        public int Round { get; private set; } = 1;
        public IReadOnlyList<Combatant> Combatants => _combatants;
        public bool IsFinished => !HasLivingSide(CombatSide.Heroes) || !HasLivingSide(CombatSide.Enemies);
        public CombatSide? WinningSide
        {
            get
            {
                if (!IsFinished)
                    return null;
                return HasLivingSide(CombatSide.Heroes) ? CombatSide.Heroes : CombatSide.Enemies;
            }
        }

        public Combatant CurrentActor
        {
            get
            {
                PrepareTurn();
                if (IsFinished)
                    throw new InvalidOperationException("The battle has ended; there is no current actor.");
                return _turnOrder[_turnCursor];
            }
        }

        public BattleEngine(IEnumerable<Combatant> heroes, IEnumerable<Combatant> enemies)
        {
            if (heroes == null)
                throw new ArgumentNullException(nameof(heroes));
            if (enemies == null)
                throw new ArgumentNullException(nameof(enemies));

            var heroList = heroes.ToList();
            var enemyList = enemies.ToList();
            if (heroList.Count == 0 || enemyList.Count == 0)
                throw new ArgumentException("A battle needs at least one hero and one enemy.");
            if (heroList.Any(unit => unit == null || unit.Side != CombatSide.Heroes))
                throw new ArgumentException("All heroes must belong to the Heroes side.", nameof(heroes));
            if (enemyList.Any(unit => unit == null || unit.Side != CombatSide.Enemies))
                throw new ArgumentException("All enemies must belong to the Enemies side.", nameof(enemies));

            _combatants = heroList.Concat(enemyList).ToList();
            _turnOrder = _combatants
                .OrderByDescending(unit => unit.Speed)
                .ThenBy(unit => unit.Side)
                .ToList();
        }

        public bool TryExecuteAction(Combatant actor, Combatant target, BattleAction action, out string message)
        {
            if (IsFinished)
            {
                message = "The battle is already over.";
                return false;
            }
            if (actor == null || actor != CurrentActor)
            {
                message = "It is not this combatant's turn.";
                return false;
            }
            if (target == null || !_combatants.Contains(target) || !target.IsAlive || target.Side == actor.Side)
            {
                message = "Choose a living opponent.";
                return false;
            }
            if (action == BattleAction.ArcaneBurst && actor.Mana < ArcaneBurstManaCost)
            {
                message = actor.Name + " does not have enough mana.";
                return false;
            }

            var multiplier = action == BattleAction.ArcaneBurst ? 1.8 : 1.0;
            var damage = Math.Max(1, (int)Math.Round(actor.Attack * multiplier));
            if (action == BattleAction.ArcaneBurst)
                actor.SpendMana(ArcaneBurstManaCost);

            target.TakeDamage(damage);
            message = actor.Name + " uses " +
                (action == BattleAction.ArcaneBurst ? "Arcane Burst" : "Strike") +
                " on " + target.Name + " for " + damage + " damage" +
                (target.IsAlive ? "." : ". " + target.Name + " is defeated.");

            AdvanceTurn();
            return true;
        }

        public IReadOnlyList<Combatant> LivingOpponentsOf(CombatSide side)
        {
            return _combatants.Where(unit => unit.Side != side && unit.IsAlive).ToList();
        }

        private bool HasLivingSide(CombatSide side)
        {
            return _combatants.Any(unit => unit.Side == side && unit.IsAlive);
        }

        private void PrepareTurn()
        {
            if (IsFinished)
                return;

            while (_turnCursor < _turnOrder.Count && !_turnOrder[_turnCursor].IsAlive)
                _turnCursor++;

            if (_turnCursor >= _turnOrder.Count)
            {
                Round++;
                _turnCursor = 0;
                foreach (var unit in _combatants)
                {
                    if (unit.IsAlive)
                        unit.RecoverMana(1);
                }

                while (_turnCursor < _turnOrder.Count && !_turnOrder[_turnCursor].IsAlive)
                    _turnCursor++;
            }
        }

        private void AdvanceTurn()
        {
            _turnCursor++;
            PrepareTurn();
        }
    }
}
