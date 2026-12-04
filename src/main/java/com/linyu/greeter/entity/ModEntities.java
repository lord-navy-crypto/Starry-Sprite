package com.linyu.greeter.entity;

import com.linyu.greeter.GreeterMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorldAccess;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;

public final class ModEntities {
    public static final RegistryKey<EntityType<?>> WISP_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(GreeterMod.MOD_ID, "stardust_wisp"));

    public static final EntityType<StardustWispEntity> WISP = Registry.register(
            Registries.ENTITY_TYPE,
            WISP_KEY,
            FabricEntityType.Builder.createMob(StardustWispEntity::new, SpawnGroup.CREATURE, builder ->
                    builder.spawnRestriction(
                            SpawnLocationTypes.ON_GROUND,
                            Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                            ModEntities::canSpawnOnSafeGround
                    )
            ).dimensions(0.6F, 0.8F).build(WISP_KEY));

    private ModEntities() {
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(WISP, StardustWispEntity.createAttributes());
    }

    /**
     * Wild Wisps begin at a clear, dry surface position and immediately take flight.
     * The biome spawn tables decide where they may appear; this predicate prevents
     * them from materializing inside blocks, fluids, or on hazardous ground.
     */
    private static boolean canSpawnOnSafeGround(
            EntityType<StardustWispEntity> type,
            ServerWorldAccess world,
            SpawnReason spawnReason,
            BlockPos pos,
            Random random
    ) {
        BlockPos floorPos = pos.down();
        BlockState floor = world.getBlockState(floorPos);

        if (!floor.isSolidBlock(world, floorPos)
                || floor.isOf(Blocks.MAGMA_BLOCK)
                || floor.isOf(Blocks.CAMPFIRE)
                || floor.isOf(Blocks.SOUL_CAMPFIRE)
                || floor.isOf(Blocks.CACTUS)) {
            return false;
        }

        return world.getBlockState(pos).isAir()
                && world.getBlockState(pos.up()).isAir()
                && world.getFluidState(pos).isEmpty()
                && world.getFluidState(pos.up()).isEmpty();
    }
}
