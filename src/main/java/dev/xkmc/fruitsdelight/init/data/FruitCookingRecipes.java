package dev.xkmc.fruitsdelight.init.data;

import com.tterrag.registrate.providers.generators.RegistrateRecipeProvider;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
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
        return new Pot(output, new ItemStackTemplate(result.asItem(), count), time, experience,
                container.length == 0 ? Optional.empty() : Optional.of(new ItemStackTemplate(container[0].asItem())));
    }

    public static Cutting cutting(Ingredient input, Ingredient tool, ItemLike result, int count, float chance) {
        return new Cutting(input, tool, result, count, chance);
    }

    public static final class Pot {
        private final RegistrateRecipeProvider output;
        private final ItemStackTemplate result;
        private final Optional<ItemStackTemplate> container;
        private final int time;
        private final float experience;
        private final NonNullList<Ingredient> ingredients = NonNullList.create();
        private CookingPotRecipeBookTab tab = CookingPotRecipeBookTab.MISC;

        private Pot(RegistrateRecipeProvider output, ItemStackTemplate result, int time, float experience, Optional<ItemStackTemplate> container) {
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
        public void save(RegistrateRecipeProvider output) { save(output, BuiltInRegistries.ITEM.getKey(result.item().value()).withPrefix("cooking/")); }
        public void save(RegistrateRecipeProvider output, Identifier id) {
            if (ingredients.isEmpty() || ingredients.size() > CookingPotRecipe.INPUT_SLOTS)
                throw new IllegalStateException("Invalid cooking ingredient count for " + id);
            var key = ResourceKey.create(Registries.RECIPE, id);
            var advancement = output.advancement()
                    .addCriterion("has_the_recipe", net.minecraft.advancements.criterion.RecipeUnlockedTrigger.unlocked(key))
                    .rewards(net.minecraft.advancements.AdvancementRewards.Builder.recipe(key))
                    .requirements(net.minecraft.advancements.AdvancementRequirements.Strategy.OR)
                    .build(id.withPrefix("recipes/"));
            // FD exposes its template constructor through the public codec. Do not instantiate
            // live ItemStacks during datagen: item components have not been bound at this stage.
            var ops = output.registries().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
            var data = new com.google.gson.JsonObject();
            data.add("ingredients", Ingredient.CODEC.listOf().encodeStart(ops, ingredients).getOrThrow());
            data.add("result", ItemStackTemplate.CODEC.encodeStart(ops, result).getOrThrow());
            container.ifPresent(value -> data.add("container", ItemStackTemplate.CODEC.encodeStart(ops, value).getOrThrow()));
            data.add("recipe_book_tab", CookingPotRecipeBookTab.CODEC.encodeStart(ops, tab).getOrThrow());
            data.addProperty("experience", experience);
            data.addProperty("cookingtime", time);
            // Datagen lookups permit forward tag references via getOrThrow, while the codec
            // calls get. Use the same real named holders for both, including tags generated here.
            var items = output.registries().lookupOrThrow(Registries.ITEM);
            var itemTags = new net.minecraft.core.HolderLookup.RegistryLookup.Delegate<Item>() {
                @Override public net.minecraft.core.HolderLookup.RegistryLookup<Item> parent() { return items; }
                @Override public Optional<net.minecraft.core.HolderSet.Named<Item>> get(TagKey<Item> tag) {
                    return Optional.of(items.getOrThrow(tag));
                }
            };
            var decodingRegistries = net.minecraft.core.HolderLookup.Provider.create(
                    output.registries().listRegistries().map(registry -> registry.key().equals(Registries.ITEM) ? itemTags : registry));
            var recipe = CookingPotRecipe.Serializer.CODEC.codec().parse(
                    decodingRegistries.createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), data).getOrThrow();
            output.accept(key, recipe, advancement);
        }
    }

    public static final class Cutting {
        private final Ingredient input, tool;
        private final NonNullList<ChanceResult> results = NonNullList.create();
        private Cutting(Ingredient input, Ingredient tool, ItemLike result, int count, float chance) {
            this.input = input; this.tool = tool;
            results.add(new ChanceResult(new ItemStackTemplate(result.asItem(), count), chance));
        }
        public Cutting addResult(ItemLike item) { return addResultWithChance(item, 1); }
        public Cutting addResultWithChance(ItemLike item, float chance) {
            results.add(new ChanceResult(new ItemStackTemplate(item.asItem()), chance));
            return this;
        }
        public void save(RegistrateRecipeProvider output, Identifier id) {
            if (results.size() > CuttingBoardRecipe.MAX_RESULTS)
                throw new IllegalStateException("Too many cutting results for " + id);
            output.accept(ResourceKey.create(Registries.RECIPE, id),
                    new CuttingBoardRecipe("", input, tool, results, Optional.empty()), null);
        }
    }
}
