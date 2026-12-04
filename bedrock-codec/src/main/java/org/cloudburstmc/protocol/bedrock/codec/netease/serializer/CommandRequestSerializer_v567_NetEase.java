package org.cloudburstmc.protocol.bedrock.codec.netease.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v567.serializer.CommandRequestSerializer_v567;
import org.cloudburstmc.protocol.bedrock.packet.CommandRequestPacket;

/**
 * NetEase {@link CommandRequestPacket} serializer for protocol versions prior to v898 NetEase,
 * appending the NetEase-only {@code unlimit} flag after {@code version}.
 */
public class CommandRequestSerializer_v567_NetEase extends CommandRequestSerializer_v567 {
    public static final CommandRequestSerializer_v567_NetEase INSTANCE = new CommandRequestSerializer_v567_NetEase();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, CommandRequestPacket packet) {
        super.serialize(buffer, helper, packet);
        buffer.writeBoolean(packet.isUnlimit());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, CommandRequestPacket packet) {
        super.deserialize(buffer, helper, packet);
        packet.setUnlimit(buffer.readBoolean());
    }
}
