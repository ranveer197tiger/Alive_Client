package com.alivemc.client.module.impl;

import com.alivemc.client.module.Category;
import com.alivemc.client.module.Module;
import com.alivemc.client.setting.BoolSetting;
import com.alivemc.client.setting.NumSetting;
import com.alivemc.client.util.Combat;
import com.alivemc.client.util.Inv;
import com.alivemc.client.util.Rot;
import com.alivemc.client.util.Targets;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;

/** Fast-aim mace aura; attacks immediately while the player is falling at least the configured distance. */
public final class AutoMaceModule extends Module {
    private final NumSetting range = add(new NumSetting("Range", 3.0, 1, 6, 0.1));
    private final NumSetting minFall = add(new NumSetting("Min Fall Distance", 2.0, 2, 10, 0.5));
    private final BoolSetting breakShields = add(new BoolSetting("Break Shields", true));
    private final BoolSetting swapBack = add(new BoolSetting("Swap Back On Land", true));

    private int originalSlot = -1;

    public AutoMaceModule() {
        super("Auto Mace", "Instant aim + trigger attack with a mace while falling at least 2 blocks.", Category.MACE);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        boolean fallingEnough = !mc.player.isOnGround() && mc.player.getVelocity().y < 0.0
                && mc.player.fallDistance >= minFall.get();
        if (!fallingEnough) {
            if (originalSlot >= 0 && swapBack.get()) Inv.select(originalSlot);
            originalSlot = -1;
            return;
        }

        PlayerEntity target = Targets.best(range.get(), 360);
        int mace = Inv.find(Items.MACE);
        if (target == null || mace < 0) return;
        if (originalSlot < 0) originalSlot = Inv.current();

        int axe = Inv.findHotbar(stack -> stack.isIn(ItemTags.AXES));
        if (breakShields.get() && target.isBlocking() && axe >= 0) {
            Inv.select(axe);
            float[] axeAim = Rot.toward(mc.player.getEyePos(), Targets.aimPoint(target));
            Rot.spoof(axeAim[0], axeAim[1], () -> Combat.attack(target));
            return;
        }

        Inv.select(mace);
        // No vanilla attack-cooldown threshold: trigger immediately during the qualifying fall.
        float[] aim = Rot.toward(mc.player.getEyePos(), Targets.aimPoint(target));
        Rot.spoof(aim[0], aim[1], () -> Combat.attack(target));
    }

    @Override
    protected void onDisable() {
        if (originalSlot >= 0 && swapBack.get() && mc.player != null) Inv.select(originalSlot);
        originalSlot = -1;
    }
}
