package org.nuentoter.forest;

import android.content.Context;
import android.graphics.*;
import static org.nuentoter.forest.InkBrush.*;

/** Five continuous painted scrolls, with live ink silhouettes and found objects. */
final class InkScene {
    static final float SURFACE=-640, FLOOR=480;
    private final InkBrush b=new InkBrush();
    private final Path shape=new Path(),d=new Path();
    private final Paint photo=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Rect src=new Rect();
    private final RectF frame=new RectF(0,SURFACE,320,FLOOR);
    private final Bitmap atlas;
    private final Shader[] fallback=new Shader[5];
    private final int[] water={0xff456f73,0xff417c78,0xff476477,0xff244653,0xff31595c};
    private final float[] driftX=new float[56],driftY=new float[56],driftR=new float[56];
    InkScene(Context context){
        Bitmap image=null;
        try(java.io.InputStream in=context.getAssets().open("ink/ocean-atlas.jpg")){
            BitmapFactory.Options opts=new BitmapFactory.Options();
            opts.inPreferredConfig=Bitmap.Config.ARGB_8888;
            image=BitmapFactory.decodeStream(in,null,opts);
        }catch(java.io.IOException ignored){}
        atlas=image;
        for(int i=0;i<5;i++)fallback[i]=new LinearGradient(0,SURFACE,0,FLOOR,
                new int[]{0xffc3c4a5,water[i],mix(water[i],INK,.7f),0xffc6ac83},
                new float[]{0,.19f,.78f,1},Shader.TileMode.CLAMP);
        java.util.Random rand=new java.util.Random(9105);
        for(int i=0;i<driftX.length;i++){
            driftX[i]=rand.nextFloat()*320; driftY[i]=rand.nextFloat()*1120;driftR[i]=.3f+rand.nextFloat()*1.25f;
        }
    }
    private static float wrap(float x,float max){float m=x%max;return m<0?m+max:m;}
    void background(Canvas c,int loc,float t,float camera,float viewH){
        loc=Math.max(0,Math.min(4,loc));
        if(atlas!=null){
            // Remove the fine divider lines in the artist's atlas, not the painted margins.
            int w=atlas.getWidth(),h=atlas.getHeight();
            int left=Math.round(w*loc/5f)+2,right=Math.round(w*(loc+1)/5f)-2;
            src.set(left,0,right,h);
            c.drawBitmap(atlas,src,frame,photo);
        }else{
            b.color(water[loc]);b.p.setShader(fallback[loc]);c.drawRect(frame,b.p);b.p.setShader(null);
            for(int i=0;i<42;i++){
                float y=SURFACE+i*26;
                d.reset();d.moveTo(0,y);d.cubicTo(85,y-15,200,y+16,320,y-10);
                b.stroke(c,d,.75f,alpha(PAPER,18));
            }
        }
        // Translucent currents follow the entire world's vertical coordinate.
        for(int i=0;i<driftX.length;i++){
            float y=SURFACE+wrap(driftY[i]-t*(1.8f+i%5*.57f),1120);
            if(y<camera-10||y>camera+viewH+10)continue;
            float x=wrap(driftX[i]+sin(t*.35f+i)*4,320);
            b.oval(c,x,y,driftR[i],driftR[i]*.61f,alpha(PAPER,30+i%4*10));
        }
        for(int i=0;i<12;i++){
            float y=SURFACE+wrap(i*113-t*(8+i%3),1120);
            if(y<camera-8||y>camera+viewH+8)continue;
            float x=(i*71)%301+9+sin(t*.9f+i)*3;
            bubble(c,x,y,1.8f+i%3*.7f,false);
        }
        for(int school=0;school<4;school++){
            float sy=SURFACE+150+school*225+sin(t*.24f+school)*13;
            if(sy<camera-32||sy>camera+viewH+32)continue;
            float dir=school%2==0?1:-1;
            float base=wrap(t*(7+school*2)*dir+school*153,410)-45;
            for(int i=0;i<5;i++){
                float x=base+dir*(i*-12),y=sy+(i%3-1)*5+sin(t*1.7f+i)*2;
                fish(c,x,y,dir*.48f,t+i*.2f,alpha(0xff314e51,150),alpha(0xffb9c1a5,145));
            }
        }
        if(camera<SURFACE+90){
            for(int i=0;i<5;i++){
                float y=SURFACE+22+i*9;
                d.reset();d.moveTo(-8,y);
                for(int k=0;k<8;k++){
                    float x=k*43;
                    d.quadTo(x+13,y-8+sin(t*1.1f+k+i)*5,x+43,y+sin(t+i+k)*2);
                }
                b.stroke(c,d,i%2==0?1.4f:.7f,alpha(PAPER,60+i*9));
            }
        }
    }
    void foreground(Canvas c,int loc,int decor,float t,float camera,float viewH){
        if(camera+viewH<340)return;
        int seaweed=loc==3?0xff244d50:loc==1?0xff547c64:0xff5c6850;
        for(int i=0;i<5;i++){
            float x=i<3?5+i*11:292+(i-3)*12;
            kelp(c,x,482,52+i%3*14,t*.9f+i*1.4f,seaweed);
        }
        if(loc==0&&decor!=0){
            for(int i=0;i<4;i++){
                float x=98+i*44,y=438+i%2*12;
                if(decor==1)crystal(c,x,y,9+i%3*2,t+i,false);
                else shell(c,x,y,0.85f+i%2*.2f);
            }
        }
    }
    private void kelp(Canvas c,float x,float y,float h,float phase,int color){
        float sway=sin(phase)*8,xx=x+sway;
        shape.reset();shape.moveTo(x-2,y);
        shape.cubicTo(x-9,y-h*.32f,xx-9,y-h*.61f,xx,y-h);
        shape.cubicTo(xx+11,y-h*.62f,x+7,y-h*.28f,x+2,y);
        shape.close();b.fill(c,shape,alpha(color,210));b.stroke(c,shape,.7f,alpha(INK,190));
        d.reset();d.moveTo(x,y);d.cubicTo(x-2,y-h*.4f,xx-1,y-h*.75f,xx,y-h+2);
        b.stroke(c,d,.58f,alpha(PAPER,110));
        for(int i=0;i<5;i++){
            float u=(i+1)/7f, yy=y-h*u,mid=x+sway*u;
            b.line(c,mid,yy,mid+(i%2==0?-5:5),yy-7,.45f,alpha(INK,128));
        }
    }
    void fish(Canvas c,float x,float y,float scale,float t,int body,int fins){
        c.save();c.translate(x,y);c.scale(scale,Math.abs(scale));
        shape.reset();shape.moveTo(-13,0);shape.cubicTo(-4,-8,8,-7,14,0);
        shape.cubicTo(6,7,-4,7,-13,0);shape.close();
        b.fill(c,shape,body);b.stroke(c,shape,.85f,alpha(INK,170));
        float f=sin(t*4)*3;
        d.reset();d.moveTo(-11,0);d.lineTo(-21,-7+f);d.quadTo(-19,0,-21,7+f);d.close();
        b.fill(c,d,fins);b.stroke(c,d,.65f,alpha(INK,165));
        d.reset();d.moveTo(-3,-5);d.quadTo(1,-12,6,-5);b.fill(c,d,fins);
        b.oval(c,8,-1.8f,1.3f,1.4f,alpha(INK,222));
        for(int j=0;j<3;j++)b.line(c,-5+j*3,-3,-6+j*3,3,.55f,alpha(PAPER,120));
        c.restore();
    }
    void bubble(Canvas c,float x,float y,float r,boolean toy){
        if(toy)b.oval(c,x,y,r,r,alpha(0xffd6e7cb,75));
        b.ring(c,x,y,r,r,.65f,alpha(PAPER,toy?235:115));
        b.oval(c,x-r*.32f,y-r*.36f,r*.28f,r*.16f,alpha(PAPER,toy?250:130));
    }
    void shell(Canvas c,float x,float y,float scale){
        c.save();c.translate(x,y);c.scale(scale,scale);
        shape.reset();shape.moveTo(-8,6);shape.cubicTo(-21,-3,-14,-14,-3,-13);
        shape.cubicTo(11,-15,17,-6,9,3);shape.quadTo(5,9,-8,6);shape.close();
        b.fill(c,shape,0xffe6c5a0);b.stroke(c,shape,1.25f,INK);
        d.reset();d.moveTo(-6,4);d.cubicTo(10,7,15,-8,1,-10);
        d.cubicTo(-10,-11,-10,2,0,1);d.cubicTo(5,0,4,-6,-1,-5);
        b.stroke(c,d,.95f,0xff945b47);
        for(int i=0;i<7;i++){
            float a=3.1f+i*.43f;
            b.line(c,cos(a)*12,sin(a)*10-2,cos(a)*8,sin(a)*7-2,.62f,alpha(INK,110));
        }
        c.restore();
    }
    void crystal(Canvas c,float x,float y,float r,float t,boolean alien){
        c.save();c.translate(x,y);
        if(alien){
            for(int i=4;i>0;i--)b.oval(c,0,0,r+4*i,r+4*i,alpha(0xffb4ead2,8+i*4+(int)(4*sin(t*2))));
            b.ring(c,0,0,r+5+sin(t*2)*2,r+5+sin(t*2)*2,.65f,alpha(0xffd6f5d4,162));
        }
        c.rotate(alien?sin(t*1.6f)*9:0);
        shape.reset();shape.moveTo(0,-r*1.55f);shape.lineTo(r*.82f,-r*.48f);
        shape.lineTo(r*.64f,r*.64f);shape.lineTo(0,r);shape.lineTo(-r*.84f,r*.30f);shape.lineTo(-r*.65f,-r*.67f);shape.close();
        b.fill(c,shape,0xff5f9e91);b.stroke(c,shape,1.15f,INK);
        d.reset();d.moveTo(0,-r*1.55f);d.lineTo(-r*.16f,-r*.33f);d.lineTo(-r*.84f,r*.30f);d.lineTo(-r*.65f,-r*.67f);d.close();
        b.fill(c,d,0xffcde2b8);
        d.reset();d.moveTo(0,-r*1.55f);d.lineTo(r*.82f,-r*.48f);d.lineTo(-r*.16f,-r*.33f);d.lineTo(0,r);d.lineTo(-r*.84f,r*.30f);
        b.stroke(c,d,.76f,INK);
        b.line(c,-r*.52f,-r*.55f,-r*.24f,-r*.93f,1.1f,PAPER);
        c.restore();
    }
    void toy(Canvas c,int toy,float x,float y,float t){
        if(toy==0)bubble(c,x,y,10.5f,true);
        else{
            b.oval(c,x,y,10,10,0xffb76848);b.ring(c,x,y,10,10,1.1f,INK);
            c.save();c.translate(x,y);c.rotate(t*30);
            d.reset();d.moveTo(-8,-4);d.quadTo(0,4,8,-4);d.moveTo(-8,4);d.quadTo(0,12,8,4);
            b.stroke(c,d,1.4f,PAPER);c.restore();
        }
    }
    void shrimp(Canvas c,float x,float y,float t){
        c.save();c.translate(x,y);c.rotate(sin(t*3)*12);
        shape.reset();shape.moveTo(-9,-3);shape.cubicTo(4,-9,11,0,5,6);shape.quadTo(-3,7,-3,2);
        shape.quadTo(1,4,2,0);shape.quadTo(-2,-3,-9,0);shape.close();
        b.fill(c,shape,0xffdb9974);b.stroke(c,shape,.9f,INK);
        for(int i=0;i<4;i++)b.line(c,-2+i*2,-5+i*.4f,-1+i*2,0,0.6f,0xff855340);
        b.oval(c,-6,-2,1,1,INK);b.line(c,-8,-3,-17,-7,.55f,PAPER);
        c.restore();
    }
    void encounter(Canvas c,int type,float x,float y,float t){
        c.save();c.translate(x,y+sin(t*1.7f)*3);
        b.ring(c,0,0,22+sin(t)*2,22+sin(t)*2,.7f,alpha(PAPER,140));
        if(type==1||type==6){
            shape.reset();shape.moveTo(-21,0);shape.quadTo(-10,-17,0,-8);shape.quadTo(13,-14,21,0);
            shape.quadTo(8,10,0,7);shape.quadTo(-10,8,-21,0);shape.close();
            b.fill(c,shape,0xffb1c6ac);b.stroke(c,shape,1.1f,INK);
            d.reset();d.moveTo(0,5);d.quadTo(-2,14,8,21);b.stroke(c,d,.9f,PAPER);
        }else if(type==2){fish(c,0,0,1,t,0xff8cac9f,0xffcde2b8);b.oval(c,13,-5,2.1f,2.1f,PAPER);}
        else if(type==3||type==4||type==7)crystal(c,0,0,11,t,true);
        else if(type==5){shell(c,0,0,1.15f);}
        else{
            shape.reset();shape.moveTo(-15,1);shape.cubicTo(-17,-16,17,-18,15,1);
            shape.quadTo(0,7,-15,1);shape.close();
            b.fill(c,shape,0xffb0c3b4);b.stroke(c,shape,1.1f,INK);
            for(int j=0;j<5;j++){
                d.reset();d.moveTo(-11+j*5,3);d.cubicTo(-15+j*5,10,-6+j*5+sin(t*3+j)*3,16,-12+j*5,22);
                b.stroke(c,d,.9f,alpha(PAPER,200));
            }
        }
        c.restore();
    }
}
