package pl.fakeboard.mixin;

import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.fakeboard.FakeBoardClient;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "canHit", at = @At("HEAD"), cancellable = true)
    private void fakeboard$noHitbox(CallbackInfoReturnable<Boolean> cir) {
        if (FakeBoardClient.NO_PLAYER_HITBOX && (Object) this instanceof OtherClientPlayerEntity) {
            cir.setReturnValue(false);
        }
    }
}
