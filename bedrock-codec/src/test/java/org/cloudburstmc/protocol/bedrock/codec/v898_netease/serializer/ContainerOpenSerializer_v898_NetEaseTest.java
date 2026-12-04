package org.cloudburstmc.protocol.bedrock.codec.v898_netease.serializer;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v898_netease.Bedrock_v898_NetEase;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.packet.ContainerOpenPacket;
import org.cloudburstmc.protocol.bedrock.util.VarInts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContainerOpenSerializer_v898_NetEaseTest {

    @Test
    void encodesV898NetEaseTailFields() {
        BedrockCodec codec = Bedrock_v898_NetEase.CODEC;
        BedrockCodecHelper helper = codec.createHelper();

        ContainerOpenPacket packet = new ContainerOpenPacket();
        packet.setId((byte) 3);
        packet.setType(ContainerType.CONTAINER);
        packet.setBlockPosition(Vector3i.from(10, 64, -5));
        packet.setUniqueEntityId(-1L);
        packet.setIgnoreBlock(true);
        packet.setScreenName("custom_chest");
        packet.setCustomDescription("Shop Inventory");
        packet.setClosedDropItem(true);

        ByteBuf buffer = Unpooled.buffer();
        try {
            codec.tryEncode(helper, buffer, packet);

            ByteBuf wire = buffer.duplicate();
            assertEquals(3, wire.readByte());
            assertEquals(ContainerType.CONTAINER.getId(), wire.readByte());
            assertEquals(Vector3i.from(10, 64, -5), helper.readBlockPosition(wire));
            assertEquals(-1L, VarInts.readLong(wire));
            assertTrue(wire.readBoolean());
            assertEquals("custom_chest", helper.readString(wire));
            assertEquals("Shop Inventory", helper.readString(wire));
            assertTrue(wire.readBoolean());
            assertFalse(wire.isReadable());

            int id = codec.getPacketDefinition(ContainerOpenPacket.class).id();
            ContainerOpenPacket decoded = (ContainerOpenPacket) codec.tryDecode(helper, buffer, id, PacketRecipient.CLIENT);
            assertTrue(decoded.isIgnoreBlock());
            assertEquals("custom_chest", decoded.getScreenName());
            assertEquals("Shop Inventory", decoded.getCustomDescription());
            assertTrue(decoded.isClosedDropItem());
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }
}
