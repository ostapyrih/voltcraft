package com.ostapyrih.voltcraft.network;

import com.ostapyrih.voltcraft.block.entity.conversion.AbstractPowerConverterBlockEntity;
import com.ostapyrih.voltcraft.block.entity.creative.CreativeGeneratorBlockEntity;
import com.ostapyrih.voltcraft.block.entity.creative.CreativeLoadBlockEntity;
import com.ostapyrih.voltcraft.screen.handler.BlockBoundScreenHandler;
import com.ostapyrih.voltcraft.screen.handler.ConverterScreenHandler;
import com.ostapyrih.voltcraft.screen.handler.CreativeGeneratorScreenHandler;
import com.ostapyrih.voltcraft.screen.handler.CreativeLoadScreenHandler;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.util.function.BiConsumer;

/**
 * Registers VoltCraft's client-to-server payloads and their server-side handlers.
 *
 * <p>Every handler runs on the server thread and only acts when the player currently has
 * the matching screen open for the targeted block, so a client cannot reconfigure a block
 * it is not looking at.
 */
public final class VoltcraftNetworking {

    private VoltcraftNetworking() {
    }

    public static void initialize() {
        registerC2S(SetConverterVoltagePayload.ID, SetConverterVoltagePayload.CODEC, (payload, player) ->
            onScreenAction(player, payload.pos(), ConverterScreenHandler.class, AbstractPowerConverterBlockEntity.class,
                (handler, converter) -> {
                    if (converter.isOutputConfigurable()) {
                        double v = clampToTenth(payload.targetVoltage(), 1.0, 600.0);
                        converter.setTargetOutputVoltage(v);
                        handler.setTargetVoltageLocal(v);
                    }
                }));

        registerC2S(SetConverterInputVoltagePayload.ID, SetConverterInputVoltagePayload.CODEC, (payload, player) ->
            onScreenAction(player, payload.pos(), ConverterScreenHandler.class, AbstractPowerConverterBlockEntity.class,
                (handler, converter) -> {
                    converter.setNominalInputVoltage(payload.nominalInputVoltage());
                    handler.setNominalInputVoltageLocal(payload.nominalInputVoltage());
                }));

        registerC2S(ResetConverterTripPayload.ID, ResetConverterTripPayload.CODEC, (payload, player) ->
            onScreenAction(player, payload.pos(), ConverterScreenHandler.class, AbstractPowerConverterBlockEntity.class,
                (handler, converter) -> converter.resetTrip()));

        registerC2S(SetCreativeGeneratorPayload.ID, SetCreativeGeneratorPayload.CODEC, (payload, player) ->
            onScreenAction(player, payload.pos(), CreativeGeneratorScreenHandler.class, CreativeGeneratorBlockEntity.class,
                (handler, generator) -> generator.setVoltage(clampToTenth(payload.voltage(), 0.0, 10000.0))));

        registerC2S(SetCreativeLoadPayload.ID, SetCreativeLoadPayload.CODEC, (payload, player) ->
            onScreenAction(player, payload.pos(), CreativeLoadScreenHandler.class, CreativeLoadBlockEntity.class,
                (handler, load) -> load.setTargetValue(clampToTenth(payload.targetValue(), 0.1, 100000.0))));
    }

    /** Registers the payload type and a receiver that runs {@code handler} on the server thread. */
    private static <P extends CustomPayload> void registerC2S(
        CustomPayload.Id<P> id,
        PacketCodec<? super RegistryByteBuf, P> codec,
        BiConsumer<P, ServerPlayerEntity> handler
    ) {
        PayloadTypeRegistry.playC2S().register(id, codec);
        ServerPlayNetworking.registerGlobalReceiver(id, (payload, context) ->
            context.server().execute(() -> handler.accept(payload, context.player())));
    }

    /**
     * Runs {@code action} only if the player has a {@code handlerType} screen open for
     * {@code pos} and the block entity there is a {@code entityType}.
     */
    private static <H extends BlockBoundScreenHandler, E> void onScreenAction(
        ServerPlayerEntity player,
        BlockPos pos,
        Class<H> handlerType,
        Class<E> entityType,
        BiConsumer<H, E> action
    ) {
        if (handlerType.isInstance(player.currentScreenHandler)) {
            H handler = handlerType.cast(player.currentScreenHandler);
            if (handler.getPos().equals(pos)) {
                BlockEntity blockEntity = player.getEntityWorld().getBlockEntity(pos);
                if (entityType.isInstance(blockEntity)) {
                    action.accept(handler, entityType.cast(blockEntity));
                }
            }
        }
    }

    /** Rounds to one decimal place, then clamps into {@code [min, max]}. */
    private static double clampToTenth(double value, double min, double max) {
        return Math.max(min, Math.min(max, Math.round(value * 10.0) / 10.0));
    }
}
