package com.linyu.greeter.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import com.linyu.greeter.ModBlocks;
import com.linyu.greeter.ModParticles;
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
    private net.minecraft.util.math.Vec3d navTarget = null;
    private int targetTicks = 0;
    private int hoverTicks = 0;
    private boolean ethereal = false;
    private net.minecraft.util.math.BlockPos caveSpot = null;
    private int caveRefreshTicks = 0;
    private double vx = 0.0, vy = 0.0, vz = 0.0;
    private double dirX = 0.0, dirY = -1.0, dirZ = 0.0;
    private int dirTimer = 0;
    private int restTicks = 0;
    private int stuckTicks = 0;
    private int etherealUntil = 0;
    private double lastX = 0.0, lastY = 0.0, lastZ = 0.0;
    private int harvestCooldown = 0;
    private net.minecraft.util.math.BlockPos harvestPos = null;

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
        this.setPathfindingPenalty(net.minecraft.entity.ai.pathing.PathNodeType.LAVA, -1.0F);
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(4, new LookAroundGoal(this));
    }

    @Override
    public void move(net.minecraft.entity.MovementType type, net.minecraft.util.math.Vec3d movement) {
        if (this.ethereal) {
            this.setPos(this.getX() + movement.x, this.getY() + movement.y, this.getZ() + movement.z);
            return;
        }
        super.move(type, movement);
    }

    public boolean isEthereal() {
        return this.ethereal;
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
            net.minecraft.util.math.BlockPos myPos = this.getBlockPos();
            boolean inAir = world.getBlockState(myPos).isAir()
                    && world.getBlockState(myPos.up()).isAir();
            int topY = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, myPos);
            int surfaceLight = world.getLightLevel(
                    new net.minecraft.util.math.BlockPos(myPos.getX(), topY, myPos.getZ()));
            boolean surfaceBright = !night && surfaceLight >= 8;

            if (this.caveRefreshTicks-- <= 0) {
                this.caveSpot = this.findCave(world);
                this.caveRefreshTicks = 300;
            }

            boolean nearSurface = this.getY() > topY - 3.0;
            double moved = Math.abs(this.getX() - this.lastX)
                    + Math.abs(this.getY() - this.lastY)
                    + Math.abs(this.getZ() - this.lastZ);
            if (moved < 0.02) {
                this.stuckTicks++;
            } else {
                this.stuckTicks = 0;
            }
            this.lastX = this.getX();
            this.lastY = this.getY();
            this.lastZ = this.getZ();
            if (this.stuckTicks > 40) {
                this.etherealUntil = this.age + 80;
                this.stuckTicks = 0;
            }
            boolean wantEthereal = !inAir
                    || this.age < this.etherealUntil
                    || (surfaceBright && nearSurface);
            if (wantEthereal != this.ethereal) {
                this.ethereal = wantEthereal;
                this.noClip = wantEthereal;
                this.setNoGravity(wantEthereal);
                this.setInvulnerable(wantEthereal);
                this.getNavigation().stop();
                this.navTarget = null;
                this.hoverTicks = 0;
            }
            if (this.ethereal) {
                this.noClip = true;
                this.setInvulnerable(true);
                this.getNavigation().stop();

                net.minecraft.util.math.BlockPos herePos = this.getBlockPos();
                boolean roomy = world.getBlockState(herePos).isAir()
                        && world.getBlockState(herePos.up()).isAir()
                        && world.getBlockState(herePos.up(2)).isAir();
                boolean buried = roomy;
                if (this.getY() < world.getBottomY() + 4) {
                    this.setPosition(this.getX(), world.getBottomY() + 4, this.getZ());
                }

                if (this.restTicks > 0) {
                    this.restTicks--;
                    this.vx *= 0.85;
                    this.vy *= 0.85;
                    this.vz *= 0.85;
                    this.setPosition(this.getX() + this.vx, this.getY() + this.vy, this.getZ() + this.vz);
                    return;
                }
                if (this.random.nextInt(240) == 0) {
                    this.restTicks = 40 + this.random.nextInt(60);
                }

                if (this.dirTimer-- <= 0) {
                    this.dirTimer = 12 + this.random.nextInt(12);
                    int surfaceY = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, this.getBlockPos());
                    double bandTop = surfaceY - 5.0;
                    double bandBottom = surfaceY - 20.0;
                    double wdx = (this.random.nextDouble() - 0.5) * 1.2;
                    double wdy = 0.0;
                    double wdz = (this.random.nextDouble() - 0.5) * 1.2;
                    if (this.getY() > bandTop) {
                        wdy -= 1.6;
                    } else if (this.getY() < bandBottom) {
                        wdy += 1.2;
                    } else {
                        wdy += (this.random.nextDouble() - 0.5) * 0.3;
                    }
                    if (!buried) {
                        net.minecraft.util.math.BlockPos bp = this.getBlockPos();
                        int bestDark = world.getLightLevel(bp);
                        int[][] offs = {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};
                        for (int[] o : offs) {
                            net.minecraft.util.math.BlockPos q = new net.minecraft.util.math.BlockPos(
                                    bp.getX() + o[0], bp.getY() + o[1], bp.getZ() + o[2]);
                            int l = world.getLightLevel(q);
                            if (l < bestDark) {
                                bestDark = l;
                                wdx += o[0] * 1.2;
                                wdz += o[2] * 1.2;
                            }
                        }
                    }
                    if (this.harvestPos != null) {
                        double bx = this.harvestPos.getX() + 0.5 - this.getX();
                        double by = this.harvestPos.getY() + 1.0 - this.getY();
                        double bz = this.harvestPos.getZ() + 0.5 - this.getZ();
                        double bd = Math.sqrt(bx * bx + by * by + bz * bz);
                        if (bd > 0.1) {
                            wdx += bx / bd * 0.7;
                            wdy += by / bd * 0.7;
                            wdz += bz / bd * 0.7;
                        }
                    }
                    for (net.minecraft.entity.Entity e : world.getOtherEntities(this,
                            this.getBoundingBox().expand(8.0),
                            e -> e instanceof net.minecraft.entity.mob.Monster)) {
                        double ex = this.getX() - e.getX();
                        double ez = this.getZ() - e.getZ();
                        double ed = Math.max(0.1, Math.sqrt(ex * ex + ez * ez));
                        wdx += ex / ed * 2.2;
                        wdz += ez / ed * 2.2;
                    }
                    double wl = Math.sqrt(wdx * wdx + wdy * wdy + wdz * wdz);
                    if (wl > 0.01) {
                        this.dirX = wdx / wl;
                        this.dirY = wdy / wl;
                        this.dirZ = wdz / wl;
                    }
                }
                double sway = Math.sin(this.age * 0.08) * 0.015;
                this.vx = this.vx * 0.965 + (this.dirX - this.dirZ * sway) * 0.022;
                this.vy = this.vy * 0.965 + this.dirY * 0.022;
                this.vz = this.vz * 0.965 + (this.dirZ + this.dirX * sway) * 0.022;
                double sp = Math.sqrt(this.vx * this.vx + this.vy * this.vy + this.vz * this.vz);
                double maxSpeed = 0.08;
                if (sp > maxSpeed) {
                    this.vx = this.vx / sp * maxSpeed;
                    this.vy = this.vy / sp * maxSpeed;
                    this.vz = this.vz / sp * maxSpeed;
                }
                this.faceDir(this.vx, this.vz);
                this.setPosition(this.getX() + this.vx, this.getY() + this.vy, this.getZ() + this.vz);
                return;
            }
            if (this.getY() < world.getBottomY() + 8) {
                int gy = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, this.getBlockPos());
                this.setPosition(this.getX(), Math.max(gy + 1.0, world.getBottomY() + 8), this.getZ());
                this.vx = 0.0;
                this.vy = 0.0;
                this.vz = 0.0;
            }
            this.faceDir(this.getVelocity().x, this.getVelocity().z);
            if (this.harvestCooldown > 0) {
                this.harvestCooldown--;
            }
            if (this.age % 60 == 0 && this.harvestCooldown <= 0) {
                net.minecraft.util.math.BlockPos best = null;
                double bestDist = 144.0;
                net.minecraft.util.math.BlockPos origin = this.getBlockPos();
                for (int ox = -8; ox <= 8; ox++) {
                    for (int oy = -4; oy <= 4; oy++) {
                        for (int oz = -8; oz <= 8; oz++) {
                            net.minecraft.util.math.BlockPos bp = new net.minecraft.util.math.BlockPos(origin.getX() + ox, origin.getY() + oy, origin.getZ() + oz);
                            if (world.getBlockState(bp).isOf(ModBlocks.STARDUST_BUSH)) {
                                double ddx = bp.getX() - origin.getX(), ddy = bp.getY() - origin.getY(), ddz = bp.getZ() - origin.getZ(); double d = ddx * ddx + ddy * ddy + ddz * ddz;
                                if (d < bestDist) {
                                    bestDist = d;
                                    best = bp.toImmutable();
                                }
                            }
                        }
                    }
                }
                if (best != null) {
                    this.harvestPos = best;
                    this.navTarget = new net.minecraft.util.math.Vec3d(
                            best.getX() + 0.5, best.getY() + 1.8, best.getZ() + 0.5);
                    this.targetTicks = 240;
                    this.hoverTicks = 0;
                    this.harvestCooldown = 700;
                }
            }
            if (this.harvestPos != null
                    && this.squaredDistanceTo(this.harvestPos.getX() + 0.5,
                            this.harvestPos.getY() + 1.0, this.harvestPos.getZ() + 0.5) < 4.0) {
                server.spawnParticles(ModParticles.STARLIGHT,
                        this.harvestPos.getX() + 0.5, this.harvestPos.getY() + 1.1,
                        this.harvestPos.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.02);
            }
            if (this.hoverTicks > 0) {
                this.hoverTicks--;
                this.getNavigation().stop();
            } else if (this.navTarget == null || this.targetTicks <= 0) {
                net.minecraft.entity.Entity threat = null;
                double threatDist = 100.0;
                java.util.List<net.minecraft.entity.Entity> nearby = world.getOtherEntities(this,
                        this.getBoundingBox().expand(10.0),
                        e -> e instanceof net.minecraft.entity.mob.Monster);
                for (net.minecraft.entity.Entity e : nearby) {
                    double d2 = this.squaredDistanceTo(e.getX(), e.getY(), e.getZ());
                    if (d2 < threatDist) {
                        threatDist = d2;
                        threat = e;
                    }
                }
                double tx = 0.0;
                double ty = 0.0;
                double tz = 0.0;
                for (int attempt = 0; attempt < 6; attempt++) {
                    if (threat != null) {
                        double dx = this.getX() - threat.getX();
                        double dz = this.getZ() - threat.getZ();
                        double len = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
                        tx = this.getX() + dx / len * 12.0;
                        tz = this.getZ() + dz / len * 12.0;
                    } else {
                        double ang = this.random.nextDouble() * Math.PI * 2.0;
                        double dist = 4.0 + this.random.nextDouble() * 8.0;
                        tx = this.getX() + Math.cos(ang) * dist;
                        tz = this.getZ() + Math.sin(ang) * dist;
                    }
                    int gy = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING,
                            new net.minecraft.util.math.BlockPos((int) tx, this.getBlockPos().getY(), (int) tz));
                    if (this.random.nextInt(5) == 0) {
                        ty = gy + 2.0 + this.random.nextDouble() * 2.0;
                    } else {
                        ty = gy - 5.0 - this.random.nextDouble() * 13.0;
                    }
                    boolean lava = false;
                    for (int step = 1; step <= 5; step++) {
                        double sx = this.getX() + (tx - this.getX()) * step / 5.0;
                        double sz = this.getZ() + (tz - this.getZ()) * step / 5.0;
                        int sy = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING,
                                new net.minecraft.util.math.BlockPos((int) sx, this.getBlockPos().getY(), (int) sz));
                        if (world.getBlockState(new net.minecraft.util.math.BlockPos((int) sx, sy - 1, (int) sz))
                                .getFluidState().isIn(net.minecraft.registry.tag.FluidTags.LAVA)) {
                            lava = true;
                            break;
                        }
                    }
                    if (!lava) {
                        break;
                    }
                }
                this.navTarget = new net.minecraft.util.math.Vec3d(tx, ty, tz);
                this.targetTicks = 160 + this.random.nextInt(160);
                this.getNavigation().startMovingTo(this.navTarget.x, this.navTarget.y, this.navTarget.z, 0.95);
            } else {
                this.targetTicks--;
                double dd = this.squaredDistanceTo(this.navTarget.x, this.navTarget.y, this.navTarget.z);
                if (dd < 2.5) {
                    this.navTarget = null;
                    this.getNavigation().stop();
                    this.hoverTicks = 60 + this.random.nextInt(120);
                } else if (this.age % 10 == 0) {
                    this.getNavigation().startMovingTo(this.navTarget.x, this.navTarget.y, this.navTarget.z, 0.95);
                }
            }
            if (this.age % 2 == 0) {
                server.spawnParticles(ModParticles.STARLIGHT,
                        this.getX() + (this.random.nextDouble() - 0.5) * 0.9,
                        this.getY() + 0.3 + this.random.nextDouble() * 0.7,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 0.9,
                        1 + (int) ((Math.sin(this.age * 0.06) + 1.0) * 1.5), 0.15, 0.15, 0.15, 0.0);
            }
            if (!night && this.lastLight != null) {
                if (server.getBlockState(this.lastLight).isOf(net.minecraft.block.Blocks.LIGHT)) {
                    server.setBlockState(this.lastLight, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
                }
                this.lastLight = null;
            }
        }
    }

    private net.minecraft.util.math.BlockPos findCave(World world) {
        net.minecraft.util.math.BlockPos p = this.getBlockPos();
        int bottom = world.getBottomY() + 4;
        net.minecraft.util.math.BlockPos best = null;
        int bestScore = 0;
        for (int dy = 2; dy <= 26; dy += 2) {
            for (int dx = -5; dx <= 5; dx += 2) {
                for (int dz = -5; dz <= 5; dz += 2) {
                    net.minecraft.util.math.BlockPos q = new net.minecraft.util.math.BlockPos(
                            p.getX() + dx, p.getY() - dy, p.getZ() + dz);
                    if (q.getY() <= bottom) {
                        continue;
                    }
                    if (!world.getBlockState(q).isAir() || !world.getBlockState(q.up()).isAir()) {
                        continue;
                    }
                    int score = this.roomScore(world, q);
                    if (score > bestScore) {
                        bestScore = score;
                        best = q;
                    }
                }
            }
        }
        return bestScore >= 6 ? best.toImmutable() : null;
    }

    private int roomScore(World world, net.minecraft.util.math.BlockPos q) {
        int s = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    net.minecraft.util.math.BlockPos r = new net.minecraft.util.math.BlockPos(
                            q.getX() + dx, q.getY() + dy, q.getZ() + dz);
                    if (world.getBlockState(r).isAir()) {
                        s++;
                    }
                }
            }
        }
        return s;
    }

    private void faceDir(double dx, double dz) {
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.008) {
            return;
        }
        float targetYaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float diff = net.minecraft.util.math.MathHelper.wrapDegrees(targetYaw - this.getYaw());
        float maxStep = Math.abs(diff) > 90.0F ? 22.0F : 9.0F;
        float step = net.minecraft.util.math.MathHelper.clamp(diff, -maxStep, maxStep);
        this.setYaw(this.getYaw() + step);
        this.bodyYaw = this.getYaw();
        this.headYaw = this.getYaw();
    }
}
