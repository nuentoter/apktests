package org.nuentoter.forest;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import java.util.*;
public class MainActivity extends Activity {
 Aquarium aquarium;
 @Override public void onCreate(Bundle b){super.onCreate(b);aquarium=new Aquarium();setContentView(aquarium);}
 @Override protected void onResume(){super.onResume();if(aquarium!=null){aquarium.active=true;aquarium.invalidate();}}
 @Override protected void onPause(){aquarium.active=false;super.onPause();}
 class Aquarium extends View {
 final Paint p=new Paint(3); final Paint pixel=new Paint(); final Bitmap background=Bitmap.createBitmap(320,480,Bitmap.Config.ARGB_8888); final Canvas bg=new Canvas(background); final Random rng=new Random(77);
 boolean active=true; float targetX=160,targetY=240,x=160,y=240; long start=android.os.SystemClock.uptimeMillis(), touched=0;
 Aquarium(){super(MainActivity.this);setContentDescription("Octopus aquarium. Tap to invite your pet to swim.");makeBackground();}
 void color(int c){p.setColor(c);p.setShader(null);}
 void oval(Canvas c,float x,float y,float w,float h,int col){color(col);c.drawOval(x,y,x+w,y+h,p);}
 void line(Canvas c,float x,float y,float xx,float yy,float width,int col){color(col);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,xx,yy,p);}
 void makeBackground(){p.setShader(new LinearGradient(0,0,0,480,new int[]{0xff398f9e,0xff18546b,0xff102f48},null,Shader.TileMode.CLAMP));bg.drawRect(0,0,320,480,p);p.setShader(null);
 for(int i=0;i<12;i++){float xx=i*29-20;Path ray=new Path();ray.moveTo(xx,0);ray.lineTo(xx+12,0);ray.lineTo(xx+100,360);ray.lineTo(xx+48,360);ray.close();color(0x0cafffe7);bg.drawPath(ray,p);}
 for(int i=0;i<15;i++){int xx=rng.nextInt(340)-10,yy=310+rng.nextInt(70);oval(bg,xx-30,yy,60,100,0xff244a56);}
 Path sand=new Path();sand.moveTo(0,392);for(int i=0;i<=320;i+=8)sand.lineTo(i,390+(float)Math.sin(i*.025)*12+(float)Math.cos(i*.07)*3);sand.lineTo(320,480);sand.lineTo(0,480);sand.close();color(0xffc1a17c);bg.drawPath(sand,p);
 for(int i=0;i<1400;i++){int xx=rng.nextInt(320),yy=407+rng.nextInt(73);oval(bg,xx,yy,1+rng.nextInt(3),1,i%3==0?0xff92775e:0xffd9bd92);}
 for(int i=0;i<10;i++){float xx=i<5?8+i*12:250+(i-5)*13;float yy=420+rng.nextInt(22);for(int j=0;j<4;j++){Path stem=new Path();stem.moveTo(xx,yy);stem.cubicTo(xx-25+j*9,yy-30,xx+20-j*8,yy-50,xx-8+j*5,yy-75-rng.nextInt(45));color(j%2==0?0xff397b68:0xff58a38a);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3+j%2);bg.drawPath(stem,p);p.setStyle(Paint.Style.FILL);}}
 oval(bg,215,389,94,58,0xff4b5960);oval(bg,224,397,75,42,0xff152d3b);oval(bg,218,389,64,12,0xff77827b);
 for(int i=0;i<22;i++){int xx=rng.nextInt(320),yy=423+rng.nextInt(45);oval(bg,xx,yy,9,4,0xff8c7869);oval(bg,xx,yy-2,7,3,0xffe0c6a0);}
 for(int i=0;i<7;i++){float xx=22+i*5,yy=432;line(bg,xx,yy,xx-5,yy-22-i%3*9,4,0xffc47776);line(bg,xx-3,yy-15,xx+5,yy-24,3,0xffe69a8a);}
 }
 void octopus(Canvas c,float t){c.save();c.translate(x,y);float pulse=(float)Math.sin(t*2);for(int i=0;i<8;i++){float a=(i-3.5f)*.48f;float bx=(i-3.5f)*7;float ex=(float)Math.sin(a)*62,ey=40+(float)Math.cos(a)*26;float wave=(float)Math.sin(t*3+i)*9;Path arm=new Path();arm.moveTo(bx,12);arm.cubicTo(bx*1.8f,37,ex-wave,ey-20,ex+wave,ey);color(i%2==0?0xff98558e:0xffb66c9e);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(13);p.setStrokeCap(Paint.Cap.ROUND);c.drawPath(arm,p);p.setStrokeWidth(8);p.setColor(0xffd28db2);c.drawPath(arm,p);p.setStyle(Paint.Style.FILL);PathMeasure pm=new PathMeasure(arm,false);float[] pos=new float[2];for(float d=18;d<pm.getLength()-3;d+=9){pm.getPosTan(d,pos,null);oval(c,pos[0]-2,pos[1]-1,4,3,0xfff4c3c7);}}
 p.setShader(new RadialGradient(-13,-20,65,new int[]{0xfff2b8cb,0xffc77da9,0xff85477f},null,Shader.TileMode.CLAMP));c.drawOval(-43,-55-pulse,43,31,p);p.setShader(null);
 oval(c,-29,-43,19,8,0x66fff1e5);for(int i=0;i<12;i++){float xx=(i*29%65)-32,yy=-35+i*11%45;oval(c,xx,yy,3,2,0x66f7c6d7);}
 boolean blink=t%4.8f>4.62f;for(int side:new int[]{-1,1}){float xx=side*19;oval(c,xx-10,-11,20,blink?3:23,0xff59334f);if(!blink){oval(c,xx-7,-9,14,17,0xffffebd5);oval(c,xx-3,-6,8,12,0xff25243a);oval(c,xx-2,-5,3,4,0xffffffff);}oval(c,xx-10,14,13,5,0x88ef819e);}
 color(0xff713e62);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);c.drawArc(-7,8,7,19,0,180,false,p);p.setStyle(Paint.Style.FILL);c.restore();}
 @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);canvas.drawColor(0xff102f48);float scale=Math.min(getWidth()/320f,getHeight()/480f);canvas.save();canvas.translate((getWidth()-320*scale)/2,(getHeight()-480*scale)/2);canvas.scale(scale,scale);canvas.drawBitmap(background,0,0,pixel);long now=android.os.SystemClock.uptimeMillis();float t=(now-start)/1000f;if(now-touched>8000){targetX=160+(float)Math.sin(t*.24)*65;targetY=235+(float)Math.cos(t*.35)*42;}x+=(targetX-x)*.035f;y+=(targetY-y)*.035f;
 for(int i=0;i<22;i++){float bx=(i*71)%320+(float)Math.sin(t+i)*4,by=470-(t*(9+i%5)+i*47)%470;color(0x66c5f5ef);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);canvas.drawCircle(bx,by,2+i%4,p);p.setStyle(Paint.Style.FILL);}
 octopus(canvas,t);color(0xffe2f3e9);p.setTypeface(Typeface.create("sans-serif-light",Typeface.NORMAL));p.setTextSize(24);canvas.drawText("Octopus",18,34,p);p.setTextSize(11);canvas.drawText("A little life beneath the waves  •  v0.1",18,51,p);canvas.drawText("Tap the water to swim",18,466,p);canvas.restore();if(active)postInvalidateDelayed(33);}
 @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==MotionEvent.ACTION_DOWN){float s=Math.min(getWidth()/320f,getHeight()/480f);targetX=Math.max(65,Math.min(255,(e.getX()-(getWidth()-320*s)/2)/s));targetY=Math.max(110,Math.min(335,(e.getY()-(getHeight()-480*s)/2)/s));touched=android.os.SystemClock.uptimeMillis();performClick();return true;}return true;}
 @Override public boolean performClick(){super.performClick();return true;}
 }
}