package dev.xkmc.fruitsdelight.init.entries;

import dev.xkmc.fruitsdelight.init.food.FruitType;
import dev.xkmc.fruitsdelight.init.food.IFruitType;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.fluids.FluidType;


public class FruitFluidType extends FluidType {
	final Identifier stillTexture;
	final Identifier flowingTexture;
	final IFruitType type;

	public FruitFluidType(Properties properties, Identifier stillTexture, Identifier flowingTexture, IFruitType type) {
		super(properties);
		this.stillTexture = stillTexture;
		this.flowingTexture = flowingTexture;
		this.type = type;
	}

}
