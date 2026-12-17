package com.skystrike;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Drone: cruises level toward the target, then dives and explodes on contact. */
public class DroneEntity extends ThrownItemEntity {
    private Vec3d target;
    private double cruiseY;
    private boolean diving;

    public DroneEntity(EntityType<? extends DroneEntity> type, World world) {
        super(type, world);
    }

    public DroneEntity(World world, LivingEntity owner, ItemStack stack) {
        super(ModEntities.SHAHED, owner, world, stack);
    }

    public void setTarget(Vec3d target, double cruiseY) {
        this.target = target;
        this.cruiseY = cruiseY;
        Vec3d h = new Vec3d(target.x - getX(), 0, target.z - getZ());
        h = h.lengthSquared() < 1.0E-6 ? new Vec3d(1, 0, 0) : h.normalize();
        setVelocity(h.multiply(SkyStrikeConfig.INSTANCE.cruiseSpeed));
        updateRotationFromVelocity();
        this.prevYaw = getYaw();
        this.prevPitch = getPitch();
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SHAHED;
    }

    @Override
    protected double getGravity() {
        return 0.0;
    }

    /** Vanilla hides small entities beyond ~64 blocks; the drone must stay visible from far away. */
    @Override
    public boolean shouldRender(double distance) {
        return distance < 256.0 * 256.0;
    }

    private void updateRotationFromVelocity() {
        Vec3d v = getVelocity();
        double h = Math.sqrt(v.x * v.x + v.z * v.z);
        if (h > 1.0E-4 || Math.abs(v.y) > 1.0E-4) {
            setYaw((float) (MathHelper.atan2(-v.x, v.z) * 180.0 / Math.PI));
            setPitch((float) (-MathHelper.atan2(v.y, h) * 180.0 / Math.PI));
        }
    }

    @Override
    public void tick() {
        if (getWorld() instanceof ServerWorld sw) {
            if (target == null || age > 1200) { // after a reload the target is lost
                discard();
                return;
            }
            SkyStrikeConfig cfg = SkyStrikeConfig.INSTANCE;
            if (!cfg.enabled) { // switched off: drones already in the air disappear too
                discard();
                return;
            }
            Vec3d pos = getPos();
            double dx = target.x - pos.x, dz = target.z - pos.z;
            double hd = Math.sqrt(dx * dx + dz * dz);

            if (!diving && hd < cfg.diveDistance) {
                diving = true;
                sw.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH,
                        SoundCategory.HOSTILE, 8.0f, 0.5f);
            }

            Vec3d vel;
            if (!diving) {
                double vy = MathHelper.clamp((cruiseY - pos.y) * 0.15, -0.3, 0.3);
                Vec3d h = hd > 1.0E-3 ? new Vec3d(dx / hd, 0, dz / hd).multiply(cfg.cruiseSpeed) : Vec3d.ZERO;
                vel = new Vec3d(h.x, vy, h.z);
                if (age % 4 == 0) { // engine buzz
                    sw.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENTITY_BEE_LOOP,
                            SoundCategory.HOSTILE, 5.0f, 0.45f);
                }
            } else {
                if (pos.squaredDistanceTo(target) < 4.0) {
                    detonate(sw, pos, BlockPos.ofFloored(target).down());
                    return;
                }
                vel = target.subtract(pos).normalize().multiply(cfg.diveSpeed);
            }
            setVelocity(vel);

            if (cfg.debug && age % 10 == 0 && getOwner() instanceof ServerPlayerEntity p) {
                p.sendMessage(Text.literal((diving ? "Шахед: пике, до цели " : "Шахед: полёт, до цели ")
                        + (int) Math.sqrt(pos.squaredDistanceTo(target)) + " м, высота " + (int) pos.y), true);
            }

            // visible trail even if the model is hidden for any reason
            sw.spawnParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y, pos.z, 2, 0.1, 0.1, 0.1, 0.0);
            sw.spawnParticles(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 1, 0.05, 0.05, 0.05, 0.0);
            if (diving) {
                sw.spawnParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 1, 0.05, 0.05, 0.05, 0.01);
            }
        }

        super.tick();
        updateRotationFromVelocity();
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (!(getWorld() instanceof ServerWorld sw) || isRemoved()) return;
        BlockPos ground = hit instanceof BlockHitResult bhr
                ? bhr.getBlockPos()
                : BlockPos.ofFloored(hit.getPos()).down();
        detonate(sw, hit.getPos(), ground);
    }

    private void detonate(ServerWorld sw, Vec3d pos, BlockPos groundPos) {
        if (!SkyStrikeConfig.INSTANCE.enabled) { // switched off: no explosion, no effects
            discard();
            return;
        }
        BlockState ground = sw.getBlockState(groundPos);
        if (ground.isAir() || !ground.getFluidState().isEmpty()) {
            ground = Blocks.STONE.getDefaultState();
        }
        SkyStrikeConfig cfg = SkyStrikeConfig.INSTANCE;
        World.ExplosionSourceType type = cfg.destroyBlocks
                ? World.ExplosionSourceType.TNT
                : World.ExplosionSourceType.NONE;
        sw.createExplosion(this, pos.x, pos.y, pos.z, cfg.power, type);
        ExplosionFx.start(sw, pos, ground, cfg.power);
        discard();
    }
}
