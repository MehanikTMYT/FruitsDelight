package dev.xkmc.fruitsdelight.content.cauldrons;

import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import java.util.Optional;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public record CauldronRecipe(Item block, Item item, int count, Item outBlock, Optional<ItemStackTemplate> output, boolean requiresHeat) {

    public CauldronRecipe(Item block, Item item, int count, Item outBlock, ItemStack outItem, boolean requiresHeat) {
        this(block, item, count, outBlock, outItem.isEmpty() ? Optional.empty() : Optional.of(ItemStackTemplate.fromNonEmptyStack(outItem)), requiresHeat);
    }

    public ItemStack outItem() { return output.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY); }

    public static ItemStack craftingRemainder(ItemStack input) {
        var template = input.getItem().getCraftingRemainder(input);
        return template == null ? ItemStack.EMPTY : template.create();
    }

	public static final List<CauldronRecipe> LIST = new ArrayList<>();

	public static void create(CauldronInteraction.Dispatcher map, Item block, Item item, int count, FDCauldronInteraction action, Item outBlock) {
		map.put(item, action);
		LIST.add(new CauldronRecipe(block, item, count, outBlock, action.output(), action.requiresHeat()));
	}

	public static void create(CauldronInteraction.Dispatcher map, Item block, Item item, FDCauldronInteraction action, Item outBlock) {
		create(map, block, item, 1, action, outBlock);
	}

	public static void create(FDCauldronBlock block, Item item, int count, FDCauldronInteraction action, Item outBlock) {
		create(block.getInteractions(), block.asItem(), item, count, action, outBlock);
	}

	public static void empty(JamCauldronBlock block, Item item, int count, FDCauldronInteraction action, Item outBlock) {
		create(block.getInteractions(), block.asItem(), item, count, action, outBlock);
	}

	public ItemStack getBlockInput() {
		return new ItemStack(block);
	}

	public ItemStack getItemInput() {
		return new ItemStack(item, count);
	}

	public ItemStack getBlockOutput() {
		return new ItemStack(outBlock);
	}

	public ItemStack getItemOutput() {
		if (outBlock == Items.CAULDRON) {
			ItemStack ans = outItem().copy();
			ans.setCount(count);
			return ans;
		}
		return outItem();
	}

}
