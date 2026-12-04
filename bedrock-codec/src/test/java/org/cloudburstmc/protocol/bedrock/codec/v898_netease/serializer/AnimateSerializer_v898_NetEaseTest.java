package org.cloudburstmc.protocol.bedrock.codec.v898_netease.serializer;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v898_netease.Bedrock_v898_NetEase;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AnimateSerializer_v898_NetEaseTest {

    @Test
    void encodesAttackIdAsSignedZigzagVarLong() {
        assertTailByteAndDecode(1L, 0x02);
        assertTailByteAndDecode(-1L, 0x01);
        assertTailByteAndDecode(0L, 0x00);
    }

    private static void assertTailByteAndDecode(long attackId, int expectedLastByte) {
        BedrockCodec codec = Bedrock_v898_NetEase.CODEC;
        BedrockCodecHelper helper = codec.createHelper();
        AnimatePacket packet = new AnimatePacket();
        packet.setAction(AnimatePacket.Action.SWING_ARM);
        packet.setRuntimeEntityId(42L);
        packet.setData(0.0f);
        packet.setSwingSource(AnimatePacket.SwingSource.NONE);
        packet.setAttackId(attackId);

        ByteBuf buffer = Unpooled.buffer();
        try {
            codec.tryEncode(helper, buffer, packet);
            assertEquals(expectedLastByte, buffer.getUnsignedByte(buffer.writerIndex() - 1));

            int id = codec.getPacketDefinition(AnimatePacket.class).id();
            AnimatePacket decoded = (AnimatePacket) codec.tryDecode(helper, buffer, id, PacketRecipient.CLIENT);
            assertEquals(attackId, decoded.getAttackId());
            assertEquals(AnimatePacket.Action.SWING_ARM, decoded.getAction());
            assertEquals(42L, decoded.getRuntimeEntityId());
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }
}
