package dev.xkmc.fruitsdelight.init.data;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import java.util.List;

public final class FruitPatchFeatures {
    private FruitPatchFeatures() {}

    public static void register(BootstrapContext<ConfiguredFeature<?, ?>> context,
                                ResourceKey<ConfiguredFeature<?, ?>> key, BlockState state,
                                int tries, int horizontalSpread, int verticalSpread, BlockPredicate predicate) {
        // An empty selector always invokes its default feature, without an extra random selection.
        // Keep the old configured-feature key and repeat the same triangular offset attempts.
        FeatureUtils.register(context, key, Feature.RANDOM_SELECTOR,
                new RandomFeatureConfiguration(List.of(), PlacementUtils.inlinePlaced(
                        Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(state)),
                        CountPlacement.of(tries), RandomOffsetPlacement.ofTriangle(horizontalSpread, verticalSpread),
                        BlockPredicateFilter.forPredicate(predicate))));
    }
}
