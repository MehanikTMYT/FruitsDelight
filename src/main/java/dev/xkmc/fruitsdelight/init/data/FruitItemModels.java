package dev.xkmc.fruitsdelight.init.data;

import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.generators.RegistrateItemModelGenerator;
import dev.xkmc.fruitsdelight.content.client.FruitOverlayTint;
import net.minecraft.client.color.item.Constant;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import java.util.LinkedHashMap;
import java.util.Map;

public final class FruitItemModels {
    private FruitItemModels() {}

    public static <T extends Item> void overlay(DataGenContext<Item, T> ctx,
                                               RegistrateItemModelGenerator pvd, int count) {
        Map<String, String> textures = new LinkedHashMap<>();
        ItemTintSource[] tints = new ItemTintSource[count + 1];
        textures.put("layer0", "item/" + ctx.getName());
        tints[0] = new Constant(-1);
        for (int i = 1; i <= count; i++) {
            textures.put("layer" + i, "item/" + ctx.getName() + "_filler_" + (i - 1));
            tints[i] = new FruitOverlayTint(i);
        }
        generated(ctx, pvd, textures, tints);
    }

    public static <T extends Item> void jam(DataGenContext<Item, T> ctx,
                                           RegistrateItemModelGenerator pvd, String fruit, int color) {
        generated(ctx, pvd, Map.of("layer0", "item/jam_bottle", "layer1", "item/" + fruit + "_jam"),
            new Constant(-1), new Constant(color));
    }

    public static <T extends Item> void tintedBlock(DataGenContext<Item, T> ctx,
                                                   RegistrateItemModelGenerator pvd, int color) {
        pvd.generateTintedModel(ctx.get(), pvd.modLoc("block/" + ctx.getName()), new Constant(color));
    }

    private static <T extends Item> void generated(DataGenContext<Item, T> ctx,
            RegistrateItemModelGenerator pvd, Map<String, String> textures, ItemTintSource... tints) {
        Identifier id = pvd.modLoc("item/" + ctx.getName());
        FruitBushModels.emit(pvd.modelOutput, id, "minecraft:item/generated", textures, false);
        pvd.itemModelOutput.accept(ctx.get(), ItemModelUtils.tintedModel(id, tints));
    }
    public static <T extends Item> void helmet(DataGenContext<Item, T> ctx, RegistrateItemModelGenerator pvd) {
        Identifier flat = pvd.modLoc("item/durian_helmet_flat");
        Identifier head = pvd.modLoc("item/durian_helmet_head");
        FruitBushModels.emit(pvd.modelOutput, flat, "minecraft:item/generated", Map.of("layer0", "item/durian_helmet"), false);
        FruitBushModels.emit(pvd.modelOutput, head, "fruitsdelight:item/durian_helmet_base",
            Map.of("upper", "item/durian_helmet_side", "inner", "item/durian_helmet_inner", "top", "item/durian_helmet_top"), false);
        pvd.itemModelOutput.accept(ctx.get(), ItemModelUtils.select(
            new net.minecraft.client.renderer.item.properties.select.DisplayContext(), ItemModelUtils.plainModel(flat),
            ItemModelUtils.when(net.minecraft.world.item.ItemDisplayContext.HEAD, ItemModelUtils.plainModel(head))));
    }

}
