package dev.xkmc.fruitsdelight.content.effects;

import dev.xkmc.l2core.base.effects.api.ClientRenderEffect;
import dev.xkmc.l2core.base.effects.api.DelayedEntityRender;
import dev.xkmc.l2core.base.effects.api.FirstPlayerRenderEffect;
import dev.xkmc.l2core.util.Proxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;

import java.util.function.Consumer;

public abstract class RangeRenderEffect extends RangeSearchEffect implements ClientRenderEffect, FirstPlayerRenderEffect {

	protected RangeRenderEffect(MobEffectCategory pCategory, int pColor) {
		super(pCategory, pColor);
	}

    @Override
    public void render(java.util.function.Supplier<net.minecraft.client.renderer.entity.state.LivingEntityRenderState> entity,
                       int lv, Consumer<DelayedEntityRender> consumer) {
        var level = Minecraft.getInstance().level;
        if (level == null || Minecraft.getInstance().isPaused()) return;
        var state = entity.get();
        var center = new Vec3(state.x, state.y + state.eyeHeight / 2, state.z);
        for (int i = 0; i < getParticleCount(lv); i++) addParticle(level, center, getRange());
    }

		@Override
	public void onClientLevelRender(AbstractClientPlayer player, MobEffectInstance ins) {
		renderEffect(ins.getAmplifier(), player);
	}

	private void renderEffect(int lv, Entity entity) {
		if (Minecraft.getInstance().isPaused()) return;
		int r = getRange();
		int count = getParticleCount(lv);
		for (int i = 0; i < count; i++) {
			addParticle(entity.level(), entity.position().add(0, entity.getEyeHeight() / 2, 0), r);
		}
	}
	private void addParticle(Level w, Vec3 vec, int r) {
		float tpi = (float) (Math.PI * 2);
		Vec3 v0 = new Vec3(0, r, 0);
		v0 = v0.xRot(tpi / 4).yRot(w.getRandom().nextFloat() * tpi);
		w.addAlwaysVisibleParticle(getParticle(),
				vec.x + v0.x,
				vec.y + v0.y,
				vec.z + v0.z, 0, 0, 0);
	}

	protected abstract int getParticleCount(int lv);

	protected abstract ParticleOptions getParticle();

}
