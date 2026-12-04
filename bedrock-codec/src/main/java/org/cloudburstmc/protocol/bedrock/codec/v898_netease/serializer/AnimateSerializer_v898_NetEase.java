package org.cloudburstmc.protocol.bedrock.codec.v898_netease.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v898.serializer.AnimateSerializer_v898;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket;
import org.cloudburstmc.protocol.bedrock.util.VarInts;

/**
 * NetEase v898 serializer for {@link AnimatePacket}, appending the signed VarLong {@code attackId}
 * after {@code swingSource}.
 */
public class AnimateSerializer_v898_NetEase extends AnimateSerializer_v898 {
    public static final AnimateSerializer_v898_NetEase INSTANCE = new AnimateSerializer_v898_NetEase();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, AnimatePacket packet) {
        super.serialize(buffer, helper, packet);
        VarInts.writeLong(buffer, packet.getAttackId());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, AnimatePacket packet) {
        super.deserialize(buffer, helper, packet);
        packet.setAttackId(VarInts.readLong(buffer));
    }
}
