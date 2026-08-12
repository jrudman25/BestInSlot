package com.bestinslot.client.query;

import net.minecraft.item.ItemStack;

import java.util.Map;

/** An item together with the values it can be sorted by. */
public final class CategorizedItem {
    private final ItemStack stack;
    private final Map<SortCriteria, Double> stats;

    public CategorizedItem(ItemStack stack, Map<SortCriteria, Double> stats) {
        this.stack = stack;
        this.stats = stats;
    }

    public ItemStack getStack() {
        return stack;
    }

    public double getStat(SortCriteria criteria) {
        Double stat = stats.get(criteria);
        return stat == null ? 0.0 : stat.doubleValue();
    }

    public String getFormattedStat(SortCriteria criteria) {
        double value = getStat(criteria);
        if (value >= Double.MAX_VALUE / 2) {
            return "\u221e";
        }
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.format("%.1f", value);
    }
}
