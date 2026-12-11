package com.railwayteam.railways.util;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public final class MessageCompat {
    private MessageCompat() {}
    public static void display(Player player, Component message, boolean overlay) {
        if (overlay) player.sendOverlayMessage(message);
        else player.sendSystemMessage(message);
    }
}
