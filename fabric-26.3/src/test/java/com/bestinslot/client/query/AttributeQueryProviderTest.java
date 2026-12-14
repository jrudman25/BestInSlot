package com.bestinslot.client.query;

import net.minecraft.SharedConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AttributeQueryProviderTest {
    private static final double EPSILON = 1.0e-9;

    @BeforeClass
    public static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    public void mixedAttributeModifiersAreGroupedByOperation() {
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, modifier("multiply_base_first", 1.0,
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, modifier("add_after_multiply_base", 2.0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, modifier("multiply_total_first", 0.5,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_DAMAGE, modifier("multiply_total_second", 0.25,
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
                .build();

        double result = AttributeQueryProvider.attributeValue(
                modifiers, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND, 1.0);

        assertEquals(11.25, result, EPSILON);
    }

    @Test
    public void attributeCalculationOnlyUsesTheRequestedSlot() {
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, modifier("mainhand_bonus", 2.0,
                        AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();

        assertEquals(3.0, AttributeQueryProvider.attributeValue(
                modifiers, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND, 1.0), EPSILON);
        assertEquals(1.0, AttributeQueryProvider.attributeValue(
                modifiers, Attributes.ATTACK_DAMAGE, EquipmentSlot.CHEST, 1.0), EPSILON);
    }

    private static AttributeModifier modifier(String name, double amount, AttributeModifier.Operation operation) {
        return new AttributeModifier(Identifier.parse("bestinslot:test/" + name), amount, operation);
    }
}
