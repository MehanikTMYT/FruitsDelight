package fruitsqa;
import net.minecraft.client.Minecraft;
import dev.xkmc.fruitsdelight.init.registrate.FDEffects;
import net.minecraft.world.effect.MobEffectInstance;

final class ClientCompletionQa {
    private static int tick;
    private static float normal;
    static void tick(Minecraft mc) {
        tick++;
        if(tick==20) {
            int items=0,states=0;
            for(var item:net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                if(!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("fruitsdelight"))continue;
                var render=new net.minecraft.client.renderer.item.ItemStackRenderState();
                mc.getItemModelResolver().updateForLiving(render,new net.minecraft.world.item.ItemStack(item),net.minecraft.world.item.ItemDisplayContext.GUI,mc.player);
                AdvancedFruitsQa.check(!render.isEmpty(),"empty item model "+item);
                items++;
            }
            System.out.println("FRUITS_QA CLIENT_ITEM_MODELS_PASS items="+items);
            mc.options.keyShift.setDown(true);
        }
        if(tick==40) {
            normal=mc.player.getBbHeight();
            mc.player.addEffect(new MobEffectInstance(FDEffects.SHRINKING,100));
        }
        if(tick==45) {
            AdvancedFruitsQa.check(mc.player.getBbHeight()<normal*0.6f,"shrinking did not halve crouched dimensions");
            System.out.println("FRUITS_QA CLIENT_SHRINK_PASS height="+mc.player.getBbHeight());
            mc.player.removeEffect(FDEffects.SHRINKING);
        }
        if(tick==55) {
            AdvancedFruitsQa.check(mc.player.getBbHeight()>=normal*0.99f,"shrinking size not restored after removal");
            mc.options.keyShift.setDown(false);

            var p=mc.player.blockPosition();
            var state=net.minecraft.world.level.block.Blocks.SUSPICIOUS_SAND.defaultBlockState();
            mc.particleEngine.clearParticles();
            state.getBlock().animateTick(state,mc.level,p,net.minecraft.util.RandomSource.create(77));
            mc.particleEngine.tick();
            AdvancedFruitsQa.check(Integer.parseInt(mc.particleEngine.countParticles())==0,"suspicious particles without effect");
            mc.player.addEffect(new MobEffectInstance(FDEffects.SUSPICIOUS_SMELL,100));
            state.getBlock().animateTick(state,mc.level,p,net.minecraft.util.RandomSource.create(77));
            mc.particleEngine.tick();
            AdvancedFruitsQa.check(Integer.parseInt(mc.particleEngine.countParticles())==4,"suspicious smell particle hook count");
        }
        if(tick==58) {
            AdvancedFruitsQa.check(Integer.parseInt(mc.particleEngine.countParticles())>0,"suspicious smell produced no particles");
            mc.player.removeEffect(FDEffects.SUSPICIOUS_SMELL);
            System.out.println("FRUITS_QA CLIENT_EFFECTS_PASS shrink_restore_and_suspicious_particles");
        }
        if(tick==240) {
            System.out.println("FRUITS_QA CLIENT_COMPLETION_PASS");
            mc.stop();
        }
    }
}

