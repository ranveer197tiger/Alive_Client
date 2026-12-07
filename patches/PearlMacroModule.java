package com.alivemc.client.module.impl;

import com.alivemc.client.module.Category;
import com.alivemc.client.module.MacroModule;
import com.alivemc.client.setting.NumSetting;
import com.alivemc.client.util.Combat;
import com.alivemc.client.util.Inv;
import com.alivemc.client.util.Scheduler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;

/** Throws a pearl straight up, then a wind charge straight up after a configurable delay. */
public final class PearlMacroModule extends MacroModule {
    private final NumSetting delay = add(new NumSetting("Delay (ticks)", 5, 1, 40, 1));

    public PearlMacroModule() {
        super("Pearl Macro", "Throws an ender pearl upward, then a wind charge upward after a configurable delay.", Category.PLAYER);
    }

    @Override
    protected void run() {
        if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null) {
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

        // Keep the server-side upward rotation in place until the use packet has been processed.
        Inv.select(pearl);
        useLookingStraightUp();

        Scheduler.in(Math.max(1, delay.asInt()), () -> {
            if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null) {
                finish();
                return;
            }

            Inv.select(charge);
            useLookingStraightUp();

            Scheduler.in(2, () -> {
                if (mc.player != null) {
                    Inv.select(previous);
                }
                finish();
            });
        });
    }

    private void useLookingStraightUp() {
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.getNetworkHandler() == null) {
            return;
        }

        float oldYaw = player.getYaw();
        float oldPitch = player.getPitch();

        // Send only a server rotation; do not move the local camera.
        sendLook(player, oldYaw, -90.0f);
        Combat.use(Hand.MAIN_HAND);

        // Restore after a tick instead of immediately racing the item-use packet.
        Scheduler.in(1, () -> {
            if (mc.player == player && mc.getNetworkHandler() != null) {
                sendLook(player, oldYaw, oldPitch);
            }
        });
    }

    private static void sendLook(ClientPlayerEntity player, float yaw, float pitch) {
        mc.getNetworkHandler().sendPacket(
                new PlayerMoveC2SPacket.LookAndOnGround(
                        yaw, pitch, player.isOnGround(), player.horizontalCollision));
    }
}
