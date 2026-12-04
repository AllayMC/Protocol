package org.cloudburstmc.protocol.bedrock.codec.v630_netease.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v554.serializer.TextSerializer_v554;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;

public class TextSerializer_v630_NetEase extends TextSerializer_v554 {
    public static final TextSerializer_v630_NetEase INSTANCE = new TextSerializer_v630_NetEase();
    public static final int MAX_NETEASE_PARAMETERS = 12;

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, TextPacket packet) {
        super.serialize(buffer, helper, packet);

        TextPacket.Type type = packet.getType();
        if (type == TextPacket.Type.CHAT) {
            helper.writeArray(buffer, packet.getParameters(), helper::writeString);
        } else if (type == TextPacket.Type.POPUP) {
            String unknown = packet.getUnknown();
            helper.writeString(buffer, unknown != null ? unknown : "");
        }
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, TextPacket packet) {
        super.deserialize(buffer, helper, packet);

        TextPacket.Type type = packet.getType();
        if (type == TextPacket.Type.CHAT) {
            helper.readArray(buffer, packet.getParameters(), helper::readString, MAX_NETEASE_PARAMETERS);
        } else if (type == TextPacket.Type.POPUP) {
            packet.setUnknown(helper.readString(buffer));
        }
    }
}
