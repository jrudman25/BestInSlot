package com.bestinslot.client.query;

import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
        Bootstrap.register();
    }

    @Test
    public void mixedAttributeModifiersAreGroupedByOperation() {
        ItemStack stack = new ItemStack(Items.STICK);
        stack.addAttributeModifier(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                modifier("10b6c8b5-839c-4c52-a24d-7f36ef1ed001", 1.0, 1), EntityEquipmentSlot.MAINHAND);
        stack.addAttributeModifier(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                modifier("10b6c8b5-839c-4c52-a24d-7f36ef1ed002", 2.0, 0), EntityEquipmentSlot.MAINHAND);
        stack.addAttributeModifier(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                modifier("10b6c8b5-839c-4c52-a24d-7f36ef1ed003", 0.5, 2), EntityEquipmentSlot.MAINHAND);
        stack.addAttributeModifier(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                modifier("10b6c8b5-839c-4c52-a24d-7f36ef1ed004", 0.25, 2), EntityEquipmentSlot.MAINHAND);

        CategorizedItem result = provider.classify(stack, ItemCategory.MELEE_WEAPONS);

        assertNotNull(result);
        assertEquals(11.25, result.getStat(SortCriteria.ATTACK_DAMAGE), EPSILON);
    }

    @Test
    public void metadataVariantsAreEnumeratedAndDeduplicated() {
        List<ItemStack> variants = AttributeQueryProvider.collectItemVariants(new MetadataVariantItem());

        assertEquals(4, variants.size());
        assertTrue(hasVariant(variants, 0, false));
        assertTrue(hasVariant(variants, 1, false));
        assertTrue(hasVariant(variants, 2, true));
        assertTrue(hasVariant(variants, 2, false));
    }

    @Test
    public void vanillaToolsAreIncludedOnlyInTheirOwnToolCategories() {
        assertTool(ItemCategory.PICKAXE, Items.DIAMOND_PICKAXE, true);
        assertTool(ItemCategory.PICKAXE, Items.DIAMOND_AXE, false);
        assertTool(ItemCategory.AXE, Items.DIAMOND_AXE, true);
        assertTool(ItemCategory.AXE, Items.DIAMOND_PICKAXE, false);
        assertTool(ItemCategory.SHOVEL, Items.DIAMOND_SHOVEL, true);
        assertTool(ItemCategory.SHOVEL, Items.DIAMOND_HOE, false);
        assertTool(ItemCategory.HOE, Items.DIAMOND_HOE, true);
        assertTool(ItemCategory.HOE, Items.DIAMOND_SHOVEL, false);
    }

    @Test
    public void representativeBlockSpeedClassifiesNonVanillaToolItems() {
        ItemStack stoneTool = new ItemStack(new StoneToolItem());

        CategorizedItem pickaxeResult = provider.classify(stoneTool, ItemCategory.PICKAXE);

        assertNotNull(pickaxeResult);
        assertEquals(8.0, pickaxeResult.getStat(SortCriteria.MINING_SPEED), EPSILON);
        assertNull(provider.classify(stoneTool, ItemCategory.AXE));
    }

    @Test
    public void meleeArmorAndRangedItemsAreClassified() {
        assertTrue(contains(provider.query(ItemCategory.MELEE_WEAPONS, SortCriteria.DPS, false), Items.DIAMOND_SWORD));
        assertTrue(contains(provider.query(ItemCategory.HELMET, SortCriteria.ARMOR, false), Items.DIAMOND_HELMET));
        assertFalse(contains(provider.query(ItemCategory.HELMET, SortCriteria.ARMOR, false), Items.DIAMOND_CHESTPLATE));
        assertTrue(contains(provider.query(ItemCategory.RANGED_WEAPONS, SortCriteria.DURABILITY, false), Items.BOW));
    }

    @Test
    public void meleeDpsIsDamageMultipliedBySpeed() {
        CategorizedItem sword = requireItem(
                provider.query(ItemCategory.MELEE_WEAPONS, SortCriteria.DPS, false), Items.DIAMOND_SWORD);

        assertEquals(sword.getStat(SortCriteria.ATTACK_DAMAGE) * sword.getStat(SortCriteria.ATTACK_SPEED),
                sword.getStat(SortCriteria.DPS), EPSILON);
    }

    @Test
    public void miningSortDirectionIsMonotonicAndDeterministic() {
        List<CategorizedItem> descending = provider.query(ItemCategory.AXE, SortCriteria.MINING_SPEED, false);
        List<CategorizedItem> descendingAgain = provider.query(ItemCategory.AXE, SortCriteria.MINING_SPEED, false);
        List<CategorizedItem> ascending = provider.query(ItemCategory.AXE, SortCriteria.MINING_SPEED, true);

        assertEquals(descending.size(), ascending.size());
        assertEquals(keysIn(descending), keysIn(descendingAgain));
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
            assertTrue(result.getStat(SortCriteria.DURABILITY) > 0.0);
        }
    }

    private static AttributeModifier modifier(String id, double amount, int operation) {
        return new AttributeModifier(UUID.fromString(id), "test modifier", amount, operation);
    }

    private static boolean contains(List<CategorizedItem> results, Item item) {
        for (CategorizedItem result : results) {
            if (result.getStack().getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static CategorizedItem requireItem(List<CategorizedItem> results, Item item) {
        for (CategorizedItem result : results) {
            if (result.getStack().getItem() == item) {
                return result;
            }
        }
        fail("Missing item " + item);
        throw new AssertionError();
    }

    private static List<String> keysIn(List<CategorizedItem> results) {
        List<String> keys = new ArrayList<String>();
        for (CategorizedItem result : results) {
            keys.add(String.valueOf(result.getStack().getItem().getRegistryName())
                    + ':' + result.getStack().getMetadata());
        }
        return keys;
    }

    private static boolean hasVariant(List<ItemStack> variants, int metadata, boolean tagged) {
        for (ItemStack variant : variants) {
            if (variant.getMetadata() == metadata && variant.hasTagCompound() == tagged) {
                return true;
            }
        }
        return false;
    }

    private static final class MetadataVariantItem extends Item {
        private MetadataVariantItem() {
            setHasSubtypes(true);
            setCreativeTab(CreativeTabs.TOOLS);
        }

        @Override
        public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
            if (!isInCreativeTab(tab)) {
                return;
            }
            items.add(new ItemStack(this, 1, 0));
            items.add(new ItemStack(this, 1, 1));
            items.add(new ItemStack(this, 1, 1));
            items.add(taggedVariant(2));
            items.add(taggedVariant(2));
            items.add(new ItemStack(this, 1, 2));
        }

        private ItemStack taggedVariant(int metadata) {
            ItemStack stack = new ItemStack(this, 1, metadata);
            NBTTagCompound tag = new NBTTagCompound();
            tag.setBoolean("variant", true);
            stack.setTagCompound(tag);
            return stack;
        }
    }

    private static final class StoneToolItem extends Item {
        @Override
        public float getDestroySpeed(ItemStack stack, IBlockState state) {
            return state.getBlock() == Blocks.STONE ? 8.0F : 1.0F;
        }
    }
}
