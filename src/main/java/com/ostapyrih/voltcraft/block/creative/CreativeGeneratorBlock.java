package com.ostapyrih.voltcraft.block.creative;

import com.ostapyrih.voltcraft.block.entity.creative.CreativeGeneratorBlockEntity;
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
 * Creative-only power generator block.
 * Connects directly to the electrical grid, supplying an adjustable EMF and current capacity.
 * Right-click opens the interactive telemetry and configuration dashboard.
 */
public class CreativeGeneratorBlock extends AbstractCreativeBlock {

    public CreativeGeneratorBlock(Settings settings) {
        super(settings);
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new CreativeGeneratorBlockEntity(pos, state);
    }

    @Override
    protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!world.isClient() && isToggleItem(stack)
            && world.getBlockEntity(pos) instanceof CreativeGeneratorBlockEntity gen) {
            // Redstone items toggle output ON/OFF
            gen.toggleEnabled();
            sendToggleMessage(player, "[Creative Generator] Power Output", gen.isEnabled());
            return ActionResult.SUCCESS;
        }
        return super.onUseWithItem(stack, state, world, pos, player, hand, hit);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient() && world.getBlockEntity(pos) instanceof CreativeGeneratorBlockEntity gen) {
            player.openHandledScreen(gen);
        }
        return ActionResult.SUCCESS;
    }
}
