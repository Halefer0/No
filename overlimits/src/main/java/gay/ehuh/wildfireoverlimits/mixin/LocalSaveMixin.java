package gay.ehuh.wildfireoverlimits.mixin;

import com.wildfire.main.entitydata.PlayerConfig;
import gay.ehuh.wildfireoverlimits.overrides.LocalOverrideStore;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * Keeps values outside FGM's original slider ranges across profile reloads.
 * FGM 3.0.1 exposes its persistence hooks on PlayerConfig.
 */
@Mixin(value = PlayerConfig.class, remap = false)
public abstract class LocalSaveMixin {
    @Inject(method = "saveGenderInfo", at = @At("TAIL"), require = 1)
    private static void wildfireoverlimits$saveLocalOverrides(PlayerConfig player, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || player == null) return;
        UUID localId = client.player.getUuid();
        if (localId.equals(player.uuid)) LocalOverrideStore.save(player);
    }

    @Inject(method = "loadCachedPlayer", at = @At("RETURN"), require = 1)
    private static void wildfireoverlimits$restoreLocalOverrides(
            UUID uuid, boolean markForSync, CallbackInfoReturnable<PlayerConfig> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerConfig player = cir.getReturnValue();
        if (client.player == null || player == null) return;
        if (client.player.getUuid().equals(uuid)) LocalOverrideStore.apply(player);
    }
}
