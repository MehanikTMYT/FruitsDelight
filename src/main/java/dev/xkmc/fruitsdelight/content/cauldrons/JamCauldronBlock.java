package dev.xkmc.fruitsdelight.content.cauldrons;

import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.generators.RegistrateBlockModelGenerator;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class JamCauldronBlock extends FDCauldronBlock {

	public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, 3);

	public final FruitType type;

	public JamCauldronBlock(Properties properties, FruitType type, String name) {
		super(properties, name);
		this.type = type;
		registerDefaultState(defaultBlockState().setValue(LEVEL, 3));
	}

	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LEVEL);
	}

    public <T extends FDCauldronBlock> void build(DataGenContext<Block, T> ctx, RegistrateBlockModelGenerator pvd) {
        dev.xkmc.fruitsdelight.init.data.FruitCauldronModels.jam(ctx, pvd);
    }
}
