package com.linyu.greeter.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.AnimatedParticle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class StarlightParticle extends AnimatedParticle {
    StarlightParticle(ClientWorld world, double x, double y, double z,
                      double vx, double vy, double vz, SpriteProvider sprites) {
        super(world, x, y, z, sprites, 0.0F);
        this.setSprite(sprites.getSprite(this.random));
        this.velocityX = vx * 0.25;
        this.velocityY = vy * 0.25 + 0.012;
        this.velocityZ = vz * 0.25;
        this.gravityStrength = -0.004F;
        this.maxAge = 22 + this.random.nextInt(10);
        this.scale = 0.16F + this.random.nextFloat() * 0.1F;
        this.setColor(0x8FCCFF);
        this.setTargetColor(0xF2FBFF);
    }

    @Override
    public void tick() {
        super.tick();
        float t = (float) this.age / (float) this.maxAge;
        float pulse = (float) Math.sin(t * Math.PI);
        this.alpha = pulse * pulse;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider sprites;

        public Factory(SpriteProvider sprites) {
            this.sprites = sprites;
        }

        @Override
        public StarlightParticle createParticle(SimpleParticleType type, ClientWorld world,
                                                double x, double y, double z,
                                                double vx, double vy, double vz,
                                                Random random) {
            return new StarlightParticle(world, x, y, z, vx, vy, vz, this.sprites);
        }
    }
}
