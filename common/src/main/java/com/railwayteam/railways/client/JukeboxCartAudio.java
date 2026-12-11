package com.railwayteam.railways.client;

import com.railwayteam.railways.content.minecarts.MinecartJukebox;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/** Client audio never appears in the common entity's fields or signatures. */
public final class JukeboxCartAudio {
    private static final Map<MinecartJukebox, WeakReference<CartSound>> SOUNDS = new WeakHashMap<>();
    private JukeboxCartAudio() {}
    public static void onRecordChanged(MinecartJukebox cart, ItemStack record) {
        var reference = SOUNDS.get(cart);
        CartSound playing = reference == null ? null : reference.get();
        var song = record.get(DataComponents.JUKEBOX_PLAYABLE);
        if (song != null && (playing == null || playing.isStopped())) {
            CartSound sound = new CartSound(cart, song.song().value().soundEvent().value());
            SOUNDS.put(cart, new WeakReference<>(sound));
            Minecraft.getInstance().getSoundManager().play(sound);
        } else if (playing != null) playing.requestStop();
    }
    private static final class CartSound extends AbstractTickableSoundInstance {
        private final WeakReference<MinecartJukebox> cart;
        CartSound(MinecartJukebox cart, SoundEvent event) {
            super(event, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
            this.cart = new WeakReference<>(cart);
        }
        @Override public void tick() {
            MinecartJukebox entity = cart.get();
            if (entity == null || entity.isRemoved()) { stop(); return; }
            x = entity.getX(); y = entity.getY(); z = entity.getZ();
        }
        void requestStop() { stop(); }
    }
}
