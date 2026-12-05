package com.linyu.greeter.entity;

import com.linyu.greeter.GreeterMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/**
 * A flying companion that can be tamed.
 *
 * Wild Wisps wander through the air and may despawn naturally. Feed one Stardust to tame it; its owner
 * can then toggle sitting with an empty hand, heal it with Stardust, and have
 * it follow them between nearby locations.
 */
public class StardustWispEntity extends TameableEntity {
    private static final int WANDER_INTERVAL = 50;
    private static final int PARTICLE_INTERVAL = 8;
    private static final int PETAL_INTERVAL = 12;
    private static final int HEART_INTERVAL = 80;

    public StardustWispEntity(EntityType<? extends StardustWispEntity> type, World world) {
        super(type, world);
        this.moveControl = new FlightMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return TameableEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 12.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_FLYING_SPEED, 0.5);
    }

    @Override
    protected EntityNavigation createNavigation(World world) {
        BirdNavigation navigation = new BirdNavigation(this, world);
        navigation.setCanPathThroughDoors(true);
        navigation.setCanSwim(true);
        return navigation;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(2, new SitGoal(this));
        this.goalSelector.add(3, new FollowOwnerGoal(this, 1.15, 6.0F, 2.5F));
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(5, new LookAroundGoal(this));
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return false;
    }

    @Override
    public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        // Wisps are companions, not a breedable animal.
        return null;
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        World world = this.getWorld();

        if (!this.isTamed() && stack.isOf(GreeterMod.STARDUST)) {
            if (!world.isClient) {
                if (!player.getAbilities().creativeMode) {
                    stack.decrement(1);
                }

                if (this.random.nextInt(3) == 0) {
                    this.setOwner(player);
                    this.setPersistent();
                    this.setSitting(false);
                    world.sendEntityStatus(this, (byte) 7);
                } else {
                    world.sendEntityStatus(this, (byte) 6);
                }
            }
            return ActionResult.SUCCESS;
        }

        if (this.isOwner(player)) {
            if (stack.isOf(GreeterMod.STARDUST) && this.getHealth() < this.getMaxHealth()) {
                if (!world.isClient) {
                    this.heal(4.0F);
                    if (!player.getAbilities().creativeMode) {
                        stack.decrement(1);
                    }
                    world.sendEntityStatus(this, (byte) 7);
                }
                return ActionResult.SUCCESS;
            }

            if (stack.isEmpty()) {
                if (!world.isClient) {
                    this.setSitting(!this.isSitting());
                    this.getNavigation().stop();
                }
                return ActionResult.SUCCESS;
            }
        }

        return super.interactMob(player, hand);
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }

        // Only wild Wisps choose independent destinations. Tamed Wisps are
        // controlled by FollowOwnerGoal and must not fight their own AI.
        if (!this.isTamed() && !this.isSitting()
                && this.getNavigation().isIdle() && this.age % WANDER_INTERVAL == 0) {
            double targetX = this.getX() + (this.random.nextDouble() - 0.5) * 14.0;
            double targetZ = this.getZ() + (this.random.nextDouble() - 0.5) * 14.0;
            BlockPos samplePos = BlockPos.ofFloored(targetX, this.getY(), targetZ);
            int groundY = server.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, samplePos.getX(), samplePos.getZ());
            double targetY = groundY + 3.0 + this.random.nextDouble() * 3.0;
            this.getNavigation().startMovingTo(targetX, targetY, targetZ, 1.0);
        }

        if (this.age % PARTICLE_INTERVAL == 0) {
            server.spawnParticles(
                    ParticleTypes.END_ROD,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.4,
                    this.getY() + 0.25 + this.random.nextDouble() * 0.4,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.4,
                    1,
                    0.01,
                    0.01,
                    0.01,
                    0.0
            );
        }

        if (this.age % PETAL_INTERVAL == 0) {
            server.spawnParticles(
                    ParticleTypes.CHERRY_LEAVES,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.7,
                    this.getY() + 0.15 + this.random.nextDouble() * 0.55,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.7,
                    1,
                    0.025,
                    0.025,
                    0.025,
                    0.005
            );
        }

        if (this.isTamed() && this.age % HEART_INTERVAL == 0 && this.random.nextFloat() < 0.2F) {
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
