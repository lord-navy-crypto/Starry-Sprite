package com.linyu.greeter.block;

import com.linyu.greeter.command.BlossomCommands;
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
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.Set;

/**
 * A craftable, bidirectional travel anchor for the Blossom Realm.
 * It never replaces terrain or builds a portal frame; right-clicking it
 * safely transfers the player to the other dimension.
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
        } else {
            destination = server.getWorld(BlossomCommands.BLOSSOM_REALM_KEY);
            if (destination == null) {
                serverPlayer.sendMessage(
                        Text.translatable("message.linyu-greeter.portal.unavailable"),
                        true
                );
                return ActionResult.SUCCESS;
            }
            preferred = BlockPos.ORIGIN;
        }

        BlockPos landing = findSafeLanding(destination, preferred);
        boolean moved = serverPlayer.teleport(
                destination,
                landing.getX() + 0.5,
                landing.getY(),
                landing.getZ() + 0.5,
                Set.of(),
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

    private static BlockPos findSafeLanding(ServerWorld world, BlockPos preferred) {
        for (int radius = 0; radius <= 12; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (radius > 0 && Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }

                    int x = preferred.getX() + dx;
                    int z = preferred.getZ() + dz;
                    BlockPos column = new BlockPos(x, world.getBottomY(), z);
                    int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
                    BlockPos feet = new BlockPos(x, y, z);
                    BlockPos floor = feet.down();

                    if (world.getBlockState(floor).isSolidBlock(world, floor)
                            && world.getFluidState(feet).isEmpty()
                            && world.getBlockState(feet).isAir()
                            && world.getBlockState(feet.up()).isAir()) {
                        return feet;
                    }
                }
            }
        }

        int fallbackY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, preferred) + 1;
        return new BlockPos(preferred.getX(), fallbackY, preferred.getZ());
    }
}
