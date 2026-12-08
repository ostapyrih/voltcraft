package com.ostapyrih.voltcraft.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.Direction;

/**
 * Shared, fail-safe lookup of a block entity's facing for terminal resolution.
 */
public final class BlockEntityFacing {

    private BlockEntityFacing() {
    }

    /**
     * Reads {@code facing} from the block entity's cached state, falling back to
     * {@link Direction#NORTH} when the state is missing, lacks the property, or cannot be
     * read (e.g. a block entity constructed outside a world in unit tests).
     */
    public static Direction readOrNorth(BlockEntity blockEntity, EnumProperty<Direction> facing) {
        try {
            BlockState cached = blockEntity.getCachedState();
            if (cached != null && cached.contains(facing)) {
                Direction direction = cached.get(facing);
                if (direction != null) {
                    return direction;
                }
            }
        } catch (Exception ignored) {
            // Fall through to NORTH.
        }
        return Direction.NORTH;
    }
}
