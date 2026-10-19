package dev.xkmc.fruitsdelight.content.cauldrons;

import com.mojang.serialization.MapCodec;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.generators.RegistrateBlockModelGenerator;
import dev.xkmc.fruitsdelight.init.data.TagRef;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.registry.ModParticleTypes;
import vectorwing.farmersdelight.common.registry.ModSounds;
import vectorwing.farmersdelight.common.tag.ModTags;

public class FDCauldronBlock extends AbstractCauldronBlock {

	private static final java.util.Map<String, CauldronInteraction.Dispatcher> DISPATCHERS = new java.util.LinkedHashMap<>();
    private static final MapCodec<FDCauldronBlock> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(i -> i.group(
        propertiesCodec(), net.minecraft.core.cauldron.CauldronInteractions.CODEC.fieldOf("interactions").forGetter(b -> b.interactions)
    ).apply(i, FDCauldronBlock::new));
    private final CauldronInteraction.Dispatcher interactions;

    public static void registerDispatchers(net.neoforged.neoforge.event.RegisterCauldronInteractionEvent.Dispatcher event) {
        DISPATCHERS.forEach((name, dispatcher) -> event.register(dev.xkmc.fruitsdelight.init.FruitsDelight.loc(name), dispatcher));
    }

	private FDCauldronBlock(Properties properties, CauldronInteraction.Dispatcher interactions) {
		super(properties, interactions);
		this.interactions = interactions;
	}

	public CauldronInteraction.Dispatcher getInteractions() {
		return interactions;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!level.getBlockState(pos.below()).is(TagRef.HEAT_SOURCES))
			return;
		{
			double x;
			double y;
			double z;
			if (random.nextFloat() < 0.5F) {
				x = pos.getX() + 0.5 + (random.nextDouble() * 0.6 - 0.3);
				y = pos.getY() + 0.95;
				z = pos.getZ() + 0.5 + (random.nextDouble() * 0.6 - 0.3);
				level.addParticle(ParticleTypes.BUBBLE_POP, x, y, z, 0.0, 0.0, 0.0);
			}

			if (random.nextFloat() < 0.05F) {
				x = pos.getX() + 0.5 + (random.nextDouble() * 0.4 - 0.2);
				y = pos.getY() + 0.5;
				z = pos.getZ() + 0.5 + (random.nextDouble() * 0.4 - 0.2);
				double motionY = random.nextBoolean() ? 0.015 : 0.005;
				level.addParticle(ModParticleTypes.STEAM.get(), x, y, z, 0.0, motionY, 0.0);
			}
		}
		{
			SoundEvent boilSound = this instanceof JamCauldronBlock ? ModSounds.BLOCK_COOKING_POT_BOIL_SOUP.get() : ModSounds.BLOCK_COOKING_POT_BOIL.get();
			double x = pos.getX() + 0.5;
			double y = pos.getY();
			double z = pos.getZ() + 0.5;
			if (random.nextInt(10) == 0) {
				level.playLocalSound(x, y, z, boilSound, SoundSource.BLOCKS, 0.5F, random.nextFloat() * 0.2F + 0.9F, false);
			}
		}
	}

	public FDCauldronBlock(Properties properties, String name) {
		this(properties, DISPATCHERS.computeIfAbsent(name, key -> new CauldronInteraction.Dispatcher()));
	}

	protected double getContentHeight(BlockState state) {
		return 0.9375D;
	}

	public boolean isFull(BlockState state) {
		return true;
	}

	public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effects, boolean precise) {
		if (entity instanceof ItemEntity item && entity.getY() < pos.getY() + getContentHeight(state) && entity.getBoundingBox().maxY > pos.getY() + 0.25) {
			var action = interactions.get(item.getItem());
			if (action instanceof FDCauldronInteraction act &&
					act.perform(state, level, pos, item.getItem())) {
				if (!level.isClientSide()) {
					ItemStack remain = CauldronRecipe.craftingRemainder(item.getItem());
					item.getItem().shrink(1);
					if (item.getItem().isEmpty()) {
						item.discard();
					}
					if (!act.result().isEmpty()) {
						Block.popResource(level, pos, act.result().copy());
						level.playSound(null, entity, act.sound(), SoundSource.BLOCKS, 1.0F, 1.0F);
					}
					if (!remain.isEmpty()) {
						Block.popResource(level, pos, remain);
					}
				}
			}
		}
	}

    public <T extends FDCauldronBlock> void build(DataGenContext<Block, T> ctx, RegistrateBlockModelGenerator pvd) {
        dev.xkmc.fruitsdelight.init.data.FruitCauldronModels.full(ctx, pvd);
    }

	@Override
	protected MapCodec<? extends AbstractCauldronBlock> codec() {
		return CODEC;
	}

}
