package com.kindred.codlings;

import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import org.junit.Test;
import static org.junit.Assert.*;

public class BarcodeDecoderTest {
    @Test public void decodesRenderedEan13Offline() throws Exception {
        String code="4006381333931";
        BitMatrix matrix=new MultiFormatWriter().encode(code,BarcodeFormat.EAN_13,560,160);
        int[] pixels=new int[matrix.getWidth()*matrix.getHeight()];
        for(int y=0;y<matrix.getHeight();y++)for(int x=0;x<matrix.getWidth();x++)
            pixels[y*matrix.getWidth()+x]=matrix.get(x,y)?0xff000000:0xffffffff;
        assertEquals(code,BarcodeDecoder.decode(matrix.getWidth(),matrix.getHeight(),pixels));
    }
    @Test public void rejectsInvalidDimensions() throws Exception {
        try {
            BarcodeDecoder.decode(20,20,new int[3]);
            fail("Expected barcode rejection");
        } catch(NotFoundException expected) {}
    }
}
