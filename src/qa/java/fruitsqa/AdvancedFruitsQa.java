package fruitsqa;

import dev.xkmc.fruitsdelight.content.block.*;
import dev.xkmc.fruitsdelight.init.plants.*;
import dev.xkmc.fruitsdelight.init.registrate.FDEffects;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.FakePlayer;

final class AdvancedFruitsQa {
    static void check(boolean value,String message) { if(!value) throw new AssertionError(message); }
    static void plants(ServerLevel level,FakePlayer player) {
        var spawned=new java.util.ArrayList<net.minecraft.world.entity.item.FallingBlockEntity>();
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> observer=event->{
            if(event.getLevel()==level && event.getEntity() instanceof net.minecraft.world.entity.item.FallingBlockEntity falling)
                spawned.add(falling);
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(observer);
        try {
        var p=new BlockPos(96,120,96);
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++) {
            level.setBlockAndUpdate(p.offset(x,-1,z),Blocks.FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.MOISTURE,7));
            for(int y=0;y<5;y++)level.setBlockAndUpdate(p.offset(x,y,z),Blocks.AIR.defaultBlockState());
        }
        var melon=FDMelons.HAMIMELON;
        level.setBlockAndUpdate(p,melon.getStem().defaultBlockState());
        var random=net.minecraft.util.RandomSource.create(99128);
        for(int i=0;i<20 && level.getBlockState(p).is(melon.getStem());i++)
            melon.getStem().performBonemeal(level,random,p,level.getBlockState(p));
        check(level.getBlockState(p).is(melon.getAttachedStem()),"hamimelon never attached after bone meal");
        BlockPos fruit=null;
        for(var d:Direction.Plane.HORIZONTAL)if(level.getBlockState(p.relative(d)).is(melon.getMelonBlock()))fruit=p.relative(d);
        check(fruit!=null,"hamimelon fruit absent");
        level.destroyBlock(fruit,true,player);
        check(level.getBlockState(p).is(melon.getStem()),"hamimelon stem did not detach after harvest");
        for(int i=0;i<20 && level.getBlockState(p).is(melon.getStem());i++)
            melon.getStem().performBonemeal(level,random,p,level.getBlockState(p));
        check(level.getBlockState(p).is(melon.getAttachedStem()),"hamimelon did not regrow");
        DurianLeavesBlock leaves=null;
        for(var b:BuiltInRegistries.BLOCK)if(b instanceof DurianLeavesBlock dl)leaves=dl;
        check(leaves!=null,"durian leaves missing");
        p=p.offset(0,8,0);
        level.setBlockAndUpdate(p.above(),Blocks.OAK_LOG.defaultBlockState());
        var bud=leaves.flowerState().setValue(LeavesBlock.DISTANCE,1).setValue(LeavesBlock.PERSISTENT,false);
        level.setBlockAndUpdate(p,bud);
        level.setBlockAndUpdate(p.below(),Blocks.AIR.defaultBlockState());
        for(int i=0;i<2000 && level.getBlockState(p.below()).isAir();i++)
            leaves.randomTick(level.getBlockState(p),level,p,random);
        check(level.getBlockState(p.below()).is(leaves),"durian hanging flower absent");
        var hanging=p.below();
        for(int i=0;i<2000 && level.getBlockState(hanging).is(leaves) &&
            level.getBlockState(hanging).getValue(DurianLeavesBlock.FRUIT)!=DurianLeavesBlock.Fruit.FRUITS;i++)
            leaves.randomTick(level.getBlockState(hanging).setValue(LeavesBlock.DISTANCE,1),level,hanging,random);
        check(level.getBlockState(hanging).isAir(),"default durian growth did not release fruit");
        check(spawned.stream().anyMatch(e->e.getBlockState().is(Durian.FRUIT.get())),"natural durian ripening produced no falling fruit");
        level.setBlockAndUpdate(hanging,bud.setValue(DurianLeavesBlock.LEAF,DurianLeavesBlock.Leaf.BARE)
            .setValue(DurianLeavesBlock.FRUIT,DurianLeavesBlock.Fruit.FRUITS));
        level.getBlockState(hanging).useWithoutItem(level,player,new BlockHitResult(Vec3.atCenterOf(hanging),Direction.UP,hanging,false));
        check(level.getBlockState(hanging).isAir(),"hanging durian not removed after harvest");
        var falling=spawned;
        check(falling.stream().anyMatch(e->e.getBlockState().is(Durian.FRUIT.get())),"durian harvest did not create falling fruit");
        for(var e:falling)e.discard();
        } finally {net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(observer);}
    }
    static void meals(ServerLevel level,FakePlayer player) {
        var p=new BlockPos(104,120,104);
        level.setBlockAndUpdate(p.below(),Blocks.STONE.defaultBlockState());
        int count=0;
        for(var b:BuiltInRegistries.BLOCK)if(b instanceof BaseCakeBlock cake) {
            level.setBlockAndUpdate(p,b.defaultBlockState());
            player.getFoodData().setFoodLevel(20);player.removeAllEffects();
            var hit=new BlockHitResult(Vec3.atCenterOf(p),Direction.UP,p,false);
            var original=level.getBlockState(p);
            original.useWithoutItem(level,player,hit);
            check(level.getBlockState(p).equals(original),"full hunger consumed placed meal");
            for(int i=0;i<=cake.maxBite;i++) {
                player.getFoodData().setFoodLevel(0);
                var state=level.getBlockState(p);
                check(state.is(cake),"meal vanished before final bite");
                state.useWithoutItem(level,player,hit);
                if(i<cake.maxBite || !cake.plate)check(player.getFoodData().getFoodLevel()>0,"meal did not feed player");
            }
            check(level.getBlockState(p).isAir(),"meal remained after final serving");
            count++;
        }
        check(count==2,"placed meal test discovered too few blocks");
        System.out.println("FRUITS_QA PLACED_MEALS count="+count);
        for(var b:BuiltInRegistries.BLOCK)if(b instanceof PineappleRiceBlock feast) {
            level.setBlockAndUpdate(p,b.defaultBlockState());
            var serving=feast.getServingItem(b.defaultBlockState());
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.BOWL,4));
            var hit=new BlockHitResult(Vec3.atCenterOf(p),Direction.UP,p,false);
            for(int i=0;i<4;i++) {
                var state=level.getBlockState(p);
                feast.useItemOn(player.getMainHandItem(),state,level,p,player,InteractionHand.MAIN_HAND,hit);
                check(player.getInventory().countItem(serving.getItem())==(i+1)*serving.getCount(),"pineapple rice serving output");
            }
            check(player.getInventory().countItem(Items.BOWL)==0,"pineapple rice container not consumed");
        }

    }
    static void worldgen(ServerLevel level) {
        var linked=new java.util.HashSet<net.minecraft.resources.Identifier>();
        int biomes=0;
        for(var biome:level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)) {
            boolean found=false;
            for(var step:biome.getGenerationSettings().features())for(var feature:step) {
                var key=feature.unwrapKey();
                if(key.isPresent() && key.get().identifier().getNamespace().equals("fruitsdelight")) {
                    linked.add(key.get().identifier());found=true;
                }
            }
            if(found)biomes++;
        }
        check(linked.size()>=15,"missing live biome feature bindings: "+linked);
        var target=level.findClosestBiome3d(b->b.is(net.minecraft.world.level.biome.Biomes.FOREST),
            new BlockPos(8192,80,8192),4096,64,64);
        check(target!=null,"natural generation fixture has no forest");
        int cx=target.getFirst().getX()>>4,cz=target.getFirst().getZ()>>4,blocks=0,chunks=0;
        outer:for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++) {
            var chunk=level.getChunk(cx+dx,cz+dz);chunks++;
            for(int x=0;x<16;x++)for(int z=0;z<16;z++) {
                int wx=((cx+dx)<<4)+x,wz=((cz+dz)<<4)+z;
                int top=level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,wx,wz);
                for(int y=top-16;y<=top;y++)
                    if(BuiltInRegistries.BLOCK.getKey(level.getBlockState(new BlockPos(wx,y,wz)).getBlock()).getNamespace().equals("fruitsdelight"))blocks++;
            }
            if(blocks>0 && chunks>=9)break outer;
        }
        check(blocks>0,"no naturally generated Fruits blocks in sampled forest");
        System.out.println("FRUITS_QA WORLDGEN_PASS linked_features="+linked.size()+" biomes="+biomes+" chunks="+chunks+" fruit_blocks="+blocks);
    }

    static void movement(ServerLevel level,FakePlayer player) {
        var p=new BlockPos(112,120,112);
        for(int x=-3;x<=9;x++)for(int y=-1;y<=3;y++)for(int z=-2;z<=2;z++)
            level.setBlockAndUpdate(p.offset(x,y,z),y==-1?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(p.offset(2,1,0),Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true));
        level.setBlockAndUpdate(p.offset(6,1,0),Blocks.STONE.defaultBlockState());
        for(boolean piercing:new boolean[]{false,true}) {
            player.removeAllEffects();
            if(piercing)player.addEffect(new net.minecraft.world.effect.MobEffectInstance(FDEffects.LEAF_PIERCING,200));
            var arrow=EntityType.ARROW.create(level,EntitySpawnReason.COMMAND);
            arrow.setOwner(player);arrow.setPos(p.getX()+0.5,p.getY()+1.5,p.getZ()+0.5);
            arrow.setNoGravity(true);arrow.setDeltaMovement(1,0,0);level.addFreshEntity(arrow);
            try {
                for(int i=0;i<12;i++)arrow.tick();
                double x=arrow.getX()-p.getX();
                check(piercing?x>5 && x<6.1:x>1 && x<2.1,"arrow flight "+piercing+" ended at "+x);
            } finally {arrow.discard();}
        }
        var boat=EntityType.OAK_BOAT.create(level,EntitySpawnReason.COMMAND);
        var rider=EntityType.COW.create(level,EntitySpawnReason.COMMAND);
        try {
            boat.setPos(p.getX()+0.5,p.getY(),p.getZ()+0.5);level.addFreshEntity(boat);
            rider.setPos(boat.position());level.addFreshEntity(rider);rider.startRiding(boat);
            float baseline=boat.getGroundFriction();
            rider.addEffect(new net.minecraft.world.effect.MobEffectInstance(FDEffects.SLIDING,200));
            check(boat.getGroundFriction()>baseline && boat.getGroundFriction()>=0.97,"sliding boat friction unchanged");
        } finally {rider.discard();boat.discard();player.removeAllEffects();}
    }
}

