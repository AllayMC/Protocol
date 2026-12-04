package org.cloudburstmc.protocol.bedrock.codec.v898_netease.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v860_netease.serializer.ContainerOpenSerializer_v860_NetEase;
import org.cloudburstmc.protocol.bedrock.packet.ContainerOpenPacket;

/**
 * NetEase v898 serializer for {@link ContainerOpenPacket}, appending {@code screenName},
 * {@code customDescription}, and {@code closedDropItem} after {@code ignoreBlock}.
 */
public class ContainerOpenSerializer_v898_NetEase extends ContainerOpenSerializer_v860_NetEase {
    public static final ContainerOpenSerializer_v898_NetEase INSTANCE = new ContainerOpenSerializer_v898_NetEase();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, ContainerOpenPacket packet) {
        super.serialize(buffer, helper, packet);
        String screenName = packet.getScreenName();
        helper.writeString(buffer, screenName != null ? screenName : "");
        String customDescription = packet.getCustomDescription();
        helper.writeString(buffer, customDescription != null ? customDescription : "");
        buffer.writeBoolean(packet.isClosedDropItem());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, ContainerOpenPacket packet) {
        super.deserialize(buffer, helper, packet);
        if (buffer.isReadable()) {
            packet.setScreenName(helper.readString(buffer));
            packet.setCustomDescription(helper.readString(buffer));
            packet.setClosedDropItem(buffer.readBoolean());
        }
    }
}
