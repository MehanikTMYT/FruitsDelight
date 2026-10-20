package dev.xkmc.fruitsdelight.content.client;

import dev.xkmc.fruitsdelight.content.effects.*;
import dev.xkmc.l2core.base.effects.api.ClientRenderEffect;
import dev.xkmc.l2core.base.effects.api.DelayedEntityRender;
import dev.xkmc.l2core.base.effects.api.FirstPlayerRenderEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Loaded only by the physical client; registered effect IDs and gameplay classes stay unchanged. */
public final class ClientAuraEffects {
    private ClientAuraEffects() {}

    public static RangeRenderEffect rage(MobEffectCategory category, int color) { return new Rage(category, color); }
    public static RangeRenderEffect heal(MobEffectCategory category, int color) { return new Heal(category, color); }
    public static RangeRenderEffect alienating(MobEffectCategory category, int color) { return new Alienating(category, color); }

    private interface RenderedAura extends ClientRenderEffect, FirstPlayerRenderEffect {
        @Override
        default void render(Supplier<LivingEntityRenderState> entity, int amplifier, Consumer<DelayedEntityRender> consumer) {
            var client = Minecraft.getInstance();
            if (client.level == null || client.isPaused()) return;
            var state = entity.get();
            if (state instanceof AvatarRenderState avatar && client.player != null && avatar.id == client.player.getId()) return;
            emit((RangeRenderEffect) this, client.level, new Vec3(state.x, state.y + state.eyeHeight / 2, state.z), amplifier);
        }

        @Override
        default void onClientLevelRender(AbstractClientPlayer player, MobEffectInstance effect) {
            if (Minecraft.getInstance().isPaused()) return;
            emit((RangeRenderEffect) this, player.level(), player.position().add(0, player.getEyeHeight() / 2, 0), effect.getAmplifier());
        }
    }

    private static void emit(RangeRenderEffect effect, Level level, Vec3 center, int amplifier) {
        float fullTurn = (float) (Math.PI * 2);
        for (int i = 0; i < effect.particleCount(amplifier); i++) {
            Vec3 offset = new Vec3(0, effect.particleRange(), 0)
                    .xRot(fullTurn / 4).yRot(level.getRandom().nextFloat() * fullTurn);
            level.addAlwaysVisibleParticle(effect.particle(), center.x + offset.x, center.y + offset.y, center.z + offset.z, 0, 0, 0);
        }
    }

    private static final class Rage extends RageAuraEffect implements RenderedAura {
        private Rage(MobEffectCategory category, int color) { super(category, color); }
    }
    private static final class Heal extends HealAuraEffect implements RenderedAura {
        private Heal(MobEffectCategory category, int color) { super(category, color); }
    }
    private static final class Alienating extends AlienatingAuraEffect implements RenderedAura {
        private Alienating(MobEffectCategory category, int color) { super(category, color); }
    }
}
