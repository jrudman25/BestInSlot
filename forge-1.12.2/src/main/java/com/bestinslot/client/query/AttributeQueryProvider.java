package com.bestinslot.client.query;

import com.google.common.collect.Multimap;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Blocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Legacy Forge attribute scanner. It deliberately reads each stack's attribute map so that
 * vanilla items and modded items which implement Forge's normal attribute contract are ranked.
 */
public final class AttributeQueryProvider implements ItemQueryProvider {
    private static final double BASE_ATTACK_DAMAGE = 1.0;
    private static final double BASE_ATTACK_SPEED = 4.0;

    @Override
    public List<CategorizedItem> query(ItemCategory category, SortCriteria sort, final boolean ascending) {
        List<CategorizedItem> results = new ArrayList<CategorizedItem>();
        for (Item item : ForgeRegistries.ITEMS) {
            for (ItemStack stack : collectItemVariants(item)) {
                if (stack.isEmpty()) {
                    continue;
                }

                CategorizedItem result = classify(stack, category);
                if (result != null) {
                    results.add(result);
                }
            }
        }

        results.sort((left, right) -> {
            int comparison = Double.compare(left.getStat(sort), right.getStat(sort));
            return ascending ? comparison : -comparison;
        });
        return results;
    }

    static List<ItemStack> collectItemVariants(Item item) {
        NonNullList<ItemStack> subItems = NonNullList.create();
        item.getSubItems(CreativeTabs.SEARCH, subItems);

        List<ItemStack> variants = new ArrayList<ItemStack>();
        for (ItemStack subItem : subItems) {
            if (!containsVariant(variants, subItem)) {
                variants.add(subItem);
            }
        }
        if (variants.isEmpty()) {
            variants.add(new ItemStack(item));
        }
        return variants;
    }

    private static boolean containsVariant(List<ItemStack> variants, ItemStack candidate) {
        for (ItemStack variant : variants) {
            if (variant.isItemEqual(candidate) && ItemStack.areItemStackTagsEqual(variant, candidate)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    CategorizedItem classify(ItemStack stack, ItemCategory category) {
        switch (category) {
            case MELEE_WEAPONS:
                return classifyMelee(stack);
            case HELMET:
                return classifyArmor(stack, EntityEquipmentSlot.HEAD);
            case CHESTPLATE:
                return classifyArmor(stack, EntityEquipmentSlot.CHEST);
            case LEGGINGS:
                return classifyArmor(stack, EntityEquipmentSlot.LEGS);
            case BOOTS:
                return classifyArmor(stack, EntityEquipmentSlot.FEET);
            case PICKAXE:
                return classifyTool(stack, ToolType.PICKAXE);
            case AXE:
                return classifyTool(stack, ToolType.AXE);
            case SHOVEL:
                return classifyTool(stack, ToolType.SHOVEL);
            case HOE:
                return classifyTool(stack, ToolType.HOE);
            case RANGED_WEAPONS:
                return classifyRanged(stack);
            default:
                return null;
        }
    }

    @Nullable
    private CategorizedItem classifyMelee(ItemStack stack) {
        Multimap<String, AttributeModifier> modifiers = stack.getAttributeModifiers(EntityEquipmentSlot.MAINHAND);
        if (!modifiers.containsKey(SharedMonsterAttributes.ATTACK_DAMAGE.getName())) {
            return null;
        }

        Map<SortCriteria, Double> stats = baseStats();
        double effectiveDamage = attributeValue(
                modifiers, SharedMonsterAttributes.ATTACK_DAMAGE, BASE_ATTACK_DAMAGE);
        double effectiveSpeed = attributeValue(
                modifiers, SharedMonsterAttributes.ATTACK_SPEED, BASE_ATTACK_SPEED);
        stats.put(SortCriteria.ATTACK_DAMAGE, effectiveDamage);
        stats.put(SortCriteria.ATTACK_SPEED, effectiveSpeed);
        stats.put(SortCriteria.DPS, effectiveDamage * effectiveSpeed);
        stats.put(SortCriteria.DURABILITY, durabilityOf(stack));
        return new CategorizedItem(stack, stats);
    }

    @Nullable
    private CategorizedItem classifyArmor(ItemStack stack, EntityEquipmentSlot slot) {
        Item item = stack.getItem();
        Multimap<String, AttributeModifier> modifiers = stack.getAttributeModifiers(slot);
        boolean concreteMatch = item instanceof ItemArmor && ((ItemArmor) item).armorType == slot;
        boolean attributeMatch = modifiers.containsKey(SharedMonsterAttributes.ARMOR.getName())
                || modifiers.containsKey(SharedMonsterAttributes.ARMOR_TOUGHNESS.getName())
                || modifiers.containsKey(SharedMonsterAttributes.KNOCKBACK_RESISTANCE.getName());
        if (!concreteMatch && !attributeMatch) {
            return null;
        }

        Map<SortCriteria, Double> stats = baseStats();
        stats.put(SortCriteria.ARMOR, attributeValue(modifiers, SharedMonsterAttributes.ARMOR, 0.0));
        stats.put(SortCriteria.ARMOR_TOUGHNESS,
                attributeValue(modifiers, SharedMonsterAttributes.ARMOR_TOUGHNESS, 0.0));
        stats.put(SortCriteria.KNOCKBACK_RESISTANCE,
                attributeValue(modifiers, SharedMonsterAttributes.KNOCKBACK_RESISTANCE, 0.0));
        stats.put(SortCriteria.DURABILITY, durabilityOf(stack));
        return new CategorizedItem(stack, stats);
    }

    @Nullable
    private CategorizedItem classifyTool(ItemStack stack, ToolType toolType) {
        Item item = stack.getItem();
        boolean concreteMatch = toolType.matches(item);
        float miningSpeed = stack.getDestroySpeed(toolType.getRepresentativeBlock());
        if (!concreteMatch && miningSpeed <= 1.0F) {
            return null;
        }

        Multimap<String, AttributeModifier> modifiers = stack.getAttributeModifiers(EntityEquipmentSlot.MAINHAND);
        Map<SortCriteria, Double> stats = baseStats();
        stats.put(SortCriteria.MINING_SPEED, (double) miningSpeed);
        stats.put(SortCriteria.ATTACK_DAMAGE,
                attributeValue(modifiers, SharedMonsterAttributes.ATTACK_DAMAGE, BASE_ATTACK_DAMAGE));
        stats.put(SortCriteria.DURABILITY, durabilityOf(stack));
        return new CategorizedItem(stack, stats);
    }

    @Nullable
    private CategorizedItem classifyRanged(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemBow) && stack.getItemUseAction() != EnumAction.BOW) {
            return null;
        }
        Map<SortCriteria, Double> stats = baseStats();
        stats.put(SortCriteria.DURABILITY, durabilityOf(stack));
        return new CategorizedItem(stack, stats);
    }

    private static Map<SortCriteria, Double> baseStats() {
        return new EnumMap<SortCriteria, Double>(SortCriteria.class);
    }

    private static double durabilityOf(ItemStack stack) {
        return stack.getMaxDamage() > 0 ? stack.getMaxDamage() : Double.MAX_VALUE;
    }

    private static double attributeValue(Multimap<String, AttributeModifier> modifiers,
                                         net.minecraft.entity.ai.attributes.IAttribute attribute,
                                         double baseValue) {
        List<AttributeCalculator.Modifier> relevantModifiers = new ArrayList<AttributeCalculator.Modifier>();
        for (AttributeModifier modifier : modifiers.get(attribute.getName())) {
            AttributeCalculator.Operation operation = null;
            if (modifier.getOperation() == 0) {
                operation = AttributeCalculator.Operation.ADD_VALUE;
            } else if (modifier.getOperation() == 1) {
                operation = AttributeCalculator.Operation.ADD_MULTIPLIED_BASE;
            } else if (modifier.getOperation() == 2) {
                operation = AttributeCalculator.Operation.ADD_MULTIPLIED_TOTAL;
            }
            if (operation != null) {
                relevantModifiers.add(new AttributeCalculator.Modifier(operation, modifier.getAmount()));
            }
        }
        return attribute.clampValue(AttributeCalculator.calculate(baseValue, relevantModifiers));
    }

    private enum ToolType {
        PICKAXE {
            @Override
            boolean matches(Item item) {
                return item instanceof ItemPickaxe;
            }

            @Override
            IBlockState getRepresentativeBlock() {
                return Blocks.STONE.getDefaultState();
            }
        },
        AXE {
            @Override
            boolean matches(Item item) {
                return item instanceof ItemAxe;
            }

            @Override
            IBlockState getRepresentativeBlock() {
                return Blocks.LOG.getDefaultState();
            }
        },
        SHOVEL {
            @Override
            boolean matches(Item item) {
                return item instanceof ItemSpade;
            }

            @Override
            IBlockState getRepresentativeBlock() {
                return Blocks.DIRT.getDefaultState();
            }
        },
        HOE {
            @Override
            boolean matches(Item item) {
                return item instanceof ItemHoe;
            }

            @Override
            IBlockState getRepresentativeBlock() {
                return Blocks.HAY_BLOCK.getDefaultState();
            }
        };

        abstract boolean matches(Item item);

        abstract IBlockState getRepresentativeBlock();
    }
}
