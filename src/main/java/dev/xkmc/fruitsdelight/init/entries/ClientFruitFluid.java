package dev.xkmc.fruitsdelight.init.entries;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

public record ClientFruitFluid(FruitFluidType type) implements IClientFluidTypeExtensions {

	public Identifier getStillTexture() {
		return type.stillTexture;
	}

	public Identifier getFlowingTexture() {
		return type.flowingTexture;
	}

	@Override
	public int getTintColor() {
		return type.type.color();
	}

}

