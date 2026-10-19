package dev.xkmc.fruitsdelight.init.data;

import com.google.gson.JsonObject;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.generators.RegistrateBlockModelGenerator;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import java.util.Map;

public final class FruitBlockModels {
    private FruitBlockModels() {}

    public static Identifier model(RegistrateBlockModelGenerator pvd, String name, String parent,
                                   Map<String, String> textures, String renderType) {
        Identifier id = pvd.modLoc("block/" + name);
        pvd.modelOutput.accept(id, () -> {
            JsonObject root = new JsonObject();
            root.addProperty("parent", parent);
            if (renderType != null) root.addProperty("render_type", renderType);
            JsonObject tex = new JsonObject();
            textures.forEach((key, value) -> tex.addProperty(key, value.contains(":") ? value : "fruitsdelight:" + value));
            root.add("textures", tex);
            return root;
        });
        return id;
    }

    public static <T extends Block> void simple(DataGenContext<Block, T> ctx, RegistrateBlockModelGenerator pvd,
            String parent, Map<String, String> textures, String renderType) {
        pvd.create(ctx.get(), model(pvd, ctx.getName(), parent, textures, renderType));
    }

    public static <T extends Block> void cross(DataGenContext<Block, T> ctx, RegistrateBlockModelGenerator pvd) {
        simple(ctx, pvd, "minecraft:block/cross", Map.of("cross", "block/" + ctx.getName()), "minecraft:cutout");
    }

    public static <T extends Block> void stages(DataGenContext<Block, T> ctx, RegistrateBlockModelGenerator pvd,
                                               IntegerProperty age, String prefix) {
        pvd.blockStateOutput.accept(MultiVariantGenerator.dispatch(ctx.get()).with(PropertyDispatch.initial(age).generate(value -> {
            String name = prefix + value;
            return BlockModelGenerators.plainVariant(model(pvd, name, "minecraft:block/cross",
                Map.of("cross", "block/" + name), "minecraft:cutout"));
        })));
    }
    public static <T extends Block> void servings(DataGenContext<Block, T> ctx, RegistrateBlockModelGenerator pvd,
            IntegerProperty servings, String parent, java.util.function.IntFunction<String> suffix,
            Map<String, String> textures, String renderType) {
        pvd.blockStateOutput.accept(MultiVariantGenerator.dispatch(ctx.get()).with(PropertyDispatch.initial(servings)
            .generate(value -> BlockModelGenerators.plainVariant(model(pvd, ctx.getName() + suffix.apply(value),
                parent + suffix.apply(value), textures, renderType))))
            .with(RegistrateBlockModelGenerator.rotationHorizontalFacing(180)));
    }

}
