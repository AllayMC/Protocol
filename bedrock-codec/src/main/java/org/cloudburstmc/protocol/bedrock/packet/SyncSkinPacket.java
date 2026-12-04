package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.cloudburstmc.protocol.bedrock.annotation.NetEaseOnly;
import org.cloudburstmc.protocol.bedrock.data.skin.SerializedSkin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Bidirectional NetEase packet used to synchronize custom player skins. Entries are encoded on the
 * wire in four interleaved rounds followed by a trailing {@link SerializedSkin}.
 *
 * @since v819
 */
@NetEaseOnly
@Data
@EqualsAndHashCode(doNotUseGetters = true)
public class SyncSkinPacket implements BedrockPacket {
    /**
     * Skin synchronization entries serialized in four interleaved passes.
     */
    private List<SyncSkinEntry> entries = new ArrayList<>();
    /**
     * Trailing serialized skin, always present on the wire even when {@link #entries} is empty.
     */
    private SerializedSkin skin;

    @Override
    public PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    @Override
    public BedrockPacketType getPacketType() {
        return BedrockPacketType.SYNC_SKIN;
    }

    @Override
    public SyncSkinPacket clone() {
        try {
            return (SyncSkinPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Single entry within a {@link SyncSkinPacket}.
     *
     * @since v819
     */
    @NetEaseOnly
    @Data
    public static class SyncSkinEntry {
        /**
         * Entry validity or sync flag written in round 1.
         */
        private boolean flag;
        /**
         * Player UUID written in round 1.
         */
        private UUID uuid;
        /**
         * Raw skin texture bytes written in round 1.
         */
        private byte[] skinBytes = new byte[0];
        /**
         * Owning NetEase account identifier written in round 2.
         */
        private String udid = "";
        /**
         * Extra skin metadata string written in round 3.
         */
        private String extraData = "";
        /**
         * Store item identifier written in round 4.
         */
        private String itemId = "";
    }
}
