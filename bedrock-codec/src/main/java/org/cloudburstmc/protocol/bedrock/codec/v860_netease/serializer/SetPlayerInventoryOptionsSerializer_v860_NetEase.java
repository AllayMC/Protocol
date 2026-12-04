package org.cloudburstmc.protocol.bedrock.codec.v860_netease.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v630.serializer.SetPlayerInventoryOptionsSerializer_v630;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerInventoryOptionsPacket;
import org.cloudburstmc.protocol.bedrock.util.VarInts;

/**
 * NetEase v860 serializer for {@link SetPlayerInventoryOptionsPacket}, carrying the anonymous
 * trailing unsigned VarInt required by v860 NetEase clients.
 */
public class SetPlayerInventoryOptionsSerializer_v860_NetEase extends SetPlayerInventoryOptionsSerializer_v630 {
    public static final SetPlayerInventoryOptionsSerializer_v860_NetEase INSTANCE = new SetPlayerInventoryOptionsSerializer_v860_NetEase();

    @Override
    public void serialize(ByteBuf buffer, BedrockCodecHelper helper, SetPlayerInventoryOptionsPacket packet) {
        super.serialize(buffer, helper, packet);
        VarInts.writeUnsignedInt(buffer, packet.getTrailingVarint());
    }

    @Override
    public void deserialize(ByteBuf buffer, BedrockCodecHelper helper, SetPlayerInventoryOptionsPacket packet) {
        super.deserialize(buffer, helper, packet);
        if (buffer.isReadable()) {
            packet.setTrailingVarint(VarInts.readUnsignedInt(buffer));
        }
    }
}
