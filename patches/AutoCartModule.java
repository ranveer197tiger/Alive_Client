package com.alivemc.client.module.impl;

import com.alivemc.client.module.Category;
import com.alivemc.client.module.MacroModule;
import com.alivemc.client.setting.NumSetting;
import com.alivemc.client.util.Combat;
import com.alivemc.client.util.Inv;
import com.alivemc.client.util.Rot;
import com.alivemc.client.util.Scheduler;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import java.util.HashSet;
import java.util.Set;

/** Places a rail and TNT minecart, ignites the cart, then shoots it with a loaded crossbow. */
public final class AutoCartModule extends MacroModule {
    private final NumSetting stepDelay = add(new NumSetting("Step Delay (ticks)", 1, 1, 5, 1));
    private int previousSlot;
    private final Set<Integer> cartsPresentBeforePlacement = new HashSet<>();

    public AutoCartModule() {
        super("Auto Cart", "Places rail + TNT cart, ignites it, then shoots it with a crossbow.", Category.MACE);
    }

    private void at(int steps, Runnable action) {
        Scheduler.in(Math.max(1, steps * stepDelay.asInt()), action);
    }

    @Override
    protected void run() {
        BlockHitResult hit = Combat.crosshairBlock();
        int rail = Inv.findHotbar(s -> s.isOf(Items.RAIL) || s.isOf(Items.POWERED_RAIL)
                || s.isOf(Items.DETECTOR_RAIL) || s.isOf(Items.ACTIVATOR_RAIL));
        int cartSlot = Inv.find(Items.TNT_MINECART);
        int steel = Inv.find(Items.FLINT_AND_STEEL);
        int bow = Inv.findHotbar(s -> s.isOf(Items.CROSSBOW) && CrossbowItem.isCharged(s));
        if (hit == null || rail < 0 || cartSlot < 0 || steel < 0 || bow < 0) {
            finish();
            return;
        }

        previousSlot = Inv.current();
        BlockPos railPos = hit.getBlockPos().offset(hit.getSide());
        // Remember carts already in the placement area so we never ignite or shoot an old cart.
        cartsPresentBeforePlacement.clear();
        Box placementArea = new Box(railPos).expand(1.5);
        for (TntMinecartEntity cart : mc.world.getEntitiesByClass(
                TntMinecartEntity.class, placementArea, e -> true)) {
            cartsPresentBeforePlacement.add(cart.getId());
        }
        Inv.select(rail);
        Combat.interact(hit.getBlockPos(), hit.getSide());

        at(1, () -> {
            if (mc.player == null || mc.world == null) { finish(); return; }
            Inv.select(cartSlot);
            Combat.interact(railPos, net.minecraft.util.math.Direction.UP);
        });

        // Flint and steel ignites the minecart entity; it is not a placeable block.
        at(2, () -> {
            if (mc.player == null || mc.world == null) { finish(); return; }
            TntMinecartEntity placed = nearestCart(railPos);
            if (placed == null) { restoreAndFinish(); return; }
            Inv.select(steel);
            mc.interactionManager.interactEntity(mc.player, placed, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
        });

        at(3, () -> {
            if (mc.player == null || mc.world == null) { finish(); return; }
            TntMinecartEntity placed = nearestCart(railPos);
            if (placed == null) { restoreAndFinish(); return; }
            Inv.select(bow);
            float[] aim = Rot.toward(mc.player.getEyePos(), placed.getBoundingBox().getCenter());
            Rot.spoof(aim[0], aim[1], () -> Combat.use(Hand.MAIN_HAND));
        });

        at(4, this::restoreAndFinish);
    }

    private void restoreAndFinish() {
        if (mc.player != null) Inv.select(previousSlot);
        finish();
    }

    private TntMinecartEntity nearestCart(BlockPos pos) {
        Box area = new Box(pos).expand(1.5);
        TntMinecartEntity best = null;
        double bestDist = Double.MAX_VALUE;
        Vec3d center = Vec3d.ofCenter(pos);
        for (TntMinecartEntity entity : mc.world.getEntitiesByClass(
                TntMinecartEntity.class, area, e -> !cartsPresentBeforePlacement.contains(e.getId()))) {
            double dist = entity.getEntityPos().distanceTo(center);
            if (dist < bestDist) { best = entity; bestDist = dist; }
        }
        return best;
    }
}
