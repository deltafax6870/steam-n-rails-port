package com.railwayteam.railways.mixin;

import com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = PortableFluidInterfaceBlockEntity.class, remap = false)
public interface AccessorPortableFluidInterfaceBlockEntity {
    @Invoker("getFluidResourceCapability") ResourceHandler<FluidResource> railways$getFluidResourceCapability();
}
