package com.linyu.greeter.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** A tiny flying companion that sparkles and occasionally emits hearts. */
public class StardustWispEntity extends PathAwareEntity {
    public StardustWispEntity(EntityType<? extends StardustWispEntity> type, World world) {
        super(type, world);
        this.moveControl = new FlightMoveControl(this, 10, true);
        this.setNoGravity(true);
        this.setGlowing(true);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.MAX_HEALTH, 8.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.FLYING_SPEED, 0.45);
    }

    @Override
    protected EntityNavigation createNavigation(World world) {
        BirdNavigation navigation = new BirdNavigation(this, world);
        navigation.setCanOpenDoors(true);
        navigation.setCanSwim(true);
        return navigation;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 1.0));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(4, new LookAroundGoal(this));
    }

    @Override
    public boolean handleFallDamage(double fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        if (!(this.getEntityWorld() instanceof ServerWorld server)) {
            return;
        }

        // Pick a real destination around the Wisp. The previous implementation
        // accidentally sampled the current Z coordinate instead of the target Z.
        if (this.getNavigation().isIdle() && this.age % 40 == 0) {
            double targetX = this.getX() + (this.random.nextDouble() - 0.5) * 16.0;
            double targetZ = this.getZ() + (this.random.nextDouble() - 0.5) * 16.0;
            BlockPos samplePos = BlockPos.ofFloored(targetX, this.getY(), targetZ);
            int groundY = server.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, samplePos);
            double targetY = groundY + 3.0 + this.random.nextDouble() * 4.0;
            this.getNavigation().startMovingTo(targetX, targetY, targetZ, 1.0);
        }

        // Particles provide the magical glow without placing blocks in the world.
        if (this.age % 4 == 0) {
            server.spawnParticles(
                    ParticleTypes.END_ROD,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.45,
                    this.getY() + 0.25 + this.random.nextDouble() * 0.45,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.45,
                    1,
                    0.01,
                    0.01,
                    0.01,
                    0.0
            );
        }

        if (this.age % 60 == 0 && this.random.nextFloat() < 0.35F) {
            server.spawnParticles(
                    ParticleTypes.HEART,
                    this.getX(),
                    this.getY() + 0.35,
                    this.getZ(),
                    1,
                    0.08,
                    0.08,
                    0.08,
                    0.0
            );
        }
    }
}
