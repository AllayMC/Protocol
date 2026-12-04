package org.cloudburstmc.protocol.bedrock.codec.netease.serializer;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v686_netease.Bedrock_v686_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v766_netease.Bedrock_v766_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v819_netease.Bedrock_v819_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v860_netease.Bedrock_v860_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v898_netease.Bedrock_v898_NetEase;
import org.cloudburstmc.protocol.bedrock.data.BuildPlatform;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerListNetEaseSerializerTest {

    @Test
    void encodesFiveInterleavedNetEaseArraysOnAdd() {
        for (BedrockCodec codec : new BedrockCodec[]{
                Bedrock_v686_NetEase.CODEC,
                Bedrock_v766_NetEase.CODEC,
                Bedrock_v819_NetEase.CODEC,
                Bedrock_v860_NetEase.CODEC,
                Bedrock_v898_NetEase.CODEC
        }) {
            BedrockCodecHelper helper = codec.createHelper();
            PlayerListPacket packet = new PlayerListPacket();
            packet.setAction(PlayerListPacket.Action.ADD);

            PlayerListPacket.Entry entry1 = buildEntry(
                    UUID.fromString("11111111-1111-1111-1111-111111111111"), 1L, "Alice",
                    true, false, new byte[]{0x10, 0x20}, 7, true);
            PlayerListPacket.Entry entry2 = buildEntry(
                    UUID.fromString("22222222-2222-2222-2222-222222222222"), 2L, "Bob",
                    false, true, new byte[]{0x30}, 42, false);
            packet.getEntries().add(entry1);
            packet.getEntries().add(entry2);

            ByteBuf buffer = Unpooled.buffer();
            try {
                codec.tryEncode(helper, buffer, packet);

                // Verify the trailing 5 interleaved NetEase arrays independently from the tail of the frame:
                // 2*vipFormatName(bool) + 2*nameTagName(bool) + bloom1(len=2 + 2B) + bloom2(len=1 + 1B)
                // + 2*growthLevel(intLE=4B) + 2*hideUserDataScreen(bool) = 2 + 2 + 3 + 2 + 8 + 2 = 19 bytes.
                int tailStart = buffer.writerIndex() - 19;
                ByteBuf tail = buffer.slice(tailStart, 19);
                assertTrue(tail.readBoolean());
                assertFalse(tail.readBoolean());
                assertFalse(tail.readBoolean());
                assertTrue(tail.readBoolean());
                assertArrayEquals(new byte[]{0x10, 0x20}, helper.readByteArray(tail));
                assertArrayEquals(new byte[]{0x30}, helper.readByteArray(tail));
                assertEquals(7, tail.readIntLE());
                assertEquals(42, tail.readIntLE());
                assertTrue(tail.readBoolean());
                assertFalse(tail.readBoolean());
                assertFalse(tail.isReadable());

                int id = codec.getPacketDefinition(PlayerListPacket.class).id();
                PlayerListPacket decoded = (PlayerListPacket) codec.tryDecode(helper, buffer, id, PacketRecipient.CLIENT);
                assertFalse(buffer.isReadable());
                assertEquals(2, decoded.getEntries().size());
                assertTrue(decoded.getEntries().get(0).isVipFormatName());
                assertFalse(decoded.getEntries().get(0).isNameTagName());
                assertArrayEquals(new byte[]{0x10, 0x20}, decoded.getEntries().get(0).getBloomData());
                assertEquals(7, decoded.getEntries().get(0).getGrowthLevel());
                assertTrue(decoded.getEntries().get(0).isHideUserDataScreen());
                assertFalse(decoded.getEntries().get(1).isVipFormatName());
                assertTrue(decoded.getEntries().get(1).isNameTagName());
                assertArrayEquals(new byte[]{0x30}, decoded.getEntries().get(1).getBloomData());
                assertEquals(42, decoded.getEntries().get(1).getGrowthLevel());
                assertFalse(decoded.getEntries().get(1).isHideUserDataScreen());
            } finally {
                buffer.release();
            }
        }
    }

    @Test
    void removeActionHasNoNetEaseTail() {
        BedrockCodec codec = Bedrock_v898_NetEase.CODEC;
        BedrockCodecHelper helper = codec.createHelper();
        PlayerListPacket packet = new PlayerListPacket();
        packet.setAction(PlayerListPacket.Action.REMOVE);
        packet.getEntries().add(new PlayerListPacket.Entry(UUID.fromString("33333333-3333-3333-3333-333333333333")));

        ByteBuf buffer = Unpooled.buffer();
        try {
            codec.tryEncode(helper, buffer, packet);
            // 1 byte action + 1 byte count(1) + 16 bytes UUID
            assertEquals(18, buffer.readableBytes());
            int id = codec.getPacketDefinition(PlayerListPacket.class).id();
            PlayerListPacket decoded = (PlayerListPacket) codec.tryDecode(helper, buffer, id, PacketRecipient.CLIENT);
            assertEquals(PlayerListPacket.Action.REMOVE, decoded.getAction());
            assertEquals(1, decoded.getEntries().size());
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    private static PlayerListPacket.Entry buildEntry(UUID uuid, long entityId, String name,
                                                     boolean vipFormatName, boolean nameTagName,
                                                     byte[] bloomData, int growthLevel, boolean hideUserDataScreen) {
        PlayerListPacket.Entry entry = new PlayerListPacket.Entry(uuid);
        entry.setEntityId(entityId);
        entry.setName(name);
        entry.setXuid("");
        entry.setPlatformChatId("");
        entry.setBuildPlatform(BuildPlatform.GOOGLE);
        entry.setSkin(SyncSkinSerializerTest.minimalSkin(name));
        entry.setTrustedSkin(true);
        entry.setColor(Color.WHITE);
        entry.setVipFormatName(vipFormatName);
        entry.setNameTagName(nameTagName);
        entry.setBloomData(bloomData);
        entry.setGrowthLevel(growthLevel);
        entry.setHideUserDataScreen(hideUserDataScreen);
        return entry;
    }
}
