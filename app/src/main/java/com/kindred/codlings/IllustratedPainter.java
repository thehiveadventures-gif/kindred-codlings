package com.kindred.codlings;

import android.content.Context;
import android.graphics.*;
import java.util.*;
import org.json.JSONObject;

/** Shared 2D painting for activities, overlay and wallpaper. No OpenGL or model geometry. */
public final class IllustratedPainter {
  public enum Mode { SINGLE, NURSERY, BIOME }
  public final List<JSONObject> residents;
  public final Mode mode;
  private final Bitmap backdrop;
  private final List<Bitmap> pictures = new ArrayList<>();
  private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
  public IllustratedPainter(Context context, List<JSONObject> residents, Mode mode, int edge) {
    this.residents = new ArrayList<>(residents); this.mode = mode;
    backdrop = VillageArt.bitmap(context);
    for (JSONObject c : residents) pictures.add(PortraitStore.bitmap(context,c,edge));
  }
  public int places() { return mode == Mode.NURSERY ? 4 : mode == Mode.SINGLE ? 1 : Math.min(4,Math.max(1,residents.size())); }
  public RectF place(int slot, int width, int height) {
    float inset = Math.max(5,width * .018f);
    if (mode == Mode.SINGLE) return new RectF(inset,inset,width-inset,height-inset);
    float w = width / 2f, h = height / 2f;
    return new RectF((slot % 2) * w + inset,(slot / 2) * h + inset,(slot % 2+1)*w-inset,(slot / 2+1)*h-inset);
  }
  private void image(Canvas canvas, Bitmap bitmap, RectF box, boolean crop) {
    float scale = crop ? Math.max(box.width()/bitmap.getWidth(),box.height()/bitmap.getHeight())
        : Math.min(box.width()/bitmap.getWidth(),box.height()/bitmap.getHeight());
    float w = bitmap.getWidth()*scale, h = bitmap.getHeight()*scale;
    canvas.drawBitmap(bitmap,null,new RectF(box.centerX()-w/2,box.centerY()-h/2,box.centerX()+w/2,box.centerY()+h/2),paint);
  }
  public void draw(Canvas canvas, int width, int height, long time, boolean reducedMotion, float textScale) {
    paint.setShader(null); paint.setAlpha(255); paint.setStyle(Paint.Style.FILL);
    canvas.save(); canvas.clipRect(0,0,width,height);
    image(canvas,backdrop,new RectF(0,0,width,height),true);
    paint.setColor(0xa00b121b); canvas.drawRect(0,0,width,height,paint);
    for (int slot=0;slot<places();slot++) {
      RectF box = place(slot,width,height); boolean occupied = slot<residents.size();
      JSONObject c = occupied?residents.get(slot):null; Bitmap picture = occupied?pictures.get(slot):null;
      float caption = mode==Mode.SINGLE?0:Math.max(28,textScale*28);
      RectF art = new RectF(box.left+2,box.top+2,box.right-2,box.bottom-caption-2);
      paint.setColor(0xff101b22); canvas.drawRoundRect(box,10,10,paint);
      canvas.save(); canvas.clipRect(art);
      if (picture != null) {
        float drift = reducedMotion?0:(float)Math.sin(time/4300.0 + CodlingLife.dna(c,18,10))*Math.min(2,textScale);
        canvas.translate(0,drift);
        if (mode==Mode.SINGLE && art.width()>art.height()*1.25f) {
          // A short conversation/card panel needs a face-and-shoulders portrait, rather than
          // a tiny full figure surrounded by empty bars. Keep the crown/horns in frame.
          float scale=art.width()/picture.getWidth(),w=picture.getWidth()*scale,h=picture.getHeight()*scale;
          canvas.drawBitmap(picture,null,new RectF(art.centerX()-w/2,art.top,art.centerX()+w/2,art.top+h),paint);
        } else image(canvas,picture,art,false);
      } else {
        image(canvas,backdrop,art,true);
        paint.setColor(0xc510202a); canvas.drawRect(art,paint);
        float radius=Math.min(art.width(),art.height())*.18f;
        paint.setShader(new RadialGradient(art.centerX(),art.centerY(),radius*2,
            new int[]{0xa8d6f2cf,0x00458472},null,Shader.TileMode.CLAMP));
        canvas.drawCircle(art.centerX(),art.centerY(),radius*2,paint); paint.setShader(null);
        paint.setColor(0xffd9c690); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Math.max(1,textScale));
        canvas.drawOval(art.centerX()-radius*.7f,art.centerY()-radius,art.centerX()+radius*.7f,art.centerY()+radius,paint);
        if (occupied) {
          for(int k=0;k<5;k++) {
            float angle=(float)((k*72+CodlingLife.dna(c,k,60))*Math.PI/180);
            canvas.drawLine(art.centerX(),art.centerY(),art.centerX()+(float)Math.cos(angle)*radius*.65f,
                art.centerY()+(float)Math.sin(angle)*radius*.65f,paint);
          }
        }
        paint.setStyle(Paint.Style.FILL); paint.setTypeface(Typeface.create("serif",Typeface.NORMAL));
        paint.setTextAlign(Paint.Align.CENTER); paint.setTextSize(Math.max(10,textScale*11));
        canvas.drawText(occupied?"A portrait waiting to be painted":"A place for a new life",art.centerX(),art.centerY()+radius*1.65f,paint);
      }
      if (!reducedMotion && occupied) {
        float phase=time/1000f; boolean reaction=c.optLong("reactionUntil")>System.currentTimeMillis();
        int count=CodlingLife.trait(c,"curiosity")>55?9:5;
        paint.setColor(reaction?0xffffe7a3:0xffb6dccd);
        for(int k=0;k<count;k++) {
          float x=art.left+art.width()*(.08f+((k*.173f)% .84f));
          float y=art.top+art.height()*(.12f+((k*.217f)% .75f))+(float)Math.sin(phase*.5f+k)*4*textScale;
          paint.setAlpha((int)(90+55*Math.sin(phase*.7f+k)));
          canvas.drawCircle(x,y,Math.max(1,textScale*(reaction?1.8f:1.1f)),paint);
        }
        paint.setAlpha(255);
      }
      canvas.restore();
      paint.setColor(occupied&&c.optBoolean("primary")?0xffe1c27f:0xff947e50);
      paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(Math.max(1,textScale));
      canvas.drawRoundRect(box,10,10,paint); paint.setStyle(Paint.Style.FILL);
      if(caption>0) {
        paint.setTextAlign(Paint.Align.CENTER); paint.setTextSize(Math.max(10,textScale*12)); paint.setTypeface(Typeface.create("serif",Typeface.BOLD));
        String name=occupied?c.optString("name"):"Empty nest · "+(slot+1);
        while(paint.measureText(name)>box.width()-8 && paint.getTextSize()>9) paint.setTextSize(paint.getTextSize()-1);
        canvas.drawText(name,box.centerX(),box.bottom-caption/2-(paint.ascent()+paint.descent())/2,paint);
      }
    }
    canvas.restore();
  }
}
