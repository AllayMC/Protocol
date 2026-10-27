package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.data.diagnostics.SystemCategory;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundDiagnosticsPacket;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundDiagnosticsPacket.EntityDiagnostics;
import org.cloudburstmc.protocol.bedrock.util.VarInts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ServerboundDiagnosticsSerializationTest {

    private static final BedrockCodec CODEC = Bedrock_v2225.CODEC;

    @Test
    void v2225AbsentOptionalsMatchWireLayout() {
        ServerboundDiagnosticsPacket packet = new ServerboundDiagnosticsPacket();
        EntityDiagnostics entity = new EntityDiagnostics();
        entity.setDisplayName("Pig");
        entity.setEntity("minecraft:pig");
        entity.setTimeInNs(1234L);
        entity.setPercentOfTotal(25);
        packet.getEntityDiagnostics().add(entity);

        BedrockCodecHelper helper = CODEC.createHelper();
        ByteBuf actual = Unpooled.buffer();
        ByteBuf expected = Unpooled.buffer();
        try {
            CODEC.tryEncode(helper, actual, packet);

            // 9 float metrics
            for (int i = 0; i < 9; i++) {
                expected.writeFloatLE(0f);
            }
            VarInts.writeUnsignedInt(expected, 0); // memoryCategoryValues
            VarInts.writeUnsignedInt(expected, 1); // entityDiagnostics
            helper.writeString(expected, "Pig");
            helper.writeString(expected, "minecraft:pig");
            expected.writeLongLE(1234L);
            expected.writeByte(25);
            expected.writeBoolean(false); // optional position absent
            expected.writeBoolean(false); // optional dimension absent
            VarInts.writeUnsignedInt(expected, 0); // systemDiagnostics
            expected.writeBoolean(false); // optional systemCategories absent
            VarInts.writeUnsignedInt(expected, 0); // whiskerScopes

            assertEquals(expected, actual);

            int id = CODEC.getPacketDefinition(ServerboundDiagnosticsPacket.class).id();
            ServerboundDiagnosticsPacket decoded = (ServerboundDiagnosticsPacket) CODEC.tryDecode(
                    helper, actual, id, PacketRecipient.SERVER);
            assertFalse(actual.isReadable());
            assertEquals(1, decoded.getEntityDiagnostics().size());
            EntityDiagnostics decodedEntity = decoded.getEntityDiagnostics().get(0);
            assertEquals("Pig", decodedEntity.getDisplayName());
            assertEquals("minecraft:pig", decodedEntity.getEntity());
            assertEquals(1234L, decodedEntity.getTimeInNs());
            assertEquals(25, decodedEntity.getPercentOfTotal());
            assertNull(decodedEntity.getPosition());
            assertNull(decodedEntity.getDimension());
            assertTrue(decoded.getSystemCategories().isEmpty());
        } finally {
            actual.release();
            expected.release();
        }
    }

    @Test
    void v2225PresentOptionalsRoundTrip() {
        ServerboundDiagnosticsPacket packet = new ServerboundDiagnosticsPacket();
        EntityDiagnostics entity = new EntityDiagnostics();
        entity.setDisplayName("Zombie");
        entity.setEntity("minecraft:zombie");
        entity.setTimeInNs(5678L);
        entity.setPercentOfTotal(50);
        entity.setPosition(Vector3f.from(1.5f, 64f, -3.25f));
        entity.setDimension("overworld");
        packet.getEntityDiagnostics().add(entity);
        packet.getSystemCategories().add(new SystemCategory("ai", 7L));

        BedrockCodecHelper helper = CODEC.createHelper();
        ByteBuf buffer = Unpooled.buffer();
        try {
            CODEC.tryEncode(helper, buffer, packet);
            int id = CODEC.getPacketDefinition(ServerboundDiagnosticsPacket.class).id();
            ServerboundDiagnosticsPacket decoded = (ServerboundDiagnosticsPacket) CODEC.tryDecode(
                    helper, buffer, id, PacketRecipient.SERVER);
            assertFalse(buffer.isReadable());
            assertEquals(packet, decoded);
        } finally {
            buffer.release();
        }
    }
}
