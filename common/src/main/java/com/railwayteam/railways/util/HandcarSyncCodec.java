package com.railwayteam.railways.util;

import io.netty.buffer.ByteBuf;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.network.codec.StreamCodec;

/** Preserve the parent train packet and append Railways' handcar state. */
public final class HandcarSyncCodec {
    private HandcarSyncCodec() {}
    public static <B extends ByteBuf, T> StreamCodec<B, T> appendFlag(StreamCodec<B, T> parent,
            Predicate<T> getter, BiConsumer<T, Boolean> setter) {
        return new StreamCodec<>() {
            @Override public T decode(B buffer) {
                T value = parent.decode(buffer);
                setter.accept(value, buffer.readBoolean());
                return value;
            }
            @Override public void encode(B buffer, T value) {
                parent.encode(buffer, value);
                buffer.writeBoolean(getter.test(value));
            }
        };
    }
}
