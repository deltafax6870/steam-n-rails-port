package com.railwayteam.railways.forge.events;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityEvent;

@EventBusSubscriber(modid = "railways")
public final class DisguiseDimensions {
    private DisguiseDimensions() {}
    @SubscribeEvent public static void resize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player player) || player.getInventory() == null || !ConductorEntity.isPlayerDisguised(player)) return;
        Pose pose = event.getPose();
        if (pose == Pose.SLEEPING || pose == Pose.FALL_FLYING || pose == Pose.SPIN_ATTACK || pose == Pose.SWIMMING || pose == Pose.DYING) return;
        var original = event.getNewSize();
        event.setNewSize(original.scale(1, 1.5F / 1.8F).withEyeHeight(original.eyeHeight() * (1.5F * 0.76F / 1.62F)));
    }
}
