package com.ostapyrih.voltcraft.block.creative;

import com.ostapyrih.voltcraft.block.entity.creative.CreativeLoadBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Creative-only electrical load block.
 * Connects directly to the electrical grid, drawing configurable resistance, power, or current.
 * Right-click opens the interactive telemetry and configuration dashboard.
 */
public class CreativeLoadBlock extends AbstractCreativeBlock {

    public CreativeLoadBlock(Settings settings) {
        super(settings);
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new CreativeLoadBlockEntity(pos, state);
    }

    @Override
    protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!world.isClient() && isToggleItem(stack)
            && world.getBlockEntity(pos) instanceof CreativeLoadBlockEntity load) {
            // Redstone items toggle load ON/OFF
            load.toggleEnabled();
            sendToggleMessage(player, "[Creative Load] Electrical Load", load.isEnabled());
            return ActionResult.SUCCESS;
        }
        return super.onUseWithItem(stack, state, world, pos, player, hand, hit);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient() && world.getBlockEntity(pos) instanceof CreativeLoadBlockEntity load) {
            player.openHandledScreen(load);
        }
        return ActionResult.SUCCESS;
    }
}
