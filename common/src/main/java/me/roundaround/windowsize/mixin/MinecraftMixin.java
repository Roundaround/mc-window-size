package me.roundaround.windowsize.mixin;

import com.mojang.blaze3d.platform.Window;
import me.roundaround.allay.api.MixinEnv;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import org.lwjgl.sdl.SDLVideo;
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
  @Final
  public Gui gui;

  @Unique
  private boolean constructed;

  @Inject(method = "<init>", at = @At("TAIL"))
  private void afterConstructed(CallbackInfo ci) {
    this.constructed = true;

    int width = this.options.overrideWidth;
    int height = this.options.overrideHeight;
    if (width <= 0 || height <= 0 || ((WindowAccessor) (Object) this.window).getFullscreen()) {
      return;
    }
    if (this.window.getScreenWidth() != width || this.window.getScreenHeight() != height) {
      // NeoForge hands over its loading window at the loading window's size
      SDLVideo.SDL_SetWindowSize(this.window.handle(), width, height);
    }
  }

  @Inject(method = "resizeGui", at = @At("RETURN"))
  private void afterResolutionChanged(CallbackInfo ci) {
    if (!this.constructed || ((WindowAccessor) (Object) this.window).getFullscreen()) {
      return;
    }

    this.options.overrideWidth = this.window.getScreenWidth();
    this.options.overrideHeight = this.window.getScreenHeight();

    // null while NeoForge's early-window handoff resizes inside Minecraft's constructor
    if (this.gui != null && this.gui.screen() instanceof VideoSettingsScreen currScreen) {
      currScreen.windowsize$onResolutionChange(this.options.overrideWidth, this.options.overrideHeight);
    }
  }
}
