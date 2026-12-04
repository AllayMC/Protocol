package org.cloudburstmc.protocol.bedrock.codec.netease.serializer;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v766_netease.Bedrock_v766_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v819_netease.Bedrock_v819_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v860_netease.Bedrock_v860_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v898_netease.Bedrock_v898_NetEase;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.data.skin.ImageData;
import org.cloudburstmc.protocol.bedrock.data.skin.SerializedSkin;
import org.cloudburstmc.protocol.bedrock.packet.SyncSkinPacket;
import org.cloudburstmc.protocol.bedrock.util.VarInts;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SyncSkinSerializerTest {

    @Test
    void registeredFromV819NetEaseOnward() {
        assertNull(Bedrock_v766_NetEase.CODEC.getPacketDefinition(SyncSkinPacket.class));
        for (BedrockCodec codec : new BedrockCodec[]{
                Bedrock_v819_NetEase.CODEC,
                Bedrock_v860_NetEase.CODEC,
                Bedrock_v898_NetEase.CODEC
        }) {
            var def = codec.getPacketDefinition(SyncSkinPacket.class);
            assertNotNull(def, "v" + codec.getProtocolVersion());
            assertEquals(236, def.id());
        }
    }

    @Test
    void encodesInterleavedRoundsAndTrailingSkin() {
        BedrockCodecHelper helper = Bedrock_v860_NetEase.CODEC.createHelper();
        UUID uuid1 = UUID.fromString("11111111-2222-3333-4444-555555555555");
        UUID uuid2 = UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

        SyncSkinPacket.SyncSkinEntry e1 = new SyncSkinPacket.SyncSkinEntry();
        e1.setFlag(true);
        e1.setUuid(uuid1);
        e1.setSkinBytes(new byte[]{1, 2, 3});
        e1.setUdid("uid-1");
        e1.setExtraData("extra-1");
        e1.setItemId("item-1");

        SyncSkinPacket.SyncSkinEntry e2 = new SyncSkinPacket.SyncSkinEntry();
        e2.setFlag(false);
        e2.setUuid(uuid2);
        e2.setSkinBytes(new byte[]{4, 5});
        e2.setUdid("uid-2");
        e2.setExtraData("extra-2");
        e2.setItemId("item-2");

        SyncSkinPacket packet = new SyncSkinPacket();
        packet.getEntries().add(e1);
        packet.getEntries().add(e2);
        packet.setSkin(minimalSkin("tail-skin"));

        ByteBuf buffer = Unpooled.buffer();
        try {
            SyncSkinSerializer.INSTANCE.serialize(buffer, helper, packet);

            // Independent wire layout verification: count, round 1 (flag+uuid+bytes), round 2 (udid),
            // round 3 (extraData), round 4 (itemId), trailing SerializedSkin.
            ByteBuf wire = buffer.duplicate();
            assertEquals(2, VarInts.readUnsignedInt(wire));

            assertTrue(wire.readBoolean());
            assertEquals(uuid1, helper.readUuid(wire));
            assertArrayEquals(new byte[]{1, 2, 3}, helper.readByteArray(wire));
            assertFalse(wire.readBoolean());
            assertEquals(uuid2, helper.readUuid(wire));
            assertArrayEquals(new byte[]{4, 5}, helper.readByteArray(wire));

            assertEquals("uid-1", helper.readString(wire));
            assertEquals("uid-2", helper.readString(wire));
            assertEquals("extra-1", helper.readString(wire));
            assertEquals("extra-2", helper.readString(wire));
            assertEquals("item-1", helper.readString(wire));
            assertEquals("item-2", helper.readString(wire));
            assertEquals("tail-skin", helper.readSkin(wire).getSkinId());
            assertFalse(wire.isReadable());

            SyncSkinPacket decoded = (SyncSkinPacket) Bedrock_v860_NetEase.CODEC.tryDecode(
                    helper, buffer, 236, PacketRecipient.SERVER);
            assertEquals(2, decoded.getEntries().size());
            assertEquals("uid-1", decoded.getEntries().get(0).getUdid());
            assertEquals("item-2", decoded.getEntries().get(1).getItemId());
            assertEquals("tail-skin", decoded.getSkin().getSkinId());
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    static SerializedSkin minimalSkin(String skinId) {
        return SerializedSkin.builder()
                .skinId(skinId)
                .playFabId("")
                .skinResourcePatch("{}")
                .skinData(ImageData.EMPTY)
                .capeData(ImageData.EMPTY)
                .geometryData("")
                .geometryDataEngineVersion("")
                .animationData("")
                .capeId("")
                .fullSkinId(skinId)
                .armSize("wide")
                .skinColor("#0")
                .build();
    }
}
