package dev.xkmc.fruitsdelight.content.recipe;

import dev.xkmc.fruitsdelight.content.item.IFDFoodItem;
import dev.xkmc.fruitsdelight.init.data.TagGen;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import dev.xkmc.fruitsdelight.init.registrate.FDItems;
import dev.xkmc.fruitsdelight.init.registrate.FDMiscs;
import dev.xkmc.l2core.serial.recipe.AbstractShapedRecipe;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import java.util.ArrayList;
import java.util.List;

public class JamCraftShapedRecipe extends AbstractShapedRecipe<JamCraftShapedRecipe> {

	public JamCraftShapedRecipe(CommonInfo commonInfo, CraftingBookInfo bookInfo, ShapedRecipePattern pattern, ItemStackTemplate result) {
		super(commonInfo, bookInfo, pattern, result);
	}

	@Override
	public ItemStack assemble(CraftingInput cont) {
		ItemStack stack = super.assemble(cont);
		List<FruitType> list = new ArrayList<>();
		for (int i = 0; i < cont.size(); i++) {
			ItemStack input = cont.getItem(i);
			if (!input.isEmpty() && input.getItem() instanceof IFDFoodItem item && input.is(TagGen.JAM)) {
				list.add(item.food().fruit());
			}
		}
		return FDItems.FRUITS.set(stack, list);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Override
	public RecipeSerializer<net.minecraft.world.item.crafting.ShapedRecipe> getSerializer() {
		return (RecipeSerializer) FDMiscs.SHAPED.get();
	}

}
