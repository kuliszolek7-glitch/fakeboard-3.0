package pl.fakeboard.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import pl.fakeboard.BoardRewriter;

@Mixin(DrawContext.class)
public class DrawContextMixin {
    @ModifyVariable(
        method = "drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)I",
        at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Text fakeboard$rewrite(Text text) {
        return BoardRewriter.rewrite(text);
    }
}
