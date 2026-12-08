package com.ostapyrih.voltcraft.block.entity.switchgear;

import com.ostapyrih.voltcraft.api.electrical.ElectricalElement;
import com.ostapyrih.voltcraft.api.electrical.GridConstants;
import com.ostapyrih.voltcraft.api.grid.KernelAttachedBlock;
import com.ostapyrih.voltcraft.block.entity.BlockEntityFacing;
import com.ostapyrih.voltcraft.block.entity.VoltcraftBlockEntityTypes;
import com.ostapyrih.voltcraft.block.switchgear.CircuitBreakerBlock;
import com.ostapyrih.voltcraft.simulation.electrical.BreakerElement;
import com.ostapyrih.voltcraft.simulation.grid.ElectricalTickDedupe;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Thermal-magnetic circuit-breaker kernel adapter.
 * Untripped stamps series admittance; tripped stamps open circuit. The discrete phase
 * reads last tick's series current, advances the thermal load and trips the block when
 * {@link BreakerElement#shouldTrip} says so (one-tick sense delay, like the fuse).
 */
public class CircuitBreakerBlockEntity extends BlockEntity implements KernelAttachedBlock {

    private final double[] telemetryCell = new double[1];
    private boolean tripped = BreakerElement.DEFAULT_TRIPPED;
    private double thermalLoad;
    private boolean legacyNodeChecked;

    private final ElectricalElement element = new BreakerElement(this::isTripped, telemetryCell);

    public CircuitBreakerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public CircuitBreakerBlockEntity(BlockPos pos, BlockState state) {
        this(VoltcraftBlockEntityTypes.CIRCUIT_BREAKER_BLOCK_ENTITY, pos, state);
    }

    public boolean isTripped() {
        return tripped;
    }

    public boolean isClosed() {
        return !tripped;
    }

    public double getLastCurrentAmps() {
        return telemetryCell[0];
    }

    public double getThermalLoad() {
        return thermalLoad;
    }

    public void setTripped(boolean tripped) {
        this.tripped = tripped;
        if (!tripped) {
            this.thermalLoad = 0.0;
            this.telemetryCell[0] = 0.0;
        }
        markDirty();
    }

    /** Clears a latched trip. */
    public void reset() {
        setTripped(false);
    }

    @Override
    public ElectricalElement getElement() {
        return element;
    }

    @Override
    public BlockPos[] getTerminalPositions() {
        return BreakerElement.resolveTerminals(pos, readFacing());
    }

    private Direction readFacing() {
        return BlockEntityFacing.readOrNorth(this, CircuitBreakerBlock.FACING);
    }

    @Override
    public double[] getStateArray() {
        return BreakerElement.snapshotState();
    }

    @Override
    public void setStateArray(double[] state) {
        BreakerElement.checkState(state);
    }

    @Override
    public BlockPos getPos() {
        return this.pos;
    }

    @Override
    public void tickElectrical(ServerWorld world) {
        if (!ElectricalTickDedupe.claim(this, world)) {
            return;
        }
        if (!legacyNodeChecked) {
            legacyNodeChecked = true;
            SwitchgearMigration.dropLegacyNode(world, pos);
        }
        if (tripped) {
            return;
        }
        double current = telemetryCell[0];
        thermalLoad = BreakerElement.nextThermalLoad(thermalLoad, current, GridConstants.DT);
        if (BreakerElement.shouldTrip(thermalLoad, current)) {
            setTripped(true);
            if (getCachedState().getBlock() instanceof CircuitBreakerBlock block) {
                block.showTrip(world, pos, getCachedState());
            }
        }
    }

    public void writeStateData(WriteView view) {
        BreakerElement.writeNbt(view, tripped);
    }

    public void readStateData(ReadView view) {
        this.tripped = BreakerElement.readNbtTripped(view);
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        writeStateData(view);
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        readStateData(view);
    }
}
