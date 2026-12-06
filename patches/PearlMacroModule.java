package com.alivemc.client.module.impl;

import com.alivemc.client.module.Category;
import com.alivemc.client.module.MacroModule;
import com.alivemc.client.setting.NumSetting;
import com.alivemc.client.util.Combat;
import com.alivemc.client.util.Inv;
import com.alivemc.client.util.Rot;
import com.alivemc.client.util.Scheduler;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** Throws a pearl straight up, then a wind charge straight up after a configurable delay. */
public final class PearlMacroModule extends MacroModule {
    private final NumSetting delay = add(new NumSetting("Delay (ticks)", 5, 1, 40, 1));

    public PearlMacroModule() {
        super("Pearl Macro", "Throws an ender pearl upward, then a wind charge upward after a configurable delay.", Category.PLAYER);
    }

    @Override
    protected void run() {
        if (mc.player == null || mc.world == null) {
            finish();
            return;
        }

        int pearl = Inv.find(Items.ENDER_PEARL);
        int charge = Inv.find(Items.WIND_CHARGE);
        if (pearl < 0 || charge < 0) {
            finish();
            return;
        }

        int previous = Inv.current();
        float yaw = mc.player.getYaw();

        // First throw the pearl vertically upward.
        Inv.select(pearl);
        Rot.spoof(yaw, -90.0f, () -> Combat.use(Hand.MAIN_HAND));

        // Throw the wind charge vertically upward along the same aim direction.
        Scheduler.in(Math.max(1, delay.asInt()), () -> {
            if (mc.player == null || mc.world == null) {
                finish();
                return;
            }
            Inv.select(charge);
            Rot.spoof(yaw, -90.0f, () -> Combat.use(Hand.MAIN_HAND));
            Scheduler.in(1, () -> {
                if (mc.player != null) Inv.select(previous);
                finish();
            });
        });
    }
}
