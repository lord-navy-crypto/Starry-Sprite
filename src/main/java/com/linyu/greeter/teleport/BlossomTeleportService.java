package com.linyu.greeter.teleport;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

/**
 * Shared landing validation for portal and administrative travel.
 *
 * A failed search returns {@code null}; callers must leave the player in the
 * source dimension rather than falling back to an unchecked coordinate.
 */
public final class BlossomTeleportService {
    private static final int MAX_SEARCH_RADIUS = 12;

    private BlossomTeleportService() {
    }

    public static boolean teleport(net.minecraft.server.network.ServerPlayerEntity player, ServerWorld destination, BlockPos landing) {
        if (destination == null || landing == null) return false;
        player.teleport(destination, landing.getX() + 0.5, landing.getY(), landing.getZ() + 0.5, player.getYaw(), player.getPitch());
        return player.getWorld() == destination;
    }

    public static BlockPos findSafeLanding(ServerWorld world, BlockPos preferred) {
        for (int radius = 0; radius <= MAX_SEARCH_RADIUS; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (radius > 0 && Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }

                    int x = preferred.getX() + dx;
                    int z = preferred.getZ() + dz;
                    BlockPos column = new BlockPos(x, world.getBottomY(), z);
                    int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                    BlockPos feet = new BlockPos(x, y, z);

                    if (isSafeLanding(world, feet)) {
                        return feet;
                    }
                }
            }
        }

        // The origin can be ocean or void. Sample distant columns without generating every intervening chunk.
        for (int radius = 32; radius <= 512; radius *= 2) {
            for (int dx = -radius; dx <= radius; dx += radius) {
                for (int dz = -radius; dz <= radius; dz += radius) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    int x = preferred.getX() + dx;
                    int z = preferred.getZ() + dz;
                    int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                    BlockPos feet = new BlockPos(x, y, z);
                    if (isSafeLanding(world, feet)) return feet;
                }
            }
        }
        return null;
    }

    /**
     * Checks a two-block-tall, dry landing space above a solid, non-hazardous floor.
     * Public so the same rule can be exercised by in-game GameTests.
     */
    public static boolean isSafeLanding(ServerWorld world, BlockPos feet) {
        BlockPos floorPos = feet.down();
        BlockState floor = world.getBlockState(floorPos);

        if (!floor.isSolidBlock(world, floorPos)
                || floor.isOf(Blocks.MAGMA_BLOCK)
                || floor.isOf(Blocks.CAMPFIRE)
                || floor.isOf(Blocks.SOUL_CAMPFIRE)
                || floor.isOf(Blocks.CACTUS)
                || floor.isOf(Blocks.FIRE)
                || floor.isOf(Blocks.SOUL_FIRE)) {
            return false;
        }

        BlockPos head = feet.up();
        return world.getBlockState(feet).isAir()
                && world.getBlockState(head).isAir()
                && world.getFluidState(feet).isEmpty()
                && world.getFluidState(head).isEmpty();
    }
}
