package com.linyu.greeter.command;

import com.linyu.greeter.GreeterMod;
import com.linyu.greeter.teleport.BlossomTeleportService;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Set;

public final class BlossomCommands {
    public static final RegistryKey<World> BLOSSOM_REALM_KEY =
            RegistryKey.of(RegistryKeys.WORLD, Identifier.of(GreeterMod.MOD_ID, "blossom_realm"));

    public static final RegistryKey<World> ASTRAL_ARCHIPELAGO_KEY =
            RegistryKey.of(RegistryKeys.WORLD, Identifier.of(GreeterMod.MOD_ID, "astral_archipelago"));

    private BlossomCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                registerCommands(dispatcher));
    }

    private static void registerCommands(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("blossom")
                .requires(source -> source.hasPermissionLevel(2))
                .executes(context -> enterRealm(context.getSource()))
                .then(CommandManager.literal("check")
                        .executes(context -> checkLanding(context.getSource())))
                .then(CommandManager.literal("sky")
                        .executes(context -> enterSky(context.getSource())))
                .then(CommandManager.literal("return")
                        .executes(context -> returnToOverworld(context.getSource()))));
    }

    private static int checkLanding(ServerCommandSource source) {
        for (RegistryKey<World> key : java.util.List.of(BLOSSOM_REALM_KEY, ASTRAL_ARCHIPELAGO_KEY)) {
            ServerWorld world = source.getServer().getWorld(key);
            BlockPos pos = world == null ? null : BlossomTeleportService.findSafeLanding(world, BlockPos.ORIGIN);
            if (pos == null || !BlossomTeleportService.isSafeLanding(world, pos)) {
                source.sendError(Text.literal("LANDING_FAILED " + key.getValue()));
                return 0;
            }
            source.sendFeedback(() -> Text.literal("LANDING_OK " + key.getValue() + " " + pos), false);
        }
        return 1;
    }

    private static int enterSky(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ServerWorld destination = source.getServer().getWorld(ASTRAL_ARCHIPELAGO_KEY);
        BlockPos landing = destination == null ? null : BlossomTeleportService.findSafeLanding(destination, BlockPos.ORIGIN);
        if (landing == null || !BlossomTeleportService.teleport(player, destination, landing)) {
            source.sendError(Text.translatable("commands.linyu-greeter.blossom.failed"));
            return 0;
        }
        source.sendFeedback(() -> Text.translatable("message.linyu-greeter.skyward.enter"), false);
        return 1;
    }

    private static int enterRealm(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ServerWorld destination = source.getServer().getWorld(BLOSSOM_REALM_KEY);

        if (destination == null) {
            source.sendError(Text.translatable("commands.linyu-greeter.blossom.unavailable"));
            return 0;
        }

        BlockPos landing = BlossomTeleportService.findSafeLanding(destination, BlockPos.ORIGIN);
        if (landing == null) {
            source.sendError(Text.translatable("commands.linyu-greeter.blossom.failed"));
            return 0;
        }

        boolean moved = BlossomTeleportService.teleport(player, destination, landing);

        if (moved) {
            source.sendFeedback(
                    () -> Text.translatable("commands.linyu-greeter.blossom.enter"),
                    false
            );
            return 1;
        }

        source.sendError(Text.translatable("commands.linyu-greeter.blossom.failed"));
        return 0;
    }

    private static int returnToOverworld(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ServerWorld destination = source.getServer().getOverworld();
        BlockPos preferred = destination.getSpawnPos();
        BlockPos landing = BlossomTeleportService.findSafeLanding(destination, preferred);

        if (landing == null) {
            source.sendError(Text.translatable("commands.linyu-greeter.blossom.failed"));
            return 0;
        }

        boolean moved = BlossomTeleportService.teleport(player, destination, landing);

        if (moved) {
            source.sendFeedback(
                    () -> Text.translatable("commands.linyu-greeter.blossom.return"),
                    false
            );
            return 1;
        }

        source.sendError(Text.translatable("commands.linyu-greeter.blossom.failed"));
        return 0;
    }
}
