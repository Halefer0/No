package com.wildfire.mixin;

import com.wildfire.main.WildfireGender;
import com.wildfire.main.config.PlayerGenderConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Plays the original Female Gender hurt voice with the player's configured pitch. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityHurtSoundMixin {
    @Shadow protected abstract SoundEvent getHurtSound(DamageSource source);

    @Inject(method = "playHurtSound", at = @At("HEAD"))
    private void wildfire$playGenderHurtSound(DamageSource source, CallbackInfo ci) {
        if (!((Object) this instanceof PlayerEntity)) return;
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (!player.getWorld().isClient || getHurtSound(source) == null) return;
        PlayerGenderConfig config = PlayerGenderConfig.getForRender(player.getUuid());
        if (!config.hurtSounds || config.gender == 1) return;
        float jitter = player.getRandom().nextFloat() - player.getRandom().nextFloat();
        player.playSound(WildfireGender.FEMALE_HURT, 1.0f, jitter * 0.2f + config.voicePitch);
    }
}
