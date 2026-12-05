package com.linyu.greeter;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModParticles {
    public static final SimpleParticleType STARLIGHT = FabricParticleTypes.simple();

    public static void register() {
        Registry.register(Registries.PARTICLE_TYPE,
                Identifier.of(GreeterMod.MOD_ID, "starlight"), STARLIGHT);
    }

    private ModParticles() {
    }
}
