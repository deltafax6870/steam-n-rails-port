package com.railwayteam.railways.util;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import org.jetbrains.annotations.Nullable;

/** Recipe IDs now live on holders. Track them without retaining recipes across data reloads. */
public final class RecipeIdentity {
    private static final ReferenceQueue<Recipe<?>> QUEUE = new ReferenceQueue<>();
    private static final Map<Key, Identifier> IDS = new HashMap<>();
    private static final class Key extends WeakReference<Recipe<?>> {
        private final int hash;
        Key(Recipe<?> recipe, boolean queued) { super(recipe, queued ? QUEUE : null); hash = System.identityHashCode(recipe); }
        @Override public int hashCode() { return hash; }
        @Override public boolean equals(Object other) { return this == other || other instanceof Key key && get() != null && get() == key.get(); }
    }
    private RecipeIdentity() {}
    private static void clean() { java.lang.ref.Reference<? extends Recipe<?>> dead; while ((dead = QUEUE.poll()) != null) IDS.remove(dead); }
    public static synchronized void register(Recipe<?> recipe, Identifier id) { clean(); IDS.put(new Key(recipe, true), id); }
    public static synchronized @Nullable Identifier id(Recipe<?> recipe) { clean(); return IDS.get(new Key(recipe, false)); }
}
