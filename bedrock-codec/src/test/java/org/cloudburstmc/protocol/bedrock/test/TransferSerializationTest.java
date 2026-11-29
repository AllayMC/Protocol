package org.cloudburstmc.protocol.bedrock.test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.packet.TransferPacket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class TransferSerializationTest {

    private static final BedrockCodec CODEC = Bedrock_v2225.CODEC;

    @ParameterizedTest
    @ValueSource(ints = {19132, 32768, 40000, 65535})
    void portIsDecodedAsUnsignedShort(int port) {
        BedrockCodecHelper helper = CODEC.createHelper();
        TransferPacket packet = new TransferPacket();
        packet.setAddress("example.com");
        packet.setPort(port);

        ByteBuf actual = Unpooled.buffer();
        ByteBuf expected = Unpooled.buffer();
        try {
            CODEC.tryEncode(helper, actual, packet);

            helper.writeString(expected, "example.com");
            expected.writeShortLE(port);
            expected.writeBoolean(false); // reloadWorld
            expected.writeBoolean(false); // gatheringsConfigurationJoinInfo absent
            assertEquals(expected, actual);

            int id = CODEC.getPacketDefinition(TransferPacket.class).id();
            TransferPacket decoded = (TransferPacket) CODEC.tryDecode(helper, actual, id, PacketRecipient.CLIENT);
            assertFalse(actual.isReadable());
            assertEquals("example.com", decoded.getAddress());
            assertEquals(port, decoded.getPort());
        } finally {
            actual.release();
            expected.release();
        }
    }
}
