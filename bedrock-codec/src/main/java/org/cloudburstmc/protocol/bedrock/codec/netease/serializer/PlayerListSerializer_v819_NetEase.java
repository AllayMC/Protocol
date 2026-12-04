package org.cloudburstmc.protocol.bedrock.codec.netease.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v800.serializer.PlayerListSerializer_v800;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;

import static org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Action;

/**
 * NetEase {@link PlayerListPacket} serializer for v819–v898 NetEase codecs, extending the v800
 * entry color layout with the five interleaved per-entry NetEase arrays on {@link Action#ADD}.
 */
public class PlayerListSerializer_v819_NetEase extends PlayerListSerializer_v800 {
    public static final PlayerListSerializer_v819_NetEase INSTANCE = new PlayerListSerializer_v819_NetEase();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, PlayerListPacket packet) {
        super.serialize(buffer, helper, packet);
        if (packet.getAction() == Action.ADD) {
            PlayerListSerializer_v686_NetEase.writeNetEaseTail(buffer, helper, packet.getEntries());
        }
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, PlayerListPacket packet) {
        super.deserialize(buffer, helper, packet);
        if (packet.getAction() == Action.ADD) {
            PlayerListSerializer_v686_NetEase.readNetEaseTail(buffer, helper, packet.getEntries());
        }
    }
}
