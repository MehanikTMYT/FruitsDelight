package dev.xkmc.fruitsdelight.init.plants;

import com.tterrag.registrate.util.entry.BlockEntry;
import dev.xkmc.fruitsdelight.content.block.BaseLeavesBlock;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.Locale;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public enum FDTrees implements FruitPlant<FDTrees> {
	PEAR(() -> Blocks.BIRCH_LOG, FDTreeType.TALL, 3, 0.3f, false, 15),
	HAWBERRY(() -> Blocks.SPRUCE_LOG, FDTreeType.TALL, 2, 0.3f, true, 20),
	LYCHEE(() -> Blocks.JUNGLE_LOG, FDTreeType.TALL, 2, 0.3f, true, 4),
	MANGO(() -> Blocks.JUNGLE_LOG, FDTreeType.NORMAL, 3, 0.3f, false, 4),
	PERSIMMON(() -> Blocks.SPRUCE_LOG, FDTreeType.FANCY, 3, 0.3f, false, 50),
	PEACH(() -> Blocks.JUNGLE_LOG, FDTreeType.PEACH, 3, 0.3f, false, 8),
	ORANGE(() -> Blocks.OAK_LOG, FDTreeType.NORMAL, 3, 0.3f, false, 20),
	APPLE(() -> Blocks.OAK_LOG, FDTreeType.NORMAL, str -> () -> Items.APPLE, 20),
	MANGOSTEEN(() -> Blocks.OAK_LOG, FDTreeType.FANCY, 3, 0.3f, false, 40),
	BAYBERRY(() -> Blocks.SPRUCE_LOG, FDTreeType.TALL, 2, 0.3f, true, 15),
	KIWI(() -> Blocks.JUNGLE_LOG, FDTreeType.NORMAL, 3, 0.3f, true, 20),
	FIG(() -> Blocks.OAK_LOG, FDTreeType.NORMAL, 3, 0.3f, false, 20),
	DURIAN(() -> Blocks.JUNGLE_LOG, FDTreeType.DURIAN, Durian::buildItem, 200),
	;

	private final BlockEntry<? extends BaseLeavesBlock> leaves;
	private final BlockEntry<SaplingBlock> sapling;
	private final Supplier<Item> fruit;
	private final BlockEntry<FlowerPotBlock> pot;
	private final Lazy<TreeConfiguration> treeConfig, treeConfigWild;

	public final ResourceKey<ConfiguredFeature<?, ?>> configKey, configKeyWild;
	public final ResourceKey<PlacedFeature> placementKey;

	public final Supplier<Block> log;
	private final int spawn;
	public boolean genTree = false;

	FDTrees(Supplier<Block> log, FDTreeType height, Function<String, Supplier<Item>> items, int spawn) {
		this.spawn = spawn;
		String name = name().toLowerCase(Locale.ROOT);
		this.log = log;
		this.treeConfig = Lazy.of(() -> buildTreeConfig(log, height, false));
		this.treeConfigWild = Lazy.of(() -> buildTreeConfig(log, height, true));
		this.configKey = ResourceKey.create(Registries.CONFIGURED_FEATURE,
				FruitsDelight.loc("tree/" + name + "_tree"));
		this.configKeyWild = ResourceKey.create(Registries.CONFIGURED_FEATURE,
				FruitsDelight.loc("tree/" + name + "_tree_wild"));
		this.placementKey = ResourceKey.create(Registries.PLACED_FEATURE,
				FruitsDelight.loc("tree/" + name + "_tree"));

		leaves = height.buildLeave(name, this);
		var saplingBuilder = FruitsDelight.REGISTRATE.block(
						name + "_sapling", p -> new SaplingBlock(new TreeGrower(
								name,
								Optional.empty(),
								Optional.of(configKey),
								Optional.empty()
						),
								p
						))
				.initialProperties(() -> Blocks.OAK_SAPLING)
				.blockstate(() -> dev.xkmc.fruitsdelight.init.data.FruitBlockModels::cross)
				.tag(BlockTags.SAPLINGS);
		sapling = height.sapling(saplingBuilder)
				.tag(ItemTags.SAPLINGS).build()
				.register();
		pot = FruitsDelight.REGISTRATE.block("potted_" + name + "_sapling",
						p -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, this::getSapling,
								p.instabreak().noOcclusion().pushReaction(PushReaction.DESTROY)))
				.blockstate(() -> (ctx, pvd) -> dev.xkmc.fruitsdelight.init.data.FruitBlockModels.simple(ctx, pvd,
                        "minecraft:block/flower_pot_cross", java.util.Map.of("plant", "block/" + name + "_sapling"), "minecraft:cutout"))
				.loot((pvd, block) -> pvd.add(block, pvd.createPotFlowerItemTable(getSapling())))
				.defaultLang()
				.register();

		fruit = items.apply(name);
	}

	FDTrees(Supplier<Block> log, FDTreeType height, int food, float sat, boolean fast, int spawn) {
		this(log, height, name -> FruitsDelight.REGISTRATE
				.item(name, p -> new Item(food(p, food, sat, fast)))
				.transform(b -> PlantDataEntry.addFruitTags(name, b))
				.register(), spawn);
		genTree = true;
	}


	public BaseLeavesBlock getLeaves() {
		return leaves.get();
	}

	public Item getFruit() {
		return fruit.get();
	}

	public SaplingBlock getSapling() {
		return sapling.get();
	}

	public void registerComposter(BiConsumer<Item, Float> builder) {
		builder.accept(getFruit(), 0.65f);
		builder.accept(getLeaves().asItem(), 0.3f);
		builder.accept(getSapling().asItem(), 0.3f);
		pot.get().getEmptyPot().addPlant(sapling.getId(), pot);
	}

	public void registerConfigs(BootstrapContext<ConfiguredFeature<?, ?>> ctx) {
		ctx.register(configKey, new ConfiguredFeature<>(Feature.TREE, treeConfig.get()));
		ctx.register(configKeyWild, new ConfiguredFeature<>(Feature.TREE, treeConfigWild.get()));
	}

	public void registerPlacements(BootstrapContext<PlacedFeature> ctx) {
		ctx.register(placementKey, new PlacedFeature(
				ctx.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(configKeyWild),
				VegetationPlacements.treePlacement(
						PlacementUtils.countExtra(0, 1f / (spawn + 3e-6f), 1), getSapling())));
	}

	@Override
	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}

	@Override
	public ResourceKey<PlacedFeature> getPlacementKey() {
		return placementKey;
	}

	private TreeConfiguration buildTreeConfig(Supplier<Block> log, FDTreeType height, boolean wild) {
		return height.build(log.get(), getLeaves(), wild);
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
