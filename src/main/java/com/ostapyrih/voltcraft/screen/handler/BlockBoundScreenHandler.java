package com.ostapyrih.voltcraft.screen.handler;

import net.minecraft.util.math.BlockPos;

/**
 * A screen handler opened for one block. Server-side packet handlers use the position to
 * check that a client request targets the block whose screen the player actually has open.
 */
public interface BlockBoundScreenHandler {

    BlockPos getPos();
}
