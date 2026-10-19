package dev.xkmc.fruitsdelight.content.recipe;

import dev.xkmc.l2core.serial.recipe.CustomShapedBuilder;
import net.minecraft.world.level.ItemLike;

public class JamCraftShapedBuilder extends CustomShapedBuilder<JamCraftShapedRecipe> {

	public JamCraftShapedBuilder(net.minecraft.core.HolderGetter<net.minecraft.world.item.Item> items, ItemLike result, int count) {
		super(JamCraftShapedRecipe::new, items, net.minecraft.data.recipes.RecipeCategory.FOOD, new net.minecraft.world.item.ItemStackTemplate(result.asItem(), count));
	}
}
