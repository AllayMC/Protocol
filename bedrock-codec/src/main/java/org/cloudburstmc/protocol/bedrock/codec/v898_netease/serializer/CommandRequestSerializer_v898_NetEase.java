package org.cloudburstmc.protocol.bedrock.codec.v898_netease.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v898.serializer.CommandRequestSerializer_v898;
import org.cloudburstmc.protocol.bedrock.packet.CommandRequestPacket;

/**
 * NetEase v898 serializer for {@link CommandRequestPacket}, encoding the NetEase-only
 * {@code unlimit} flag between {@code internal} and {@code version}.
 */
public class CommandRequestSerializer_v898_NetEase extends CommandRequestSerializer_v898 {
    public static final CommandRequestSerializer_v898_NetEase INSTANCE = new CommandRequestSerializer_v898_NetEase();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, CommandRequestPacket packet) {
        helper.writeString(buffer, packet.getCommand());
        helper.writeCommandOrigin(buffer, packet.getCommandOriginData());
        buffer.writeBoolean(packet.isInternal());
        buffer.writeBoolean(packet.isUnlimit());

        helper.writeString(buffer, "latest"); // Hardcode "latest" for now
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, CommandRequestPacket packet) {
        packet.setCommand(helper.readStringMaxLen(buffer, 1000));
        packet.setCommandOriginData(helper.readCommandOrigin(buffer));
        packet.setInternal(buffer.readBoolean());
        packet.setUnlimit(buffer.readBoolean());

        helper.readString(buffer);
        packet.setVersion(48); // Hardcode "latest" for now
    }
}
