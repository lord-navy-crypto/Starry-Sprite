package com.linyu.greeter.block;

import com.linyu.greeter.command.BlossomCommands;
import com.linyu.greeter.teleport.BlossomTeleportService;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A craftable, bidirectional travel anchor between the Overworld and Blossom Realm.
 * It never replaces terrain or builds a portal frame; right-clicking it safely
 * transfers the player only when a verified landing location exists.
 */
public class BlossomPortalStoneBlock extends TransparentBlock {
    public BlossomPortalStoneBlock(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                              PlayerEntity player, BlockHitResult hit) {
        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }
        if (!(world instanceof ServerWorld sourceWorld)
                || !(player instanceof ServerPlayerEntity serverPlayer)) {
            return ActionResult.PASS;
        }

        MinecraftServer server = sourceWorld.getServer();
        ServerWorld destination;
        BlockPos preferred;

        if (sourceWorld.getRegistryKey().equals(BlossomCommands.BLOSSOM_REALM_KEY)) {
            destination = server.getOverworld();
            preferred = destination.getSpawnPoint().getPos();
        } else if (sourceWorld.getRegistryKey().equals(server.getOverworld().getRegistryKey())) {
            destination = server.getWorld(BlossomCommands.BLOSSOM_REALM_KEY);
            if (destination == null) {
                serverPlayer.sendMessage(
                        Text.translatable("message.linyu-greeter.portal.unavailable"),
                        true
                );
                return ActionResult.SUCCESS;
            }
            preferred = BlockPos.ORIGIN;
        } else {
            serverPlayer.sendMessage(
                    Text.translatable("message.linyu-greeter.portal.invalid_dimension"),
                    true
            );
            return ActionResult.SUCCESS;
        }

        BlockPos landing = BlossomTeleportService.findSafeLanding(destination, preferred);
        if (landing == null) {
            serverPlayer.sendMessage(Text.translatable("message.linyu-greeter.portal.failed"), true);
            return ActionResult.SUCCESS;
        }

        boolean moved = serverPlayer.teleport(
                destination,
                landing.getX() + 0.5,
                landing.getY(),
                landing.getZ() + 0.5,
                java.util.Set.of(),
                serverPlayer.getYaw(),
                serverPlayer.getPitch(),
                true
        );

        if (!moved) {
            serverPlayer.sendMessage(Text.translatable("message.linyu-greeter.portal.failed"), true);
            return ActionResult.SUCCESS;
        }

        sourceWorld.spawnParticles(
                ParticleTypes.CHERRY_LEAVES,
                pos.getX() + 0.5,
                pos.getY() + 0.8,
                pos.getZ() + 0.5,
                12,
                0.35,
                0.35,
                0.35,
                0.02
        );
        destination.spawnParticles(
                ParticleTypes.CHERRY_LEAVES,
                landing.getX() + 0.5,
                landing.getY() + 0.8,
                landing.getZ() + 0.5,
                16,
                0.45,
                0.4,
                0.45,
                0.025
        );

        String messageKey = destination.getRegistryKey().equals(BlossomCommands.BLOSSOM_REALM_KEY)
                ? "message.linyu-greeter.portal.enter"
                : "message.linyu-greeter.portal.return";
        serverPlayer.sendMessage(Text.translatable(messageKey), true);
        return ActionResult.SUCCESS;
    }
}
