package org.cloudburstmc.protocol.bedrock.codec.v860_netease.serializer;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v860_netease.Bedrock_v860_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v898.Bedrock_v898;
import org.cloudburstmc.protocol.bedrock.codec.v898_netease.Bedrock_v898_NetEase;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryLayout;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabLeft;
import org.cloudburstmc.protocol.bedrock.data.inventory.InventoryTabRight;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerInventoryOptionsPacket;
import org.cloudburstmc.protocol.bedrock.util.VarInts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SetPlayerInventoryOptionsSerializer_v860_NetEaseTest {

    @Test
    void trailingVarintWrittenOnlyOnV860NetEase() {
        byte[] v860Bytes = encode(Bedrock_v860_NetEase.CODEC, 5);
        byte[] v898NetEaseBytes = encode(Bedrock_v898_NetEase.CODEC, 5);
        byte[] v898StandardBytes = encode(Bedrock_v898.CODEC, 5);

        assertEquals(v898StandardBytes.length, v898NetEaseBytes.length);
        assertEquals(v898StandardBytes.length + 1, v860Bytes.length);
        assertEquals(5, v860Bytes[v860Bytes.length - 1] & 0xFF);

        ByteBuf buffer = Unpooled.wrappedBuffer(v860Bytes);
        try {
            BedrockCodecHelper helper = Bedrock_v860_NetEase.CODEC.createHelper();
            int id = Bedrock_v860_NetEase.CODEC.getPacketDefinition(SetPlayerInventoryOptionsPacket.class).id();
            SetPlayerInventoryOptionsPacket decoded = (SetPlayerInventoryOptionsPacket)
                    Bedrock_v860_NetEase.CODEC.tryDecode(helper, buffer, id, PacketRecipient.SERVER);
            assertEquals(5, decoded.getTrailingVarint());
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    @Test
    void wireLayoutMatchesStandardFiveFieldsPlusUnsignedVarint() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            SetPlayerInventoryOptionsPacket packet = buildPacket(300);
            SetPlayerInventoryOptionsSerializer_v860_NetEase.INSTANCE.serialize(buffer, null, packet);

            assertEquals(InventoryTabLeft.RECIPE_CONSTRUCTION.ordinal(), VarInts.readInt(buffer));
            assertEquals(InventoryTabRight.CRAFTING.ordinal(), VarInts.readInt(buffer));
            assertEquals(true, buffer.readBoolean());
            assertEquals(InventoryLayout.INVENTORY_ONLY.ordinal(), VarInts.readInt(buffer));
            assertEquals(InventoryLayout.RECIPE_BOOK_ONLY.ordinal(), VarInts.readInt(buffer));
            assertEquals(300, VarInts.readUnsignedInt(buffer));
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    private static byte[] encode(BedrockCodec codec, int trailingVarint) {
        ByteBuf buffer = Unpooled.buffer();
        try {
            codec.tryEncode(codec.createHelper(), buffer, buildPacket(trailingVarint));
            byte[] out = new byte[buffer.readableBytes()];
            buffer.readBytes(out);
            return out;
        } finally {
            buffer.release();
        }
    }

    private static SetPlayerInventoryOptionsPacket buildPacket(int trailingVarint) {
        SetPlayerInventoryOptionsPacket packet = new SetPlayerInventoryOptionsPacket();
        packet.setLeftTab(InventoryTabLeft.RECIPE_CONSTRUCTION);
        packet.setRightTab(InventoryTabRight.CRAFTING);
        packet.setFiltering(true);
        packet.setLayout(InventoryLayout.INVENTORY_ONLY);
        packet.setCraftingLayout(InventoryLayout.RECIPE_BOOK_ONLY);
        packet.setTrailingVarint(trailingVarint);
        return packet;
    }
}
