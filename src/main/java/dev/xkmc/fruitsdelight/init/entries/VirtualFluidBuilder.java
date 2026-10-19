
package dev.xkmc.fruitsdelight.init.entries;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

public class VirtualFluidBuilder<T extends BaseFlowingFluid, P> extends FluidBuilder<T, P> {

	public VirtualFluidBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
							   Identifier stillTexture, Identifier flowingTexture,
							   FluidBuilder.FluidTypeFactory typeFactory,
							   NonNullFunction<BaseFlowingFluid.Properties, T> factory) {
		super(owner, parent, name, callback, typeFactory, factory::apply);
		model(() -> () -> ClientFruitFluid.model((FruitFluidType) getEntry().getFluidType()));
		this.source(factory);
	}

	public NonNullSupplier<T> asSupplier() {
		return this::getEntry;
	}

}
