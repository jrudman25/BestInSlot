package com.bestinslot.client.query;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.Blocks;

import org.jetbrains.annotations.Nullable;

import java.util.*;

@SuppressWarnings("null")
public class AttributeQueryProvider implements ItemQueryProvider {

    private static final double BASE_ATTACK_DAMAGE = 1.0;
    private static final double BASE_ATTACK_SPEED = 4.0;

    private static double durabilityOf(ItemStack stack) {
        int maxDmg = stack.getMaxDamage();
        return maxDmg > 0 ? (double) maxDmg : Double.MAX_VALUE;
    }

    @Override
    public List<CategorizedItem> query(ItemCategory category, SortCriteria sort, boolean ascending) {
        List<CategorizedItem> results = new ArrayList<>();

        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = item.getDefaultInstance();
            if (stack.isEmpty()) continue;

            CategorizedItem categorized = classify(stack, category);
            if (categorized != null) {
                results.add(categorized);
            }
        }

        results.sort((a, b) -> {
            int cmp = Double.compare(a.getStat(sort), b.getStat(sort));
            return ascending ? cmp : -cmp;
        });

        return results;
    }

    @Nullable
    private CategorizedItem classify(ItemStack stack, ItemCategory category) {
        return switch (category) {
            case MELEE_WEAPONS -> classifyMelee(stack);
            case HELMET -> classifyArmor(stack, EquipmentSlot.HEAD);
            case CHESTPLATE -> classifyArmor(stack, EquipmentSlot.CHEST);
            case LEGGINGS -> classifyArmor(stack, EquipmentSlot.LEGS);
            case BOOTS -> classifyArmor(stack, EquipmentSlot.FEET);
            case PICKAXE -> classifyTool(stack, ToolType.PICKAXE);
            case SHOVEL -> classifyTool(stack, ToolType.SHOVEL);
            case HOE -> classifyTool(stack, ToolType.HOE);
            case RANGED_WEAPONS -> classifyRanged(stack);
        };
    }

    @Nullable
    private CategorizedItem classifyMelee(ItemStack stack) {
        ItemAttributeModifiers modifiers = stack.getAttributeModifiers();
        if (modifiers.modifiers().isEmpty()) return null;

        boolean hasAttackDamage = false;
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.slot().test(EquipmentSlot.MAINHAND)
                    && entry.attribute() == Attributes.ATTACK_DAMAGE) {
                hasAttackDamage = true;
                break;
            }
        }

        if (!hasAttackDamage) return null;

        double effectiveDamage = attributeValue(
                modifiers, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND, BASE_ATTACK_DAMAGE);
        double effectiveSpeed = attributeValue(
                modifiers, Attributes.ATTACK_SPEED, EquipmentSlot.MAINHAND, BASE_ATTACK_SPEED);
        double dps = effectiveDamage * effectiveSpeed;

        Map<SortCriteria, Double> stats = new EnumMap<>(SortCriteria.class);
        stats.put(SortCriteria.ATTACK_DAMAGE, effectiveDamage);
        stats.put(SortCriteria.ATTACK_SPEED, effectiveSpeed);
        stats.put(SortCriteria.DPS, dps);
        stats.put(SortCriteria.DURABILITY, durabilityOf(stack));

        return new CategorizedItem(stack, stats);
    }

    @Nullable
    private CategorizedItem classifyArmor(ItemStack stack, EquipmentSlot slot) {
        Item item = stack.getItem();
        ItemAttributeModifiers modifiers = stack.getAttributeModifiers();
        boolean concreteMatch = item instanceof ArmorItem armorItem && armorItem.getEquipmentSlot() == slot;
        boolean attributeMatch = hasAttribute(modifiers, Attributes.ARMOR, slot)
                || hasAttribute(modifiers, Attributes.ARMOR_TOUGHNESS, slot)
                || hasAttribute(modifiers, Attributes.KNOCKBACK_RESISTANCE, slot);
        if (!concreteMatch && !attributeMatch) return null;

        Map<SortCriteria, Double> stats = new EnumMap<>(SortCriteria.class);
        stats.put(SortCriteria.ARMOR, attributeValue(modifiers, Attributes.ARMOR, slot, 0.0));
        stats.put(SortCriteria.ARMOR_TOUGHNESS,
                attributeValue(modifiers, Attributes.ARMOR_TOUGHNESS, slot, 0.0));
        stats.put(SortCriteria.KNOCKBACK_RESISTANCE,
                attributeValue(modifiers, Attributes.KNOCKBACK_RESISTANCE, slot, 0.0));
        stats.put(SortCriteria.DURABILITY, durabilityOf(stack));

        return new CategorizedItem(stack, stats);
    }

    @Nullable
    private CategorizedItem classifyTool(ItemStack stack, ToolType toolType) {
        Item item = stack.getItem();
        boolean matches = switch (toolType) {
            case PICKAXE -> item instanceof PickaxeItem;
            case SHOVEL -> item instanceof ShovelItem;
            case HOE -> item instanceof HoeItem;
        };

        if (!matches) {
            // Fallback: check if the item can mine the representative block faster than bare hand
            float speed = stack.getDestroySpeed(toolType.getRepresentativeBlockState());
            if (speed <= 1.0f) return null;
        }

        float miningSpeed = stack.getDestroySpeed(toolType.getRepresentativeBlockState());

        ItemAttributeModifiers modifiers = stack.getAttributeModifiers();

        Map<SortCriteria, Double> stats = new EnumMap<>(SortCriteria.class);
        stats.put(SortCriteria.MINING_SPEED, (double) miningSpeed);
        stats.put(SortCriteria.ATTACK_DAMAGE,
                attributeValue(modifiers, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND, BASE_ATTACK_DAMAGE));
        stats.put(SortCriteria.DURABILITY, durabilityOf(stack));

        return new CategorizedItem(stack, stats);
    }

    @Nullable
    private CategorizedItem classifyRanged(ItemStack stack) {
        Item item = stack.getItem();
        UseAnim useAnimation = stack.getUseAnimation();
        boolean isRanged = item instanceof BowItem
                || item instanceof CrossbowItem
                || item instanceof TridentItem
                || item instanceof ProjectileWeaponItem
                || useAnimation == UseAnim.BOW
                || useAnimation == UseAnim.CROSSBOW
                || useAnimation == UseAnim.SPEAR;

        if (!isRanged) return null;

        Map<SortCriteria, Double> stats = new EnumMap<>(SortCriteria.class);
        stats.put(SortCriteria.DURABILITY, durabilityOf(stack));

        return new CategorizedItem(stack, stats);
    }

    private static boolean hasAttribute(ItemAttributeModifiers modifiers, Holder<Attribute> attribute,
                                        EquipmentSlot slot) {
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.slot().test(slot) && entry.attribute() == attribute) return true;
        }
        return false;
    }

    private static double attributeValue(ItemAttributeModifiers modifiers, Holder<Attribute> attribute,
                                         EquipmentSlot slot, double baseValue) {
        double value = baseValue;
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.slot().test(slot) && entry.attribute() == attribute
                    && entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) {
                value += entry.modifier().amount();
            }
        }
        double valueAfterAdditions = value;
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.slot().test(slot) && entry.attribute() == attribute
                    && entry.modifier().operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE) {
                value += valueAfterAdditions * entry.modifier().amount();
            }
        }
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.slot().test(slot) && entry.attribute() == attribute
                    && entry.modifier().operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
                value *= 1.0 + entry.modifier().amount();
            }
        }
        return attribute.value().sanitizeValue(value);
    }

    private enum ToolType {
        PICKAXE,
        SHOVEL,
        HOE;

        public net.minecraft.world.level.block.state.BlockState getRepresentativeBlockState() {
            return switch (this) {
                case PICKAXE -> Blocks.STONE.defaultBlockState();
                case SHOVEL -> Blocks.DIRT.defaultBlockState();
                case HOE -> Blocks.HAY_BLOCK.defaultBlockState();
            };
        }
    }
}
