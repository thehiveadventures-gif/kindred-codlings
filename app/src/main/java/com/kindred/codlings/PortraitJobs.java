package com.kindred.codlings;

import android.content.Context;
import java.util.concurrent.*;
import org.json.JSONObject;

/** One local render at a time; rotation never resubmits or loses a job's original identity. */
public final class PortraitJobs {
  private static final ExecutorService executor=Executors.newSingleThreadExecutor();
  private static Job current;
  private PortraitJobs() {}
  public static final class Job {
    public final String key;
    private final PortraitGenerator generator=new PortraitGenerator();
    public volatile boolean done,success;
    public volatile String message="The phone artist is painting. You can stop waiting; your existing portrait stays safe.";
    private Job(String key){this.key=key;}
    public synchronized void cancel(){generator.cancel();message="Stopped waiting. Your Codling and previous portrait are safe.";}
  }
  public static synchronized Job find(JSONObject c){return current!=null&&current.key.equals(PortraitStore.key(c))?current:null;}
  public static synchronized Job start(Context context,JSONObject subject) throws Exception {
    if(current!=null&&!current.done){if(current.key.equals(PortraitStore.key(subject)))return current;throw new IllegalStateException("The artist is finishing another Codling. Please wait or stop that request first.");}
    Context app=context.getApplicationContext();JSONObject c=new JSONObject(subject.toString());
    android.content.SharedPreferences prefs=app.getSharedPreferences("settings",Context.MODE_PRIVATE);
    String token=prefs.getString("portraitToken","");
    if(token.trim().isEmpty())throw new IllegalStateException("Connect the phone artist in Portrait setup first.");
    Job job=new Job(PortraitStore.key(c));current=job;
    String base=prefs.getString("portraitBase",PortraitGenerator.DEFAULT_BASE),model=prefs.getString("portraitModel","");
    executor.execute(()->{
      try{
        PortraitGenerator.Result result=job.generator.generate(base,token,model,new CodlingArtBrief(c));
        synchronized(job){
          if(job.generator.cancelled())throw new java.io.InterruptedIOException("Portrait request stopped");
          PortraitStore.save(app,c,result.png,"nightmare-local-a1111",result.info);
          job.success=true;job.message="Your new portrait is saved on this phone.";
        }
      }catch(Exception e){job.message=job.generator.cancelled()?"Stopped waiting. Your previous portrait is safe.":
          e.getMessage()==null?"The phone artist is unavailable. Your Codling is safe.":e.getMessage();}
      finally{job.done=true;}
    });
    return job;
  }
}
