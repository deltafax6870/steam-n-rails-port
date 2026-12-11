package com.railwayteam.railways.forge.mixin;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Filter optional track loot at discovery, before either native resource parser decodes it. */
@Mixin(FileToIdConverter.class)
public abstract class MixinLootDataManager {
    @Shadow public abstract String prefix();
    @Shadow public abstract Identifier fileToId(Identifier file);

    @Inject(method = "listMatchingResources", at = @At("RETURN"), cancellable = true)
    private void railways$skipMissingLoot(ResourceManager manager,
            CallbackInfoReturnable<Map<Identifier, Resource>> cir) {
        if (!prefix().equals("loot_table")) return;
        var filtered = new LinkedHashMap<>(cir.getReturnValue());
        filtered.entrySet().removeIf(entry -> {
            var id = fileToId(entry.getKey());
            if (!id.getNamespace().equals("railways") || !id.getPath().startsWith("blocks/track_")) return false;
            return !BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("railways", id.getPath().substring(7)));
        });
        cir.setReturnValue(filtered);
    }
}
