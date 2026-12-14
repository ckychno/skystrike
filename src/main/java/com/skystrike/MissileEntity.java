package com.skystrike;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Missile: flies straight (no gravity), leaves a trail, explodes on first contact. */
public class MissileEntity extends ThrownItemEntity {
    private double speedTarget = SkyStrikeConfig.INSTANCE.speed;

    public MissileEntity(EntityType<? extends MissileEntity> type, World world) {
        super(type, world);
    }

    public MissileEntity(World world, LivingEntity owner, ItemStack stack) {
        super(ModEntities.MISSILE, owner, world, stack);
    }

    public void setSpeedTarget(double speed) {
        this.speedTarget = speed;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.MISSILE;
    }

    @Override
    protected double getGravity() {
        return 0.0;
    }

    @Override
    public void tick() {
        super.tick();

        // keep the speed constant (vanilla projectiles apply air drag)
        Vec3d v = getVelocity();
        if (v.lengthSquared() > 1.0E-6) {
            setVelocity(v.normalize().multiply(speedTarget));
        }

        if (getWorld() instanceof ServerWorld sw) {
            Vec3d p = getPos();
            sw.spawnParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 3, 0.1, 0.1, 0.1, 0.01);
            sw.spawnParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 4, 0.15, 0.15, 0.15, 0.01);
            sw.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.x, p.y, p.z, 0, 0, 0.02, 0, 1.0);
            if (age > 600) discard(); // safety net
        }
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (!(getWorld() instanceof ServerWorld sw) || isRemoved()) return;

        Vec3d pos = hit.getPos();
        BlockPos groundPos = hit instanceof BlockHitResult bhr
                ? bhr.getBlockPos()
                : BlockPos.ofFloored(pos).down();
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
