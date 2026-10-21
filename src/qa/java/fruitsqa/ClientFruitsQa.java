package fruitsqa;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiStack;
import dev.xkmc.fruitsdelight.content.cauldrons.CauldronRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;

final class ClientFruitsQa {
    private static boolean recipesChecked, received, consumed;
    private static int ticks;
    static void register() { NeoForge.EVENT_BUS.addListener(ClientFruitsQa::tick); }
    private static void check(boolean value,String message) { if(!value)throw new AssertionError(message); }
    private static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.level==null)return;
        if(!recipesChecked) {
            var manager=EmiApi.getRecipeManager();
            var recipes=manager.getRecipes();
            long count=recipes.stream().filter(r -> r.getCategory().getId().getNamespace().equals("fruitsdelight")).count();
            if(count==0)return;
            var ids=new java.util.HashSet<net.minecraft.resources.Identifier>();
            for(var category:manager.getCategories())check(ids.add(category.getId()),"duplicate category "+category.getId());
            check(count==CauldronRecipe.LIST.size(),"cauldron recipe count "+count);
            for(int i=0;i<CauldronRecipe.LIST.size();i++) {
                final var id=net.minecraft.resources.Identifier.parse("fruitsdelight:/cauldron/"+i);
                var shown=recipes.stream().filter(r->id.equals(r.getId())).findFirst().orElseThrow();
                var source=CauldronRecipe.LIST.get(i);
                check(ItemStack.matches(((EmiStack)shown.getInputs().get(0)).getItemStack(),source.getBlockInput()),"cauldron block input "+i);
                check(ItemStack.matches(((EmiStack)shown.getInputs().get(1)).getItemStack(),source.getItemInput()),"cauldron item input "+i);
                check(ItemStack.matches(shown.getOutputs().get(0).getItemStack(),source.getBlockOutput()),"cauldron block output "+i);
                check(ItemStack.matches(shown.getOutputs().get(1).getItemStack(),source.getItemOutput()),"cauldron item output "+i);
            }
            recipesChecked=true;
            System.out.println("FRUITS_QA CLIENT_EMI_PASS recipes="+count+" unique_categories="+ids.size());
        }
        if(Boolean.getBoolean("fruits.qa.completion")) ClientCompletionQa.tick(mc);
        if(Boolean.getBoolean("fruits.qa.skipNetwork")) return;
        if(!received) {
            if(!ItemStack.matches(mc.player.getMainHandItem(),FruitsQa.networkStack()))return;
            received=true;ticks=0;
            System.out.println("FRUITS_QA NETWORK_RECEIVED_PASS custom_name_and_fruit_components");
            mc.options.keyUse.setDown(true);
        }
        if(received && mc.player.getMainHandItem().getCount()<3) mc.options.keyUse.setDown(false);
        if(received && !consumed && ++ticks>100) {
            mc.options.keyUse.setDown(false);
            var expected=FruitsQa.networkStack().copyWithCount(2);
            check(ItemStack.matches(mc.player.getMainHandItem(),expected),"network consumption lost components/count");
            check(mc.player.getInventory().countItem(Items.GLASS_BOTTLE)==1,"consumption bottle remainder");
            consumed=true;
            System.out.println("FRUITS_QA NETWORK_CONSUME_PASS authoritative_stack_and_remainder");
        }
    }
}
