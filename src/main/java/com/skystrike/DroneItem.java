package com.skystrike;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Right-click on a block: a drone takes off far away, cruises over, dives onto the target. */
public class DroneItem extends Item {
    public DroneItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        SkyStrikeConfig cfg = SkyStrikeConfig.INSTANCE;
        ItemStack stack = user.getStackInHand(hand);

        if (!cfg.enabled) {
            if (!world.isClient) user.sendMessage(Text.translatable("message.skystrike.disabled"), true);
            return ActionResult.FAIL;
        }
        HitResult hit = user.raycast(cfg.maxRange, 1.0f, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            if (!world.isClient) user.sendMessage(Text.translatable("message.skystrike.no_target"), true);
            return ActionResult.FAIL;
        }
        if (world.isClient) return ActionResult.SUCCESS;

        ServerWorld sw = (ServerWorld) world;
        Vec3d target = ((BlockHitResult) hit).getPos();

        Vec3d look = user.getRotationVec(1.0f);
        Vec3d flat = new Vec3d(look.x, 0, look.z);
        flat = flat.lengthSquared() < 1.0E-4 ? new Vec3d(1, 0, 0) : flat.normalize();

        // Start behind the target along the look direction; come closer if that chunk is not loaded
        double dist = cfg.startDistance;
        double sx, sz;
        while (true) {
            sx = target.x - flat.x * dist;
            sz = target.z - flat.z * dist;
            boolean loaded = sw.getChunkManager().isChunkLoaded(((int) Math.floor(sx)) >> 4, ((int) Math.floor(sz)) >> 4);
            if (loaded || dist <= 20) break;
            dist -= 15;
        }
        double topY = sw.getTopYInclusive() - 3;
        double cruiseY = Math.min(target.y + cfg.cruiseHeight, topY);
        Vec3d start = new Vec3d(sx, cruiseY, sz);

        DroneEntity drone = new DroneEntity(sw, user, stack.copyWithCount(1));
        drone.setPosition(start);
        drone.setTarget(target, cruiseY);
        sw.spawnEntity(drone);

        user.sendMessage(Text.translatable("message.skystrike.launched", (int) dist), true);
        SkyStrike.LOGGER.info("Shahed launched from {} to {}", start, target);

        user.getItemCooldownManager().set(stack, cfg.cooldownTicks);
        stack.decrementUnlessCreative(1, user);
        return ActionResult.SUCCESS;
    }
}
