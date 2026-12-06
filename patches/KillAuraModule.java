package com.alivemc.client.module.impl;

import com.alivemc.client.module.Category;
import com.alivemc.client.module.Module;
import com.alivemc.client.setting.NumSetting;
import com.alivemc.client.util.Combat;
import com.alivemc.client.util.Rot;
import com.alivemc.client.util.Targets;
import net.minecraft.entity.player.PlayerEntity;

/** Selects the nearest valid player, silently aims at them, and attacks every client tick. */
public final class KillAuraModule extends Module {
    private final NumSetting range = add(new NumSetting("Range", 4.5, 1.0, 8.0, 0.1));
    private final NumSetting fov = add(new NumSetting("FOV", 360.0, 30.0, 360.0, 5.0));

    public KillAuraModule() {
        super("Kill Aura", "Instantly aims at the closest valid player and attacks continuously.", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) {
            return;
        }

        PlayerEntity target = Targets.best(range.get(), fov.get());
        if (target == null) {
            return;
        }

        float[] aim = Rot.toward(mc.player.getEyePos(), Targets.aimPoint(target));
        // Runs once per client tick (up to 20 attacks/second); the server still applies its own combat rules.
        Rot.spoof(aim[0], aim[1], () -> Combat.attack(target));
    }
}
