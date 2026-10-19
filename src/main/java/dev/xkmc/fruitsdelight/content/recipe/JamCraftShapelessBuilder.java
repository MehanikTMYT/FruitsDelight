package dev.xkmc.fruitsdelight.content.recipe;

import dev.xkmc.l2core.serial.recipe.CustomShapelessBuilder;
import net.minecraft.world.level.ItemLike;

public class JamCraftShapelessBuilder extends CustomShapelessBuilder<JamCraftShapelessRecipe> {

	public JamCraftShapelessBuilder(net.minecraft.core.HolderGetter<net.minecraft.world.item.Item> items, ItemLike result, int count) {
		super(JamCraftShapelessRecipe::new, items, net.minecraft.data.recipes.RecipeCategory.FOOD, new net.minecraft.world.item.ItemStackTemplate(result.asItem(), count));
	}

}
