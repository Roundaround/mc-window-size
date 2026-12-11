package me.roundaround.windowsize.mixin;

import com.mojang.blaze3d.platform.Window;
import me.roundaround.allay.api.MixinEnv;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
@MixinEnv(MixinEnv.Env.CLIENT)
public abstract class MinecraftMixin {
  @Shadow
  @Final
  public Options options;

  @Shadow
  @Final
  private Window window;

  @Shadow
  @Nullable
  public Screen screen;

  @Unique
  private boolean constructed;

  @Inject(method = "<init>", at = @At("TAIL"))
  private void afterConstructed(CallbackInfo ci) {
    this.constructed = true;

    int width = this.options.overrideWidth;
    int height = this.options.overrideHeight;
    if (width <= 0 || height <= 0 || this.window.isFullscreen()) {
      return;
    }
    if (this.window.getScreenWidth() != width || this.window.getScreenHeight() != height) {
      // NeoForge hands over its loading window at the loading window's size
      this.window.setWindowed(width, height);
    }
  }

  @Inject(method = "resizeGui", at = @At("RETURN"))
  private void afterResolutionChanged(CallbackInfo ci) {
    if (!this.constructed || this.window.isFullscreen()) {
      return;
    }

    this.options.overrideWidth = this.window.getScreenWidth();
    this.options.overrideHeight = this.window.getScreenHeight();

    if (this.screen instanceof VideoSettingsScreen currScreen) {
      currScreen.windowsize$onResolutionChange(this.options.overrideWidth, this.options.overrideHeight);
    }
  }
}
