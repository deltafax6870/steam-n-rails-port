package com.railwayteam.railways.mixin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(Entity.class)
public interface AccessorEntityLevel {
    @Invoker("setLevel") void railways$setLevel(Level level);
}
