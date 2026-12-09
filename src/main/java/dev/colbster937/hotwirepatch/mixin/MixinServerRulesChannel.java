package dev.colbster937.hotwirepatch.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.moon.hotwire.fabric.ServerRulesChannel", remap = false)
public class MixinServerRulesChannel {
  @Inject(method = "register", at = @At("HEAD"), cancellable = true)
  private void register(CallbackInfo ci) {
    ci.cancel();
  }
}
