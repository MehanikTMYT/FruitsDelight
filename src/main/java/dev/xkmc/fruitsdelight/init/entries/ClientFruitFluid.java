package dev.xkmc.fruitsdelight.init.entries;

import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.neoforged.neoforge.client.fluid.FluidTintSources;

/** Fluid textures and colors belong to FluidModel in 26.1. */
public final class ClientFruitFluid {
    private ClientFruitFluid() {}

    public static FluidModel.Unbaked model(FruitFluidType type) {
        return new FluidModel.Unbaked(new Material(type.stillTexture),
            new Material(type.flowingTexture), null, FluidTintSources.constant(type.type.color()));
    }
}
