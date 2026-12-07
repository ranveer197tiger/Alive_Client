package com.alivemc.client.module.impl;

import com.alivemc.client.AliveClient;
import com.alivemc.client.module.Category;
import com.alivemc.client.module.Module;
import com.alivemc.client.setting.NumSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class HitboxesModule extends Module {
    // This changes the local targeting margin only; the server's hit range is separate.
    private final NumSetting expand = add(new NumSetting("Expand", 0.30, 0.0, 2.0, 0.05));

    public HitboxesModule() {
        super("Hitboxes", "Enlarges other players' client-side targeting boxes.", Category.COMBAT);
    }

    /** Called from EntityMixin when Minecraft calculates an entity's targeting margin. */
    public static float expansion(Entity entity) {
        if (entity == null || !(entity instanceof PlayerEntity)) {
            return 0f;
        }

        if (AliveClient.modules() == null) {
            return 0f;
        }

        HitboxesModule module = AliveClient.modules().get(HitboxesModule.class);
        MinecraftClient mc = MinecraftClient.getInstance();
        if (module == null || !module.isEnabled() || mc.player == null || entity == mc.player) {
            return 0f;
        }

        return module.expand.asFloat();
    }
}
