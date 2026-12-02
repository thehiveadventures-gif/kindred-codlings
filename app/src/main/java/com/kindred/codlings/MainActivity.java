package com.kindred.codlings;

import android.app.*;
import android.os.Bundle;
import android.graphics.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;
import java.io.InputStream;
import java.io.File;
import android.net.Uri;
import androidx.core.content.FileProvider;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;

public final class MainActivity extends Activity {
    private final ArrayList<JSONObject> codlings=new ArrayList<>();
    private boolean storageHealthy=true;
    private Uri pendingCaptureUri;
    private File pendingCaptureFile;
    private String storageWarning="";
    private static final int PICK_BARCODE_IMAGE=4401, CAPTURE_BARCODE=4402;
    private LinearLayout root, list;
    private final ArrayList<Codling3DView> active3D=new ArrayList<>();
    @Override protected void onPause(){for(Codling3DView v:active3D)v.onPause();super.onPause();}
    @Override protected void onResume(){super.onResume();for(Codling3DView v:active3D)v.onResume();}
    private void show3D(String genome){show3D(genome,false);}
    private void show3D(String genome,boolean biomeMode){
        Codling3DView view=new Codling3DView(this,genome,biomeMode);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1,300));
        active3D.add(view);root.addView(view);
    }
    private EditText codeInput;
    private Spinner genreInput, genderInput;
    private TextView status;
    private final String[] genres={"Fantasy","Sci-Fi","Post-Apocalyptic","Western","Superhero","Horror","Modern","Steampunk","Tactical","Robotic","Angelic","Demonic"};
    private final String[] genders={"Female","Male"};
    private int background=Color.rgb(19,24,37);
    @Override public void onCreate(Bundle b){super.onCreate(b);if(b!=null){String capture=b.getString("pending-barcode-photo");if(capture!=null){pendingCaptureFile=new File(getCacheDir(),"barcode-camera/"+capture);pendingCaptureUri=FileProvider.getUriForFile(this,getPackageName()+".barcodefiles",pendingCaptureFile);}}load();if(storageHealthy){try{final int[] advanced={0};CodlingTransaction.commit(codlings,candidate->{advanced[0]=SocialSimulation.advance(candidate,System.currentTimeMillis());},candidate->{if(advanced[0]>0)persistSnapshot(candidate);});}catch(Exception e){storageHealthy=false;storageWarning="Offline simulation could not be saved. Existing Codlings were preserved.";}}showHome();}
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        if(pendingCaptureFile!=null)out.putString("pending-barcode-photo",pendingCaptureFile.getName());
    }
    private void captureBarcode(){
        try {
            File dir=new File(getCacheDir(),"barcode-camera");
            if(!dir.exists()&&!dir.mkdirs())throw new IllegalStateException("Camera cache unavailable");
            pendingCaptureFile=File.createTempFile("scan-", ".jpg",dir);
            pendingCaptureUri=FileProvider.getUriForFile(this,getPackageName()+".barcodefiles",pendingCaptureFile);
            Intent intent=new Intent("android.media.action.IMAGE_CAPTURE");
            intent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,pendingCaptureUri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            if(intent.resolveActivity(getPackageManager())==null){
                clearCapture();status.setText("No camera application available.");return;
            }
            startActivityForResult(intent,CAPTURE_BARCODE);
        }catch(Exception e){clearCapture();status.setText("Camera capture could not start. Try importing a photo.");}
    }
    private void clearCapture(){
        if(pendingCaptureFile!=null)pendingCaptureFile.delete();
        pendingCaptureFile=null;pendingCaptureUri=null;
    }
    private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);t.setPadding(8,12,8,12);return t;}
    private void base(String title){
        for(Codling3DView v:active3D)v.onPause();
        active3D.clear();
        ScrollView scroll=new ScrollView(this);
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(24,32,24,32);root.setBackgroundColor(background);
        scroll.addView(root);setContentView(scroll);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});
        scroll.requestApplyInsets();
        root.addView(text(title,27));
    }
    private Button button(String label,Runnable action){Button b=new Button(this);b.setText(label);b.setOnClickListener(v->action.run());root.addView(b);return b;}
    private Spinner spinner(String[] values){
        Spinner s=new Spinner(this);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values);s.setAdapter(adapter);root.addView(s);return s;
    }
    private void showHome(){
        base("KINDRED: CODLINGS");
        root.addView(text("Born from a code. Raised by you.",16));
        if(!storageHealthy)root.addView(text("SAVE RECOVERY REQUIRED: "+storageWarning+" Existing data is protected; creation and care changes are disabled.",15));
        int nursery=HabitatPolicy.count(codlings,"Nursery");
        root.addView(text("Your nursery: "+nursery+"/4 • Total Codlings: "+codlings.size(),19));
        if(nursery<4 && storageHealthy) button("Create a Codling",this::showCreate);
        else root.addView(text("Nursery full. Move a Codling to your biome before creating another.",14));
        button("My Codlings",this::showCollection);
        button("Living Biome",this::showBiome);
        button("Sanctuary",this::showSanctuary);
        root.addView(text("Genesis prototype • local saves • procedural 3D creatures. Camera/gallery barcode import available; voice and autonomous relationships are not yet enabled.",13));
    }
    private void showCreate(){
        base("BARCODE GENESIS");
        root.addView(text("Enter UPC-A (12 digits) or EAN-13 (13 digits). For multi-scan DNA, separate barcodes with commas or new lines. Leading zeroes matter.",15));
        codeInput=new EditText(this);codeInput.setHint("Barcode digits");codeInput.setSingleLine(false);codeInput.setMinLines(2);codeInput.setInputType(2|0x20000);root.addView(codeInput);
        button("Scan with Camera",this::captureBarcode);
        button("Import Barcode Photo",()->{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(Intent.createChooser(i,"Choose barcode photo"),PICK_BARCODE_IMAGE);});
        root.addView(text("World genre",15));genreInput=spinner(genres);
        root.addView(text("Gender",15));genderInput=spinner(genders);
        status=text("",14);root.addView(status);
        button("Generate Codling",()->{
            ArrayList<String> codes;
            try { codes=new ArrayList<>(BarcodeSession.parse(codeInput.getText().toString())); }
            catch(IllegalArgumentException e) { status.setText(e.getMessage()); return; }
            if(codes.isEmpty()){status.setText("Enter at least one barcode.");return;}
            int nurseryCount=HabitatPolicy.count(codlings,"Nursery");
            if(nurseryCount>=4){status.setText("Nursery full.");return;}
            try{
                String genre=genreInput.getSelectedItem().toString(),gender=genderInput.getSelectedItem().toString();
                String genome=Genome.hash(codes,genre,gender);
                JSONObject c=new JSONObject();
                c.put("id",UUID.randomUUID().toString());c.put("barcode",String.join(",",new TreeSet<>(codes)));c.put("genre",genre);c.put("gender",gender);c.put("genome",genome);
                c.put("name",names[Genome.trait(genome,0,names.length)]+"-"+genome.substring(0,4).toUpperCase(Locale.US));
                c.put("home","Nursery");c.put("stage",0);c.put("care",0);
                ArrayList<JSONObject> candidate=new ArrayList<>(codlings);
                candidate.add(c);
                persistSnapshot(candidate);
                codlings.add(c);
                showCodling(c);
            }catch(Exception e){status.setText("Could not save Codling: "+e.getMessage());}
        });
        button("Back",this::showHome);
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=CAPTURE_BARCODE && request!=PICK_BARCODE_IMAGE)return;
        if(result!=RESULT_OK){
            if(request==CAPTURE_BARCODE)clearCapture();
            return;
        }
        if(status==null||codeInput==null){if(request==CAPTURE_BARCODE)clearCapture();return;}
        try{
            Uri source=request==CAPTURE_BARCODE?pendingCaptureUri:(data==null?null:data.getData());
            if(source==null){status.setText("No image was returned.");return;}
            // Decode bounds first, keeping the longest edge at 2400px and avoiding full-size allocations.
            BitmapFactory.Options bounds=new BitmapFactory.Options();
            bounds.inJustDecodeBounds=true;
            try(InputStream in=getContentResolver().openInputStream(source)){
                if(in==null)throw new IllegalStateException("Image unavailable");
                BitmapFactory.decodeStream(in,null,bounds);
            }
            if(bounds.outWidth<=0||bounds.outHeight<=0)throw new IllegalStateException("Invalid image");
            BitmapFactory.Options opts=new BitmapFactory.Options();
            int sample=1;
            while(Math.max(bounds.outWidth,bounds.outHeight)/sample>2400)sample*=2;
            opts.inSampleSize=sample;
            Bitmap image;
            try(InputStream in=getContentResolver().openInputStream(source)){
                if(in==null)throw new IllegalStateException("Image unavailable");
                image=BitmapFactory.decodeStream(in,null,opts);
            }
            if(image==null)throw new IllegalStateException("Image decode failed");
            int w=image.getWidth(),h=image.getHeight();
            int[] pixels=new int[w*h];image.getPixels(pixels,0,w,0,0,w,h);
            image.recycle();
            String code=BarcodeDecoder.decode(w,h,pixels);
            String existing=codeInput.getText().toString();
            String updated=BarcodeSession.append(existing,code);
            if(updated.equals(existing.trim()))status.setText("Already scanned "+code+". No duplicate added.");
            else {codeInput.setText(updated);status.setText("Scanned "+code+". You can scan more before generating.");}
        }catch(Exception e){status.setText("Barcode not detected. Try a clearer, well-lit image or enter digits manually.");}
        finally {if(request==CAPTURE_BARCODE)clearCapture();}
    }
    private static final String[] names={"Nyx","Kiro","Mora","Vexa","Pip","Astra","Rook","Zuri","Thorn","Ember","Nox","Echo"};
    private void showCollection(){
        base("MY CODLINGS");
        if(codlings.isEmpty())root.addView(text("No Codlings yet. Create one from a barcode.",16));
        for(JSONObject c:codlings) button(c.optString("name")+" • "+c.optString("home"),()->showCodling(c));
        button("Back",this::showHome);
    }
    private void showCodling(JSONObject c){
        base(c.optString("name"));
        show3D(c.optString("genome"));
        root.addView(text(c.optString("genre")+" • "+c.optString("gender")+" • "+c.optString("home"),17));
        root.addView(text("Genome "+c.optString("genome").substring(0,16)+"…\nIdentity "+c.optString("id").substring(0,8)+"\nEvolution "+c.optInt("stage")+" • Care "+c.optInt("care"),13));
        String primary=getPreferences(MODE_PRIVATE).getString("primary-id","");
        root.addView(text(c.optString("id").equals(primary)?"★ Primary Codling":"Not primary",15));
        if(storageHealthy)button("Set as Primary",()->{getPreferences(MODE_PRIVATE).edit().putString("primary-id",c.optString("id")).apply();showCodling(c);});
        root.addView(text("Mood "+c.optInt("mood",50)+"/100 • Daily offline mood changes (up to 7 days)",14));
        if(c.has("lastSocialEvent"))root.addView(text("Latest activity: "+c.optString("lastSocialEvent"),14));
        root.addView(text("Appearance: genome-driven OpenGL 3D mesh. Drag horizontally to orbit; idle motion is animated.",12));
        if(storageHealthy)button("Offer care",()->{
            try {
                int index=codlings.indexOf(c);
                if(index<0)throw new IllegalStateException("Codling no longer in collection");
                JSONObject cared=new JSONObject(c.toString());
                cared.put("care",cared.optInt("care")+1);
                ArrayList<JSONObject> candidate=new ArrayList<>(codlings);
                candidate.set(index,cared);
                persistSnapshot(candidate);
                codlings.set(index,cared);
                showCodling(cared);
            }catch(Exception e){new AlertDialog.Builder(this).setMessage("Care was not saved. Existing data was preserved.").setPositiveButton("OK",null).show();}
        });
        if(storageHealthy && "Nursery".equals(c.optString("home")))button("Move to Living Biome",()->moveHome(c,"Biome"));
        if(storageHealthy && !"Nursery".equals(c.optString("home")))button("Return to Nursery",()->moveHome(c,"Nursery"));
        if(storageHealthy && !"Sanctuary".equals(c.optString("home")))button("Move to Sanctuary",()->moveHome(c,"Sanctuary"));
        if(storageHealthy && "Sanctuary".equals(c.optString("home")))button("Move to Living Biome",()->moveHome(c,"Biome"));
        button("All Codlings",this::showCollection);
    }
    private void moveHome(JSONObject c,String home){
        if(!storageHealthy)return;
        try {
            int selectedIndex=codlings.indexOf(c);
            ArrayList<JSONObject> candidate=CodlingTransfer.prepare(codlings,c,home);
            // Commit first: failed writes must never change the live collection.
            persistSnapshot(candidate);
            codlings.clear();
            codlings.addAll(candidate);
            showCodling(codlings.get(selectedIndex)); 
        }catch(Exception e){
            new AlertDialog.Builder(this).setMessage("Transfer not saved. Existing Codlings were preserved.")
                .setPositiveButton("OK",null).show();
        }
    }
    private void showSanctuary(){
        base("SANCTUARY");
        root.addView(text("Long-term home for Codlings. Residents retain their identity, care and genome. Move them back when a biome slot is open.",15));
        int count=0;
        for(JSONObject c:codlings)if("Sanctuary".equals(c.optString("home"))){
            count++;button(c.optString("name")+" • Care "+c.optInt("care"),()->showCodling(c));
        }
        if(count==0)root.addView(text("No Sanctuary residents yet.",16));
        root.addView(text("Residents "+count+" • Sanctuary has no capacity limit.",14));
        button("Back",this::showHome);
    }
    private void showBiome(){
        base("LIVING BIOME");
        int count=0;for(JSONObject c:codlings)if("Biome".equals(c.optString("home"))){count++;show3D(c.optString("genome"),true);button(c.optString("name")+" • Mood "+c.optInt("mood",50),()->showCodling(c));}
        if(count==0)root.addView(text("Your biome is empty. Transfer a Codling from the nursery.",17));
        root.addView(text("Residents "+count+"/4 • Each resident renders in interactive 3D. Daily mood simulation active; individual wandering active; relationships upcoming.",14));
        button("Back",this::showHome);
    }
    private void persistSnapshot(List<JSONObject> snapshot) throws Exception {
        if(!storageHealthy)throw new IllegalStateException("Storage recovery required");
        String encoded=CodlingStore.encode(snapshot);
        if(!getPreferences(MODE_PRIVATE).edit().putString("codlings-v2",encoded).commit())
            throw new IllegalStateException("Android storage commit failed");
    }
    private void save(){
        if(!storageHealthy)return;
        try {
            String encoded=CodlingStore.encode(codlings);
            if(!getPreferences(MODE_PRIVATE).edit().putString("codlings-v2",encoded).commit())
                throw new IllegalStateException("Android storage commit failed");
        } catch(Exception e) {
            storageHealthy=false;
            storageWarning="Unable to write local snapshot. Do not clear app data.";
            new AlertDialog.Builder(this).setTitle("Save not completed").setMessage(storageWarning).setPositiveButton("OK",null).show();
        }
    }
    private void load(){
        String v2=getPreferences(MODE_PRIVATE).getString("codlings-v2",null);
        String legacy=getPreferences(MODE_PRIVATE).getString("codlings-v1","[]");
        try {
            codlings.addAll(v2!=null?CodlingStore.decode(v2):CodlingStore.decodeLegacy(legacy));
            // Preserve original v1 save as a rollback copy during migration.
            if(v2==null && !codlings.isEmpty())save();
        } catch(Exception e) {
            storageHealthy=false;
            storageWarning="Local save could not be decoded. Do not uninstall or clear app data.";
        }
    }
    private static final class CreatureView extends View {
        private final String genome;private final Paint p=new Paint(3);
        CreatureView(Context c,String g){super(c);genome=g;setMinimumHeight(280);}
        private int t(int i,int n){return Genome.trait(genome,i,n);}
        @Override protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),280);}
        @Override protected void onDraw(Canvas c){
            float cx=getWidth()/2f,cy=145;int color=Color.HSVToColor(new float[]{t(1,360),0.50f+t(2,40)/100f,0.85f});
            p.setColor(Color.rgb(29,40,55));c.drawRoundRect(0,0,getWidth(),275,22,22,p);
            p.setColor(color);float rx=57+t(3,38),ry=65+t(4,45);
            c.drawOval(cx-rx,cy-ry,cx+rx,cy+ry,p);
            p.setColor(Color.rgb(245,225,180));int horns=t(5,4);
            for(int i=0;i<horns;i++){Path horn=new Path();float x=cx-rx/2+i*rx/Math.max(1,horns-1);horn.moveTo(x,cy-ry+8);horn.lineTo(x-12,cy-ry-30-t(6,32));horn.lineTo(x+13,cy-ry+9);horn.close();c.drawPath(horn,p);}
            p.setColor(Color.rgb(230,240,245));int eyes=1+t(7,3);
            for(int i=0;i<eyes;i++){float x=cx+(i-(eyes-1)/2f)*36;c.drawCircle(x,cy-14,10,p);}
            p.setColor(Color.rgb(20,29,46));for(int i=0;i<eyes;i++){float x=cx+(i-(eyes-1)/2f)*36;c.drawCircle(x,cy-14,4,p);}
            p.setColor(color);for(int i=0;i<2+t(8,3);i++){float x=cx-rx+14+i*rx*2/(2+t(8,3));c.drawCircle(x,cy+ry+7,13,p);}
            if(t(9,2)==1){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(12);c.drawArc(cx+rx-10,cy-10,cx+rx+75,cy+105,-95,220,false,p);p.setStyle(Paint.Style.FILL);}
        }
    }
}
