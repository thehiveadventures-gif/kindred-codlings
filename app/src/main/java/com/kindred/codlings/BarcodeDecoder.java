package com.kindred.codlings;

import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import java.util.*;

/** Pure-Java UPC/EAN scanner so decoding can be tested without an Android device. */
public final class BarcodeDecoder {
  private BarcodeDecoder() {}

  public static String decode(int width, int height, int[] argb) throws NotFoundException {
    if (width <= 0 || height <= 0 || argb == null || argb.length != (long) width * height)
      throw NotFoundException.getNotFoundInstance();
    Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
    hints.put(
        DecodeHintType.POSSIBLE_FORMATS, Arrays.asList(BarcodeFormat.UPC_A, BarcodeFormat.EAN_13));
    hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
    int[] pixels = argb;
    for (int rotation = 0; rotation < 4; rotation++) {
      RGBLuminanceSource source = new RGBLuminanceSource(width, height, pixels);
      for (boolean inverted : new boolean[] {false, true})
        try {
          Result result =
              new MultiFormatReader()
                  .decode(
                      new BinaryBitmap(new HybridBinarizer(inverted ? source.invert() : source)),
                      hints);
          String code = Genome.normalize(result.getText());
          if (Genome.valid(code)) return code;
        } catch (NotFoundException ignored) {
        }
      if (rotation < 3) {
        int[] turned = new int[pixels.length];
        for (int y = 0; y < height; y++)
          for (int x = 0; x < width; x++)
            turned[x * height + (height - 1 - y)] = pixels[y * width + x];
        pixels = turned;
        int old = width;
        width = height;
        height = old;
      }
    }
    throw NotFoundException.getNotFoundInstance();
  }
}
