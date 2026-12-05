package com.linyu.greeter.entity;

import com.linyu.greeter.GreeterMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class ModEntities {
    public static final RegistryKey<EntityType<?>> WISP_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(GreeterMod.MOD_ID, "stardust_wisp"));

    public static final EntityType<StardustWispEntity> WISP = Registry.register(
            Registries.ENTITY_TYPE,
            WISP_KEY,
            EntityType.Builder.create(StardustWispEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6F, 0.8F)
                    .build(WISP_KEY));

    public static void register() {
        FabricDefaultAttributeRegistry.register(WISP, StardustWispEntity.createAttributes());
    }
}
