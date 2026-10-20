package dev.xkmc.fruitsdelight.compat.create;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.mixer.CompactingRecipe;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import com.tterrag.registrate.providers.generators.RegistrateRecipeProvider;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.FluidEntry;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import dev.xkmc.fruitsdelight.content.item.FDFoodItem;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.fruitsdelight.init.food.FDJuice;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import dev.xkmc.fruitsdelight.init.plants.FDBushes;
import dev.xkmc.fruitsdelight.init.plants.FDMelons;
import dev.xkmc.fruitsdelight.init.plants.FDPineapple;
import dev.xkmc.fruitsdelight.init.plants.FDTrees;
import dev.xkmc.fruitsdelight.init.registrate.FDBlocks;
import dev.xkmc.fruitsdelight.init.registrate.FDFluids;
import dev.xkmc.fruitsdelight.init.registrate.FDItems;
import dev.xkmc.l2core.serial.recipe.ConditionalRecipeWrapper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;

public class CreateRecipeGen {
	public static void onRecipeGen(RegistrateRecipeProvider pvd) {
		for (var e : FruitType.values()) {
			var jamFluid = FDFluids.JAM[e.ordinal()];
			var jelloFluid = FDFluids.JELLO[e.ordinal()];
			var jamBlock = FDBlocks.JAM[e.ordinal()];
			var jelloBlock = FDBlocks.JELLO[e.ordinal()];
			var jamItem = FDItems.JAM[e.ordinal()];
			var jelloItem = FDItems.JELLO[e.ordinal()];
			int cost = e.jamCost;

			var b = mixing(jamFluid.getId());
			b.withFluidIngredients(fluidIngredient(Fluids.WATER, 100));
			List<Ingredient> list = new ArrayList<>(List.of(
					Ingredient.of(FDFood.LEMON_SLICE.get()), Ingredient.of(Items.SUGAR)));
			for (int i = 0; i < cost; i++)
				list.add(e.getFruitTag(pvd.registries().lookupOrThrow(net.minecraft.core.registries.Registries.ITEM)));
			b.withItemIngredients(list.toArray(Ingredient[]::new));
			b.output(jamFluid.get(), 125);
			b.requiresHeat(HeatCondition.HEATED);
			b.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

			mixing(jelloFluid.getId())
					.withFluidIngredients(fluidIngredient(jamFluid.get(), 125))
					.withItemIngredients(Ingredient.of(Items.SLIME_BALL))
					.requiresHeat(HeatCondition.HEATED)
					.output(jelloFluid.get(), 125)
					.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

			filling(jamItem.getId().withSuffix("_bread"))
					.withFluidIngredients(fluidIngredient(jamFluid.get(), 125))
					.withItemIngredients(Ingredient.of(Items.BREAD))
					.output(fruitOutput(FDFood.JAM_BREAD.get(), e))
					.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

			filling(jamItem.getId().withSuffix("_roll"))
					.withFluidIngredients(fluidIngredient(jamFluid.get(), 125))
					.withItemIngredients(Ingredient.of(FDFood.HAWBERRY_SHEET.get()))
					.output(fruitOutput(FDFood.HAWBERRY_ROLL.get(), e))
					.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

			fluidRecipes(pvd, jamBlock, jamFluid, jamItem, Items.GLASS_BOTTLE);
			fluidRecipes(pvd, jelloBlock, jelloFluid, jelloItem, Items.BOWL);
		}

		for (var e : FDJuice.values()) {
			var juice = FDFluids.JUICE[e.ordinal()];
			var builder = mixing(juice.getId());
			if (e.type.category.waterMix) {
				builder.withFluidIngredients(fluidIngredient(Fluids.WATER, 250));
			}
			List<Ingredient> list = new ArrayList<>(e.type.list.apply(pvd.registries().lookupOrThrow(net.minecraft.core.registries.Registries.ITEM)));
			for (int i = 0; i < e.fruit.jamCost; i++)
				list.add(e.getFruitTag(pvd.registries().lookupOrThrow(net.minecraft.core.registries.Registries.ITEM)));
			builder.withItemIngredients(list.toArray(Ingredient[]::new));
			builder.output(juice.get(), 250);
			if (e.type.category.heated)
				builder.requiresHeat(HeatCondition.HEATED);
			builder.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

			filling(e.item.getId())
					.withFluidIngredients(fluidIngredient(juice.get(), 250))
					.withItemIngredients(Ingredient.of(Items.GLASS_BOTTLE))
					.output(e.item)
					.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

			emptying(e.item.getId().withSuffix("_emptying"))
					.withItemIngredients(Ingredient.of(e.item.get()))
					.output(Items.GLASS_BOTTLE)
					.output(juice.get(), 250)
					.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));
		}

		// cut
		{
			cutting(FDFood.LEMON_SLICE.item.getId())
					.withItemIngredients(Ingredient.of(FDBushes.LEMON.getFruit()))
					.output(FDFood.LEMON_SLICE.get(), 4)
					.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

			cutting(FDFood.ORANGE_SLICE.item.getId())
					.withItemIngredients(Ingredient.of(FDTrees.ORANGE.getFruit()))
					.output(FDFood.ORANGE_SLICE.get(), 4)
					.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

			cutting(FruitsDelight.loc("hamimelon_slice"))
					.withItemIngredients(Ingredient.of(FDMelons.HAMIMELON.getMelonBlock()))
					.output(FDMelons.HAMIMELON.getSlice(), 9)
					.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

			cutting(FruitsDelight.loc("pineapple_slice"))
					.withItemIngredients(Ingredient.of(FDPineapple.PINEAPPLE.getWholeFruit()))
					.output(FDPineapple.PINEAPPLE.getSlice(), 8)
					.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

			compacting(FruitsDelight.loc("hawberry_sheet"))
					.withItemIngredients(
							Ingredient.of(FDTrees.HAWBERRY.getFruit()),
							Ingredient.of(FDTrees.HAWBERRY.getFruit()),
							Ingredient.of(FDTrees.HAWBERRY.getFruit()),
							Ingredient.of(Items.SUGAR))
					.output(FDFood.HAWBERRY_SHEET.item.get())
					.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

		}
	}

    private static SizedFluidIngredient fluidIngredient(net.minecraft.world.level.material.Fluid fluid, int amount) {
        return SizedFluidIngredient.of(com.simibubi.create.foundation.fluid.FluidHelper.convertToStill(fluid), amount);
    }

    private static net.minecraft.world.item.ItemStackTemplate fruitOutput(Item item, FruitType fruit) {
        return new net.minecraft.world.item.ItemStackTemplate(item,
                net.minecraft.core.component.DataComponentPatch.builder().set(FDItems.FRUITS.get(), List.of(fruit)).build());
    }

	private static void fluidRecipes(RegistrateRecipeProvider pvd,
									 BlockEntry<?> block,
									 FluidEntry<?> fluid,
									 ItemProviderEntry<?, ?> item,
									 Item container) {

		compacting(block.getId())
				.withFluidIngredients(fluidIngredient(fluid.get(), 1000))
				.output(block)
				.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

		filling(item.getId())
				.withFluidIngredients(fluidIngredient(fluid.get(), 125))
				.withItemIngredients(Ingredient.of(container))
				.output(item)
				.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));

		emptying(item.getId().withSuffix("_emptying"))
				.withItemIngredients(Ingredient.of(item.get()))
				.output(container)
				.output(fluid.get(), 125)
				.build(ConditionalRecipeWrapper.mod(pvd, Create.ID));
	}

	private static StandardProcessingRecipe.Builder<MixingRecipe> mixing(Identifier id) {
		return new TemplateBuilder<>(MixingRecipe::new, id);
	}

	private static StandardProcessingRecipe.Builder<CompactingRecipe> compacting(Identifier id) {
		return new TemplateBuilder<>(CompactingRecipe::new, id);
	}

	private static StandardProcessingRecipe.Builder<FillingRecipe> filling(Identifier id) {
		return new TemplateBuilder<>(FillingRecipe::new, id);
	}

	private static StandardProcessingRecipe.Builder<EmptyingRecipe> emptying(Identifier id) {
		return new TemplateBuilder<>(EmptyingRecipe::new, id);
	}

	private static StandardProcessingRecipe.Builder<CuttingRecipe> cutting(Identifier id) {
		return new TemplateBuilder<>(CuttingRecipe::new, id);
	}

    /** Create's fluid convenience overload creates live stacks before datagen components bind. */
    private static final class TemplateBuilder<R extends StandardProcessingRecipe<?>>
            extends StandardProcessingRecipe.Builder<R> {
        private TemplateBuilder(StandardProcessingRecipe.Factory<R> factory, Identifier id) {
            super(factory, id);
        }

        @Override
        protected TemplateParams createParams() { return new TemplateParams(); }

        @Override
        public StandardProcessingRecipe.Builder<R> output(net.minecraft.world.level.material.Fluid fluid, int amount) {
            ((TemplateParams) params).addFluid(
                    com.simibubi.create.foundation.fluid.FluidHelper.convertToStill(fluid), amount);
            return this;
        }
    }

    private static final class TemplateParams extends com.simibubi.create.content.processing.recipe.ProcessingRecipeParams {
        private void addFluid(net.minecraft.world.level.material.Fluid fluid, int amount) {
            fluidResultTemplates.add(new net.neoforged.neoforge.fluids.FluidStackTemplate(fluid, amount));
        }
    }

}
