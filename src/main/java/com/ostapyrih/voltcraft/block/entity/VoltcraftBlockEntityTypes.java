package com.ostapyrih.voltcraft.block.entity;

import com.ostapyrih.voltcraft.Voltcraft;
import com.ostapyrih.voltcraft.block.VoltcraftBlocks;
import com.ostapyrih.voltcraft.block.entity.conversion.ConverterBlockEntity;
import com.ostapyrih.voltcraft.block.entity.conversion.EuConverterBlockEntity;
import com.ostapyrih.voltcraft.block.entity.conversion.InverterBlockEntity;
import com.ostapyrih.voltcraft.block.entity.conversion.RectifierBlockEntity;
import com.ostapyrih.voltcraft.block.entity.conversion.TransformerBlockEntity;
import com.ostapyrih.voltcraft.block.entity.creative.CreativeGeneratorBlockEntity;
import com.ostapyrih.voltcraft.block.entity.creative.CreativeLoadBlockEntity;
import com.ostapyrih.voltcraft.block.entity.generation.ChargeControllerBlockEntity;
import com.ostapyrih.voltcraft.block.entity.generation.HandCrankGeneratorBlockEntity;
import com.ostapyrih.voltcraft.block.entity.generation.PortableGeneratorBlockEntity;
import com.ostapyrih.voltcraft.block.entity.generation.SolarPanelBlockEntity;
import com.ostapyrih.voltcraft.block.entity.storage.BatteryBlockEntity;
import com.ostapyrih.voltcraft.block.entity.storage.BatteryRackBlockEntity;
import com.ostapyrih.voltcraft.block.entity.switchgear.CircuitBreakerBlockEntity;
import com.ostapyrih.voltcraft.block.entity.switchgear.ContactorRelayBlockEntity;
import com.ostapyrih.voltcraft.block.entity.switchgear.CopperBusbarBlockEntity;
import com.ostapyrih.voltcraft.block.entity.switchgear.FuseBoxBlockEntity;
import com.ostapyrih.voltcraft.block.entity.switchgear.JunctionBoxBlockEntity;
import com.ostapyrih.voltcraft.block.entity.switchgear.KnifeSwitchBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Registry for VoltCraft BlockEntity types.
 */
public class VoltcraftBlockEntityTypes {

    public static final BlockEntityType<BatteryBlockEntity> BATTERY_BLOCK_ENTITY = register(
        "battery_block_entity",
        BatteryBlockEntity::new,
        VoltcraftBlocks.BATTERY_BLOCK_LIFEPO4,
        VoltcraftBlocks.BATTERY_BLOCK_LEAD_ACID,
        VoltcraftBlocks.BATTERY_BLOCK_LTO,
        VoltcraftBlocks.BATTERY_BLOCK_NIMH,
        VoltcraftBlocks.BATTERY_BLOCK_NICD
    );

    public static final BlockEntityType<BatteryRackBlockEntity> BATTERY_RACK_BLOCK_ENTITY = register(
        "battery_rack_block_entity",
        BatteryRackBlockEntity::new,
        VoltcraftBlocks.BATTERY_RACK_MODULAR
    );

    public static final BlockEntityType<ConverterBlockEntity> CONVERTER_BLOCK_ENTITY = register(
        "converter_block_entity",
        ConverterBlockEntity::new,
        VoltcraftBlocks.CONVERTER_DC_BUCK,
        VoltcraftBlocks.CONVERTER_DC_BOOST,
        VoltcraftBlocks.CONVERTER_DC_BUCK_BOOST,
        VoltcraftBlocks.REGULATOR_LINEAR_LDO
    );

    public static final BlockEntityType<TransformerBlockEntity> TRANSFORMER_BLOCK_ENTITY = register(
        "transformer_block_entity",
        TransformerBlockEntity::new,
        VoltcraftBlocks.TRANSFORMER_AC_STEP_DOWN,
        VoltcraftBlocks.TRANSFORMER_AC_STEP_UP
    );

    public static final BlockEntityType<RectifierBlockEntity> RECTIFIER_BLOCK_ENTITY = register(
        "rectifier_block_entity",
        RectifierBlockEntity::new,
        VoltcraftBlocks.RECTIFIER_BRIDGE,
        VoltcraftBlocks.RECTIFIER_ACTIVE_SYNCHRONOUS
    );

    public static final BlockEntityType<InverterBlockEntity> INVERTER_BLOCK_ENTITY = register(
        "inverter_block_entity",
        InverterBlockEntity::new,
        VoltcraftBlocks.INVERTER_SQUARE_WAVE,
        VoltcraftBlocks.INVERTER_MODIFIED_SINE,
        VoltcraftBlocks.INVERTER_PURE_SINE,
        VoltcraftBlocks.INVERTER_GRID_TIE,
        VoltcraftBlocks.INVERTER_HYBRID_ESS
    );

    public static final BlockEntityType<EuConverterBlockEntity> EU_CONVERTER_BLOCK_ENTITY = register(
        "eu_converter_block_entity",
        EuConverterBlockEntity::new,
        VoltcraftBlocks.CONVERTER_EU
    );

    public static final BlockEntityType<SolarPanelBlockEntity> SOLAR_PANEL_BLOCK_ENTITY = register(
        "solar_panel_block_entity",
        SolarPanelBlockEntity::new,
        VoltcraftBlocks.SOLAR_PANEL_MONOCRYSTALLINE,
        VoltcraftBlocks.SOLAR_PANEL_POLYCRYSTALLINE,
        VoltcraftBlocks.SOLAR_PANEL_THIN_FILM,
        VoltcraftBlocks.SOLAR_PANEL_CONCENTRATOR
    );

    public static final BlockEntityType<ChargeControllerBlockEntity> CHARGE_CONTROLLER_BLOCK_ENTITY = register(
        "charge_controller_block_entity",
        ChargeControllerBlockEntity::new,
        VoltcraftBlocks.CHARGE_CONTROLLER_MPPT
    );

    public static final BlockEntityType<HandCrankGeneratorBlockEntity> HAND_CRANK_GENERATOR_BLOCK_ENTITY = register(
        "hand_crank_generator_block_entity",
        HandCrankGeneratorBlockEntity::new,
        VoltcraftBlocks.GENERATOR_HAND_CRANK
    );

    public static final BlockEntityType<PortableGeneratorBlockEntity> PORTABLE_GENERATOR_BLOCK_ENTITY = register(
        "portable_generator_block_entity",
        PortableGeneratorBlockEntity::new,
        VoltcraftBlocks.GENERATOR_PORTABLE_INVERTER
    );

    public static final BlockEntityType<CreativeGeneratorBlockEntity> CREATIVE_GENERATOR_BLOCK_ENTITY = register(
        "creative_generator_block_entity",
        CreativeGeneratorBlockEntity::new,
        VoltcraftBlocks.CREATIVE_GENERATOR
    );

    public static final BlockEntityType<CreativeLoadBlockEntity> CREATIVE_LOAD_BLOCK_ENTITY = register(
        "creative_load_block_entity",
        CreativeLoadBlockEntity::new,
        VoltcraftBlocks.CREATIVE_LOAD
    );

    // --- Static switchgear adapters (kernel-attached, no wire ticking) ---

    public static final BlockEntityType<KnifeSwitchBlockEntity> KNIFE_SWITCH_BLOCK_ENTITY = register(
        "knife_switch_block_entity",
        KnifeSwitchBlockEntity::new,
        VoltcraftBlocks.KNIFE_SWITCH
    );

    public static final BlockEntityType<ContactorRelayBlockEntity> CONTACTOR_RELAY_BLOCK_ENTITY = register(
        "contactor_relay_block_entity",
        ContactorRelayBlockEntity::new,
        VoltcraftBlocks.CONTACTOR_RELAY
    );

    public static final BlockEntityType<CopperBusbarBlockEntity> COPPER_BUSBAR_BLOCK_ENTITY = register(
        "copper_busbar_block_entity",
        CopperBusbarBlockEntity::new,
        VoltcraftBlocks.COPPER_BUSBAR
    );

    public static final BlockEntityType<JunctionBoxBlockEntity> JUNCTION_BOX_BLOCK_ENTITY = register(
        "junction_box_block_entity",
        JunctionBoxBlockEntity::new,
        VoltcraftBlocks.JUNCTION_BOX
    );

    public static final BlockEntityType<CircuitBreakerBlockEntity> CIRCUIT_BREAKER_BLOCK_ENTITY = register(
        "circuit_breaker_block_entity",
        CircuitBreakerBlockEntity::new,
        VoltcraftBlocks.CIRCUIT_BREAKER
    );

    public static final BlockEntityType<FuseBoxBlockEntity> FUSE_BOX_BLOCK_ENTITY = register(
        "fuse_box_block_entity",
        FuseBoxBlockEntity::new,
        VoltcraftBlocks.FUSE_BOX
    );

    private static <T extends BlockEntity> BlockEntityType<T> register(
        String name,
        FabricBlockEntityTypeBuilder.Factory<? extends T> factory,
        Block... blocks
    ) {
        return Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(Voltcraft.MOD_ID, name),
            FabricBlockEntityTypeBuilder.<T>create(factory, blocks).build()
        );
    }

    public static void initialize() {
        // Loads static fields
    }
}
