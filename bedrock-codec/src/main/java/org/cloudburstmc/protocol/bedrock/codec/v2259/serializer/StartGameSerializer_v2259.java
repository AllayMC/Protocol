package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2225.serializer.StartGameSerializer_v2225;
import org.cloudburstmc.protocol.bedrock.packet.StartGamePacket;
import org.cloudburstmc.protocol.bedrock.util.OptionalBoolean;

public class StartGameSerializer_v2259 extends StartGameSerializer_v2225 {

    public static final StartGameSerializer_v2259 INSTANCE = new StartGameSerializer_v2259();

    @Override
    protected void writeServerJoinInformation(ByteBuf buffer, BedrockCodecHelper helper, StartGamePacket packet) {
        super.writeServerJoinInformation(buffer, helper, packet);

        if (packet.isHasServerJoinInformation()) {
            helper.writeOptional(
                    buffer,
                    OptionalBoolean::isPresent,
                    packet.getManagedChatEnabled(),
                    (buf, managedChat) -> buf.writeBoolean(managedChat.getAsBoolean())
            );
        }
    }

    @Override
    protected void readServerJoinInformation(ByteBuf buffer, BedrockCodecHelper helper, StartGamePacket packet) {
        super.readServerJoinInformation(buffer, helper, packet);

        if (packet.isHasServerJoinInformation()) {
            packet.setManagedChatEnabled(
                    helper.readOptional(
                            buffer,
                            OptionalBoolean.empty(),
                            buf -> OptionalBoolean.of(buf.readBoolean())
                    )
            );
        } else {
            packet.setManagedChatEnabled(OptionalBoolean.empty());
        }
    }
}