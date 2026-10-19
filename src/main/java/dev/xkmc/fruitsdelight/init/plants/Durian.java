package dev.xkmc.fruitsdelight.init.plants;

import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import dev.xkmc.fruitsdelight.content.block.DurianBlock;
import dev.xkmc.fruitsdelight.content.item.DurianHelmetItem;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.l2core.init.reg.registrate.L2Registrate;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class Durian {

	public static BlockEntry<DurianBlock> FRUIT;
	public static ItemEntry<DurianHelmetItem> UPPER;
	public static ItemEntry<Item> LOWER;

	public static Supplier<Item> buildItem(String s) {
		FRUIT = FruitsDelight.REGISTRATE.block(s, p ->
						new DurianBlock(p.noOcclusion()))
				.initialProperties(() -> Blocks.OAK_WOOD)
                .blockstate(() -> (ctx, pvd) -> dev.xkmc.fruitsdelight.init.data.FruitBlockModels.simple(ctx, pvd,
                    "fruitsdelight:block/durian_base", java.util.Map.of("top", "block/durian_top", "side", "block/durian_side"), "minecraft:cutout")).tag(BlockTags.MINEABLE_WITH_AXE)
				.simpleItem().register();
		UPPER = FruitsDelight.REGISTRATE.item("durian_helmet", DurianHelmetItem::new)
				.model(() -> dev.xkmc.fruitsdelight.init.data.FruitItemModels::helmet)
				.register();
		LOWER = FruitsDelight.REGISTRATE.item("durian_shell", Item::new)
				.model(() -> (ctx, pvd) -> pvd.generateFlatItem(ctx.get(), pvd.modItemTexture("durian_shell")))
				.register();
		return FRUIT::asItem;
	}

	public static ItemBuilder<? extends BlockItem, BlockBuilder<SaplingBlock, L2Registrate>> sapling(
			BlockBuilder<SaplingBlock, L2Registrate> builder) {
		return builder.item(BlockItem::new)
				.properties(p -> p.useItemDescriptionPrefix())
                .model(() -> (ctx, pvd) -> pvd.generateFlatItem(ctx.get(), pvd.modItemTexture("durian_seed")))
				.lang("Durian Seed");
	}

	public static Item getSlice() {
		return FDFood.DURIAN_FLESH.get();
	}

	public static void registerComposter(BiConsumer<Item, Float> builder) {
		builder.accept(UPPER.get(), 0.3f);
		builder.accept(LOWER.get(), 0.3f);
		builder.accept(getSlice(), 0.3f);
	}

}
