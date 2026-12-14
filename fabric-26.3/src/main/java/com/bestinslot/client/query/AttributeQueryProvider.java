package com.bestinslot.client.query;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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
    CategorizedItem classify(ItemStack stack, ItemCategory category) {
        return switch (category) {
            case MELEE_WEAPONS -> classifyMelee(stack);
            case HELMET -> classifyArmor(stack, EquipmentSlot.HEAD);
            case CHESTPLATE -> classifyArmor(stack, EquipmentSlot.CHEST);
            case LEGGINGS -> classifyArmor(stack, EquipmentSlot.LEGS);
            case BOOTS -> classifyArmor(stack, EquipmentSlot.FEET);
            case PICKAXE -> classifyTool(stack, ToolType.PICKAXE);
            case AXE -> classifyTool(stack, ToolType.AXE);
            case SHOVEL -> classifyTool(stack, ToolType.SHOVEL);
            case HOE -> classifyTool(stack, ToolType.HOE);
            case RANGED_WEAPONS -> classifyRanged(stack);
        };
    }

    @Nullable
    private CategorizedItem classifyMelee(ItemStack stack) {
        ItemAttributeModifiers modifiers = modifiersOf(stack);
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
        ItemAttributeModifiers modifiers = modifiersOf(stack);
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        boolean concreteMatch = equippable != null && equippable.slot() == slot;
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
        float miningSpeed = stack.getDestroySpeed(toolType.getRepresentativeBlockState());
        if (miningSpeed <= 1.0f) return null;

        ItemAttributeModifiers modifiers = modifiersOf(stack);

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
        ItemUseAnimation useAnimation = stack.getUseAnimation();
        boolean isRanged = item instanceof BowItem
                || item instanceof CrossbowItem
                || item instanceof TridentItem
                || item instanceof ProjectileWeaponItem
                || useAnimation == ItemUseAnimation.BOW
                || useAnimation == ItemUseAnimation.CROSSBOW
                || useAnimation == ItemUseAnimation.TRIDENT;

        if (!isRanged) return null;

        Map<SortCriteria, Double> stats = new EnumMap<>(SortCriteria.class);
        stats.put(SortCriteria.DURABILITY, durabilityOf(stack));

        return new CategorizedItem(stack, stats);
    }

    private static ItemAttributeModifiers modifiersOf(ItemStack stack) {
        return stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
    }

    private static boolean hasAttribute(ItemAttributeModifiers modifiers, Holder<Attribute> attribute,
                                        EquipmentSlot slot) {
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.slot().test(slot) && entry.attribute() == attribute) return true;
        }
        return false;
    }

    static double attributeValue(ItemAttributeModifiers modifiers, Holder<Attribute> attribute,
                                         EquipmentSlot slot, double baseValue) {
        List<AttributeCalculator.Modifier> relevantModifiers = new ArrayList<>();
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.slot().test(slot) && entry.attribute() == attribute) {
                relevantModifiers.add(new AttributeCalculator.Modifier(
                        operationOf(entry.modifier().operation()), entry.modifier().amount()));
            }
        }
        return attribute.value().sanitizeValue(AttributeCalculator.calculate(baseValue, relevantModifiers));
    }

    private static AttributeCalculator.Operation operationOf(AttributeModifier.Operation operation) {
        return switch (operation) {
            case ADD_VALUE -> AttributeCalculator.Operation.ADD_VALUE;
            case ADD_MULTIPLIED_BASE -> AttributeCalculator.Operation.ADD_MULTIPLIED_BASE;
            case ADD_MULTIPLIED_TOTAL -> AttributeCalculator.Operation.ADD_MULTIPLIED_TOTAL;
        };
    }

    private enum ToolType {
        PICKAXE,
        AXE,
        SHOVEL,
        HOE;

        public BlockState getRepresentativeBlockState() {
            return switch (this) {
                case PICKAXE -> Blocks.STONE.defaultBlockState();
                case AXE -> Blocks.OAK_LOG.defaultBlockState();
                case SHOVEL -> Blocks.DIRT.defaultBlockState();
                case HOE -> Blocks.HAY_BLOCK.defaultBlockState();
            };
        }
    }
}
