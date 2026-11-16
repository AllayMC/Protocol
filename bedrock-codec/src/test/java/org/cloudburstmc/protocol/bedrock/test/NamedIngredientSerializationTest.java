package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.DefaultDescriptor;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.cloudburstmc.protocol.bedrock.definition.SimpleDefinitionRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NamedIngredientSerializationTest {

    private static final ItemDefinition OAK_PLANKS = new SimpleItemDefinition("minecraft:oak_planks", 5, false);

    private static BedrockCodecHelper v2225Helper() {
        BedrockCodecHelper helper = Bedrock_v2225.CODEC.createHelper();
        helper.setItemDefinitions(SimpleDefinitionRegistry.<ItemDefinition>builder()
                .add(OAK_PLANKS)
                .build());
        return helper;
    }

    @Test
    void v2225PreservesAuxSuffixWhileResolvingBaseDefinition() {
        BedrockCodecHelper helper = v2225Helper();
        ItemDescriptorWithCount original = new ItemDescriptorWithCount(
                new DefaultDescriptor(OAK_PLANKS, 2, "minecraft:oak_planks:2"), 4);

        ByteBuf buffer = Unpooled.buffer();
        try {
            helper.writeIngredient(buffer, original);
            ItemDescriptorWithCount decoded = helper.readIngredient(buffer);
            assertFalse(buffer.isReadable());

            DefaultDescriptor descriptor = assertInstanceOf(DefaultDescriptor.class, decoded.descriptor());
            assertEquals(OAK_PLANKS, descriptor.itemId());
            assertEquals(2, descriptor.auxValue());
            assertEquals("minecraft:oak_planks:2", descriptor.identifier());
            assertEquals(4, decoded.count());
        } finally {
            buffer.release();
        }
    }

    @Test
    void v2168PreservesUnresolvedWireIdentifier() {
        BedrockCodecHelper helper = Bedrock_v2168.CODEC.createHelper();
        helper.setItemDefinitions(SimpleDefinitionRegistry.<ItemDefinition>builder().build());

        ItemDescriptorWithCount original = new ItemDescriptorWithCount(
                new DefaultDescriptor(null, 0, "custom:unknown_item"), 1);

        ByteBuf buffer = Unpooled.buffer();
        try {
            helper.writeIngredient(buffer, original);
            ItemDescriptorWithCount decoded = helper.readIngredient(buffer);
            assertFalse(buffer.isReadable());

            DefaultDescriptor descriptor = assertInstanceOf(DefaultDescriptor.class, decoded.descriptor());
            assertNull(descriptor.itemId());
            assertEquals("custom:unknown_item", descriptor.identifier());
        } finally {
            buffer.release();
        }
    }

    @Test
    void twoArgConstructorPopulatesIdentifierFromDefinition() {
        DefaultDescriptor withDef = new DefaultDescriptor(OAK_PLANKS, 0);
        assertEquals("minecraft:oak_planks", withDef.identifier());

        DefaultDescriptor withoutDef = new DefaultDescriptor(null, 0);
        assertNull(withoutDef.identifier());
    }
}
