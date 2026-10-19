package dev.xkmc.fruitsdelight.compat.emi;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.xkmc.fruitsdelight.content.cauldrons.CauldronRecipe;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.data.LangData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import vectorwing.farmersdelight.common.registry.ModItems;
import java.util.List;

@EmiEntrypoint
public final class FruitsEmiPlugin implements EmiPlugin {
    private static EmiRecipeCategory category(String id, LangData name) {
        return new EmiRecipeCategory(FruitsDelight.loc(id), EmiStack.of(Items.CAULDRON)) {
            @Override public Component getName() { return name.get(); }
        };
    }
    public static final EmiRecipeCategory COLD = category("cauldron", LangData.JEI_CAULDRON);
    public static final EmiRecipeCategory HOT = category("cauldron_heated", LangData.JEI_CAULDRON_HEAT);

    @Override public void register(EmiRegistry registry) {
        registry.addCategory(COLD);
        registry.addCategory(HOT);
        registry.addWorkstation(COLD, EmiStack.of(Items.CAULDRON));
        registry.addWorkstation(HOT, EmiStack.of(Items.CAULDRON));
        registry.addWorkstation(HOT, EmiStack.of(Items.LAVA_BUCKET));
        registry.addWorkstation(HOT, EmiStack.of(Items.FLINT_AND_STEEL));
        registry.addWorkstation(HOT, EmiStack.of(ModItems.STOVE.get()));
        for (int i = 0; i < CauldronRecipe.LIST.size(); i++) {
            registry.addRecipe(new Display(CauldronRecipe.LIST.get(i),
                FruitsDelight.loc("/cauldron/" + i)));
        }
    }

    private static final class Display implements EmiRecipe {
        private final CauldronRecipe recipe;
        private final Identifier id;
        private final List<EmiIngredient> inputs;
        private final List<EmiStack> outputs;
        private Display(CauldronRecipe recipe, Identifier id) {
            this.recipe = recipe;
            this.id = id;
            inputs = List.of(EmiStack.of(recipe.getBlockInput()), EmiStack.of(recipe.getItemInput()));
            outputs = List.of(EmiStack.of(recipe.getBlockOutput()), EmiStack.of(recipe.getItemOutput().copy()));
        }
        @Override public EmiRecipeCategory getCategory() { return recipe.requiresHeat() ? HOT : COLD; }
        @Override public Identifier getId() { return id; }
        @Override public List<EmiIngredient> getInputs() { return inputs; }
        @Override public List<EmiStack> getOutputs() { return outputs; }
        @Override public int getDisplayWidth() { return 108; }
        @Override public int getDisplayHeight() { return 18; }
        @Override public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(inputs.get(0), 0, 0);
            widgets.addSlot(inputs.get(1), 18, 0);
            widgets.addFillingArrow(41, 0, 1000);
            widgets.addSlot(outputs.get(0), 72, 0).recipeContext(this);
            widgets.addSlot(outputs.get(1), 90, 0).recipeContext(this);
        }
    }
}
