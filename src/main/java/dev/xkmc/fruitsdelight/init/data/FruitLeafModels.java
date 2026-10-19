package dev.xkmc.fruitsdelight.init.data;

import com.tterrag.registrate.providers.generators.RegistrateBlockModelGenerator;
import dev.xkmc.fruitsdelight.content.block.DurianLeavesBlock;
import dev.xkmc.fruitsdelight.content.block.PassableLeavesBlock;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import java.util.Map;

public final class FruitLeafModels {
    private FruitLeafModels() {}

    public static void leaves(Block block, String name, RegistrateBlockModelGenerator pvd) {
        pvd.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
            PropertyDispatch.initial(PassableLeavesBlock.STATE).generate(state -> {
                String path = name + "_" + state.getSerializedName();
                Identifier id = FruitsDelight.loc("block/" + path);
                FruitBushModels.emit(pvd.modelOutput, id, "minecraft:block/leaves", Map.of("all", "block/" + path), false);
                return BlockModelGenerators.plainVariant(id);
            })));
    }

    public static void durian(Block block, String name, RegistrateBlockModelGenerator pvd) {
        Identifier leaves = FruitsDelight.loc("block/" + name + "_leaves");
        Identifier flowers = FruitsDelight.loc("block/" + name + "_flowers");
        Identifier small = FruitsDelight.loc("block/" + name + "_small");
        Identifier fruits = FruitsDelight.loc("block/" + name + "_fruits");
        FruitBushModels.emit(pvd.modelOutput, leaves, "minecraft:block/leaves", Map.of("all", "block/" + name + "_leaves"), false);
        FruitBushModels.emit(pvd.modelOutput, flowers, "minecraft:block/cross", Map.of("cross", "block/" + name + "_flowers"), true);
        FruitBushModels.emit(pvd.modelOutput, small, "fruitsdelight:block/durian_small_base",
            Map.of("top", "block/durian_top_small", "side", "block/durian_side_small"), true);
        FruitBushModels.emit(pvd.modelOutput, fruits, "fruitsdelight:block/durian_base",
            Map.of("top", "block/durian_top", "side", "block/durian_side"), true);
        pvd.blockStateOutput.accept(MultiPartGenerator.multiPart(block)
            .with(new ConditionBuilder().term(DurianLeavesBlock.LEAF, DurianLeavesBlock.Leaf.LEAF, DurianLeavesBlock.Leaf.BUDDING), BlockModelGenerators.plainVariant(leaves))
            .with(new ConditionBuilder().term(DurianLeavesBlock.FRUIT, DurianLeavesBlock.Fruit.FLOWERS), BlockModelGenerators.plainVariant(flowers))
            .with(new ConditionBuilder().term(DurianLeavesBlock.FRUIT, DurianLeavesBlock.Fruit.SMALL), BlockModelGenerators.plainVariant(small))
            .with(new ConditionBuilder().term(DurianLeavesBlock.FRUIT, DurianLeavesBlock.Fruit.FRUITS), BlockModelGenerators.plainVariant(fruits)));
    }
}
