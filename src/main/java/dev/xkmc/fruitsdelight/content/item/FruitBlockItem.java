package dev.xkmc.fruitsdelight.content.item;

import dev.xkmc.fruitsdelight.content.block.JamBlock;
import dev.xkmc.fruitsdelight.content.block.JelloBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import java.util.function.Consumer;

/** Block tooltips moved to the item API in 26.1. */
public final class FruitBlockItem extends BlockItem {
    public FruitBlockItem(Block block, Properties properties) { super(block, properties); }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                          Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        if (getBlock() instanceof JamBlock jam) jam.appendHoverText(stack, context, display, tooltip, flag);
        if (getBlock() instanceof JelloBlock jello) jello.appendHoverText(stack, context, display, tooltip, flag);
    }
}
