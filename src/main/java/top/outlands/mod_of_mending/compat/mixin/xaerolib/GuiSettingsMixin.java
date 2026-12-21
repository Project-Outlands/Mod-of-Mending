package top.outlands.mod_of_mending.compat.mixin.xaerolib;

import net.minecraft.client.gui.GuiTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "xaero.lib.client.gui.GuiSettings", remap = false)
public abstract class GuiSettingsMixin {
    @Shadow protected GuiTextField searchField;

    @Shadow
    private void updateSearch() {
        throw new AssertionError();
    }

    @Inject(method = {"drawScreen(IIF)V", "func_73863_a(IIF)V"}, at = @At("HEAD"))
    private void syncSearchBeforeDraw(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        // IME commits bypass keyTyped. Wait until drawing because updateSearch replaces
        // the field targeted by the remaining characters of a multi-character commit.
        if (searchField != null) updateSearch();
    }
}
