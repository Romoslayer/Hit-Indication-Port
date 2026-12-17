package com.rosymaple.hitindication.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.rosymaple.hitindication.event.HitEvents;
import com.rosymaple.hitindication.fabric.HitIndicationFabric;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow
    public abstract boolean canBeAffected(MobEffectInstance newEffect);

    /**
     * Fabric has no mob effect event. This is where vanilla decides whether an effect applies at
     * all, matching where Forge's MobEffectEvent.Added fires.
     */
    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"))
    private void hitindication$onAddEffect(MobEffectInstance newEffect, @Nullable Entity source, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity)(Object)this;
        if(!self.level().isClientSide() && canBeAffected(newEffect))
            HitEvents.onEffectApplied(self, newEffect, source);
    }

    /**
     * One frame per hit, so a hit nested inside another (from some mod) keeps its own damage. On
     * 1.20.1 hurt also runs on the client, where it does nothing; the frames are server-only.
     */
    @WrapMethod(method = "hurt")
    private boolean hitindication$trackHit(DamageSource source, float damage, Operation<Boolean> original) {
        LivingEntity self = (LivingEntity)(Object)this;
        if(self.level().isClientSide())
            return original.call(source, damage);

        HitIndicationFabric.beginHurt(self);
        try {
            return original.call(source, damage);
        } finally {
            HitIndicationFabric.endHurt(self);
        }
    }

    /**
     * Every hit that gets through LivingEntity#hurt ends here, fatal or not (Fabric API 0.92 has no
     * AFTER_DAMAGE event on 1.20.1). Earlier returns are hits the game ignored: invulnerable,
     * already dead, or not stronger than the last one during the damage cooldown.
     */
    @Inject(method = "hurt", at = @At("TAIL"))
    private void hitindication$afterDamage(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir,
                                           @Local(ordinal = 0) boolean blocked) {
        HitIndicationFabric.afterDamage((LivingEntity)(Object)this, source, damage, blocked);
    }
}
