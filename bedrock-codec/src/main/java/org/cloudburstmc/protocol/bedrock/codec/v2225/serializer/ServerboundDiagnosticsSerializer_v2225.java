package org.cloudburstmc.protocol.bedrock.codec.v2225.serializer;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.v2193.serializer.ServerboundDiagnosticsSerializer_v2193;
import org.cloudburstmc.protocol.bedrock.data.MemoryCategoryCounter;
import org.cloudburstmc.protocol.bedrock.data.diagnostics.SystemCategory;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundDiagnosticsPacket.EntityDiagnostics;
import org.cloudburstmc.protocol.bedrock.util.TypeMap;

import java.util.List;

public class ServerboundDiagnosticsSerializer_v2225 extends ServerboundDiagnosticsSerializer_v2193 {

    public ServerboundDiagnosticsSerializer_v2225(TypeMap<MemoryCategoryCounter.Category> memoryCategoryTypes) {
        super(memoryCategoryTypes);
    }

    @Override
    protected EntityDiagnostics readEntityDiagnostics(ByteBuf buffer, BedrockCodecHelper helper) {
        EntityDiagnostics info = new EntityDiagnostics();
        info.setDisplayName(helper.readString(buffer));
        info.setEntity(helper.readString(buffer));
        info.setTimeInNs(buffer.readLongLE());
        info.setPercentOfTotal(buffer.readUnsignedByte());
        info.setPosition(helper.readOptional(buffer, null, helper::readVector3f));
        info.setDimension(helper.readOptional(buffer, null, helper::readString));
        return info;
    }

    @Override
    protected void writeEntityDiagnostics(ByteBuf buffer, BedrockCodecHelper helper, EntityDiagnostics info) {
        helper.writeString(buffer, info.getDisplayName());
        helper.writeString(buffer, info.getEntity());
        buffer.writeLongLE(info.getTimeInNs());
        buffer.writeByte(info.getPercentOfTotal());
        helper.writeOptionalNull(buffer, info.getPosition(), helper::writeVector3f);
        helper.writeOptionalNull(buffer, info.getDimension(), helper::writeString);
    }

    @Override
    protected void writeSystemCategories(ByteBuf buffer, BedrockCodecHelper helper, List<SystemCategory> categories) {
        boolean present = !categories.isEmpty();
        buffer.writeBoolean(present);
        if (present) {
            super.writeSystemCategories(buffer, helper, categories);
        }
    }

    @Override
    protected void readSystemCategories(ByteBuf buffer, BedrockCodecHelper helper, List<SystemCategory> categories) {
        if (buffer.readBoolean()) {
            super.readSystemCategories(buffer, helper, categories);
        }
    }
}
