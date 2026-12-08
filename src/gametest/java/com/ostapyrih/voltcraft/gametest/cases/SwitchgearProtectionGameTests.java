package com.ostapyrih.voltcraft.gametest.cases;

import com.ostapyrih.voltcraft.api.grid.KernelAttachedBlock;
import com.ostapyrih.voltcraft.block.VoltcraftBlocks;
import com.ostapyrih.voltcraft.block.cable.ConductorType;
import com.ostapyrih.voltcraft.block.creative.CreativeGeneratorBlock;
import com.ostapyrih.voltcraft.block.creative.CreativeLoadBlock;
import com.ostapyrih.voltcraft.block.entity.creative.CreativeGeneratorBlockEntity;
import com.ostapyrih.voltcraft.block.entity.creative.CreativeLoadBlockEntity;
import com.ostapyrih.voltcraft.block.entity.switchgear.CircuitBreakerBlockEntity;
import com.ostapyrih.voltcraft.block.entity.switchgear.FuseBoxBlockEntity;
import com.ostapyrih.voltcraft.block.switchgear.CircuitBreakerBlock;
import com.ostapyrih.voltcraft.block.switchgear.FuseBoxBlock;
import com.ostapyrih.voltcraft.gametest.framework.GameTestGenCircuitBuilder;
import com.ostapyrih.voltcraft.simulation.creative.CreativeLoadLogic;
import com.ostapyrih.voltcraft.simulation.grid.GridManager;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.block.Blocks;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * In-engine overcurrent protection: a breaker or fuse in series with a creative
 * source and a resistive creative load.
 *
 * <pre>
 *   GEN  (1,1,1) NORTH: (-) (1,1,0), (+) (1,1,2)
 *   LOAD (3,1,1) NORTH: (3,1,0), (3,1,2)
 *   (-) rail z=0: cables (1,1,0) (2,1,0) (3,1,0)
 *   (+) rail z=2: cable (1,1,2), PROTECTION (2,1,2) EAST, cable (3,1,2)
 * </pre>
 * The protective device has no node of its own, so its element is the only path
 * between the two (+) cables.
 */
public class SwitchgearProtectionGameTests {

    private static final BlockPos GEN_POS = new BlockPos(1, 1, 1);
    private static final BlockPos LOAD_POS = new BlockPos(3, 1, 1);
    private static final BlockPos PROTECTION_POS = new BlockPos(2, 1, 2);
    private static final double SOURCE_V = 48.0;

    private enum Device { BREAKER, FUSE }

    private static void build(TestContext context, Device device, double loadOhms) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                context.setBlockState(new BlockPos(x, 0, z), Blocks.SMOOTH_STONE);
                for (int y = 1; y < 8; y++) {
                    context.setBlockState(new BlockPos(x, y, z), Blocks.AIR);
                }
            }
        }
        context.setBlockState(GEN_POS, VoltcraftBlocks.CREATIVE_GENERATOR.getDefaultState()
            .with(CreativeGeneratorBlock.FACING, Direction.NORTH));
        context.setBlockState(LOAD_POS, VoltcraftBlocks.CREATIVE_LOAD.getDefaultState()
            .with(CreativeLoadBlock.FACING, Direction.NORTH));
        if (device == Device.BREAKER) {
            context.setBlockState(PROTECTION_POS, VoltcraftBlocks.CIRCUIT_BREAKER.getDefaultState()
                .with(CircuitBreakerBlock.FACING, Direction.EAST));
        } else {
            context.setBlockState(PROTECTION_POS, VoltcraftBlocks.FUSE_BOX.getDefaultState()
                .with(FuseBoxBlock.FACING, Direction.EAST));
        }

        for (int x = 1; x <= 3; x++) {
            GameTestGenCircuitBuilder.setCable(context, new BlockPos(x, 1, 0), ConductorType.HEAVY_COPPER);
        }
        GameTestGenCircuitBuilder.setCable(context, new BlockPos(1, 1, 2), ConductorType.HEAVY_COPPER);
        GameTestGenCircuitBuilder.setCable(context, new BlockPos(3, 1, 2), ConductorType.HEAVY_COPPER);

        CreativeGeneratorBlockEntity gen = generator(context);
        gen.setVoltage(SOURCE_V);
        gen.setFrequency(0.0);
        gen.setInternalResistance(0.01);
        gen.setMaxCurrent(2000.0);
        gen.setEnabled(true);

        CreativeLoadBlockEntity load = load(context);
        load.setMode(CreativeLoadLogic.LoadMode.CONSTANT_RESISTANCE);
        load.setTargetValue(loadOhms);
        load.setEnabled(true);

        GridManager grids = GridManager.get(context.getWorld());
        for (BlockPos pos : new BlockPos[]{GEN_POS, LOAD_POS, PROTECTION_POS}) {
            if (context.getWorld().getBlockEntity(context.getAbsolutePos(pos)) instanceof KernelAttachedBlock kab) {
                grids.putAttachedBlock(kab);
            }
        }
        grids.rebuildIslands();
    }

    private static CreativeGeneratorBlockEntity generator(TestContext context) {
        return (CreativeGeneratorBlockEntity) context.getWorld().getBlockEntity(context.getAbsolutePos(GEN_POS));
    }

    private static CreativeLoadBlockEntity load(TestContext context) {
        return (CreativeLoadBlockEntity) context.getWorld().getBlockEntity(context.getAbsolutePos(LOAD_POS));
    }

    private static CircuitBreakerBlockEntity breaker(TestContext context) {
        return context.getWorld().getBlockEntity(context.getAbsolutePos(PROTECTION_POS))
            instanceof CircuitBreakerBlockEntity be ? be : null;
    }

    private static FuseBoxBlockEntity fuse(TestContext context) {
        return context.getWorld().getBlockEntity(context.getAbsolutePos(PROTECTION_POS))
            instanceof FuseBoxBlockEntity be ? be : null;
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 120)
    public void testBreakerCarriesNominalCurrent(TestContext context) {
        build(context, Device.BREAKER, 4.8); // ~10 A, well under 32 A
        context.runAtTick(100, () -> {
            CircuitBreakerBlockEntity cb = breaker(context);
            context.assertTrue(cb != null, "Breaker must have a block entity");
            context.assertFalse(cb.isTripped(), "Breaker must not trip at nominal current");
            double i = load(context).getLastDeliveredCurrent();
            context.assertTrue(i > 8.0 && i < 12.0, "Load must draw ~10 A through the breaker, got: " + i);
            context.complete();
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 60)
    public void testBreakerTripsOnShortCircuit(TestContext context) {
        build(context, Device.BREAKER, 0.05); // ~800 A, above the 320 A magnetic threshold
        context.runAtTick(20, () -> {
            CircuitBreakerBlockEntity cb = breaker(context);
            context.assertTrue(cb != null && cb.isTripped(), "Breaker must trip magnetically on a short circuit");
            context.assertTrue(context.getBlockState(PROTECTION_POS).get(CircuitBreakerBlock.TRIPPED),
                "Blockstate must show the trip");
            double i = load(context).getLastDeliveredCurrent();
            context.assertTrue(Math.abs(i) < 0.5, "No current may flow after the trip, got: " + i);
            context.complete();
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 200)
    public void testBreakerTripsThermallyOnOverload(TestContext context) {
        build(context, Device.BREAKER, 0.75); // ~64 A = 2x rated: trips after ~3.3 s
        context.runAtTick(20, () -> context.assertFalse(breaker(context).isTripped(),
            "Thermal trip must be delayed at 2x rated current"));
        context.runAtTick(160, () -> {
            context.assertTrue(breaker(context).isTripped(), "Breaker must trip thermally at 2x rated current");
            context.complete();
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 120)
    public void testFuseCarriesNominalCurrent(TestContext context) {
        build(context, Device.FUSE, 4.8); // ~10 A, under 30 A
        context.runAtTick(100, () -> {
            FuseBoxBlockEntity fb = fuse(context);
            context.assertTrue(fb != null, "Fuse box must have a block entity");
            context.assertFalse(fb.isBlown(), "Fuse must not blow at nominal current");
            double i = load(context).getLastDeliveredCurrent();
            context.assertTrue(i > 8.0 && i < 12.0, "Load must draw ~10 A through the fuse, got: " + i);
            context.complete();
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 60)
    public void testFuseBlowsOnShortCircuit(TestContext context) {
        build(context, Device.FUSE, 0.05);
        context.runAtTick(20, () -> {
            FuseBoxBlockEntity fb = fuse(context);
            context.assertTrue(fb != null && fb.isBlown(), "Fuse must blow on a short circuit");
            context.assertTrue(context.getBlockState(PROTECTION_POS).get(FuseBoxBlock.BLOWN),
                "Blockstate must show the blown fuse");
            double i = load(context).getLastDeliveredCurrent();
            context.assertTrue(Math.abs(i) < 0.5, "No current may flow after the fuse blew, got: " + i);
            context.complete();
        });
    }
}
