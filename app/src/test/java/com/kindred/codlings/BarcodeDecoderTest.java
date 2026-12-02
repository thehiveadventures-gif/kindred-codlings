package com.kindred.codlings;

import static org.junit.Assert.*;

import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import org.junit.Test;

public class BarcodeDecoderTest {
  @Test
  public void decodesRenderedEan13Offline() throws Exception {
    String code = "4006381333931";
    BitMatrix matrix = new MultiFormatWriter().encode(code, BarcodeFormat.EAN_13, 560, 160);
    int[] pixels = new int[matrix.getWidth() * matrix.getHeight()];
    for (int y = 0; y < matrix.getHeight(); y++)
      for (int x = 0; x < matrix.getWidth(); x++)
        pixels[y * matrix.getWidth() + x] = matrix.get(x, y) ? 0xff000000 : 0xffffffff;
    assertEquals(code, BarcodeDecoder.decode(matrix.getWidth(), matrix.getHeight(), pixels));
  }

  @Test
  public void rejectsInvalidDimensions() throws Exception {
    try {
      BarcodeDecoder.decode(20, 20, new int[3]);
      fail("Expected barcode rejection");
    } catch (NotFoundException expected) {
    }
  }

  @Test
  public void decodesRotatedAndInvertedCameraPhotos() throws Exception {
    String code = "4006381333931";
    int w = 560, h = 160;
    BitMatrix matrix = new MultiFormatWriter().encode(code, BarcodeFormat.EAN_13, w, h);
    int[] rotated = new int[w * h];
    for (int y = 0; y < h; y++)
      for (int x = 0; x < w; x++)
        rotated[x * h + (h - 1 - y)] = matrix.get(x, y) ? 0xffffffff : 0xff000000;
    assertEquals(code, BarcodeDecoder.decode(h, w, rotated));
  }

  @Test
  public void rejectsDimensionOverflow() throws Exception {
    try {
      BarcodeDecoder.decode(1 << 30, 4, new int[0]);
      fail();
    } catch (NotFoundException expected) {
    }
  }
}
