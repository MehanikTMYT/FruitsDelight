package dev.xkmc.fruitsdelight.init.plants;

import com.tterrag.registrate.util.entry.BlockEntry;
import dev.xkmc.fruitsdelight.content.block.DoubleFruitBushBlock;
import dev.xkmc.fruitsdelight.content.block.FruitBushBlock;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.data.FruitBushModels;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;

public enum FDBushType {
    CROSS, BLOCK, TALL;

    public BlockEntry<? extends VegetationBlock> build(String name, FDBushes bush) {
        // Use Registrate's supplied properties: they carry the registered block ID.
        return switch (this) {
            case CROSS -> FruitsDelight.REGISTRATE
                .block(name, p -> new FruitBushBlock(p, bush::getFruit, this))
                .initialProperties(() -> Blocks.SWEET_BERRY_BUSH)
                .blockstate(() -> (ctx, pvd) -> FruitBushModels.generate(ctx.get(), ctx.getName(), this, pvd))
                .loot(bush::buildLoot).tag(BlockTags.SWORD_EFFICIENT).register();
            case BLOCK -> FruitsDelight.REGISTRATE
                .block(name, p -> new FruitBushBlock(p, bush::getFruit, this))
                .initialProperties(() -> Blocks.AZALEA)
                .blockstate(() -> (ctx, pvd) -> FruitBushModels.generate(ctx.get(), ctx.getName(), this, pvd))
                .loot(bush::buildLoot).tag(BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT)
                .item().build().register();
            case TALL -> FruitsDelight.REGISTRATE
                .block(name, p -> new DoubleFruitBushBlock(p, bush::getFruit, this))
                .initialProperties(() -> Blocks.AZALEA)
                .blockstate(() -> (ctx, pvd) -> FruitBushModels.generate(ctx.get(), ctx.getName(), this, pvd))
                .loot(bush::buildLoot).tag(BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT)
                .item().model(() -> FruitBushModels::item).build().register();
        };
    }
}
