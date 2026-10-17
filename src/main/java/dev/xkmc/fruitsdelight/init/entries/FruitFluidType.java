package dev.xkmc.fruitsdelight.init.entries;

import dev.xkmc.fruitsdelight.init.food.FruitType;
import dev.xkmc.fruitsdelight.init.food.IFruitType;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.function.Consumer;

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

	public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {//TODO
		consumer.accept(new ClientFruitFluid(this));
	}

}
