package com.linyu.greeter.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/** 星光精灵：会飞、发光、会看着你。 */
public class StardustWispEntity extends PathAwareEntity {
    private net.minecraft.util.math.BlockPos lastLight = null;

    public StardustWispEntity(EntityType<? extends StardustWispEntity> type, World world) {
        super(type, world);
        this.moveControl = new FlightMoveControl(this, 10, true);
        this.setNoGravity(true);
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
    public boolean handleFallDamage(double fallDistance, float damageMultiplier, net.minecraft.entity.damage.DamageSource source) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        World world = this.getEntityWorld();
        if (world.isClient()) {
            return;
        }
        boolean night = world.isNight();
        if (world instanceof ServerWorld server) {
            if (this.getNavigation().isIdle() && this.age % 40 == 0) {
                double dx = this.getX() + (this.random.nextDouble() - 0.5) * 16.0;
                double dz = this.getZ() + (this.random.nextDouble() - 0.5) * 16.0;
                int groundY = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING,
                        net.minecraft.util.math.BlockPos.ofFloored(dx, this.getZ(), dz));
                double targetY = groundY + 3.0 + this.random.nextDouble() * 4.0;
                targetY = Math.min(targetY, groundY + 8.0);
                this.getNavigation().startMovingTo(dx, targetY, dz, 1.0);
            }
            if (this.age % 3 == 0) {
                server.spawnParticles(ParticleTypes.END_ROD,
                        this.getX() + (this.random.nextDouble() - 0.5) * 0.9,
                        this.getY() + 0.3 + this.random.nextDouble() * 0.7,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 0.9,
                        2, 0.02, 0.02, 0.02, 0.01);
            }
            if (night) {
                net.minecraft.util.math.BlockPos here = this.getBlockPos();
                if (this.lastLight == null || !this.lastLight.equals(here)) {
                    if (this.lastLight != null && server.getBlockState(this.lastLight).isOf(net.minecraft.block.Blocks.LIGHT)) {
                        server.setBlockState(this.lastLight, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
                    }
                    if (server.getBlockState(here).isAir()) {
                        server.setBlockState(here, net.minecraft.block.Blocks.LIGHT.getDefaultState()
                                .with(net.minecraft.block.LightBlock.LEVEL_15, 6), 3);
                        this.lastLight = here;
                    }
                }
            } else if (this.lastLight != null) {
                if (server.getBlockState(this.lastLight).isOf(net.minecraft.block.Blocks.LIGHT)) {
                    server.setBlockState(this.lastLight, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
                }
                this.lastLight = null;
            }
        }
    }
}
