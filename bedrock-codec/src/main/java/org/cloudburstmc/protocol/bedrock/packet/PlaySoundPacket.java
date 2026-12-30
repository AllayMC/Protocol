package org.cloudburstmc.protocol.bedrock.packet;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.sound.SoundAttachOptions;

/**
 * Sent by the server to play a sound to the client. Some of the sounds may only be started using
 * this packet and must be stopped using the StopSound packet.
 */
@Data
@EqualsAndHashCode(doNotUseGetters = true)
@ToString(doNotUseGetters = true)
public class PlaySoundPacket implements BedrockPacket {
    /**
     * The name of the sound to play.
     */
    private String sound;
    /**
     * The position at which the sound was played. Some sounds do not depend on a position, which
     * will then ignore it, but most of them will play with the direction based on the position
     * compared to the player's position.
     */
    private Vector3f position;
    /**
     * The relative volume of the sound to play. It will be less loud for the player if it is
     * farther away from the position of the sound.
     */
    private float volume;
    /**
     * The pitch of the sound to play. Some sounds completely ignore this field, whereas others use
     * it to specify the pitch as the field is intended.
     */
    private float pitch;
    /**
     * The number of additional times the sound should loop. Encoded as an unsigned VarInt
     * in v2168 and as a signed VarInt from v2193.
     *
     * @since v2168
     */
    private int loopCount;
    /**
     * Optional server-assigned sound handle for long-lived sounds.
     *
     * @since v975
     */
    private Long serverSoundHandle;
    /**
     * Whether playback bypasses the listener range check.
     *
     * @since v2192
     */
    private boolean bypassListenerRangeCheck;
    /**
     * The optional playback position in seconds; null omits the position, while zero
     * explicitly selects the start of the sound.
     *
     * @since v2192
     */
    @Nullable
    private Float playbackPositionSeconds;
    /**
     * @since v2259
     */
    @Nullable
    private Float startDelaySeconds;
    /**
     * @since v2259
     */
    @Nullable
    private SoundAttachOptions soundAttachOptions;

    @Override
    public final PacketSignal handle(BedrockPacketHandler handler) {
        return handler.handle(this);
    }

    public BedrockPacketType getPacketType() {
        return BedrockPacketType.PLAY_SOUND;
    }

    @Override
    public PlaySoundPacket clone() {
        try {
            return (PlaySoundPacket) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
