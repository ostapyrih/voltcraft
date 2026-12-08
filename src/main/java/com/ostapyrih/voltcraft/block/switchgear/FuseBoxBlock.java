package com.ostapyrih.voltcraft.block.switchgear;

import com.ostapyrih.voltcraft.block.AbstractGridBlock;
import com.ostapyrih.voltcraft.block.entity.switchgear.FuseBoxBlockEntity;
import com.ostapyrih.voltcraft.item.VoltcraftItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Sacrificial cartridge fuse enclosure block.
 * Its block entity sits in series between the front and back cables and blows when
 * sustained current exceeds the rating ({@code FuseElement}). {@link #BLOWN} mirrors
 * the block entity's latch for rendering.
 * Right-clicking with Fuse Alloy Ingot replaces the blown fuse.
 */
public class FuseBoxBlock extends AbstractGridBlock {

    public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;
    public static final BooleanProperty HAS_FUSE = BooleanProperty.of("has_fuse");
    public static final BooleanProperty BLOWN = BooleanProperty.of("blown");

    private static final VoxelShape SHAPE = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 8.0, 13.0);

    public FuseBoxBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
            .with(FACING, Direction.NORTH)
            .with(HAS_FUSE, true)
            .with(BLOWN, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, HAS_FUSE, BLOWN);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing());
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    /** Series device: cables attach only at its two terminals (front and back). */
    @Override
    public boolean canConnect(BlockView world, BlockPos pos, Direction side, BlockState state) {
        return side.getAxis() == state.get(FACING).getAxis();
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new FuseBoxBlockEntity(pos, state);
    }

    /** Called by the block entity after the element burnt through: blockstate, sound, smoke. */
    public void showBlow(World world, BlockPos pos, BlockState state) {
        if (state.get(HAS_FUSE) && !state.get(BLOWN)) {
            world.setBlockState(pos, state.with(BLOWN, true), Block.NOTIFY_ALL);
            world.playSound(null, pos, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.BLOCKS, 0.8f, 1.6f);
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    5, 0.1, 0.1, 0.1, 0.02
                );
            }
        }
    }

    @Override
    protected ActionResult onUseWithItem(
        ItemStack stack,
        BlockState state,
        World world,
        BlockPos pos,
        PlayerEntity player,
        Hand hand,
        BlockHitResult hit
    ) {
        if (stack.isOf(VoltcraftItems.FUSE_ALLOY_INGOT) && (!state.get(HAS_FUSE) || state.get(BLOWN))) {
            if (world.isClient()) {
                return ActionResult.SUCCESS;
            }
            if (!(world.getBlockEntity(pos) instanceof FuseBoxBlockEntity fuse)) {
                return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
            }
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            fuse.replaceFuse();
            world.setBlockState(pos, state.with(HAS_FUSE, true).with(BLOWN, false), Block.NOTIFY_ALL);
            world.playSound(null, pos, SoundEvents.BLOCK_DISPENSER_DISPENSE, SoundCategory.BLOCKS, 1.0f, 1.5f);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
    }
}
