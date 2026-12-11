package com.railwayteam.railways.util;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

/** Diagnostic component JSON keeps translated text, arguments, and styling. */
public final class ComponentCompat {
    private ComponentCompat() {}
    public static net.minecraft.network.chat.MutableComponent fromJson(String json) {
        return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow().copy();
    }
    public static String toJson(Component component) {
        return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, component).getOrThrow().toString();
    }
}
