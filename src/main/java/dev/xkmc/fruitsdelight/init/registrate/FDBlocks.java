package dev.xkmc.fruitsdelight.init.registrate;

import com.tterrag.registrate.util.entry.BlockEntry;
import dev.xkmc.fruitsdelight.content.block.*;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.food.FDCrates;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import dev.xkmc.fruitsdelight.init.data.FruitBlockModels;
import java.util.Map;
import vectorwing.farmersdelight.common.block.FeastBlock;

import java.util.Locale;

public class FDBlocks {

	public static final BlockEntry<PineappleRiceBlock> PINEAPPLE_RICE;
	public static final BlockEntry<MangosteenCakeBlock> MANGOSTEEN_CAKE;
	public static final BlockEntry<FigPuddingBlock> FIG_PUDDING;

	public static final BlockEntry<JamBlock>[] JAM;
	public static final BlockEntry<JelloBlock>[] JELLO;

	static {

		PINEAPPLE_RICE = FruitsDelight.REGISTRATE.block("pineapple_fried_rice",
						p -> new PineappleRiceBlock(p,
								FDFood.BOWL_OF_PINEAPPLE_FRIED_RICE.item, true))
				.initialProperties(() -> Blocks.YELLOW_WOOL)
                .blockstate(() -> (ctx, pvd) -> FruitBlockModels.servings(ctx, pvd, FeastBlock.SERVINGS,
                    "fruitsdelight:block/fried_rice_base", value -> value == 4 ? "" : "_" + (4 - value), Map.of("food", "block/" + ctx.getName()), null))
				.item().defaultModel().build()
				.loot((pvd, block) -> pvd.add(block, LootTable.lootTable()
						.withPool(LootPool.lootPool().add(LootItem.lootTableItem(block.asItem())
								.when(ExplosionCondition.survivesExplosion())
								.when(getServe(block))))
						.withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.BOWL))
								.when(ExplosionCondition.survivesExplosion())
								.when(InvertedLootItemCondition.invert(getServe(block))))))
				.register();

		MANGOSTEEN_CAKE = FruitsDelight.REGISTRATE.block("mangosteen_cake",
						p -> new MangosteenCakeBlock(p))
				.initialProperties(() -> Blocks.WHITE_WOOL)
                .blockstate(() -> (ctx, pvd) -> FruitBlockModels.servings(ctx, pvd, MangosteenCakeBlock.BITES,
                    "fruitsdelight:block/mangosteen_cake_base", value -> "_" + value, Map.of("cake", "block/" + ctx.getName() + "_cake", "base", "block/" + ctx.getName() + "_base"), null))
				.loot((pvd, block) -> pvd.add(block, LootTable.lootTable()
						.withPool(LootPool.lootPool().add(LootItem.lootTableItem(block.asItem())
								.when(ExplosionCondition.survivesExplosion())
								.when(getServe(block))))
						.withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.BOWL))
								.when(ExplosionCondition.survivesExplosion())
								.when(InvertedLootItemCondition.invert(getServe(block))))))
				.register();

		FIG_PUDDING = FruitsDelight.REGISTRATE.block("fig_pudding",
						p -> new FigPuddingBlock(p))
				.initialProperties(() -> Blocks.BROWN_WOOL)
                .blockstate(() -> (ctx, pvd) -> FruitBlockModels.servings(ctx, pvd, FigPuddingBlock.BITES,
                    "fruitsdelight:block/fig_pudding_base", value -> "_" + value, Map.of("top", "block/" + ctx.getName() + "_top", "bottom", "block/" + ctx.getName() + "_bottom"), "minecraft:cutout"))
				.item().defaultModel().build()
				.loot((pvd, block) -> pvd.add(block, LootTable.lootTable()
						.withPool(LootPool.lootPool().add(LootItem.lootTableItem(block.asItem())
								.when(ExplosionCondition.survivesExplosion())
								.when(getServe(block))))))
				.register();

		FDCrates.register();

		int size = FruitType.values().length;

		JAM = new BlockEntry[size];
		for (int i = 0; i < size; i++) {
			FruitType type = FruitType.values()[i];
			String name = type.name().toLowerCase(Locale.ROOT);
			JAM[i] = FruitsDelight.REGISTRATE.block(name + "_jam_block", p ->
							new JamBlock(p, type))
					.initialProperties(() -> Blocks.HONEY_BLOCK)
                    .blockstate(() -> (ctx, pvd) -> FruitBlockModels.simple(ctx, pvd,
                        "fruitsdelight:block/tinted", Map.of("all", "block/jam"), "minecraft:translucent"))
					.lang(FDItems.toEnglishName(name) + " Jam Block")
					.color(() -> () -> java.util.List.of(net.minecraft.client.color.block.BlockTintSources.constant(type.color)))
					.item(dev.xkmc.fruitsdelight.content.item.FruitBlockItem::new)
                    .model(() -> (ctx, pvd) -> pvd.generateTintedModel(ctx.get(), pvd.modLoc("block/" + ctx.getName()), new net.minecraft.client.color.item.Constant(type.color)))
					.build()
					.register();
		}

		JELLO = new BlockEntry[size];
		for (int i = 0; i < size; i++) {
			FruitType type = FruitType.values()[i];
			String name = type.name().toLowerCase(Locale.ROOT);
			JELLO[i] = FruitsDelight.REGISTRATE.block(name + "_jello_block", p ->
							new JelloBlock(p, type))
					.initialProperties(() -> Blocks.SLIME_BLOCK)
                    .blockstate(() -> (ctx, pvd) -> FruitBlockModels.simple(ctx, pvd,
                        "fruitsdelight:block/tinted", Map.of("all", "block/jello"), "minecraft:translucent"))
					.color(() -> () -> java.util.List.of(net.minecraft.client.color.block.BlockTintSources.constant(type.color)))
					.item(dev.xkmc.fruitsdelight.content.item.FruitBlockItem::new)
                    .model(() -> (ctx, pvd) -> pvd.generateTintedModel(ctx.get(), pvd.modLoc("block/" + ctx.getName()), new net.minecraft.client.color.item.Constant(type.color)))
					.build()
					.register();
		}
	}

	private static <T extends FeastBlock> LootItemBlockStatePropertyCondition.Builder getServe(T block) {
		return LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).
				setProperties(StatePropertiesPredicate.Builder.properties()
						.hasProperty(block.getServingsProperty(), block.getMaxServings()));
	}

	private static <T extends BaseCakeBlock> LootItemBlockStatePropertyCondition.Builder getServe(T block) {
		return LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).
				setProperties(StatePropertiesPredicate.Builder.properties()
						.hasProperty(block.bite, block.maxBite));
	}

	public static void register() {
	}

}
