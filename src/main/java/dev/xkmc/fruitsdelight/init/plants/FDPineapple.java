package dev.xkmc.fruitsdelight.init.plants;

import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.generators.RegistrateBlockModelGenerator;
import com.tterrag.registrate.providers.generators.RegistrateRecipeProvider;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import dev.xkmc.fruitsdelight.content.block.BaseBushBlock;
import dev.xkmc.fruitsdelight.content.block.PineappleBlock;
import dev.xkmc.fruitsdelight.content.block.WildPineappleBlock;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.data.TagRef;
import dev.xkmc.l2core.serial.loot.LootHelper;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import dev.xkmc.fruitsdelight.init.data.FruitCookingRecipes;

import java.util.Locale;
import java.util.function.BiConsumer;

public enum FDPineapple implements PlantDataEntry<FDPineapple> {
	PINEAPPLE(2, 0.3f, true);

	private final BlockEntry<PineappleBlock> PLANT;
	private final BlockEntry<WildPineappleBlock> WILD;

	private final ItemEntry<Item> fruit, slice;
	private final ItemEntry<BlockItem> seed;

	public final ResourceKey<ConfiguredFeature<?, ?>> configKey;
	public final ResourceKey<PlacedFeature> placementKey;

	FDPineapple(int food, float sat, boolean fast) {
		String name = name().toLowerCase(Locale.ROOT);
		this.configKey = ResourceKey.create(Registries.CONFIGURED_FEATURE,
				FruitsDelight.loc(name));
		this.placementKey = ResourceKey.create(Registries.PLACED_FEATURE,
				FruitsDelight.loc(name));

		PLANT = FruitsDelight.REGISTRATE.block(name, p -> new PineappleBlock(p))
				.initialProperties(() -> Blocks.WHEAT)
                .properties(p -> p.mapColor(net.minecraft.world.level.material.MapColor.PLANT))
                .blockstate(() -> this::buildPlantModel)
				.loot(this::buildPlantLoot)
				.register();

		WILD = FruitsDelight.REGISTRATE.block("wild_" + name, p -> new WildPineappleBlock(p))
				.initialProperties(() -> Blocks.SHORT_GRASS)
                .blockstate(() -> this::buildWildModel)
				.loot(this::buildWildLoot)
				.item().model(() -> (ctx, pvd) -> {
                    var id = FruitsDelight.loc("item/" + ctx.getName());
                    dev.xkmc.fruitsdelight.init.data.FruitBushModels.emit(pvd.modelOutput, id,
                            "minecraft:item/generated", java.util.Map.of("layer0", "block/" + name + "_wild"), false);
                    pvd.itemModelOutput.accept(ctx.get(), net.minecraft.client.data.models.model.ItemModelUtils.plainModel(id));
                }).build()
				.register();

		fruit = FruitsDelight.REGISTRATE.item(name, Item::new)
				.transform(b -> PlantDataEntry.addFruitTags(name, b))
				.register();

		slice = FruitsDelight.REGISTRATE.item(name + "_slice", p -> new Item(food(p, food, sat, fast)))
				.register();

		seed = FruitsDelight.REGISTRATE
				.item(name + "_sapling", p -> new BlockItem(getPlant(), p))
				.register();

	}

    private void buildPlantModel(DataGenContext<Block, PineappleBlock> ctx, RegistrateBlockModelGenerator pvd) {
        dev.xkmc.fruitsdelight.init.data.FruitBlockModels.stages(ctx, pvd, PineappleBlock.AGE, getName() + "_stage_");
    }

    private void buildWildModel(DataGenContext<Block, WildPineappleBlock> ctx, RegistrateBlockModelGenerator pvd) {
        dev.xkmc.fruitsdelight.init.data.FruitBlockModels.simple(ctx, pvd, "minecraft:block/cross",
            java.util.Map.of("cross", "block/" + getName() + "_wild"), "minecraft:cutout");
    }

	private void buildPlantLoot(RegistrateBlockLootTables pvd, PineappleBlock block) {
		var helper = new LootHelper(pvd);
		pvd.add(block, LootTable.lootTable().withPool(LootPool.lootPool()
				.add(LootItem.lootTableItem(getWholeFruit())
						.when(helper.intState(block, PineappleBlock.AGE, 4))
						.otherwise(pvd.applyExplosionDecay(block, LootItem.lootTableItem(getSapling())))
				)));
	}

	private void buildWildLoot(RegistrateBlockLootTables pvd, WildPineappleBlock block) {
		var helper = new LootHelper(pvd);
		pvd.add(block, LootTable.lootTable().withPool(LootPool.lootPool()
				.add(LootItem.lootTableItem(block.asItem())
						.when(helper.silk())
						.otherwise(pvd.applyExplosionDecay(block, LootItem.lootTableItem(getWholeFruit())))
				)));
	}

	public void genRecipe(RegistrateRecipeProvider pvd) {
		FruitCookingRecipes.cutting(Ingredient.of(getWholeFruit()),
						Ingredient.of(pvd.registries().lookupOrThrow(net.minecraft.core.registries.Registries.ITEM).getOrThrow(TagRef.KNIFE)), getSlice(), 6, 1)
				.addResult(getSapling())
				.addResultWithChance(getSapling(), 0.5f)
				.save(pvd, FruitsDelight.loc("cutting/" + name().toLowerCase(Locale.ROOT)));
	}

	public BaseBushBlock getPlant() {
		return PLANT.get();
	}

	public Block getWildPlant() {
		return WILD.get();
	}

	public Item getWholeFruit() {
		return fruit.get();
	}

	public Item getSlice() {
		return slice.get();
	}

	public Item getSapling() {
		return seed.get();
	}

	@Override
	public void registerComposter(BiConsumer<Item, Float> builder) {
		builder.accept(getSapling(), 0.3f);
		builder.accept(getSlice(), 0.5f);
		builder.accept(getWholeFruit(), 0.65f);
		builder.accept(getWildPlant().asItem(), 0.65f);
	}

	@Override
	public void registerConfigs(BootstrapContext<ConfiguredFeature<?, ?>> ctx) {
        dev.xkmc.fruitsdelight.init.data.FruitPatchFeatures.register(ctx, configKey,
                getWildPlant().defaultBlockState(), 24, 5, 3,
                BlockPredicate.allOf(BlockPredicate.replaceable(), BlockPredicate.noFluid(),
                        BlockPredicate.matchesBlocks(new net.minecraft.core.BlockPos(0, -1, 0), Blocks.SAND)));
	}

	@Override
	public void registerPlacements(BootstrapContext<PlacedFeature> ctx) {
		PlacementUtils.register(ctx, placementKey, ctx.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(configKey),
				RarityFilter.onAverageOnceEvery(32), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome());
	}

	@Override
	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}

	@Override
	public ResourceKey<PlacedFeature> getPlacementKey() {
		return placementKey;
	}

	private static Item.Properties food(Item.Properties properties, int food, float sat, boolean fast) {
		var ans = new FoodProperties.Builder()
				.nutrition(food).saturationModifier(sat);
		var consumable = net.minecraft.world.item.component.Consumable.builder();
		if (fast) consumable.consumeSeconds(0.8F);
		return properties.food(ans.build(), consumable.build());
	}

	public static void register() {

	}

}
