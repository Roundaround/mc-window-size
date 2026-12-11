package me.roundaround.windowsize.gametest;

import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.Window;
import me.roundaround.allay.api.gametest.ClientGameTest;
import me.roundaround.trove.gametest.ClientTest;
import me.roundaround.trove.gametest.ClientTestContext;
import me.roundaround.trove.gametest.GameTestAssertionException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Checks the window opened at the size options.txt saved, and that startup left the saved size alone.
 * Runs before the picker and resize tests (name order), which change both.
 */
@ClientGameTest
public class WindowSizeLaunchTest implements ClientTest {
  // what Allay's prepareDevWorld saves before every launch
  private static final int SAVED_WIDTH = 1920;
  private static final int SAVED_HEIGHT = 1080;

  @Override
  public void runTest(ClientTestContext context) {
    context.waitTicks(20);

    boolean fits = context.computeOnClient((mc) -> {
      Monitor monitor = mc.getWindow().findBestMonitor();
      return monitor != null && monitor.getCurrentMode().getWidth() > SAVED_WIDTH &&
          monitor.getCurrentMode().getHeight() > SAVED_HEIGHT;
    });
    if (!fits) {
      System.out.println("[windowsize] monitor too small for a " + SAVED_WIDTH + "x" + SAVED_HEIGHT + " window; skipping");
      return;
    }

    String mismatch = context.computeOnClient((mc) -> {
      Window window = mc.getWindow();
      int[] saved = readSavedSize(mc.gameDirectory.toPath().resolve("options.txt"));
      if (window.getScreenWidth() == SAVED_WIDTH && window.getScreenHeight() == SAVED_HEIGHT &&
          mc.options.overrideWidth == SAVED_WIDTH && mc.options.overrideHeight == SAVED_HEIGHT &&
          saved[0] == SAVED_WIDTH && saved[1] == SAVED_HEIGHT) {
        return null;
      }
      return "window=" + window.getScreenWidth() + "x" + window.getScreenHeight() + " override=" +
          mc.options.overrideWidth + "x" + mc.options.overrideHeight + " options.txt=" + saved[0] + "x" + saved[1];
    });
    if (mismatch != null) {
      throw new GameTestAssertionException(
          "expected the saved " + SAVED_WIDTH + "x" + SAVED_HEIGHT + " everywhere after startup: " + mismatch);
    }
  }

  private static int[] readSavedSize(Path optionsTxt) {
    int[] size = {-1, -1};
    try {
      List<String> lines = Files.readAllLines(optionsTxt);
      for (String line : lines) {
        if (line.startsWith("overrideWidth:")) {
          size[0] = Integer.parseInt(line.substring("overrideWidth:".length()).trim());
        } else if (line.startsWith("overrideHeight:")) {
          size[1] = Integer.parseInt(line.substring("overrideHeight:".length()).trim());
        }
      }
    } catch (IOException | NumberFormatException e) {
      throw new GameTestAssertionException("could not read the saved size from " + optionsTxt + ": " + e);
    }
    return size;
  }
}
