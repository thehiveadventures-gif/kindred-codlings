package com.kindred.codlings;

import android.app.*;
import android.content.*;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

/** Genome-driven original portrait creation through the phone's explicitly configured local artist. */
public final class ArtStudioActivity extends Activity {
  private static final int IMPORT_PORTRAIT=5101;
  private JSONObject subject;
  private LinearLayout root,preview,setup;
  private TextView status;
  private Button paintButton;
  private ProgressBar busy;
  private PortraitJobs.Job handled;
  private final Handler clock=new Handler(Looper.getMainLooper());
  private final ExecutorService io=Executors.newSingleThreadExecutor();
  private boolean active;
  private final Runnable poll=new Runnable(){public void run(){
    if(!active)return;
    PortraitJobs.Job job=PortraitJobs.find(subject);
    if(job!=null){
      status.setText(job.message);busy.setVisibility(job.done?View.GONE:View.VISIBLE);paintButton.setEnabled(job.done);
      if(job.done&&job!=handled){handled=job;if(job.success){refreshPortrait();setResult(RESULT_OK);}}
    }
    clock.postDelayed(this,400);
  }};
  private SharedPreferences prefs(){return getSharedPreferences("settings",MODE_PRIVATE);}
  @Override public void onCreate(Bundle state){
    super.onCreate(state);
    subject=FamilyLife.find(WorldRepository.get(this).snapshot(),getIntent().getStringExtra("id"));
    if(subject==null){finish();return;}
    LinearLayout outer=Ui.column(this);outer.setBackgroundColor(Ui.BG);setContentView(outer);Ui.insets(this,outer);
    outer.addView(VillageArt.banner(this,"Collection",subject.optString("name"),"The Portrait Atelier"));
    ScrollView scroll=new ScrollView(this);root=Ui.column(this);root.setPadding(Ui.dp(this,16),Ui.dp(this,8),Ui.dp(this,16),Ui.dp(this,16));scroll.addView(root);outer.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    preview=Ui.column(this);root.addView(preview);refreshPortrait();
    root.addView(Ui.text(this,subject.optString("genre")+" · "+subject.optString("gender")+" · "+CodlingLife.temperament(subject),14,Ui.GOLD));
    root.addView(Ui.text(this,"Your barcode DNA shapes this companion's features, colors and portrait. Painting changes the artwork; their identity and life stay with them.",14,Ui.MUTED));
    status=Ui.text(this,"Paint on this phone with a connected artist, or choose a picture you already have.",14,Ui.ACCENT);root.addView(status);
    busy=new ProgressBar(this);busy.setVisibility(View.GONE);root.addView(busy);
    paintButton=Ui.button(this,"Paint this Codling",this::paint);root.addView(paintButton);
    root.addView(Ui.button(this,"Stop waiting",()->{PortraitJobs.Job j=PortraitJobs.find(subject);if(j!=null)j.cancel();}));
    root.addView(Ui.button(this,"Use a portrait picture",()->{
      Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
      startActivityForResult(pick,IMPORT_PORTRAIT);
    }));
    root.addView(Ui.button(this,"Phone artist setup",()->setup.setVisibility(setup.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE)));
    setup=Ui.column(this);setup.setVisibility(prefs().getString("portraitToken","").isEmpty()?View.VISIBLE:View.GONE);root.addView(setup);buildSetup();
    outer.addView(Ui.button(this,"Return to your Codling",this::finish));
    if(state==null&&getIntent().getBooleanExtra("auto",false)&&!prefs().getString("portraitToken","").isEmpty()
        &&PortraitJobs.find(subject)==null)paint();
  }
  private void refreshPortrait(){
    preview.removeAllViews();
    IllustratedSceneView art=new IllustratedSceneView(this,Collections.singletonList(subject),IllustratedPainter.Mode.SINGLE,null);
    art.setTag("studio-portrait");preview.addView(art,new LinearLayout.LayoutParams(-1,Ui.dp(this,360)));
  }
  private void paint(){
    try{PortraitJobs.start(this,subject);handled=null;busy.setVisibility(View.VISIBLE);paintButton.setEnabled(false);}
    catch(Exception e){status.setText(e.getMessage());setup.setVisibility(View.VISIBLE);}
  }
  private void buildSetup(){
    setup.addView(Ui.text(this,"Free on-phone painting",20,Ui.GOLD));
    setup.addView(Ui.text(this,"In Nightmare Mobile, choose an installed image model, then open Settings → Advanced → API and turn on Listen on the local network. Copy its token here. Kindred connects only to this same phone; no paid image service is used.",14,Ui.MUTED));
    setup.addView(Ui.button(this,"Open Nightmare Mobile",()->{
      Intent open=getPackageManager().getLaunchIntentForPackage("com.abrah.nightmare");
      if(open!=null)startActivity(open);else startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/AbrahamPaulJ/nightmare-mobile/releases")));
    }));
    EditText endpoint=Ui.field(this,PortraitGenerator.DEFAULT_BASE);endpoint.setSingleLine(true);endpoint.setText(prefs().getString("portraitBase",PortraitGenerator.DEFAULT_BASE));setup.addView(endpoint);
    EditText token=Ui.field(this,"Nightmare local API token");token.setSingleLine(true);token.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);token.setText(prefs().getString("portraitToken",""));token.setSaveEnabled(false);setup.addView(token);
    EditText model=Ui.field(this,"Installed model name (blank uses Nightmare's selected model)");model.setSingleLine(true);model.setText(prefs().getString("portraitModel",""));setup.addView(model);
    Switch automatic=new Switch(this);automatic.setText("Automatically paint newly scanned Codlings");automatic.setTextColor(Ui.INK);automatic.setMinHeight(Ui.dp(this,48));automatic.setChecked(prefs().getBoolean("autoPortrait",true));setup.addView(automatic);
    setup.addView(Ui.button(this,"Save and check phone artist",()->{
      try{
        String base=endpoint.getText().toString().trim(),key=token.getText().toString().trim(),modelName=model.getText().toString().trim();
        PortraitGenerator.validate(base,"/sdapi/v1/sd-models");
        if(key.isEmpty()||key.contains("\n")||key.contains("\r"))throw new IllegalArgumentException("Copy the local API token from Nightmare first.");
        if(!prefs().edit().putString("portraitBase",base).putString("portraitToken",key).putString("portraitModel",modelName).putBoolean("autoPortrait",automatic.isChecked()).commit())throw new IOException("Setup could not be saved");
        status.setText("Checking the phone artist…");
        io.execute(()->{
          try{JSONArray models=new PortraitGenerator().models(base,key);StringBuilder names=new StringBuilder();
            for(int i=0;i<models.length();i++){if(i>0)names.append(", ");names.append(models.optJSONObject(i).optString("title"));}
            runOnUiThread(()->status.setText(models.length()==0?"No image model is installed in Nightmare yet.":"Phone artist connected. Installed models: "+names));
          }catch(Exception e){runOnUiThread(()->status.setText("The phone artist could not be reached. Check its API switch, current token and installed image model."));}
        });
      }catch(Exception e){status.setText(e.getMessage());}
    }));
    setup.addView(Ui.text(this,"Choose a model suitable for detailed character art in Nightmare. Quality and render time depend on that model and your phone. No internet inference, subscription or API credits are needed by this connection.",12,Ui.MUTED));
  }
  @Override protected void onActivityResult(int request,int result,Intent data){
    super.onActivityResult(request,result,data);if(request!=IMPORT_PORTRAIT||result!=RESULT_OK||data==null||data.getData()==null)return;
    Uri uri=data.getData();status.setText("Saving your portrait…");
    io.execute(()->{
      try{Bitmap image=ImageTools.read(this,uri,1536);ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        image.compress(Bitmap.CompressFormat.PNG,100,bytes);image.recycle();
        PortraitStore.save(this,subject,bytes.toByteArray(),"user-imported","Selected through the Android image picker");
        runOnUiThread(()->{refreshPortrait();setResult(RESULT_OK);status.setText("Your portrait is saved. Your Codling's history is unchanged.");});
      }catch(Exception e){runOnUiThread(()->status.setText("That portrait could not be saved. Existing artwork is safe."));}
    });
  }
  @Override protected void onResume(){super.onResume();active=true;clock.post(poll);}
  @Override protected void onPause(){active=false;clock.removeCallbacks(poll);super.onPause();}
  @Override protected void onDestroy(){clock.removeCallbacksAndMessages(null);io.shutdown();super.onDestroy();}
}
