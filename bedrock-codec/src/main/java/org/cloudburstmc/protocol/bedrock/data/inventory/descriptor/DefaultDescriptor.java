package org.cloudburstmc.protocol.bedrock.data.inventory.descriptor;

import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;

/**
 * Represents default descriptor used in the Bedrock protocol.
 *
 * @param itemId     The resolved item definition, or {@code null} if unknown to the local registry.
 * @param auxValue   The aux value.
 * @param identifier The wire item identifier. Preserved verbatim for named recipe ingredients
 *                   starting in v2168, including any trailing aux suffix in v2225.
 */
public record DefaultDescriptor(ItemDefinition itemId, int auxValue, String identifier) implements ItemDescriptor {
    public DefaultDescriptor(ItemDefinition itemId, int auxValue) {
        this(itemId, auxValue, itemId == null ? null : itemId.identifier());
    }
    @Override
    public ItemDescriptorType getType() {
        return ItemDescriptorType.DEFAULT;
    }

    @Override
    public ItemData.Builder toItem() {
        return ItemData.builder()
                .definition(itemId)
                .damage(auxValue);
    }
}
