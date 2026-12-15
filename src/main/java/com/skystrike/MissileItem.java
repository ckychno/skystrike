package com.skystrike;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Right-click: strike the block you are looking at. */
public class MissileItem extends Item {
    public MissileItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        SkyStrikeConfig cfg = SkyStrikeConfig.INSTANCE;
        ItemStack stack = user.getStackInHand(hand);

        if (!cfg.enabled) {
            if (!world.isClient) {
                user.sendMessage(Text.translatable("message.skystrike.disabled"), true);
            }
            return ActionResult.FAIL;
        }

        HitResult hit = user.raycast(cfg.maxRange, 1.0f, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            if (!world.isClient) {
                user.sendMessage(Text.translatable("message.skystrike.no_target"), true);
            }
            return ActionResult.FAIL;
        }
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }

        ServerWorld sw = (ServerWorld) world;
        Vec3d target = ((BlockHitResult) hit).getPos();

        // Start point: above the target and shifted back along the player's horizontal look direction.
        Vec3d look = user.getRotationVec(1.0f);
        Vec3d flat = new Vec3d(look.x, 0, look.z);
        flat = flat.lengthSquared() < 1.0E-4 ? new Vec3d(1, 0, 0) : flat.normalize();
        double topY = sw.getTopYInclusive() - 2;
        double startY = Math.min(target.y + cfg.dropHeight, topY);
        Vec3d start = new Vec3d(
                target.x - flat.x * cfg.dropOffset,
                startY,
                target.z - flat.z * cfg.dropOffset);

        MissileEntity missile = new MissileEntity(sw, user, stack.copyWithCount(1));
        missile.setPosition(start);
        Vec3d dir = target.subtract(start).normalize();
        missile.setVelocity(dir.multiply(cfg.speed));
        missile.setSpeedTarget(cfg.speed);
        sw.spawnEntity(missile);

        sw.playSound(null, start.x, start.y, start.z, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH,
                SoundCategory.PLAYERS, 4.0f, 0.5f);
        sw.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH,
                SoundCategory.PLAYERS, 1.0f, 0.7f);

        user.getItemCooldownManager().set(stack, cfg.cooldownTicks);
        stack.decrementUnlessCreative(1, user);
        return ActionResult.SUCCESS;
    }
}
