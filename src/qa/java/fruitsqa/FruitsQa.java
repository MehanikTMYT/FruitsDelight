package fruitsqa;

import dev.xkmc.fruitsdelight.content.block.*;
import dev.xkmc.fruitsdelight.content.cauldrons.*;
import dev.xkmc.fruitsdelight.content.item.*;
import dev.xkmc.fruitsdelight.init.food.*;
import dev.xkmc.fruitsdelight.init.registrate.FDEffects;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@Mod("fruits_qa")
public final class FruitsQa {
    private int checks, failures;
    public FruitsQa() {
        if(net.neoforged.fml.ModList.get().isLoaded("create")) throw new IllegalStateException("QA must run without Create");
        NeoForge.EVENT_BUS.addListener(this::start);
        NeoForge.EVENT_BUS.addListener(this::serverTick);
        NeoForge.EVENT_BUS.addListener(this::login);
        if(net.neoforged.fml.loading.FMLEnvironment.getDist().isClient()) ClientFruitsQa.register();
    }
    private void login(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if(Boolean.getBoolean("fruits.qa.skipNetwork")) return;
        var player=event.getEntity();
        player.getInventory().clearContent();
        player.getFoodData().setFoodLevel(10);
        var stack=networkStack();
        player.getInventory().setItem(0,stack);
        player.inventoryMenu.broadcastChanges();
        System.out.println("FRUITS_QA NETWORK_SENT "+player.getName().getString());
    }
    static ItemStack networkStack() {
        var stack=new ItemStack(FruitType.APPLE.getJam(),3);
        stack.set(DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Fruits network QA"));
        return dev.xkmc.fruitsdelight.init.registrate.FDItems.FRUITS.set(stack,java.util.List.of(FruitType.APPLE,FruitType.PEAR));
    }
    private void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }
    private void test(String name, Runnable action) {
        try { action.run(); System.out.println("FRUITS_QA PASS " + name); }
        catch (Throwable e) { failures++; System.out.println("FRUITS_QA FAIL " + name + ": " + e); e.printStackTrace(); }
    }
    private ServerStartedEvent pendingStart;
    private int warmup;
    private void start(ServerStartedEvent event) { pendingStart=event; warmup=0; }
    private void serverTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if(pendingStart!=null && ++warmup>=40) {
            var started=pendingStart;pendingStart=null;runTests(started);
        }
    }
    private void runTests(ServerStartedEvent event) {
        var level=event.getServer().overworld();
        var player=FakePlayerFactory.getMinecraft(level);
        player.getAbilities().instabuild=false;
        BlockPos pos=new BlockPos(0,120,0);
        level.getChunkAt(pos);
        test("natural_worldgen", () -> AdvancedFruitsQa.worldgen(level));
        test("advanced_plants", () -> AdvancedFruitsQa.plants(level,player));
        test("placed_meals", () -> AdvancedFruitsQa.meals(level,player));
        test("projectile_and_boat_movement", () -> AdvancedFruitsQa.movement(level,player));
        test("effect_behaviors", () -> effects(level,player));
        test("entity_effect_behaviors", () -> entityEffects(level,player));
        test("teleport_and_leaf_collision", () -> teleportAndLeaves(level,player));
        test("component_network_and_save", () -> components(level));
        for (var fruit : FruitType.values()) test("cauldron/"+fruit, () -> cauldron(level,player,pos,fruit));
        for (var block : BuiltInRegistries.BLOCK) {
            if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals("fruitsdelight") &&
                (block instanceof FruitBushBlock || block instanceof DoubleFruitBushBlock))
                test("growth_harvest_regrowth/"+BuiltInRegistries.BLOCK.getKey(block), () -> bush(level,player,pos,block));
        }
        for(var block:BuiltInRegistries.BLOCK) {
            if(block instanceof PassableLeavesBlock leaves) test("leaf_growth_harvest/"+BuiltInRegistries.BLOCK.getKey(block), () -> leaves(level,player,pos,leaves));
            if(block instanceof PineappleBlock crop) test("pineapple_growth_harvest", () -> pineapple(level,player,pos,crop));
        }
        for (var item : BuiltInRegistries.ITEM) {
            if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("fruitsdelight") && new ItemStack(item).has(DataComponents.FOOD)) test("consume/"+BuiltInRegistries.ITEM.getKey(item), () -> food(level,player,item));
            if (item instanceof DurianHelmetItem) test("helmet", () -> {
                var stack=new ItemStack(item);
                check(item.getEquipmentSlot(stack)==EquipmentSlot.HEAD,"helmet equipment slot");
                player.removeAllEffects();
                item.inventoryTick(stack,level,player,EquipmentSlot.MAINHAND);
                check(!player.hasEffect(FDEffects.ALIENATING),"helmet activates in hand");
                item.inventoryTick(stack,level,player,EquipmentSlot.HEAD);
                check(player.hasEffect(FDEffects.ALIENATING),"helmet aura absent");
            });
        }
        for (var holder : event.getServer().getRecipeManager().getRecipes()) {
            if (holder.id().identifier().getNamespace().equals("fruitsdelight") && holder.value() instanceof CraftingRecipe recipe)
                test("craft/"+holder.id().identifier(), () -> craft(level,recipe));
        }
        for (var holder : event.getServer().getRecipeManager().getRecipes()) {
            if (!holder.id().identifier().getNamespace().equals("fruitsdelight")) continue;
            if (holder.value() instanceof vectorwing.farmersdelight.common.crafting.CookingPotRecipe recipe)
                test("cook_pot/"+holder.id().identifier(), () -> cook(level,pos,recipe));
            if (holder.value() instanceof vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe recipe)
                test("cut/"+holder.id().identifier(), () -> cut(level,recipe));
        }
        var features=level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.CONFIGURED_FEATURE);
        for(var entry:features.listElements().toList()) {
            var id=entry.key().identifier();
            if(id.getNamespace().equals("fruitsdelight") && id.getPath().startsWith("tree/"))
                test("worldgen/"+id, () -> tree(level,entry.value()));
        }
        System.out.println("FRUITS_QA SUMMARY checks="+checks+" failures="+failures);
    }
    private void cauldron(ServerLevel level, FakePlayer player, BlockPos pos, FruitType fruit) {
        player.getInventory().clearContent();
        level.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos,Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,3));
        var lemon=new ItemStack(FDFood.LEMON_SLICE.item.get());
        CauldronInteractions.WATER.get(lemon).interact(level.getBlockState(pos),level,pos,player,InteractionHand.MAIN_HAND,lemon);
        check(level.getBlockState(pos).is(FDCauldrons.LEMON.get()),"lemonade not produced");
        var input=new ItemStack(fruit.getFruit(),3*fruit.jamCost);
        var noHeat=(FDCauldronInteraction)FDCauldrons.LEMON.get().getInteractions().get(input);
        check(!noHeat.perform(level.getBlockState(pos),level,pos,input),"unheated recipe accepted");
        level.setBlockAndUpdate(pos.below(),Blocks.MAGMA_BLOCK.defaultBlockState());
        int count=input.getCount();
        for(int i=0;i<count;i++) {
            var block=(FDCauldronBlock)level.getBlockState(pos).getBlock();
            block.getInteractions().get(input).interact(level.getBlockState(pos),level,pos,player,InteractionHand.MAIN_HAND,input);
        }
        check(input.isEmpty(),"fruit not consumed");
        check(level.getBlockState(pos).getValue(FruitCauldronBlock.LEVEL)==FruitCauldronBlock.MAX,"fruit level not full");
        var sugar=new ItemStack(Items.SUGAR);
        ((FDCauldronBlock)level.getBlockState(pos).getBlock()).getInteractions().get(sugar).interact(level.getBlockState(pos),level,pos,player,InteractionHand.MAIN_HAND,sugar);
        check(level.getBlockState(pos).is(FDCauldrons.JAM[fruit.ordinal()].get()),"jam not produced");
        var bottles=new ItemStack(Items.GLASS_BOTTLE,3);
        for(int i=0;i<3;i++) ((FDCauldronBlock)level.getBlockState(pos).getBlock()).getInteractions().get(bottles).interact(level.getBlockState(pos),level,pos,player,InteractionHand.MAIN_HAND,bottles);
        check(level.getBlockState(pos).is(Blocks.CAULDRON),"cauldron not emptied");
        check(bottles.isEmpty(),"bottles not consumed");
        check(player.getInventory().countItem(fruit.getJam())==3,"jam yield mismatch");
        level.setBlockAndUpdate(pos,FDCauldrons.JAM[fruit.ordinal()].get().defaultBlockState());
        var slime=new ItemStack(Items.SLIME_BALL);
        ((FDCauldronBlock)level.getBlockState(pos).getBlock()).getInteractions().get(slime).interact(level.getBlockState(pos),level,pos,player,InteractionHand.MAIN_HAND,slime);
        check(level.getBlockState(pos).is(FDCauldrons.JELLO[fruit.ordinal()].get()),"jello not produced");
        var bowls=new ItemStack(Items.BOWL,3);
        for(int i=0;i<3;i++) ((FDCauldronBlock)level.getBlockState(pos).getBlock()).getInteractions().get(bowls).interact(level.getBlockState(pos),level,pos,player,InteractionHand.MAIN_HAND,bowls);
        check(player.getInventory().countItem(fruit.getJello())==3,"jello yield mismatch");
    }
    private void bush(ServerLevel level, FakePlayer player, BlockPos pos, Block block) {
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.above(),Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(),Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(pos,block.defaultBlockState().setValue(BaseBushBlock.AGE,0));
        var grow=(BonemealableBlock)block;
        for(int age=0;age<4;age++) {
            check(level.getBlockState(pos).getValue(BaseBushBlock.AGE)==age,"growth stage "+age);
            grow.performBonemeal(level,level.getRandom(),pos,level.getBlockState(pos));
        }
        check(level.getBlockState(pos).getValue(BaseBushBlock.AGE)==4,"not mature");
        var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
        int before=level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(pos).inflate(3)).stream().mapToInt(e->e.getItem().getCount()).sum();
        level.getBlockState(pos).useWithoutItem(level,player,hit);
        check(level.getBlockState(pos).getValue(BaseBushBlock.AGE)==2,"harvest did not reset age");
        check(level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(pos).inflate(3)).stream().mapToInt(e->e.getItem().getCount()).sum()>before,"harvest no dropped fruit");
        for(int i=0;i<2;i++)grow.performBonemeal(level,level.getRandom(),pos,level.getBlockState(pos));
        check(level.getBlockState(pos).getValue(BaseBushBlock.AGE)==4,"regrowth failed");
        check(((dev.xkmc.l2harvester.api.HarvestableBlock)block).getHarvestResult(level,level.getBlockState(pos),pos)!=null,"harvester API rejects mature plant");
    }
    private void food(ServerLevel level, FakePlayer player, Item item) {
        player.removeAllEffects(); player.getFoodData().setFoodLevel(0);player.getFoodData().setSaturation(0);
        var stack=new ItemStack(item,2);
        var properties=stack.get(DataComponents.FOOD);
        check(properties!=null,"missing food component");
        var consumable=FDFoodItem.effectiveConsumable(stack);
        check(consumable!=null,"missing consumable");
        item.finishUsingItem(stack,level,player);
        check(stack.getCount()==1,"consume count");
        check(player.getFoodData().getFoodLevel()==Math.min(20,properties.nutrition()),"nutrition mismatch");
        for(var effect:consumable.onConsumeEffects()) if(effect instanceof net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect status && status.probability()==1) {
            for(var instance:status.effects()) if(!instance.getEffect().value().isInstantenous())
                check(player.hasEffect(instance.getEffect()),"missing guaranteed effect "+instance);
        }
    }
    private ItemStack ingredient(Ingredient ingredient) {
        var display=ingredient.display();
        var stack=display instanceof net.minecraft.world.item.crafting.display.SlotDisplay.ItemStackSlotDisplay exact
                ? exact.stack().create() : new ItemStack(ingredient.items().findFirst().orElseThrow());
        check(ingredient.test(stack),"QA ingredient must preserve required components: "+ingredient);
        return stack;
    }
    private void craft(ServerLevel level, CraftingRecipe recipe) {
        java.util.List<ItemStack> stacks=new java.util.ArrayList<>();
        int width,height;
        if(recipe instanceof ShapedRecipe shaped) {
            width=shaped.getWidth();height=shaped.getHeight();
            for(var ingredient:shaped.getIngredients()) stacks.add(ingredient.map(this::ingredient).orElse(ItemStack.EMPTY));
        } else {
            var ingredients=recipe.placementInfo().ingredients();
            if(ingredients.isEmpty())return;
            width=3;height=3;
            for(var ingredient:ingredients) stacks.add(ingredient(ingredient));
            while(stacks.size()<9)stacks.add(ItemStack.EMPTY);
        }
        var input=CraftingInput.of(width,height,stacks);
        check(recipe.matches(input,level),"recipe does not match valid ingredients");
        check(!recipe.assemble(input).isEmpty(),"empty crafting result");
        check(!recipe.matches(CraftingInput.of(1,1,java.util.List.of(ItemStack.EMPTY)),level),"empty ingredients accepted");
        var player=FakePlayerFactory.getMinecraft(level);
        var menu=new net.minecraft.world.inventory.CraftingMenu(17,player.getInventory(),
            net.minecraft.world.inventory.ContainerLevelAccess.create(level,new BlockPos(0,120,0)));
        for(int y=0;y<height;y++)for(int x=0;x<width;x++)
            menu.getSlot(1+x+y*3).set(stacks.get(x+y*width).copy());
        var expected=recipe.assemble(input);
        check(ItemStack.matches(menu.getSlot(0).getItem(),expected),"crafting table output mismatch");
        var taken=menu.getSlot(0).remove(expected.getCount());
        check(ItemStack.matches(taken,expected),"crafting table output cannot be taken");
        menu.getSlot(0).onTake(player,taken);
        check(menu.getSlot(0).getItem().isEmpty(),"crafting table did not consume input");

    }
    private void cook(ServerLevel level, BlockPos pos, vectorwing.farmersdelight.common.crafting.CookingPotRecipe recipe) {
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(),Blocks.MAGMA_BLOCK.defaultBlockState());
        var state=vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get().defaultBlockState();
        level.setBlockAndUpdate(pos,state);
        var pot=(vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity)level.getBlockEntity(pos);
        check(pot!=null && pot.isHeated(),"pot not heated");
        var inventory=pot.getInventory();
        for(int i=0;i<recipe.getIngredients().size();i++)inventory.setStackInSlot(i,ingredient(recipe.getIngredients().get(i)));
        var container=recipe.getOutputContainer();
        if(!container.isEmpty())inventory.setStackInSlot(7,container.copyWithCount(64));
        for(int i=0;i<recipe.getCookTime()+2;i++)vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity.cookingTick(level,pos,state,pot);
        var output=inventory.getStackInSlot(8);
        check(ItemStack.matches(output,recipe.getResultItem()),"actual cooked output "+output+" expected "+recipe.getResultItem());
    }
    private void cut(ServerLevel level, vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe recipe) {
        var input=new vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput(ingredient(recipe.getIngredients().getFirst()),ingredient(recipe.getTool()));
        check(recipe.matches(input,level),"cutting ingredients rejected");
        check(!recipe.assemble(input).isEmpty(),"cutting empty result");
        check(!recipe.matches(new vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput(input.item(),ItemStack.EMPTY),level),"cutting accepts absent tool");
        var pos=new BlockPos(108,120,108);
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos,vectorwing.farmersdelight.common.registry.ModBlocks.CUTTING_BOARD.get().defaultBlockState());
        var board=(vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity)level.getBlockEntity(pos);
        check(board!=null,"actual cutting board missing");
        for(var e:level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(pos).inflate(2)))e.discard();
        check(board.addItem(input.item().copy()).isEmpty(),"board refused input");
        var tool=input.tool().copy();
        check(!board.processStoredItemUsingTool(ItemStack.EMPTY,null),"board accepted absent knife");
        check(board.processStoredItemUsingTool(tool,null),"board did not cut actual item");
        check(board.getStoredItem().isEmpty(),"cutting did not consume input");
        if(tool.isDamageableItem())check(tool.getDamageValue()==input.tool().getDamageValue()+1,"knife not damaged");
        var result=recipe.assemble(input);
        int output=level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(pos).inflate(2)).stream()
            .filter(e->ItemStack.isSameItemSameComponents(e.getItem(),result)).mapToInt(e->e.getItem().getCount()).sum();
        check(output>=result.getCount(),"cutting board did not emit expected result");

    }
    private void tree(ServerLevel level, net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?,?> feature) {
        BlockPos origin=new BlockPos(32,120,32);
        for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++) {
            level.setBlock(origin.offset(x,-1,z),Blocks.DIRT.defaultBlockState(),2);
            for(int y=0;y<24;y++)level.setBlock(origin.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        check(feature.place(level,level.getChunkSource().getGenerator(),net.minecraft.util.RandomSource.create(8123),origin),"configured tree placement failed");
        check(!level.getBlockState(origin).isAir(),"tree placed no base block");
    }

    private void effects(ServerLevel level, FakePlayer player) {
        player.removeAllEffects();
        player.getFoodData().setFoodLevel(20);
        check(!player.canEat(false),"full player can eat without appetizing");
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(FDEffects.APPETIZING,200));
        check(player.canEat(false),"appetizing cannot eat at full hunger");
        player.removeAllEffects();
        for(var holder:BuiltInRegistries.MOB_EFFECT.listElements().toList()) {
            if(holder.value() instanceof dev.xkmc.fruitsdelight.content.effects.EffectRemovalEffect removal) {
                player.removeAllEffects();
                for(var blocked:removal.set.get())player.addEffect(new net.minecraft.world.effect.MobEffectInstance(blocked,200));
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(holder,200));
                for(var blocked:removal.set.get()) {
                    check(!player.hasEffect(blocked),"existing negative effect not removed");
                    check(!player.addEffect(new net.minecraft.world.effect.MobEffectInstance(blocked,200)),"immunity allowed blocked effect");
                }
            }
        }
        player.removeAllEffects();
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(FDEffects.LOZENGE,200));
        var use=new net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start(player,new ItemStack(Items.APPLE),InteractionHand.MAIN_HAND,32);
        NeoForge.EVENT_BUS.post(use);
        check(use.getDuration()==16,"lozenge food duration");
        player.removeAllEffects();player.setHealth(10);player.tickCount=0;
        FDEffects.HEAL_AURA.get().applyEffectTick(level,player,0);
        check(player.getHealth()>10,"heal aura does not heal");
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(FDEffects.ASTRINGENT,200));
        check(dev.xkmc.fruitsdelight.events.EffectHandlers.getFriction(player,0.98f)==0.6f,"astringent friction");
        player.removeAllEffects();
        player.getFoodData().setFoodLevel(19);player.getFoodData().setSaturation(0);
        player.getFoodData().eat(4,0);float baseline=player.getFoodData().getSaturationLevel();
        player.getFoodData().setFoodLevel(19);player.getFoodData().setSaturation(0);
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(FDEffects.DIGESTING,200));
        player.getFoodData().eat(4,0);
        check(player.getFoodData().getSaturationLevel()>baseline,"digesting overflow saturation");
        player.removeAllEffects();
    }
    private void entityEffects(ServerLevel level, FakePlayer player) {
        var cow=net.minecraft.world.entity.EntityType.COW.create(level,net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        var zombie=net.minecraft.world.entity.EntityType.ZOMBIE.create(level,net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        check(cow!=null && zombie!=null,"effect fixture entities");
        var old=player.position();
        try {
            player.setPos(0,120,0);player.tickCount=0;player.removeAllEffects();
            cow.setPos(1,120,0);zombie.setPos(2,120,0);
            level.addFreshEntity(cow);level.addFreshEntity(zombie);
            check(cow.canFallInLove(),"healthy adult cannot breed");
            cow.addEffect(new net.minecraft.world.effect.MobEffectInstance(FDEffects.DISGUSTED,200));
            check(!cow.canFallInLove(),"disgusted allows breeding");
            cow.removeAllEffects();
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(FDEffects.ALIENATING,200));
            FDEffects.ALIENATING.get().applyEffectTick(level,player,0);
            check(cow.hasEffect(FDEffects.DISGUSTED),"alienating does not affect neighbor");
            check(cow.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS),"alienating missing weakness");
            check(!player.hasEffect(FDEffects.DISGUSTED),"alienating affects immune source");
            player.removeAllEffects();
            cow.tickCount=0;
            check(zombie.canAttack(cow),"rage fixture target cannot be attacked");
            FDEffects.RAGE_AURA.get().applyEffectTick(level,cow,0);
            check(zombie.getTarget()==cow,"rage aura does not target source");
            player.experienceLevel=10;player.experienceProgress=0;player.takeXpDelay=0;
            FDEffects.CYCLING.get().applyEffectTick(level,player,0);
            check(player.experienceLevel==9,"cycling did not remove one XP level");
            check(!level.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class,player.getBoundingBox().inflate(2)).isEmpty(),"cycling did not emit XP");
        } finally {
            cow.discard();zombie.discard();player.removeAllEffects();player.setPos(old);
        }
    }

    private void teleportAndLeaves(ServerLevel level, FakePlayer player) {
        var cow=net.minecraft.world.entity.EntityType.COW.create(level,net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        var arrow=net.minecraft.world.entity.EntityType.ARROW.create(level,net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        check(cow!=null && arrow!=null,"teleport/projectile fixture");
        var origin=new BlockPos(64,120,64);
        try {
            for(int x=-9;x<=9;x++)for(int z=-9;z<=9;z++) {
                level.setBlock(origin.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
                for(int y=0;y<10;y++)level.setBlock(origin.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
            }
            cow.setPos(64.5,120,64.5);level.addFreshEntity(cow);
            var before=cow.position();cow.getRandom().setSeed(71823);
            FDEffects.CHORUS.get().applyEffectTick(level,cow,0);
            check(cow.position().distanceToSqr(before)>0.01,"chorus did not teleport");
            check(level.noCollision(cow) && !level.containsAnyLiquid(cow.getBoundingBox()),"chorus destination unsafe");
            check(level.getBlockState(cow.blockPosition().below()).blocksMotion(),"chorus destination unsupported");
            var leaves=Blocks.OAK_LEAVES.defaultBlockState();
            var context=net.minecraft.world.phys.shapes.CollisionContext.of(arrow);
            check(!leaves.getCollisionShape(level,origin,context).isEmpty(),"ordinary arrow ignores leaves");
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(FDEffects.LEAF_PIERCING,200));
            arrow.setOwner(player);arrow.setPos(64,125,64);level.addFreshEntity(arrow);
            check(arrow.entityTags().contains(FDEffects.LEAF_PIERCING.key().identifier().toString()),"projectile effect not inherited");
            check(leaves.getCollisionShape(level,origin,context).isEmpty(),"leaf piercing collision retained");
            check(!Blocks.STONE.defaultBlockState().getCollisionShape(level,origin,context).isEmpty(),"leaf piercing ignores solid stone");
        } finally {
            cow.discard();arrow.discard();player.removeAllEffects();
        }
    }

    private void components(ServerLevel level) {
        for(var fruit:FruitType.values()) {
            var stack=new ItemStack(fruit.getJam(),3);
            stack.set(DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("QA "+fruit));
            dev.xkmc.fruitsdelight.init.registrate.FDItems.FRUITS.set(stack,java.util.List.of(fruit,FruitType.APPLE));
            var ops=level.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
            var nbt=ItemStack.CODEC.encodeStart(ops,stack).getOrThrow();
            var restored=ItemStack.CODEC.parse(ops,nbt).getOrThrow();
            check(ItemStack.matches(stack,restored),"NBT component round trip "+fruit);
            var buffer=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),level.registryAccess());
            try {
                ItemStack.STREAM_CODEC.encode(buffer,stack);
                check(ItemStack.matches(stack,ItemStack.STREAM_CODEC.decode(buffer)),"network component round trip "+fruit);
            } finally {buffer.release();}
        }
    }

    private int dropped(ServerLevel level, BlockPos pos) {
        return level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(pos).inflate(4)).stream().mapToInt(e->e.getItem().getCount()).sum();
    }
    private void leaves(ServerLevel level, FakePlayer player, BlockPos pos, PassableLeavesBlock leaves) {
        level.setBlockAndUpdate(pos.above(),Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(),Blocks.OAK_LOG.defaultBlockState());
        var flower=leaves.flowerState().setValue(LeavesBlock.DISTANCE,1).setValue(LeavesBlock.PERSISTENT,false);
        level.setBlockAndUpdate(pos,flower);
        if(leaves instanceof PeachLeavesBlock) {
            check(!leaves.isValidBonemealTarget(level,pos,flower),"natural peach unexpectedly bonemealable");
            var random=net.minecraft.util.RandomSource.create(91823);
            for(int trial=0;trial<1000 && level.getBlockState(pos).getValue(PassableLeavesBlock.STATE)!=PassableLeavesBlock.State.FRUITS;trial++) {
                level.setBlockAndUpdate(pos,flower);
                leaves.randomTick(flower,level,pos,random);
            }
        } else {
            check(leaves.isValidBonemealTarget(level,pos,flower),"flower not bonemealable");
            leaves.performBonemeal(level,level.getRandom(),pos,flower);
        }
        check(level.getBlockState(pos).getValue(PassableLeavesBlock.STATE)==PassableLeavesBlock.State.FRUITS,"leaves did not fruit");
        int before=dropped(level,pos);
        level.getBlockState(pos).useWithoutItem(level,player,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));
        check(level.getBlockState(pos).getValue(PassableLeavesBlock.STATE)==PassableLeavesBlock.State.LEAVES,"fruit harvest did not reset leaves");
        check(dropped(level,pos)>before,"leaf harvest produced no fruit");
    }
    private void pineapple(ServerLevel level, FakePlayer player, BlockPos pos, PineappleBlock crop) {
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(pos.below(),Blocks.COARSE_DIRT.defaultBlockState());
        level.setBlockAndUpdate(pos,crop.defaultBlockState().setValue(BaseBushBlock.AGE,0));
        check(level.getBlockState(pos).canSurvive(level,pos),"pineapple invalid soil");
        for(int age=0;age<4;age++) {
            check(crop.getHarvestResult(level,level.getBlockState(pos),pos)==null,"immature pineapple harvestable");
            crop.performBonemeal(level,level.getRandom(),pos,level.getBlockState(pos));
        }
        check(crop.getHarvestResult(level,level.getBlockState(pos),pos)!=null,"mature pineapple not harvestable");
        int before=dropped(level,pos);
        level.destroyBlock(pos,true,player);
        check(dropped(level,pos)>before,"pineapple breaking dropped nothing");
    }

}
