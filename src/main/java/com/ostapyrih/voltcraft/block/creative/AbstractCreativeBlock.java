package com.ostapyrih.voltcraft.block.creative;

import com.ostapyrih.voltcraft.block.AbstractGridBlock;
import com.ostapyrih.voltcraft.block.cable.ConductorType;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Direction;

/**
 * Shared base for the creative test source and sink blocks: horizontal facing,
 * through-conductor grid behaviour, and the redstone-item ON/OFF toggle.
 *
 * <p>No ticker: no per-block tick work. Grid participation is discovered
 * centrally by the grid manager.
 */
public abstract class AbstractCreativeBlock extends AbstractGridBlock {

    public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;

    protected AbstractCreativeBlock(Settings settings) {
        super(settings);
        setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    /**
     * Creative test devices join adjacent cable grids in either placement order, so
     * they stay through-conductors (as before the consolidation).
     */
    @Override
    public boolean isThroughConductor() {
        return true;
    }

    @Override
    protected ConductorType getPlacementConductorType() {
        return ConductorType.HEAVY_COPPER;
    }

    /** Redstone items (dust, lever, torch, block) toggle a creative device ON/OFF. */
    protected static boolean isToggleItem(ItemStack stack) {
        return stack.isOf(Items.REDSTONE) || stack.isOf(Items.LEVER)
            || stack.isOf(Items.REDSTONE_TORCH) || stack.isOf(Items.REDSTONE_BLOCK);
    }

    /** Sends the action-bar ON/OFF message shown after a toggle. */
    protected static void sendToggleMessage(PlayerEntity player, String prefix, boolean enabled) {
        player.sendMessage(Text.literal(String.format("%s: %s",
            prefix, enabled ? "ENABLED (ON)" : "DISABLED (OFF)"))
            .formatted(enabled ? Formatting.GREEN : Formatting.RED), true);
    }
}
