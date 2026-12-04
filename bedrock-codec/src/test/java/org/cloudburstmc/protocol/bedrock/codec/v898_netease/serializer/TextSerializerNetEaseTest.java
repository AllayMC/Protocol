package org.cloudburstmc.protocol.bedrock.codec.v898_netease.serializer;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.PacketSerializeException;
import org.cloudburstmc.protocol.bedrock.codec.v630_netease.Bedrock_v630_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v686_netease.Bedrock_v686_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v860_netease.Bedrock_v860_NetEase;
import org.cloudburstmc.protocol.bedrock.codec.v898_netease.Bedrock_v898_NetEase;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;
import org.cloudburstmc.protocol.bedrock.util.VarInts;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TextSerializerNetEaseTest {

    @Test
    void legacyNetEaseEncodesChatParametersAndPopupUnknown() {
        for (BedrockCodec codec : new BedrockCodec[]{
                Bedrock_v630_NetEase.CODEC,
                Bedrock_v686_NetEase.CODEC,
                Bedrock_v860_NetEase.CODEC
        }) {
            BedrockCodecHelper helper = codec.createHelper();
            int id = codec.getPacketDefinition(TextPacket.class).id();

            TextPacket chat = new TextPacket();
            chat.setType(TextPacket.Type.CHAT);
            chat.setSourceName("Alice");
            chat.setMessage("Hello");
            chat.setXuid("");
            chat.setPlatformChatId("");
            chat.setFilteredMessage("");
            chat.getParameters().addAll(List.of("p1", "p2"));

            ByteBuf buffer = Unpooled.buffer();
            try {
                codec.tryEncode(helper, buffer, chat);
                TextPacket decoded = (TextPacket) codec.tryDecode(helper, buffer, id, PacketRecipient.CLIENT);
                assertEquals(List.of("p1", "p2"), decoded.getParameters());
                assertFalse(buffer.isReadable());
            } finally {
                buffer.release();
            }

            TextPacket popup = new TextPacket();
            popup.setType(TextPacket.Type.POPUP);
            popup.setMessage("Popup");
            popup.setXuid("");
            popup.setPlatformChatId("");
            popup.setFilteredMessage("");
            popup.setUnknown("extra");

            ByteBuf popupBuf = Unpooled.buffer();
            try {
                codec.tryEncode(helper, popupBuf, popup);
                TextPacket decoded = (TextPacket) codec.tryDecode(helper, popupBuf, id, PacketRecipient.CLIENT);
                assertEquals("extra", decoded.getUnknown());
                assertFalse(popupBuf.isReadable());
            } finally {
                popupBuf.release();
            }
        }
    }

    @Test
    void v898NetEasePlacesParametersInsideAuthorAndMessageBranch() {
        BedrockCodec codec = Bedrock_v898_NetEase.CODEC;
        BedrockCodecHelper helper = codec.createHelper();
        int id = codec.getPacketDefinition(TextPacket.class).id();

        TextPacket packet = new TextPacket();
        packet.setType(TextPacket.Type.CHAT);
        packet.setNeedsTranslation(false);
        packet.setSourceName("Alice");
        packet.setMessage("Hello");
        packet.getParameters().addAll(List.of("a", "b"));
        packet.setXuid("xuid-1");
        packet.setPlatformChatId("plat-1");
        packet.setFilteredMessage("");

        ByteBuf buffer = Unpooled.buffer();
        try {
            codec.tryEncode(helper, buffer, packet);

            ByteBuf wire = buffer.duplicate();
            assertEquals(false, wire.readBoolean());
            assertEquals(1, wire.readByte()); // AuthorAndMessage
            assertEquals("chat", helper.readString(wire));
            assertEquals("whisper", helper.readString(wire));
            assertEquals("announcement", helper.readString(wire));
            assertEquals(TextPacket.Type.CHAT.ordinal(), wire.readUnsignedByte());
            assertEquals("Alice", helper.readString(wire));
            assertEquals("Hello", helper.readString(wire));
            assertEquals(2, VarInts.readUnsignedInt(wire));
            assertEquals("a", helper.readString(wire));
            assertEquals("b", helper.readString(wire));
            assertEquals("xuid-1", helper.readString(wire));
            assertEquals("plat-1", helper.readString(wire));
            assertEquals(false, wire.readBoolean()); // no filteredMessage
            assertFalse(wire.isReadable());

            TextPacket decoded = (TextPacket) codec.tryDecode(helper, buffer, id, PacketRecipient.CLIENT);
            assertEquals(List.of("a", "b"), decoded.getParameters());
            assertEquals("Alice", decoded.getSourceName());
            assertEquals("Hello", decoded.getMessage());
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    @Test
    void v898NetEaseMessageOnlyHasNoExtraParameters() {
        BedrockCodec codec = Bedrock_v898_NetEase.CODEC;
        BedrockCodecHelper helper = codec.createHelper();
        int id = codec.getPacketDefinition(TextPacket.class).id();

        TextPacket packet = new TextPacket();
        packet.setType(TextPacket.Type.RAW);
        packet.setMessage("Server notice");
        packet.getParameters().add("ignored");
        packet.setXuid("");
        packet.setPlatformChatId("");
        packet.setFilteredMessage("");

        ByteBuf buffer = Unpooled.buffer();
        try {
            codec.tryEncode(helper, buffer, packet);
            TextPacket decoded = (TextPacket) codec.tryDecode(helper, buffer, id, PacketRecipient.CLIENT);
            assertEquals(TextPacket.Type.RAW, decoded.getType());
            assertEquals("Server notice", decoded.getMessage());
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    @Test
    void v898NetEaseRejectsMoreThanTwelveAuthorAndMessageParameters() {
        BedrockCodec codec = Bedrock_v898_NetEase.CODEC;
        BedrockCodecHelper helper = codec.createHelper();
        int id = codec.getPacketDefinition(TextPacket.class).id();

        TextPacket packet = new TextPacket();
        packet.setType(TextPacket.Type.CHAT);
        packet.setSourceName("Alice");
        packet.setMessage("Hello");
        packet.getParameters().addAll(IntStream.range(0, 13).mapToObj(i -> "p" + i).toList());
        packet.setXuid("");
        packet.setPlatformChatId("");
        packet.setFilteredMessage("");

        ByteBuf buffer = Unpooled.buffer();
        try {
            codec.tryEncode(helper, buffer, packet);
            assertThrows(PacketSerializeException.class,
                    () -> codec.tryDecode(helper, buffer, id, PacketRecipient.SERVER));
        } finally {
            buffer.release();
        }
    }
}
