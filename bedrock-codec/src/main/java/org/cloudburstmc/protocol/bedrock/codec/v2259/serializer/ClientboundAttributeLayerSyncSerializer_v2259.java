package org.cloudburstmc.protocol.bedrock.codec.v2259.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2225.serializer.ClientboundAttributeLayerSyncSerializer_v2225;
import org.cloudburstmc.protocol.bedrock.data.attributelayer.*;
import org.cloudburstmc.protocol.bedrock.util.VarInts;

import java.util.List;

public class ClientboundAttributeLayerSyncSerializer_v2259 extends ClientboundAttributeLayerSyncSerializer_v2225 {

    public static final ClientboundAttributeLayerSyncSerializer_v2259 INSTANCE = new ClientboundAttributeLayerSyncSerializer_v2259();

    private static final List<String> STRING_OPERATIONS = List.of("override");

    @Override
    protected void writeAttributeData(ByteBuf buf, BedrockCodecHelper helper, AttributeData data) {
        switch (data) {
            case BoolAttributeData(boolean value, BoolAttributeData.Operation operation) -> {
                VarInts.writeUnsignedInt(buf, 0);
                buf.writeBoolean(value);
                helper.writeString(buf, BOOL_OPERATIONS.get(operation.ordinal()));
            }
            case FloatAttributeData(
                    float value, FloatAttributeData.Operation operation, Float constraintMin, Float constraintMax
            ) -> {
                VarInts.writeUnsignedInt(buf, 1);
                buf.writeFloatLE(value);
                helper.writeString(buf, FLOAT_OPERATIONS.get(operation.ordinal()));
                helper.writeOptionalNull(buf, constraintMin, ByteBuf::writeFloatLE);
                helper.writeOptionalNull(buf, constraintMax, ByteBuf::writeFloatLE);
            }
            case ColorAttributeData(
                    ColorAttributeData.Color255RGBA value, ColorAttributeData.Operation operation
            ) -> {
                VarInts.writeUnsignedInt(buf, 2);
                writeColor255(buf, helper, value);
                helper.writeString(buf, COLOR_OPERATIONS.get(operation.ordinal()));
            }
            case StringAttributeData at -> {
                VarInts.writeUnsignedInt(buf, 3);
                helper.writeString(buf, at.getValue());
                helper.writeString(buf, STRING_OPERATIONS.get(at.getOperation().ordinal()));
            }
            case null, default -> throw new IllegalArgumentException("Unknown AttributeData: " + data);
        }
    }

    @Override
    protected AttributeData readAttributeData(ByteBuf buf, BedrockCodecHelper helper) {
        int type = VarInts.readUnsignedInt(buf);
        return switch (type) {
            case 0 -> new BoolAttributeData(
                    buf.readBoolean(),
                    BoolAttributeData.Operation.values()[BOOL_OPERATIONS.indexOf(helper.readString(buf))]
            );
            case 1 -> new FloatAttributeData(
                    buf.readFloatLE(),
                    FloatAttributeData.Operation.values()[FLOAT_OPERATIONS.indexOf(helper.readString(buf))],
                    helper.readOptional(buf, null, ByteBuf::readFloatLE),
                    helper.readOptional(buf, null, ByteBuf::readFloatLE)
            );
            case 2 -> new ColorAttributeData(
                    readColor255(buf, helper),
                    ColorAttributeData.Operation.values()[COLOR_OPERATIONS.indexOf(helper.readString(buf))]
            );
            case 3 -> new StringAttributeData(
                    helper.readString(buf),
                    StringAttributeData.Operation.values()[STRING_OPERATIONS.indexOf(helper.readString(buf))]
            );
            default -> throw new IllegalArgumentException("Unknown AttributeData type: " + type);
        };
    }
}
