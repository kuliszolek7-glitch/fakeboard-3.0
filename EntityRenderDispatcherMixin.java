package pl.fakeboard.mixin;

import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.fakeboard.FakeBoardClient;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(
        method = "render(Lnet/minecraft/entity/Entity;DDDFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
        at = @At("HEAD"), cancellable = true)
    private void fakeboard$hidePlayers(Entity entity, double x, double y, double z, float tickDelta,
                                       MatrixStack matrices, VertexConsumerProvider vcp, int light,
                                       CallbackInfo ci) {
        if (FakeBoardClient.HIDE_PLAYERS && entity instanceof OtherClientPlayerEntity) ci.cancel();
    }
}
