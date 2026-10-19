package dev.xkmc.fruitsdelight.content.item;

import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.tterrag.registrate.util.CreativeModeTabModifier;
import dev.xkmc.fruitsdelight.init.data.LangData;
import dev.xkmc.fruitsdelight.init.data.TagGen;
import dev.xkmc.fruitsdelight.init.food.FoodType;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import dev.xkmc.fruitsdelight.init.food.IFDFood;
import dev.xkmc.fruitsdelight.init.food.IFruitType;
import dev.xkmc.fruitsdelight.init.registrate.FDItems;
import dev.xkmc.fruitsdelight.util.FDConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemUseAnimation;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.Configuration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FDFoodItem extends Item implements IFDFoodItem {

	public static List<IFruitType> getFruits(ItemStack stack) {
		var ans = new ArrayList<IFruitType>();
		ans.addAll(FDItems.FRUITS.getOrDefault(stack, List.of()));
		return ans;
	}

	public static Component getTooltip(MobEffectInstance eff) {
		MutableComponent ans = Component.translatable(eff.getDescriptionId());
		MobEffect mobeffect = eff.getEffect().value();
		if (eff.getAmplifier() > 0) {
			ans = Component.translatable("potion.withAmplifier", ans,
					Component.translatable("potion.potency." + eff.getAmplifier()));
		}

		if (eff.getDuration() > 20) {
			ans = Component.translatable("potion.withDuration", ans,
					MobEffectUtil.formatDuration(eff, 1, 20));
		}

		return ans.withStyle(mobeffect.getCategory().getTooltipFormatting());
	}

    public static void getFoodEffects(ItemStack stack, java.util.function.Consumer<Component> tooltip) {
        var consumable = effectiveConsumable(stack);
        if (consumable == null) return;
        for (var effect : consumable.onConsumeEffects()) {
            if (effect instanceof net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect status) {
                int chance = Math.round(status.probability() * 100);
                for (var instance : status.effects()) {
                    Component line = getTooltip(instance);
                    tooltip.accept(chance == 100 ? line : LangData.CHANCE_EFFECT.get(line, chance));
                }
            }
        }
    }

    public static void getFoodEffects(ItemStack stack, List<Component> tooltip) {
        getFoodEffects(stack, tooltip::add);
    }

	public static int color(ItemStack stack, int layer) {
		var list = getFruits(stack);
		if (layer == 0 || list.isEmpty()) return -1;
		return list.get(layer % list.size()).color();
	}

	public static ItemStack setContent(FDFoodItem item, FruitType e) {
		return FDItems.FRUITS.set(item.getDefaultInstance(), List.of(e));
	}

    public static net.minecraft.world.item.component.Consumable effectiveConsumable(ItemStack stack) {
        var original = stack.get(net.minecraft.core.component.DataComponents.CONSUMABLE);
        var fruits = getFruits(stack);
        if (original == null || fruits.isEmpty() || !(stack.getItem() instanceof FDFoodItem item) || item.food == null)
            return original;
        Map<IFruitType, Integer> levels = new LinkedHashMap<>();
        levels.put(item.food.fruit(), item.food.getType().effectLevel);
        for (var fruit : fruits) levels.merge(fruit, FoodType.JAM.effectLevel, Integer::sum);
        List<net.minecraft.world.item.consume_effects.ConsumeEffect> effects = new ArrayList<>();
        for (var effect : original.onConsumeEffects()) {
            if (!(effect instanceof net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect)) effects.add(effect);
        }
        for (var entry : levels.entrySet()) {
            for (var effect : entry.getKey().getFruitEffects()) {
                effects.add(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(
                    effect.getEffect(entry.getValue()), effect.getChance(entry.getValue())));
            }
        }
        for (var effect : item.food.getEffects()) {
            effects.add(new net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect(effect.getEffect(), effect.chance()));
        }
        return new net.minecraft.world.item.component.Consumable(original.consumeSeconds(), original.animation(),
            original.sound(), original.hasConsumeParticles(), effects);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, net.minecraft.world.level.Level level, LivingEntity entity) {
        var consumable = effectiveConsumable(stack);
        return consumable == null ? stack : consumable.onConsume(level, entity, stack);
    }

	public final IFDFood food;

	private final ItemUseAnimation anim;

	public FDFoodItem(Properties props, IFDFood food, ItemUseAnimation anim) {
		super(props);
		this.food = food;
		this.anim = anim;
	}

	public FDFoodItem(Properties props, IFDFood food) {
		this(props, food, ItemUseAnimation.EAT);
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return anim;
	}


	@Override
	public void appendHoverText(ItemStack stack, TooltipContext level, TooltipDisplay display, Consumer<Component> list, TooltipFlag flag) {
		var types = getFruits(stack);
		if (!types.isEmpty()) {
			list.accept(LangData.JAM_CONTENT.get());
			for (var type : types) {
				list.accept(type.getJam().getDefaultInstance().getHoverName().copy().withStyle(ChatFormatting.GRAY));
			}
		} else if (stack.is(TagGen.ALLOW_JAM)) {
			list.accept(LangData.ALLOW_JAM.get());
		}
		if (FDConfig.addTooltip())
			getFoodEffects(stack, list);
	}

	public void fillItemCategory(int size, CreativeModeTabModifier tab) {
		for (FruitType fruit : FruitType.values()) {
			ItemStack stack = new ItemStack(this);
			List<FruitType> list = new ArrayList<>();
			for (int i = 0; i < size; i++) {
				list.add(fruit);
			}
			tab.accept(FDItems.FRUITS.set(stack, list));
		}
	}

	@Override
	public IFDFood food() {
		return food;
	}

}
