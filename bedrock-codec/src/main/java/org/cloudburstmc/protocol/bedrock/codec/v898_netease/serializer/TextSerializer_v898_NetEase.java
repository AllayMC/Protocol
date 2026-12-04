package org.cloudburstmc.protocol.bedrock.codec.v898_netease.serializer;

import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v630_netease.serializer.TextSerializer_v630_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v898.serializer.TextSerializer_v898;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;

/**
 * NetEase v898 serializer for {@link TextPacket}.
 *
 * <p>Extends the v898 {@code oneOf} layout by writing and reading the NetEase parameter list
 * (capped at 12 entries) immediately after {@code message} in the {@code AuthorAndMessage} branch
 * ({@link TextPacket.Type#CHAT}, {@link TextPacket.Type#WHISPER}, and
 * {@link TextPacket.Type#ANNOUNCEMENT}). Legacy trailing NetEase fields are no longer present.</p>
 */
public class TextSerializer_v898_NetEase extends TextSerializer_v898 {
    public static final TextSerializer_v898_NetEase INSTANCE = new TextSerializer_v898_NetEase();

    @Override
    protected void writeAuthorAndMessageExtra(ByteBuf buffer, BedrockCodecHelper helper, TextPacket packet) {
        helper.writeArray(buffer, packet.getParameters(), helper::writeString);
    }

    @Override
    protected void readAuthorAndMessageExtra(ByteBuf buffer, BedrockCodecHelper helper, TextPacket packet) {
        ObjectList<String> netEaseParams = new ObjectArrayList<>();
        helper.readArray(buffer, netEaseParams, helper::readString, TextSerializer_v630_NetEase.MAX_NETEASE_PARAMETERS);
        packet.setParameters(netEaseParams);
    }
}
