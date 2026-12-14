package com.bestinslot.client.query;

public enum ItemCategory {
    MELEE_WEAPONS("Melee Weapons"),
    HELMET("Helmets"),
    CHESTPLATE("Chestplates"),
    LEGGINGS("Leggings"),
    BOOTS("Boots"),
    PICKAXE("Pickaxes"),
    AXE("Axes"),
    SHOVEL("Shovels"),
    HOE("Hoes"),
    RANGED_WEAPONS("Ranged Weapons");

    private final String displayName;

    ItemCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public SortCriteria[] getApplicableSorts() {
        switch (this) {
            case MELEE_WEAPONS:
                return new SortCriteria[]{
                    SortCriteria.DPS, SortCriteria.ATTACK_DAMAGE, SortCriteria.ATTACK_SPEED, SortCriteria.DURABILITY
            };
            case HELMET:
            case CHESTPLATE:
            case LEGGINGS:
            case BOOTS:
                return new SortCriteria[]{
                    SortCriteria.ARMOR, SortCriteria.ARMOR_TOUGHNESS, SortCriteria.KNOCKBACK_RESISTANCE, SortCriteria.DURABILITY
            };
            case PICKAXE:
            case AXE:
            case SHOVEL:
            case HOE:
                return new SortCriteria[]{
                    SortCriteria.MINING_SPEED, SortCriteria.ATTACK_DAMAGE, SortCriteria.DURABILITY
            };
            case RANGED_WEAPONS:
                return new SortCriteria[]{
                    SortCriteria.DURABILITY
            };
            default:
                throw new IllegalStateException("Unhandled category: " + this);
        }
    }

    public SortCriteria getDefaultSort() {
        return getApplicableSorts()[0];
    }
}
