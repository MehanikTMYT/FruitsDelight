package dev.xkmc.fruitsdelight.content.client;

import com.mojang.serialization.MapCodec;
import dev.xkmc.fruitsdelight.content.cauldrons.CauldronRenderHandler;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public record CauldronTint() implements ItemTintSource, BlockTintSource {
    public static final CauldronTint INSTANCE = new CauldronTint();
    public static final MapCodec<CauldronTint> CODEC = MapCodec.unit(INSTANCE);
    @Override public int calculate(ItemStack stack, ClientLevel level, LivingEntity owner) {
        return CauldronRenderHandler.getItemColor(stack, 0);
    }
    @Override public int color(BlockState state) {
        return CauldronRenderHandler.getBlockColor(state, null, null, 0);
    }
    @Override public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        return CauldronRenderHandler.getBlockColor(state, level, pos, 0);
    }
    public static BlockTintSource block(boolean variesWithLevel) {
        return new BlockTintSource() {
            @Override public int color(BlockState state) { return INSTANCE.color(state); }
            @Override public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return INSTANCE.colorInWorld(state, level, pos);
            }
            @Override public java.util.Set<net.minecraft.world.level.block.state.properties.Property<?>> relevantProperties() {
                return variesWithLevel ? java.util.Set.of(dev.xkmc.fruitsdelight.content.cauldrons.FruitCauldronBlock.LEVEL) : java.util.Set.of();
            }
        };
    }
    @Override public MapCodec<CauldronTint> type() { return CODEC; }
}
