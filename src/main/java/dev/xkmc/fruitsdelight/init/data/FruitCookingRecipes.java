package dev.xkmc.fruitsdelight.init.data;

import com.tterrag.registrate.providers.generators.RegistrateRecipeProvider;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import vectorwing.farmersdelight.client.recipebook.CookingPotRecipeBookTab;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.crafting.ingredient.ChanceResult;

import java.util.Optional;

/** Fruits Delight data generation using the recipe classes shipped by the target FD jar. */
public final class FruitCookingRecipes {
    private FruitCookingRecipes() {}

    public static Pot pot(RegistrateRecipeProvider output, ItemLike result, int count, int time, float experience, ItemLike... container) {
        return new Pot(output, new ItemStack(result, count), time, experience,
                container.length == 0 ? ItemStack.EMPTY : new ItemStack(container[0]));
    }

    public static Cutting cutting(Ingredient input, Ingredient tool, ItemLike result, int count, float chance) {
        return new Cutting(input, tool, result, count, chance);
    }

    public static final class Pot {
        private final RegistrateRecipeProvider output;
        private final ItemStack result, container;
        private final int time;
        private final float experience;
        private final NonNullList<Ingredient> ingredients = NonNullList.create();
        private CookingPotRecipeBookTab tab = CookingPotRecipeBookTab.MISC;

        private Pot(RegistrateRecipeProvider output, ItemStack result, int time, float experience, ItemStack container) {
            this.output = output; this.result = result; this.time = time;
            this.experience = experience; this.container = container;
        }
        public Pot addIngredient(Ingredient ingredient) { return addIngredient(ingredient, 1); }
        public Pot addIngredient(Ingredient ingredient, int count) {
            for (int i = 0; i < count; i++) ingredients.add(ingredient);
            return this;
        }
        public Pot addIngredient(ItemLike item) { return addIngredient(Ingredient.of(item)); }
        public Pot addIngredient(ItemLike item, int count) { return addIngredient(Ingredient.of(item), count); }
        public Pot addIngredient(TagKey<Item> tag) {
            return addIngredient(Ingredient.of(output.registries().lookupOrThrow(Registries.ITEM).getOrThrow(tag)));
        }
        public Pot setRecipeBookTab(CookingPotRecipeBookTab tab) { this.tab = tab; return this; }
        public void save(RegistrateRecipeProvider output) { save(output, BuiltInRegistries.ITEM.getKey(result.getItem()).withPrefix("cooking/")); }
        public void save(RegistrateRecipeProvider output, Identifier id) {
            if (ingredients.isEmpty() || ingredients.size() > CookingPotRecipe.INPUT_SLOTS)
                throw new IllegalStateException("Invalid cooking ingredient count for " + id);
            output.accept(ResourceKey.create(Registries.RECIPE, id),
                    new CookingPotRecipe("", tab, ingredients, result.copy(), container.copy(), experience, time), null);
        }
    }

    public static final class Cutting {
        private final Ingredient input, tool;
        private final NonNullList<ChanceResult> results = NonNullList.create();
        private Cutting(Ingredient input, Ingredient tool, ItemLike result, int count, float chance) {
            this.input = input; this.tool = tool;
            results.add(new ChanceResult(new ItemStack(result, count), chance));
        }
        public Cutting addResult(ItemLike item) { return addResultWithChance(item, 1); }
        public Cutting addResultWithChance(ItemLike item, float chance) {
            results.add(new ChanceResult(new ItemStack(item), chance));
            return this;
        }
        public void save(RegistrateRecipeProvider output) { save(output, BuiltInRegistries.ITEM.getKey(results.getFirst().stack().getItem()).withPrefix("cutting/")); }
        public void save(RegistrateRecipeProvider output, Identifier id) {
            if (results.size() > CuttingBoardRecipe.MAX_RESULTS)
                throw new IllegalStateException("Too many cutting results for " + id);
            output.accept(ResourceKey.create(Registries.RECIPE, id),
                    new CuttingBoardRecipe("", input, tool, results, Optional.empty()), null);
        }
    }
}
