package com.bestinslot.client.query;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

public class ItemCategoryTest {
    @Test
    public void axesHaveTheirOwnToolCategoryAndSorts() {
        assertArrayEquals(new SortCriteria[]{
                SortCriteria.MINING_SPEED,
                SortCriteria.ATTACK_DAMAGE,
                SortCriteria.DURABILITY
        }, ItemCategory.AXE.getApplicableSorts());
    }

    @Test
    public void everyCategoryHasAnApplicableDefaultSort() {
        for (ItemCategory category : ItemCategory.values()) {
            SortCriteria defaultSort = category.getDefaultSort();
            boolean applicable = false;
            for (SortCriteria sort : category.getApplicableSorts()) {
                applicable |= sort == defaultSort;
            }
            assertTrue(category + " default sort is not applicable", applicable);
        }
    }
}
