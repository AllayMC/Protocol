package org.cloudburstmc.protocol.bedrock.codec.netease.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketSerializer;
import org.cloudburstmc.protocol.bedrock.packet.SyncSkinPacket;
import org.cloudburstmc.protocol.bedrock.util.VarInts;

import java.util.List;

/**
 * Serializer for NetEase {@link SyncSkinPacket}.
 *
 * <p>Entries are serialized in four interleaved passes (not per-entry): round 1 writes
 * {@code flag}, {@code uuid}, and {@code skinBytes}; round 2 writes {@code udid}; round 3 writes
 * {@code extraData}; round 4 writes {@code itemId}. A trailing {@code SerializedSkin} always
 * follows even when the entry list is empty.</p>
 */
public class SyncSkinSerializer implements BedrockPacketSerializer<SyncSkinPacket> {
    public static final SyncSkinSerializer INSTANCE = new SyncSkinSerializer();

    private static final byte[] EMPTY_BYTES = new byte[0];

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, SyncSkinPacket packet) {
        List<SyncSkinPacket.SyncSkinEntry> entries = packet.getEntries();
        VarInts.writeUnsignedInt(buffer, entries.size());

        for (SyncSkinPacket.SyncSkinEntry entry : entries) {
            buffer.writeBoolean(entry.isFlag());
            helper.writeUuid(buffer, entry.getUuid());
            byte[] skinBytes = entry.getSkinBytes();
            helper.writeByteArray(buffer, skinBytes != null ? skinBytes : EMPTY_BYTES);
        }

        for (SyncSkinPacket.SyncSkinEntry entry : entries) {
            String udid = entry.getUdid();
            helper.writeString(buffer, udid != null ? udid : "");
        }

        for (SyncSkinPacket.SyncSkinEntry entry : entries) {
            String extraData = entry.getExtraData();
            helper.writeString(buffer, extraData != null ? extraData : "");
        }

        for (SyncSkinPacket.SyncSkinEntry entry : entries) {
            String itemId = entry.getItemId();
            helper.writeString(buffer, itemId != null ? itemId : "");
        }

        helper.writeSkin(buffer, packet.getSkin());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, SyncSkinPacket packet) {
        List<SyncSkinPacket.SyncSkinEntry> entries = packet.getEntries();
        helper.readArray(buffer, entries, (buf, h) -> {
            SyncSkinPacket.SyncSkinEntry entry = new SyncSkinPacket.SyncSkinEntry();
            entry.setFlag(buf.readBoolean());
            entry.setUuid(h.readUuid(buf));
            entry.setSkinBytes(h.readByteArray(buf));
            return entry;
        });

        for (SyncSkinPacket.SyncSkinEntry entry : entries) {
            entry.setUdid(helper.readString(buffer));
        }

        for (SyncSkinPacket.SyncSkinEntry entry : entries) {
            entry.setExtraData(helper.readString(buffer));
        }

        for (SyncSkinPacket.SyncSkinEntry entry : entries) {
            entry.setItemId(helper.readString(buffer));
        }

        packet.setSkin(helper.readSkin(buffer));
    }
}
