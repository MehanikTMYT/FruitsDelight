package dev.xkmc.fruitsdelight.init.plants;

import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.generators.RegistrateBlockModelGenerator;
import com.tterrag.registrate.providers.generators.RegistrateRecipeProvider;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.DataIngredient;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.data.TagRef;
import dev.xkmc.l2core.serial.loot.LootHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import dev.xkmc.fruitsdelight.init.data.FruitBlockModels;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import java.util.Map;
import dev.xkmc.fruitsdelight.init.data.FruitCookingRecipes;

import javax.annotation.Nullable;
import java.util.Locale;
import java.util.function.BiConsumer;

public enum FDMelons implements PlantDataEntry<FDMelons> {
	HAMIMELON(2, 0.3f, true);

	private final BlockEntry<Block> melon;
	private final BlockEntry<StemBlock> stem;
	private final BlockEntry<AttachedStemBlock> attachedStem;

	private final ItemEntry<Item> slice;
	private final ItemEntry<BlockItem> seed;

	public final ResourceKey<ConfiguredFeature<?, ?>> configKey;
	public final ResourceKey<PlacedFeature> placementKey;

	FDMelons(int food, float sat, boolean fast) {
		String name = name().toLowerCase(Locale.ROOT);
		this.configKey = ResourceKey.create(Registries.CONFIGURED_FEATURE,
				FruitsDelight.loc(name));
		this.placementKey = ResourceKey.create(Registries.PLACED_FEATURE,
				FruitsDelight.loc(name));

		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, FruitsDelight.loc(name));
		ResourceKey<Block> stemKey = ResourceKey.create(Registries.BLOCK, FruitsDelight.loc(name + "_stem"));
		ResourceKey<Block> attachKey = ResourceKey.create(Registries.BLOCK, FruitsDelight.loc("attached_" + name + "_stem"));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, FruitsDelight.loc(name + "_seeds"));

		melon = FruitsDelight.REGISTRATE
				.block(name, p -> new Block(p))
				.initialProperties(() -> Blocks.MELON)
                .blockstate(() -> this::buildMelonModel)
				.loot(this::buildMelonLoot)
				.tag(BlockTags.ENDERMAN_HOLDABLE, BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT)
				.item().build()
				.register();
		stem = FruitsDelight.REGISTRATE
				.block(name + "_stem", p -> new StemBlock(blockKey, attachKey, itemKey, BlockTags.SUPPORTS_MELON_STEM, BlockTags.SUPPORTS_MELON_STEM_FRUIT,
						p))
				.initialProperties(() -> Blocks.MELON_STEM)
                .blockstate(() -> this::buildStemModel)
				.loot(this::buildStemLoot)
				.color(() -> () -> java.util.List.of(net.minecraft.client.color.block.BlockTintSources.stem()))
				.tag(BlockTags.MAINTAINS_FARMLAND, BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT)
				.register();
		attachedStem = FruitsDelight.REGISTRATE
				.block("attached_" + name + "_stem", p -> new AttachedStemBlock(stemKey, blockKey, itemKey, BlockTags.SUPPORTS_MELON_STEM,
						p))
				.initialProperties(() -> Blocks.ATTACHED_MELON_STEM)
                .blockstate(() -> this::buildAttachedStemModel)
				.loot(this::buildAttachedStemLoot)
				.color(() -> () -> java.util.List.of(net.minecraft.client.color.block.BlockTintSources.constant(0xE0C71C)))
				.tag(BlockTags.MAINTAINS_FARMLAND, BlockTags.MINEABLE_WITH_AXE, BlockTags.SWORD_EFFICIENT)
				.register();

		slice = FruitsDelight.REGISTRATE
				.item(name + "_slice", p -> new Item(food(p, food, sat, fast)))
				.register();

		seed = FruitsDelight.REGISTRATE
				.item(name + "_seeds", p -> new BlockItem(getStem(), p))
				.register();

	}

	public Block getMelonBlock() {
		return melon.get();
	}

	public StemBlock getStem() {
		return stem.get();
	}

	public AttachedStemBlock getAttachedStem() {
		return attachedStem.get();
	}

	public Item getSlice() {
		return slice.get();
	}

	public BlockItem getSeed() {
		return seed.get();
	}

	@Override
	public void registerConfigs(BootstrapContext<ConfiguredFeature<?, ?>> ctx) {
        dev.xkmc.fruitsdelight.init.data.FruitPatchFeatures.register(ctx, configKey,
                getMelonBlock().defaultBlockState(), 24, 5, 3,
                BlockPredicate.allOf(BlockPredicate.replaceable(), BlockPredicate.noFluid(),
                        BlockPredicate.matchesBlocks(new net.minecraft.core.BlockPos(0, -1, 0), Blocks.SAND)));
	}

	@Override
	public void registerPlacements(BootstrapContext<PlacedFeature> ctx) {
		PlacementUtils.register(ctx, placementKey, ctx.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(configKey),
				RarityFilter.onAverageOnceEvery(64), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome());
	}

	@Override
	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}

	@Override
	public ResourceKey<PlacedFeature> getPlacementKey() {
		return placementKey;
	}

	public void registerComposter(BiConsumer<Item, Float> builder) {
		builder.accept(getSeed(), 0.3f);
		builder.accept(getSlice(), 0.5f);
		builder.accept(getMelonBlock().asItem(), 0.65f);
	}

	public void genRecipe(RegistrateRecipeProvider pvd) {
		pvd.singleItem(DataIngredient.items(getSlice()), RecipeCategory.MISC, this::getSeed, 1, 1);
		pvd.square(DataIngredient.items(getSlice()), RecipeCategory.MISC, this::getMelonBlock, false);
		FruitCookingRecipes.cutting(Ingredient.of(getMelonBlock()),
				Ingredient.of(pvd.registries().lookupOrThrow(net.minecraft.core.registries.Registries.ITEM).getOrThrow(TagRef.KNIFE)), getSlice(), 9, 1).save(pvd, FruitsDelight.loc("cutting/" + name().toLowerCase(Locale.ROOT)));
	}

    private void buildMelonModel(DataGenContext<Block, Block> ctx, RegistrateBlockModelGenerator pvd) {
        String name = name().toLowerCase(Locale.ROOT);
        FruitBlockModels.simple(ctx, pvd, "minecraft:block/cube_column",
            Map.of("side", "block/" + name + "_side", "end", "block/" + name + "_top"), null);
    }

    private void buildStemModel(DataGenContext<Block, StemBlock> ctx, RegistrateBlockModelGenerator pvd) {
        String name = name().toLowerCase(Locale.ROOT);
        pvd.blockStateOutput.accept(MultiVariantGenerator.dispatch(ctx.get()).with(PropertyDispatch.initial(StemBlock.AGE)
            .generate(age -> BlockModelGenerators.plainVariant(FruitBlockModels.model(pvd, ctx.getName() + "_stage" + age,
                "minecraft:block/stem_growth" + age, Map.of("stem", "block/" + name + "_stem"), "minecraft:cutout")))));
    }

    private void buildAttachedStemModel(DataGenContext<Block, AttachedStemBlock> ctx, RegistrateBlockModelGenerator pvd) {
        String name = name().toLowerCase(Locale.ROOT);
        pvd.generateHorizontalBlock(ctx.get(), BlockModelGenerators.plainVariant(FruitBlockModels.model(pvd, ctx.getName(),
            "minecraft:block/stem_fruit", Map.of("stem", "block/" + name + "_stem", "upperstem", "block/" + name + "_attached"), "minecraft:cutout")), 270);
    }

	private void buildMelonLoot(RegistrateBlockLootTables pvd, Block block) {
		var helper = new LootHelper(pvd);
		pvd.add(block, pvd.createSilkTouchDispatchTable(block,
				pvd.applyExplosionDecay(block,
						LootItem.lootTableItem(getSlice())
								.apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 7.0F)))
								.apply(helper.fortuneCount(1))
								.apply(LimitCount.limitCount(IntRange.upperBound(9))))));
	}

	private void buildStemLoot(RegistrateBlockLootTables pvd, StemBlock block) {
		pvd.add(block, pvd.createStemDrops(block, getSeed()));
	}

	private void buildAttachedStemLoot(RegistrateBlockLootTables pvd, AttachedStemBlock block) {
		pvd.add(block, pvd.createAttachedStemDrops(block, getSeed()));
	}

	private static Item.Properties food(Item.Properties properties, int food, float sat, boolean fast) {
		var ans = new FoodProperties.Builder()
				.nutrition(food).saturationModifier(sat);
		var consumable = net.minecraft.world.item.component.Consumable.builder();
		if (fast) consumable.consumeSeconds(0.8F);
		return properties.food(ans.build(), consumable.build());
	}

	private static int stemColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int index) {
		int i = state.getValue(StemBlock.AGE);
		return i << 21 | (255 - (i << 3)) << 8 | i << 2;
	}

	private static int attachedColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int index) {
		return 14731036;
	}

	public static void register() {

	}

}
