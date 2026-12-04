package org.cloudburstmc.protocol.bedrock.codec.netease;

import io.netty.buffer.ByteBuf;
import lombok.experimental.UtilityClass;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.util.VarInts;

import java.math.BigInteger;
import java.util.Set;

/**
 * Shared NetEase codec helper routines for wire-level flag layout differences.
 */
@UtilityClass
public class NetEaseCodecUtils {
    private static final int AUTH_INPUT_OFFSET_START = PlayerAuthInputData.RECEIVED_SERVER_DATA.ordinal();

    /**
     * Reads enum flags from an unsigned BigInteger VarInt while shifting {@link PlayerAuthInputData}
     * ordinals at or above {@link PlayerAuthInputData#RECEIVED_SERVER_DATA} by {@code extraAuthInputFlags}
     * to skip NetEase-only wire bits.
     */
    public static <T extends Enum<?>> void readLargeVarIntFlags(
            ByteBuf buffer, Set<T> flags, Class<T> clazz, int extraAuthInputFlags) {
        boolean adaptNetEase = clazz == PlayerAuthInputData.class && extraAuthInputFlags > 0;
        T[] values = clazz.getEnumConstants();
        int maxBits = values.length + (adaptNetEase ? extraAuthInputFlags : 0);
        BigInteger flagsInt = VarInts.readUnsignedBigVarInt(buffer, maxBits);
        for (T flag : values) {
            int bit = flag.ordinal();
            if (adaptNetEase && bit >= AUTH_INPUT_OFFSET_START) {
                bit += extraAuthInputFlags;
            }
            if (flagsInt.testBit(bit)) {
                flags.add(flag);
            }
        }
    }

    /**
     * Writes enum flags as an unsigned BigInteger VarInt while shifting {@link PlayerAuthInputData}
     * ordinals at or above {@link PlayerAuthInputData#RECEIVED_SERVER_DATA} by {@code extraAuthInputFlags}
     * to leave room for NetEase-only wire bits.
     */
    public static <T extends Enum<?>> void writeLargeVarIntFlags(
            ByteBuf buffer, Set<T> flags, Class<T> clazz, int extraAuthInputFlags) {
        boolean adaptNetEase = clazz == PlayerAuthInputData.class && extraAuthInputFlags > 0;
        BigInteger flagsInt = BigInteger.ZERO;
        for (T flag : flags) {
            int bit = flag.ordinal();
            if (adaptNetEase && bit >= AUTH_INPUT_OFFSET_START) {
                bit += extraAuthInputFlags;
            }
            flagsInt = flagsInt.setBit(bit);
        }
        VarInts.writeUnsignedBigVarInt(buffer, flagsInt);
    }
}
