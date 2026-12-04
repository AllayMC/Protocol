package org.cloudburstmc.protocol.bedrock.codec.netease.serializer;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v630_netease.Bedrock_v630_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v860_netease.Bedrock_v860_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v898_netease.Bedrock_v898_NetEase;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.data.command.CommandOriginData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandOriginType;
import org.cloudburstmc.protocol.bedrock.packet.CommandRequestPacket;
import org.cloudburstmc.protocol.bedrock.util.VarInts;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandRequestNetEaseSerializerTest {

    @Test
    void preV898WritesUnlimitAfterVersion() {
        for (BedrockCodec codec : new BedrockCodec[]{Bedrock_v630_NetEase.CODEC, Bedrock_v860_NetEase.CODEC}) {
            BedrockCodecHelper helper = codec.createHelper();
            CommandRequestPacket packet = buildPacket();

            ByteBuf buffer = Unpooled.buffer();
            try {
                codec.tryEncode(helper, buffer, packet);

                ByteBuf wire = buffer.duplicate();
                assertEquals("/say hi", helper.readString(wire));
                helper.readCommandOrigin(wire);
                assertFalse(wire.readBoolean()); // internal
                assertEquals(36, VarInts.readInt(wire)); // version
                assertTrue(wire.readBoolean()); // unlimit at tail
                assertFalse(wire.isReadable());

                int id = codec.getPacketDefinition(CommandRequestPacket.class).id();
                CommandRequestPacket decoded = (CommandRequestPacket) codec.tryDecode(helper, buffer, id, PacketRecipient.SERVER);
                assertTrue(decoded.isUnlimit());
                assertEquals(36, decoded.getVersion());
                assertFalse(buffer.isReadable());
            } finally {
                buffer.release();
            }
        }
    }

    @Test
    void v898WritesUnlimitBetweenInternalAndVersionString() {
        BedrockCodec codec = Bedrock_v898_NetEase.CODEC;
        BedrockCodecHelper helper = codec.createHelper();
        CommandRequestPacket packet = buildPacket();

        ByteBuf buffer = Unpooled.buffer();
        try {
            codec.tryEncode(helper, buffer, packet);

            ByteBuf wire = buffer.duplicate();
            assertEquals("/say hi", helper.readString(wire));
            helper.readCommandOrigin(wire);
            assertFalse(wire.readBoolean()); // internal
            assertTrue(wire.readBoolean()); // unlimit before version
            assertEquals("latest", helper.readString(wire)); // version string
            assertFalse(wire.isReadable());

            int id = codec.getPacketDefinition(CommandRequestPacket.class).id();
            CommandRequestPacket decoded = (CommandRequestPacket) codec.tryDecode(helper, buffer, id, PacketRecipient.SERVER);
            assertTrue(decoded.isUnlimit());
            assertEquals("/say hi", decoded.getCommand());
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    private static CommandRequestPacket buildPacket() {
        CommandRequestPacket packet = new CommandRequestPacket();
        packet.setCommand("/say hi");
        packet.setCommandOriginData(new CommandOriginData(
                CommandOriginType.PLAYER,
                UUID.fromString("12345678-1234-5678-9abc-def012345678"),
                "req-1",
                99L));
        packet.setInternal(false);
        packet.setVersion(36);
        packet.setUnlimit(true);
        return packet;
    }
}
