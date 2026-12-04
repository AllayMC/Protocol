package org.cloudburstmc.protocol.bedrock.codec.netease;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v686_netease.Bedrock_v686_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v766_netease.Bedrock_v766_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v819_netease.Bedrock_v819_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v860_netease.Bedrock_v860_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v898_netease.Bedrock_v898_NetEase;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.util.VarInts;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetEaseCodecUtilsTest {

    @Test
    void v686AndV766ShiftAuthInputFlagsByOneStartingAtReceivedServerData() {
        for (BedrockCodecHelper helper : new BedrockCodecHelper[]{
                Bedrock_v686_NetEase.CODEC.createHelper(),
                Bedrock_v766_NetEase.CODEC.createHelper()
        }) {
            assertWireBitMapping(helper, 1);
        }
    }

    @Test
    void v819V860AndV898ShiftAuthInputFlagsByTwoStartingAtReceivedServerData() {
        for (BedrockCodecHelper helper : new BedrockCodecHelper[]{
                Bedrock_v819_NetEase.CODEC.createHelper(),
                Bedrock_v860_NetEase.CODEC.createHelper(),
                Bedrock_v898_NetEase.CODEC.createHelper()
        }) {
            assertWireBitMapping(helper, 2);
        }
    }

    private static void assertWireBitMapping(BedrockCodecHelper helper, int extraFlags) {
        int start = PlayerAuthInputData.RECEIVED_SERVER_DATA.ordinal();
        Set<PlayerAuthInputData> input = EnumSet.of(
                PlayerAuthInputData.STOP_FLYING,
                PlayerAuthInputData.RECEIVED_SERVER_DATA,
                PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE,
                PlayerAuthInputData.SNEAK_CURRENT_RAW
        );

        ByteBuf buffer = Unpooled.buffer();
        try {
            helper.writeLargeVarIntFlags(buffer, input, PlayerAuthInputData.class);
            BigInteger wire = VarInts.readUnsignedBigVarInt(buffer.duplicate(), 128);
            assertTrue(wire.testBit(PlayerAuthInputData.STOP_FLYING.ordinal()));
            for (int i = 0; i < extraFlags; i++) {
                assertFalse(wire.testBit(start + i), "NetEase private slot must stay clear on write");
            }
            assertTrue(wire.testBit(PlayerAuthInputData.RECEIVED_SERVER_DATA.ordinal() + extraFlags));
            assertTrue(wire.testBit(PlayerAuthInputData.IN_CLIENT_PREDICTED_IN_VEHICLE.ordinal() + extraFlags));
            assertTrue(wire.testBit(PlayerAuthInputData.SNEAK_CURRENT_RAW.ordinal() + extraFlags));

            // Inject NetEase-only private bits into the wire value and verify read skips them.
            BigInteger wireWithNetEaseBits = wire;
            for (int i = 0; i < extraFlags; i++) {
                wireWithNetEaseBits = wireWithNetEaseBits.setBit(start + i);
            }
            buffer.clear();
            VarInts.writeUnsignedBigVarInt(buffer, wireWithNetEaseBits);

            Set<PlayerAuthInputData> decoded = EnumSet.noneOf(PlayerAuthInputData.class);
            helper.readLargeVarIntFlags(buffer, decoded, PlayerAuthInputData.class);
            assertEquals(input, decoded);
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }
}
