package dev.xkmc.fruitsdelight.content.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.xkmc.fruitsdelight.content.item.FDFoodItem;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/** A layer's fruit color follows the stack's existing FRUITS component. */
@EventBusSubscriber(modid = FruitsDelight.MODID, value = Dist.CLIENT)
public record FruitOverlayTint(int layer) implements ItemTintSource {
    public static final MapCodec<FruitOverlayTint> CODEC = Codec.intRange(0, 32)
        .fieldOf("layer").xmap(FruitOverlayTint::new, FruitOverlayTint::layer);

    @Override public int calculate(ItemStack stack, ClientLevel level, LivingEntity owner) {
        return FDFoodItem.color(stack, layer);
    }
    @Override public MapCodec<FruitOverlayTint> type() { return CODEC; }

    @SubscribeEvent
    public static void register(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(FruitsDelight.loc("fruit_overlay"), CODEC);
        event.register(FruitsDelight.loc("cauldron"), CauldronTint.CODEC);
    }
}
