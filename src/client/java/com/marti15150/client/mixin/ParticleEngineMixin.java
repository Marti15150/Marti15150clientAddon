package com.marti15150.client.mixin;

import com.marti15150.client.Module;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
	@Inject(method = "createParticle", at = @At("HEAD"), cancellable = true, require = 0)
	private void marti15150$noExplosions(ParticleOptions options, double x, double y, double z,
			double xSpeed, double ySpeed, double zSpeed, CallbackInfoReturnable<Particle> cir) {
		if (Module.NOEXPLOSIONS.enabled() && (options.getType() == ParticleTypes.EXPLOSION
				|| options.getType() == ParticleTypes.EXPLOSION_EMITTER || options.getType() == ParticleTypes.POOF)) {
			cir.setReturnValue(null);
		}
	}

	@Inject(method = "add", at = @At("HEAD"), cancellable = true, require = 0)
	private void marti15150$noParticles(Particle particle, CallbackInfo ci) {
		if (Module.NOPARTICLES.enabled()) {
			ci.cancel();
		}
	}
}
