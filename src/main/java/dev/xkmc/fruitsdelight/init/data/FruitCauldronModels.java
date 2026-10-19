package dev.xkmc.fruitsdelight.init.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.generators.RegistrateBlockModelGenerator;
import com.tterrag.registrate.providers.generators.RegistrateItemModelGenerator;
import dev.xkmc.fruitsdelight.content.cauldrons.FDCauldronBlock;
import dev.xkmc.fruitsdelight.content.cauldrons.JamCauldronBlock;
import dev.xkmc.fruitsdelight.content.client.CauldronTint;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import java.util.function.BiConsumer;

public final class FruitCauldronModels {
    private FruitCauldronModels() {}
    private static Identifier model(BiConsumer<Identifier, ModelInstance> output, Identifier id, String parent, String content) {
        output.accept(id, () -> {
            JsonObject root = new JsonObject();
            root.addProperty("parent", "minecraft:block/" + parent);
            root.addProperty("gui_light", "side");
            JsonObject textures = new JsonObject();
            textures.addProperty("bottom", "minecraft:block/cauldron_bottom");
            textures.addProperty("inside", "minecraft:block/cauldron_inner");
            textures.addProperty("particle", "minecraft:block/cauldron_side");
            textures.addProperty("side", "minecraft:block/cauldron_side");
            textures.addProperty("top", "minecraft:block/cauldron_top");
            textures.addProperty("content", content);
            root.add("textures", textures);
            JsonObject gui = new JsonObject();
            JsonArray rotation = new JsonArray(); rotation.add(30); rotation.add(225); rotation.add(0);
            JsonArray scale = new JsonArray(); scale.add(0.625); scale.add(0.625); scale.add(0.625);
            gui.add("rotation", rotation); gui.add("scale", scale);
            JsonObject display = new JsonObject(); display.add("gui", gui); root.add("display", display);
            return root;
        });
        return id;
    }
    public static <T extends FDCauldronBlock> void full(DataGenContext<Block, T> ctx, RegistrateBlockModelGenerator pvd) {
        pvd.create(ctx.get(), model(pvd.modelOutput, pvd.modLoc("block/" + ctx.getName()),
            "template_cauldron_full", "minecraft:block/water_still"));
    }
    public static <T extends FDCauldronBlock> void jam(DataGenContext<Block, T> ctx, RegistrateBlockModelGenerator pvd) {
        String content = "fruitsdelight:block/" + ctx.getName().split("_")[1];
        pvd.blockStateOutput.accept(MultiVariantGenerator.dispatch(ctx.get()).with(PropertyDispatch.initial(JamCauldronBlock.LEVEL)
            .generate(value -> BlockModelGenerators.plainVariant(model(pvd.modelOutput,
                pvd.modLoc("block/" + ctx.getName() + (value == 3 ? "" : "_level" + value)),
                "template_cauldron" + (value == 3 ? "_full" : "_level" + value), content)))));
    }
    public static <T extends Item> void item(DataGenContext<Item, T> ctx, RegistrateItemModelGenerator pvd, boolean dummy) {
        Identifier id = dummy ? model(pvd.modelOutput, pvd.modLoc("item/" + ctx.getName()),
            "water_cauldron_full", "minecraft:block/water_still") : pvd.modLoc("block/" + ctx.getName());
        pvd.itemModelOutput.accept(ctx.get(), ItemModelUtils.tintedModel(id, CauldronTint.INSTANCE));
    }
}
