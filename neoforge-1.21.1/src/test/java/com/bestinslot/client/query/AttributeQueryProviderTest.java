package com.bestinslot.client.query;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class AttributeQueryProviderTest {
    private static final double EPSILON = 1.0e-9;

    private final AttributeQueryProvider provider = new AttributeQueryProvider();

    @BeforeClass
    public static void bootstrapMinecraft() {
        Bootstrap.bootStrap();
        bindMiningTags();
    }

    private static void bindMiningTags() {
        Map<TagKey<Block>, List<Holder<Block>>> tags = new HashMap<>();
        tags.put(BlockTags.MINEABLE_WITH_PICKAXE, List.<Holder<Block>>of(Blocks.STONE.builtInRegistryHolder()));
        tags.put(BlockTags.MINEABLE_WITH_AXE, List.<Holder<Block>>of(Blocks.OAK_LOG.builtInRegistryHolder()));
        tags.put(BlockTags.MINEABLE_WITH_SHOVEL, List.<Holder<Block>>of(Blocks.DIRT.builtInRegistryHolder()));
        tags.put(BlockTags.MINEABLE_WITH_HOE, List.<Holder<Block>>of(Blocks.HAY_BLOCK.builtInRegistryHolder()));
        BuiltInRegistries.BLOCK.bindTags(tags);
    }

    @Test
    public void mixedAttributeModifiersAreGroupedByOperation() {
        ItemStack stack = new ItemStack(Items.STICK);
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, modifier("multiply_base_first", 1.0,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, modifier("add_after_multiply_base", 2.0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, modifier("multiply_total_first", 0.5,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, modifier("multiply_total_second", 0.25,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
                .build());

        CategorizedItem result = provider.classify(stack, ItemCategory.MELEE_WEAPONS);

        assertNotNull(result);
        assertEquals(11.25, result.getStat(SortCriteria.ATTACK_DAMAGE), EPSILON);
    }

    @Test
    public void vanillaToolsAreIncludedOnlyInTheirOwnToolCategories() {
        assertTool(ItemCategory.PICKAXE, Items.NETHERITE_PICKAXE, true);
        assertTool(ItemCategory.PICKAXE, Items.NETHERITE_AXE, false);
        assertTool(ItemCategory.AXE, Items.NETHERITE_AXE, true);
        assertTool(ItemCategory.AXE, Items.NETHERITE_PICKAXE, false);
        assertTool(ItemCategory.SHOVEL, Items.NETHERITE_SHOVEL, true);
        assertTool(ItemCategory.SHOVEL, Items.NETHERITE_HOE, false);
        assertTool(ItemCategory.HOE, Items.NETHERITE_HOE, true);
        assertTool(ItemCategory.HOE, Items.NETHERITE_SHOVEL, false);
    }

    @Test
    public void representativeBlockSpeedClassifiesNonVanillaToolItems() {
        ItemStack stoneTool = new ItemStack(Items.STICK);
        stoneTool.set(DataComponents.TOOL, new Tool(
                List.of(Tool.Rule.overrideSpeed(List.of(Blocks.STONE), 8.0F)), 1.0F, 1));

        CategorizedItem pickaxeResult = provider.classify(stoneTool, ItemCategory.PICKAXE);

        assertNotNull(pickaxeResult);
        assertEquals(8.0, pickaxeResult.getStat(SortCriteria.MINING_SPEED), EPSILON);
        assertNull(provider.classify(stoneTool, ItemCategory.AXE));
    }

    @Test
    public void meleeArmorAndRangedItemsAreClassified() {
        assertTrue(contains(provider.query(ItemCategory.MELEE_WEAPONS, SortCriteria.DPS, false), Items.NETHERITE_SWORD));
        assertTrue(contains(provider.query(ItemCategory.HELMET, SortCriteria.ARMOR, false), Items.NETHERITE_HELMET));
        assertFalse(contains(provider.query(ItemCategory.HELMET, SortCriteria.ARMOR, false), Items.NETHERITE_CHESTPLATE));
        assertTrue(contains(provider.query(ItemCategory.RANGED_WEAPONS, SortCriteria.DURABILITY, false), Items.BOW));
    }

    @Test
    public void meleeDpsIsDamageMultipliedBySpeed() {
        CategorizedItem sword = requireItem(
                provider.query(ItemCategory.MELEE_WEAPONS, SortCriteria.DPS, false), Items.NETHERITE_SWORD);

        assertEquals(sword.getStat(SortCriteria.ATTACK_DAMAGE) * sword.getStat(SortCriteria.ATTACK_SPEED),
                sword.getStat(SortCriteria.DPS), EPSILON);
    }

    @Test
    public void miningSortDirectionIsMonotonicAndDeterministic() {
        List<CategorizedItem> descending = provider.query(ItemCategory.AXE, SortCriteria.MINING_SPEED, false);
        List<CategorizedItem> descendingAgain = provider.query(ItemCategory.AXE, SortCriteria.MINING_SPEED, false);
        List<CategorizedItem> ascending = provider.query(ItemCategory.AXE, SortCriteria.MINING_SPEED, true);

        assertEquals(descending.size(), ascending.size());
        assertEquals(itemsIn(descending), itemsIn(descendingAgain));
        for (int index = 1; index < descending.size(); index++) {
            assertTrue(descending.get(index - 1).getStat(SortCriteria.MINING_SPEED)
                    >= descending.get(index).getStat(SortCriteria.MINING_SPEED));
            assertTrue(ascending.get(index - 1).getStat(SortCriteria.MINING_SPEED)
                    <= ascending.get(index).getStat(SortCriteria.MINING_SPEED));
        }
    }

    private void assertTool(ItemCategory category, Item item, boolean expected) {
        List<CategorizedItem> results = provider.query(category, SortCriteria.MINING_SPEED, false);
        assertEquals(expected, contains(results, item));
        if (expected) {
            CategorizedItem result = requireItem(results, item);
            assertTrue(result.getStat(SortCriteria.MINING_SPEED) > 1.0);
            assertTrue(result.getStat(SortCriteria.DURABILITY) > 0.0);
        }
    }

    private static AttributeModifier modifier(String path, double amount, AttributeModifier.Operation operation) {
        return new AttributeModifier(ResourceLocation.parse("bestinslot:" + path), amount, operation);
    }

    private static boolean contains(List<CategorizedItem> results, Item item) {
        for (CategorizedItem result : results) {
            if (result.stack().getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static CategorizedItem requireItem(List<CategorizedItem> results, Item item) {
        for (CategorizedItem result : results) {
            if (result.stack().getItem() == item) {
                return result;
            }
        }
        fail("Missing item " + item);
        throw new AssertionError();
    }

    private static List<Item> itemsIn(List<CategorizedItem> results) {
        List<Item> items = new ArrayList<>();
        for (CategorizedItem result : results) {
            items.add(result.stack().getItem());
        }
        return items;
    }
}
