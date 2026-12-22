namespace AstralTactics.Combat
{
    public enum CombatSide
    {
        Heroes,
        Enemies
    }

    public enum BattleAction
    {
        Strike,
        ArcaneBurst
    }

    public sealed class Combatant
    {
        public string Name { get; }
        public CombatSide Side { get; }
        public int MaxHealth { get; }
        public int Health { get; private set; }
        public int MaxMana { get; }
        public int Mana { get; private set; }
        public int Attack { get; }
        public int Speed { get; }
        public bool IsAlive => Health > 0;

        public Combatant(
            string name,
            CombatSide side,
            int maxHealth,
            int maxMana,
            int attack,
            int speed)
        {
            if (string.IsNullOrWhiteSpace(name))
                throw new System.ArgumentException("A combatant needs a name.", nameof(name));
            if (maxHealth <= 0 || maxMana < 0 || attack <= 0 || speed <= 0)
                throw new System.ArgumentOutOfRangeException(nameof(maxHealth), "Combatant stats must be positive (mana may be zero).");

            Name = name;
            Side = side;
            MaxHealth = maxHealth;
            Health = maxHealth;
            MaxMana = maxMana;
            Mana = maxMana;
            Attack = attack;
            Speed = speed;
        }

        internal void TakeDamage(int amount)
        {
            Health = System.Math.Max(0, Health - amount);
        }

        internal void SpendMana(int amount)
        {
            Mana -= amount;
        }

        internal void RecoverMana(int amount)
        {
            Mana = System.Math.Min(MaxMana, Mana + amount);
        }
    }
}
