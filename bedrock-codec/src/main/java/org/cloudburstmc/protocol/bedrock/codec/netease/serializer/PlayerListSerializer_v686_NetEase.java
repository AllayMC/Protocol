package org.cloudburstmc.protocol.bedrock.codec.netease.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v649.serializer.PlayerListSerializer_v649;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;

import java.util.List;

import static org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Action;
import static org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Entry;

/**
 * NetEase {@link PlayerListPacket} serializer for v686–v766 NetEase codecs.
 *
 * <p>Appends the five interleaved per-entry NetEase arrays after {@code isTrusted} on
 * {@link Action#ADD} packets: {@code vipFormatName}, {@code nameTagName}, {@code bloomData},
 * {@code growthLevel}, and {@code hideUserDataScreen}.</p>
 */
public class PlayerListSerializer_v686_NetEase extends PlayerListSerializer_v649 {
    public static final PlayerListSerializer_v686_NetEase INSTANCE = new PlayerListSerializer_v686_NetEase();

    private static final byte[] EMPTY_BYTES = new byte[0];

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, PlayerListPacket packet) {
        super.serialize(buffer, helper, packet);
        if (packet.getAction() == Action.ADD) {
            writeNetEaseTail(buffer, helper, packet.getEntries());
        }
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, PlayerListPacket packet) {
        super.deserialize(buffer, helper, packet);
        if (packet.getAction() == Action.ADD) {
            readNetEaseTail(buffer, helper, packet.getEntries());
        }
    }

    static void writeNetEaseTail(ByteBuf buffer, BedrockCodecHelper helper, List<Entry> entries) {
        for (Entry entry : entries) {
            buffer.writeBoolean(entry.isVipFormatName());
        }
        for (Entry entry : entries) {
            buffer.writeBoolean(entry.isNameTagName());
        }
        for (Entry entry : entries) {
            byte[] bloomData = entry.getBloomData();
            helper.writeByteArray(buffer, bloomData != null ? bloomData : EMPTY_BYTES);
        }
        for (Entry entry : entries) {
            buffer.writeIntLE(entry.getGrowthLevel());
        }
        for (Entry entry : entries) {
            buffer.writeBoolean(entry.isHideUserDataScreen());
        }
    }

    static void readNetEaseTail(ByteBuf buffer, BedrockCodecHelper helper, List<Entry> entries) {
        for (Entry entry : entries) {
            entry.setVipFormatName(buffer.readBoolean());
        }
        for (Entry entry : entries) {
            entry.setNameTagName(buffer.readBoolean());
        }
        for (Entry entry : entries) {
            entry.setBloomData(helper.readByteArray(buffer));
        }
        for (Entry entry : entries) {
            entry.setGrowthLevel(buffer.readIntLE());
        }
        for (Entry entry : entries) {
            entry.setHideUserDataScreen(buffer.readBoolean());
        }
    }
}
