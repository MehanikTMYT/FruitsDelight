package dev.xkmc.fruitsdelight.content.effects;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.effect.MobEffectCategory;

/** Common aura behavior; client render interfaces live exclusively in ClientAuraEffects. */
public abstract class RangeRenderEffect extends RangeSearchEffect {
    protected RangeRenderEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    protected abstract int getParticleCount(int level);
    protected abstract ParticleOptions getParticle();

    public final int particleCount(int level) { return getParticleCount(level); }
    public final ParticleOptions particle() { return getParticle(); }
    public final int particleRange() { return getRange(); }
}
