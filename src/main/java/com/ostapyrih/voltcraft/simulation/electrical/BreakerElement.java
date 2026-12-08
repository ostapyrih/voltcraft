package com.ostapyrih.voltcraft.simulation.electrical;

import com.ostapyrih.voltcraft.api.electrical.Complex;
import com.ostapyrih.voltcraft.api.electrical.ElectricalElement;
import com.ostapyrih.voltcraft.api.electrical.Stamps;
import com.mojang.serialization.Codec;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Thermal-magnetic circuit breaker. Untripped stamps a series admittance, tripped stamps
 * an open circuit. The trip decision lives in the block entity's discrete phase and uses
 * the pure helpers {@link #nextThermalLoad} and {@link #shouldTrip}:
 * <ul>
 *   <li>magnetic: instant trip at {@code I >= MAGNETIC_TRIP_MULTIPLE * RATED_CURRENT_A};</li>
 *   <li>thermal: a load integral {@code dL/dt = (I/In)^2 - 1}, floored at 0, trips at
 *       {@code THERMAL_TRIP_LOAD} (about 3.3 s at 2x rated, 23 s at 1.2x rated).</li>
 * </ul>
 */
public final class BreakerElement implements ElectricalElement {
        public static final double R_CLOSED_OHM = 0.001;
        public static final double RATED_CURRENT_A = 32.0;
        public static final double MAGNETIC_TRIP_MULTIPLE = 10.0;
        public static final double THERMAL_TRIP_LOAD = 10.0;

        public static final String KEY_STATE_ARRAY = "stateArray";
        public static final String KEY_TRIPPED = "tripped";
    public static final int[][] TERMINAL_OFFSETS = {{0, 0, -1}, {0, 0, 1}};

    /** FACING-relative: {@code [FRONT, BACK]}; null facing degrades to NORTH. */
    public static BlockPos[] resolveTerminals(BlockPos pos, Direction facing) {
        Direction f = facing != null ? facing : Direction.NORTH;
        return new BlockPos[]{pos.offset(f), pos.offset(f.getOpposite())};
    }
    /** BE default: untripped (conducting). */
    public static final boolean DEFAULT_TRIPPED = false;

    private final BooleanSupplier tripped;
    private final double[] telemetryCell;

    public BreakerElement(BooleanSupplier tripped) {
        this(tripped, new double[1]);
    }

    /**
     * @param telemetryCell receives the last solved series current magnitude in A
     *                      (index 0), read by the block entity on the next tick
     */
    public BreakerElement(BooleanSupplier tripped, double[] telemetryCell) {
        this.tripped = Objects.requireNonNull(tripped, "tripped");
        if (telemetryCell.length < 1) {
            throw new IllegalArgumentException("telemetryCell needs length >= 1");
        }
        this.telemetryCell = telemetryCell;
    }

    @Override
    public int terminalCount() {
        return 2;
    }

    @Override
    public int stateCount() {
        return 0;
    }

    @Override
    public void stamp(Complex[][] y, Complex[] in, int[] terminals, Complex[] v,
                      double[] state, double omega) {
        if (!tripped.getAsBoolean()) {
            Stamps.admittance(y, terminals[0], terminals[1],
                new Complex(1.0 / R_CLOSED_OHM, 0.0));
        }
    }

    @Override
    public void derivatives(double[] dxdt, double[] state, Complex[] vt, Complex[] it) {
        // No kernel states; only caches the series current for the discrete trip phase.
        telemetryCell[0] = (it.length > 0 && it[0] != null) ? it[0].magnitude() : 0.0;
    }

    /** Advances the thermal load integral by {@code dt} seconds at {@code currentA}. */
    public static double nextThermalLoad(double load, double currentA, double dt) {
        double ratio = currentA / RATED_CURRENT_A;
        return Math.max(0.0, load + (ratio * ratio - 1.0) * dt);
    }

    /** Whether the breaker trips: magnetic (instant) or thermal (accumulated). */
    public static boolean shouldTrip(double thermalLoad, double currentA) {
        return currentA >= MAGNETIC_TRIP_MULTIPLE * RATED_CURRENT_A
            || thermalLoad >= THERMAL_TRIP_LOAD;
    }

    public static void checkState(double[] state) {
        if (state == null || state.length != 0) {
            throw new IllegalArgumentException(
                "CircuitBreakerBlockEntity holds 0 states, got length " + (state == null ? "null" : state.length));
        }
    }

    public static double[] snapshotState() {
        return new double[0];
    }

    public static void writeNbt(WriteView view, boolean tripped) {
        view.put(KEY_STATE_ARRAY, Codec.DOUBLE.listOf(), List.of());
        view.putBoolean(KEY_TRIPPED, tripped);
    }

    public static boolean readNbtTripped(ReadView view) {
        view.read(KEY_STATE_ARRAY, Codec.DOUBLE.listOf()).orElse(List.of());
        return view.getBoolean(KEY_TRIPPED, DEFAULT_TRIPPED);
    }
}
