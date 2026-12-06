package com.alivemc.client.module.impl;

import com.alivemc.client.module.Category;
import com.alivemc.client.module.MacroModule;
import com.alivemc.client.util.Combat;
import com.alivemc.client.util.Inv;
import com.alivemc.client.util.Rot;
import com.alivemc.client.util.Scheduler;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** Throws a pearl straight up, then a wind charge downward five ticks later. */
public final class PearlMacroModule extends MacroModule {
    public PearlMacroModule() {
        super("Pearl Macro", "Throws an ender pearl upward, then a wind charge downward.", Category.PLAYER);
    }

    @Override
    protected void run() {
        int pearl = Inv.find(Items.ENDER_PEARL);
        int charge = Inv.find(Items.WIND_CHARGE);
        if (pearl < 0 || charge < 0) {
            finish();
            return;
        }
        int previous = Inv.current();
        Inv.select(pearl);
        Rot.spoof(mc.player.getYaw(), -90.0f, () -> Combat.use(Hand.MAIN_HAND));
        Scheduler.in(5, () -> {
            if (mc.player == null || mc.world == null) {
                finish();
                return;
            }
            Inv.select(charge);
            Rot.spoof(mc.player.getYaw(), 90.0f, () -> Combat.use(Hand.MAIN_HAND));
            Scheduler.in(1, () -> {
                if (mc.player != null) Inv.select(previous);
                finish();
            });
        });
    }
}
