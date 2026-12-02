package com.kindred.codlings;

import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import java.util.*;

/** Pure-Java UPC/EAN scanner so decoding can be tested without an Android device. */
public final class BarcodeDecoder {
    private BarcodeDecoder() {}
    public static String decode(int width,int height,int[] argb) throws NotFoundException {
        if(width<=0||height<=0||argb==null||argb.length!=width*height)throw NotFoundException.getNotFoundInstance();
        RGBLuminanceSource source=new RGBLuminanceSource(width,height,argb);
        Map<DecodeHintType,Object> hints=new EnumMap<>(DecodeHintType.class);
        hints.put(DecodeHintType.POSSIBLE_FORMATS,Arrays.asList(BarcodeFormat.UPC_A,BarcodeFormat.EAN_13));
        hints.put(DecodeHintType.TRY_HARDER,Boolean.TRUE);
        Result result=new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(source)),hints);
        String code=Genome.normalize(result.getText());
        if(!Genome.valid(code))throw NotFoundException.getNotFoundInstance();
        return code;
    }
}
