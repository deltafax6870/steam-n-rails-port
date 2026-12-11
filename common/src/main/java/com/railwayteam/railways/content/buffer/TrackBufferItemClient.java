package com.railwayteam.railways.content.buffer;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;

/** Client feedback is isolated from common item class verification. */
final class TrackBufferItemClient {
    private TrackBufferItemClient() {}

    static boolean rejectCurvePlacement() {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player != null && minecraft.level != null) {
            com.railwayteam.railways.util.MessageCompat.display(player,
                CreateLang.translateDirect("track_target.invalid").withStyle(ChatFormatting.RED), true);
            AllSoundEvents.DENY.play(minecraft.level, player, player.position(), .5f, 1);
        }
        return false;
    }
}
