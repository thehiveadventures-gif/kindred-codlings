package com.kindred.codlings;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.view.MotionEvent;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/** Real OpenGL ES 2.0 procedural 3D creature. Drag to orbit; geometry derives from genome. */
public final class Codling3DView extends GLSurfaceView {
    private final CreatureRenderer renderer;
    private float previousX;
    public Codling3DView(Context context, String genome) { this(context, genome, false); }
    public Codling3DView(Context context, String genome, boolean biomeMode) {
        super(context);
        setEGLContextClientVersion(2);
        renderer = new CreatureRenderer(genome, biomeMode);
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        if(e.getActionMasked()==MotionEvent.ACTION_DOWN){previousX=e.getX();return true;}
        if(e.getActionMasked()==MotionEvent.ACTION_MOVE){
            float delta=e.getX()-previousX;
            previousX=e.getX();
            queueEvent(()->renderer.turn(delta*0.55f));
            return true;
        }
        return true;
    }
    private static final class CreatureRenderer implements Renderer {
        private final float[] projection=new float[16],view=new float[16],model=new float[16],mvp=new float[16],temp=new float[16];
        private final FloatBuffer vertices, normals;
        private final ShortBuffer indices;
        private final int count;
        private final float[] color=new float[4];
        private final CodlingAnatomy anatomy;
        private final String genome;
        private final boolean biomeMode;
        private final float[] partModel=new float[16],partTemp=new float[16],partMvp=new float[16];
        private final float[] eyeColor={0.95f,0.98f,1f,1f};
        private float angle=0;
        private int program,positionHandle,normalHandle,mvpHandle,colorHandle;
        private long started=System.nanoTime();
        CreatureRenderer(String genome, boolean biomeMode) {
            this.genome=genome;
            this.biomeMode=biomeMode;
            int rings=22, slices=32;
            float[] v=new float[(rings+1)*(slices+1)*3],n=new float[v.length];
            short[] idx=new short[rings*slices*6];
            anatomy=CodlingAnatomy.fromGenome(genome);
            float width=anatomy.width;
            float height=anatomy.height;
            int horns=anatomy.horns;
            for(int r=0;r<=rings;r++){
                float phi=(float)Math.PI*r/rings;
                for(int s=0;s<=slices;s++){
                    float theta=(float)(Math.PI*2*s/slices);
                    float nx=(float)(Math.sin(phi)*Math.cos(theta));
                    float ny=(float)Math.cos(phi);
                    float nz=(float)(Math.sin(phi)*Math.sin(theta));
                    int k=(r*(slices+1)+s)*3;
                    float spike=0f;
                    if(horns>0 && r>0 && r<6){
                        float center=(float)(Math.PI*2*(s%slices)/slices);
                        for(int h=0;h<horns;h++){
                            float target=(float)(2*Math.PI*(h+0.5)/horns);
                            float distance=Math.abs(center-target);
                            distance=Math.min(distance,(float)(Math.PI*2-distance));
                            spike=Math.max(spike,Math.max(0f,1f-distance*5f)*Math.max(0f,1f-r/6f)*0.48f);
                        }
                    }
                    float radial=anatomy.radialScale(ny);
                    v[k]=nx*(width*radial+spike);v[k+1]=ny*(height+spike);v[k+2]=nz*(width*radial+spike);
                    n[k]=nx;n[k+1]=ny;n[k+2]=nz;
                }
            }
            int offset=0;
            for(int r=0;r<rings;r++)for(int s=0;s<slices;s++){
                short a=(short)(r*(slices+1)+s),b=(short)(a+slices+1);
                idx[offset++]=a;idx[offset++]=b;idx[offset++]=(short)(a+1);
                idx[offset++]=(short)(a+1);idx[offset++]=b;idx[offset++]=(short)(b+1);
            }
            vertices=buffer(v);normals=buffer(n);
            indices=ByteBuffer.allocateDirect(idx.length*2).order(ByteOrder.nativeOrder()).asShortBuffer();
            indices.put(idx).position(0);count=idx.length;
            float[] hsv={Genome.trait(genome,1,360),0.5f+Genome.trait(genome,2,40)/100f,0.85f};
            int rgb=android.graphics.Color.HSVToColor(hsv);
            color[0]=android.graphics.Color.red(rgb)/255f;
            color[1]=android.graphics.Color.green(rgb)/255f;
            color[2]=android.graphics.Color.blue(rgb)/255f;color[3]=1;
        }
        private static FloatBuffer buffer(float[] values){
            FloatBuffer b=ByteBuffer.allocateDirect(values.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            b.put(values).position(0);return b;
        }
        void turn(float degrees){angle=(angle+degrees)%360f;}
        private static int shader(int type,String source){
            int id=GLES20.glCreateShader(type);GLES20.glShaderSource(id,source);GLES20.glCompileShader(id);
            int[] ok=new int[1];GLES20.glGetShaderiv(id,GLES20.GL_COMPILE_STATUS,ok,0);
            if(ok[0]==0)throw new IllegalStateException(GLES20.glGetShaderInfoLog(id));
            return id;
        }
        @Override public void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 gl,javax.microedition.khronos.egl.EGLConfig config){
            GLES20.glClearColor(0.11f,0.16f,0.22f,1);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            String vertex="attribute vec3 aPosition; attribute vec3 aNormal; uniform mat4 uMvp; varying float light; void main(){ gl_Position=uMvp*vec4(aPosition,1.0); light=0.35+0.65*max(dot(normalize(aNormal),normalize(vec3(0.5,0.8,1.0))),0.0); }";
            String fragment="precision mediump float; uniform vec4 uColor; varying float light; void main(){ gl_FragColor=vec4(uColor.rgb*light,uColor.a); }";
            int vs=shader(GLES20.GL_VERTEX_SHADER,vertex),fs=shader(GLES20.GL_FRAGMENT_SHADER,fragment);
            program=GLES20.glCreateProgram();GLES20.glAttachShader(program,vs);GLES20.glAttachShader(program,fs);GLES20.glLinkProgram(program);
            int[] ok=new int[1];GLES20.glGetProgramiv(program,GLES20.GL_LINK_STATUS,ok,0);
            if(ok[0]==0)throw new IllegalStateException(GLES20.glGetProgramInfoLog(program));
            GLES20.glDeleteShader(vs);GLES20.glDeleteShader(fs);
            positionHandle=GLES20.glGetAttribLocation(program,"aPosition");
            normalHandle=GLES20.glGetAttribLocation(program,"aNormal");
            mvpHandle=GLES20.glGetUniformLocation(program,"uMvp");
            colorHandle=GLES20.glGetUniformLocation(program,"uColor");
            started=System.nanoTime();
        }
        @Override public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 gl,int width,int height){
            GLES20.glViewport(0,0,width,height);
            Matrix.perspectiveM(projection,0,45f,Math.max(1,width)/(float)Math.max(1,height),0.1f,20f);
        }
        @Override public void onDrawFrame(javax.microedition.khronos.opengles.GL10 gl){
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
            float seconds=(System.nanoTime()-started)/1000000000f;
            Matrix.setLookAtM(view,0,0,0,4.1f,0,0,0,0,1,0);
            Matrix.setIdentityM(model,0);
            Matrix.translateM(model,0,biomeMode?CodlingMotion.wanderX(genome,seconds):0f,(float)Math.sin(seconds*2)*0.065f,0);
            Matrix.rotateM(model,0,angle+seconds*8,0,1,0);
            Matrix.multiplyMM(temp,0,view,0,model,0);
            Matrix.multiplyMM(mvp,0,projection,0,temp,0);
            GLES20.glUseProgram(program);
            vertices.position(0);normals.position(0);indices.position(0);
            GLES20.glEnableVertexAttribArray(positionHandle);
            GLES20.glEnableVertexAttribArray(normalHandle);
            GLES20.glVertexAttribPointer(positionHandle,3,GLES20.GL_FLOAT,false,0,vertices);
            GLES20.glVertexAttribPointer(normalHandle,3,GLES20.GL_FLOAT,false,0,normals);
            GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0);
            GLES20.glUniform4fv(colorHandle,1,color,0);
            GLES20.glDrawElements(GLES20.GL_TRIANGLES,count,GLES20.GL_UNSIGNED_SHORT,indices);
            // Separate 3D eye and appendage meshes share the existing indexed body topology.
            // Each gets its own transform and draw call, remaining attached during orbit and idle.
            int eyeCount=anatomy.eyes;
            for(int i=0;i<eyeCount;i++){
                float x=(i-(eyeCount-1)/2f)*0.29f;
                drawPart(x,anatomy.height*0.47f,anatomy.width*0.79f,
                         0.12f,0.12f,0.10f,eyeColor);
            }
            for(int i=0;i<anatomy.limbs;i++){
                float side=i%2==0?-1f:1f;
                boolean lower=i>=2;
                float y=lower?-anatomy.height*0.66f:-anatomy.height*0.12f;
                float x=side*anatomy.width*(lower?0.55f:0.94f);
                float step=biomeMode?CodlingMotion.footSwing(seconds,i):0f;
                drawPart(x,y+step,0f,0.19f,lower?0.35f:0.27f,0.19f,color);
            }
            GLES20.glDisableVertexAttribArray(positionHandle);
            GLES20.glDisableVertexAttribArray(normalHandle);
        }
        private void drawPart(float x,float y,float z,float sx,float sy,float sz,float[] tint){
            Matrix.setIdentityM(partModel,0);
            Matrix.translateM(partModel,0,x,y,z);
            Matrix.scaleM(partModel,0,sx,sy,sz);
            Matrix.multiplyMM(partTemp,0,model,0,partModel,0);
            Matrix.multiplyMM(partMvp,0,view,0,partTemp,0);
            Matrix.multiplyMM(partTemp,0,projection,0,partMvp,0);
            GLES20.glUniformMatrix4fv(mvpHandle,1,false,partTemp,0);
            GLES20.glUniform4fv(colorHandle,1,tint,0);
            GLES20.glDrawElements(GLES20.GL_TRIANGLES,count,GLES20.GL_UNSIGNED_SHORT,indices);
        }
    }
}
