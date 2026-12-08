package com.ostapyrih.voltcraft;

import com.ostapyrih.voltcraft.block.VoltcraftBlocks;
import com.ostapyrih.voltcraft.block.entity.VoltcraftBlockEntityTypes;
import com.ostapyrih.voltcraft.command.VoltcraftCreativeCommands;
import com.ostapyrih.voltcraft.component.VoltcraftDataComponents;
import com.ostapyrih.voltcraft.item.VoltcraftItemGroups;
import com.ostapyrih.voltcraft.item.VoltcraftItems;
import com.ostapyrih.voltcraft.network.VoltcraftNetworking;
import com.ostapyrih.voltcraft.screen.VoltcraftScreenHandlers;
import com.ostapyrih.voltcraft.simulation.grid.GridManager;
import com.ostapyrih.voltcraft.world.VoltcraftBiomeModifications;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import team.reborn.energy.api.EnergyStorage;

public class Voltcraft implements ModInitializer {
    public static final String MOD_ID = "voltcraft";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing VoltCraft Materials, Ores & Components...");
        VoltcraftDataComponents.initialize();
        VoltcraftBlocks.initialize();
        VoltcraftBlockEntityTypes.initialize();
        VoltcraftItems.initialize();
        VoltcraftItemGroups.initialize();
        VoltcraftBiomeModifications.initialize();

        LOGGER.info("Registering VoltCraft Energy API integrations...");
        EnergyStorage.SIDED.registerForBlockEntity((be, side) -> be.getEnergyStorage(side), VoltcraftBlockEntityTypes.EU_CONVERTER_BLOCK_ENTITY);

        LOGGER.info("Initializing VoltCraft Screens & Handlers...");
        VoltcraftScreenHandlers.initialize();

        LOGGER.info("Registering VoltCraft Network Payloads...");
        VoltcraftNetworking.initialize();

        LOGGER.info("Initializing VoltCraft Physics Simulation Engine...");
        GridManager.initialize();

        LOGGER.info("Registering VoltCraft Commands...");
        VoltcraftCreativeCommands.register();

        LOGGER.info("VoltCraft initialized successfully.");
    }
}
