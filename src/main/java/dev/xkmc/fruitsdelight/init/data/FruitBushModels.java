package dev.xkmc.fruitsdelight.init.data;

import com.google.gson.JsonObject;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.generators.RegistrateBlockModelGenerator;
import com.tterrag.registrate.providers.generators.RegistrateItemModelGenerator;
import dev.xkmc.fruitsdelight.content.block.FruitBushBlock;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.plants.FDBushType;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

/** Model generation using the 26.1 Registrate client generator API. */
public final class FruitBushModels {
    private FruitBushModels() {}

    public static void generate(Block block, String name, FDBushType type, RegistrateBlockModelGenerator pvd) {
        Set<Identifier> emitted = new HashSet<>();
        if (type == FDBushType.TALL) {
            pvd.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(FruitBushBlock.AGE, DoublePlantBlock.HALF).generate((age, half) ->
                    BlockModelGenerators.plainVariant(model(name, type, age, half == DoubleBlockHalf.UPPER, pvd, emitted)))));
        } else {
            pvd.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                PropertyDispatch.initial(FruitBushBlock.AGE).generate(age ->
                    BlockModelGenerators.plainVariant(model(name, type, age, false, pvd, emitted)))));
        }
    }

    private static Identifier model(String name, FDBushType type, int age, boolean upper,
                                    RegistrateBlockModelGenerator pvd, Set<Identifier> emitted) {
        String suffix = age == 3 ? "_flowers" : age == 4 ? "_fruits" : "";
        String parent;
        String path;
        Map<String, String> textures;
        if (type == FDBushType.CROSS) {
            path = name + "_" + (age <= 1 ? 0 : age - 1);
            parent = "minecraft:block/cross";
            textures = Map.of("cross", "block/" + path);
        } else if (type == FDBushType.BLOCK) {
            path = name + (age <= 1 ? "_small" : suffix);
            parent = "fruitsdelight:block/bush" + (age <= 1 ? "_small" : "");
            textures = Map.of("face", "block/" + path + "_face", "cross", "block/" + path + "_cross");
        } else {
            path = name + (age == 0 ? "_small" : age == 1 ? "_mid" : "") + suffix;
            String tex = "block/" + name + suffix;
            if (upper) {
                path += "_upper";
                parent = "minecraft:block/cube_column";
                textures = Map.of("side", tex + "_upper", "end", tex + "_top", "particle", tex + "_upper");
            } else {
                parent = "fruitsdelight:block/tall_bush" + (age == 0 ? "_small" : age == 1 ? "_mid" : "");
                textures = Map.of("upper", tex + "_upper", "lower", tex + "_lower", "top", tex + "_top",
                    "trunk", "block/" + name + (age <= 1 ? "_small_trunk" : "_trunk"));
            }
        }
        Identifier id = FruitsDelight.loc("block/" + path);
        if (emitted.add(id)) emit(pvd.modelOutput, id, parent, textures, type == FDBushType.CROSS);
        return id;
    }

    public static <T extends Item> void item(DataGenContext<Item, T> ctx, RegistrateItemModelGenerator pvd) {
        Identifier id = FruitsDelight.loc("item/" + ctx.getName());
        String tex = "block/" + ctx.getName();
        emit(pvd.modelOutput, id, "fruitsdelight:block/tall_bush_item",
            Map.of("upper", tex + "_upper", "lower", tex + "_lower", "trunk", tex + "_trunk", "top", tex + "_top"), false);
        pvd.itemModelOutput.accept(ctx.get(), ItemModelUtils.plainModel(id));
    }

    public static void emit(BiConsumer<Identifier, ModelInstance> output, Identifier id,
                             String parent, Map<String, String> textures, boolean cutout) {
        output.accept(id, () -> {
            JsonObject model = new JsonObject();
            model.addProperty("parent", parent);
            if (cutout) model.addProperty("render_type", "minecraft:cutout");
            JsonObject tex = new JsonObject();
            textures.forEach((key, value) -> tex.addProperty(key, value.contains(":") ? value : "fruitsdelight:" + value));
            model.add("textures", tex);
            return model;
        });
    }
}
