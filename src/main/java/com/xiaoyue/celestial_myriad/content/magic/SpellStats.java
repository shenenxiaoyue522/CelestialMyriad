package com.xiaoyue.celestial_myriad.content.magic;

public record SpellStats(double manaCost, int range, float damage, double speed, boolean extended, boolean ignoreTier, int cooldown) {

    public SpellStats(int mana, int range, float damage, double speed) {
        this(mana, range, damage, speed, false, false, 0);
    }

    public int mana() {
        return (int) Math.ceil(manaCost);
    }

    public SpellStats scaleMana(int percent) {
        // 两枚扩展各提供整数百分比，保留四位小数，结算时只取整一次。
        double cost = Math.round(manaCost * percent * 100) / 10000.0;
        return new SpellStats(cost, range, damage, speed, extended, ignoreTier, cooldown);
    }

    public SpellStats withRange(int value) {
        return new SpellStats(manaCost, value, damage, speed, extended, ignoreTier, cooldown);
    }

    public SpellStats withReach(int bonus) {
        return new SpellStats(manaCost, range + bonus, damage, speed, true, ignoreTier, cooldown);
    }

    public SpellStats withHarvest() {
        return new SpellStats(manaCost, range, damage, speed, extended, true, cooldown);
    }

    public SpellStats withDamage(float value) {
        return new SpellStats(manaCost, range, value, speed, extended, ignoreTier, cooldown);
    }

    public SpellStats withSpeed(double value) {
        return new SpellStats(manaCost, range, damage, value, extended, ignoreTier, cooldown);
    }
}
