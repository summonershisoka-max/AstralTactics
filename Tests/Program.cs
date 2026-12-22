using AstralTactics.Combat;

static void Check(bool condition, string message)
{
    if (!condition)
        throw new InvalidOperationException(message);
}

var hero = new Combatant("Lyra", CombatSide.Heroes, 100, 6, 20, 12);
var ally = new Combatant("Doran", CombatSide.Heroes, 100, 0, 15, 8);
var enemy = new Combatant("Ash Wolf", CombatSide.Enemies, 50, 0, 10, 9);
var battle = new BattleEngine(new[] { hero, ally }, new[] { enemy });

Check(battle.CurrentActor == hero, "The fastest unit should act first.");
Check(!battle.TryExecuteAction(hero, hero, BattleAction.Strike, out _), "A unit must not target its own side.");
Check(battle.TryExecuteAction(hero, enemy, BattleAction.ArcaneBurst, out _), "A hero with enough mana should use a skill.");
Check(hero.Mana == 3, "The skill should spend its mana cost.");
Check(battle.CurrentActor == enemy, "Turn order should advance to the next living combatant.");
Check(battle.TryExecuteAction(enemy, hero, BattleAction.Strike, out _), "Enemy basic attacks should resolve.");
Check(battle.CurrentActor == ally, "The next ally should act after the enemy.");
Check(battle.TryExecuteAction(ally, enemy, BattleAction.Strike, out _), "An ally should be able to defeat a weakened target.");
Check(battle.IsFinished && battle.WinningSide == CombatSide.Heroes, "Defeating the last enemy should end the battle in victory.");

Console.WriteLine("Combat checks passed.");
