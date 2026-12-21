package org.nuentoter.forest;

import android.graphics.*;
import static org.nuentoter.forest.InkBrush.*;

/**
 * A poseable cephalopod drawn as pigment washes with carved contours.
 * Each arm is a tapered ribbon, not a stroked stick. Attachment, curvature,
 * suction cups, mantle anatomy, eyes and skin markings respond to saved genes.
 */
final class InkCreature {
    private static final int SAMPLES=32;
    private final InkBrush b=new InkBrush();
    private final Path silhouette=new Path(), detail=new Path(), mantle=new Path();
    private final float[] px=new float[SAMPLES+1],py=new float[SAMPLES+1],
            nx=new float[SAMPLES+1],ny=new float[SAMPLES+1],
            radius=new float[SAMPLES+1];
    private final float[] fleckX=new float[250],fleckY=new float[250],fleckR=new float[250];
    private final int ink=0xff392e2b;
    InkCreature() {
        java.util.Random r=new java.util.Random(1483);
        for(int i=0;i<fleckX.length;i++){
            fleckX[i]=r.nextFloat()*104-52; fleckY[i]=r.nextFloat()*112-68;
            fleckR[i]=.28f+r.nextFloat()*.8f;
        }
    }
    void draw(Canvas c,MainActivity a,float x,float y,float t,float vx,float vy){
        float s=(.70f+.30f*a.size())*1.08f;
        float swim=Math.min(1,(float)Math.hypot(vx,vy)/85);
        float speed=a.sleeping?.65f:1.6f+swim*2.4f;
        float pulse=sin(t*speed)*(.65f+swim*1.0f);
        int pigment=a.tint(0xffbe694b);
        if(a.mutations>0) pigment=mix(pigment,a.geneColor,.48f);
        pigment=mix(pigment,0xffdca278,.16f);
        int light=mix(pigment,0xfff1d1a0,.59f);
        int shade=mix(pigment,0xff513b43,.47f);
        float tilt=Math.max(-17,Math.min(17,vx*.12f));
        c.save();c.translate(x,y+sin(t*1.8f)*1.5f);
        c.rotate(tilt);c.scale(s*a.bodyWidth,s);
        if((a.adaptations&1)!=0){
            for(int i=3;i>=0;i--)b.oval(c,0,-1,57+i*7,67+i*7,alpha(0xffb7e9d4,9+i*3));
        }
        int n=Math.max(6,Math.min(12,a.arms));
        // Far-side arms first; near-side arms overlap their roots.
        for(int i=0;i<n;i+=2) arm(c,i,n,t,speed,swim,vx,vy,a.armLength,pulse,pigment,light,shade,false,a.sleeping);
        for(int i=1;i<n;i+=2) arm(c,i,n,t,speed,swim,vx,vy,a.armLength,pulse,pigment,light,shade,true,a.sleeping);
        // Organic hood, neck and eye ridge; small asymmetry resembles a carved print.
        mantle.reset();
        mantle.moveTo(-26,16);
        mantle.cubicTo(-41,5,-47,-12,-42,-34-pulse);
        mantle.cubicTo(-38,-56-pulse,-22,-69-pulse,5,-63-pulse);
        mantle.cubicTo(31,-61-pulse,46,-45-pulse,43,-23);
        mantle.cubicTo(45,-4,33,10,24,20);
        mantle.cubicTo(12,27,-9,28,-26,16);mantle.close();
        b.color(pigment);
        b.p.setShader(new LinearGradient(-36,-55,32,27,new int[]{light,pigment,shade},new float[]{0,.47f,1},Shader.TileMode.CLAMP));
        c.drawPath(mantle,b.p);b.p.setShader(null);
        c.save();c.clipPath(mantle);
        // Soft block-print color separations and engraved crescent hatching.
        detail.reset();detail.moveTo(-57,-19);
        detail.cubicTo(-35,1,-15,0,-6,21);detail.cubicTo(15,31,48,13,53,-13);
        detail.lineTo(60,40);detail.lineTo(-55,40);detail.close();
        b.fill(c,detail,alpha(shade,99));
        for(int i=0;i<28;i++){
            float q=i/27f, hx=-38+q*74, hy=-50+17*abs(q-.44f)*2;
            detail.reset();detail.moveTo(hx,hy);
            detail.quadTo(hx-5,hy+8,hx-3+sin(i*2.2f)*2,hy+12+(i%4)*1.8f);
            b.stroke(c,detail,.48f+(i%4)*.12f,alpha(ink,55+i%4*18));
        }
        for(int i=0;i<fleckX.length;i++){
            float xx=fleckX[i], yy=fleckY[i];
            b.oval(c,xx,yy-pulse*.3f,fleckR[i],fleckR[i]*.62f,
                    i%5==0?alpha(PAPER,80):alpha(ink,18+i%4*11));
        }
        // Printed skin markings evolve without replacing the underlying drawing.
        for(int i=0;i<(a.pattern==0?0:12);i++){
            float mx=sin(i*2.399f)*((i%3)*6+10),my=-43+(i*19%56);
            if(a.pattern==1){b.ring(c,mx,my,3.9f,2.8f,.9f,alpha(light,180));b.oval(c,mx,my,1.2f,1,alpha(ink,160));}
            if(a.pattern==2){detail.reset();detail.moveTo(mx-4,my-2);detail.quadTo(mx,my+5,mx+5,my-2);b.stroke(c,detail,1.4f,alpha(light,180));}
            if(a.pattern==3){b.oval(c,mx,my,4,2.5f,alpha(ink,95));b.oval(c,mx-1,my-1,1.5f,1.1f,alpha(light,220));}
        }
        c.restore();
        b.stroke(c,mantle,1.65f,ink);
        // Uneven internal brush edge and mantle fold.
        detail.reset();detail.moveTo(-36,-30);detail.cubicTo(-30,-55,-7,-63,14,-57);
        b.stroke(c,detail,.85f,alpha(PAPER,210));
        detail.reset();detail.moveTo(-29,13);detail.cubicTo(-10,23,11,23,29,10);
        b.stroke(c,detail,1.25f,alpha(ink,165));
        // Expressive eyes on raised eye ridges, with horizontal cephalopod pupils.
        boolean blink=a.sleeping||t%5.6f>5.43f;
        float eyeLook=Math.max(-2.2f,Math.min(2.2f,vx*.027f));
        eye(c,-24,-5,0.96f,blink,eyeLook,pigment,light);
        eye(c,24,-7,1.04f,blink,eyeLook,pigment,light);
        for(int i=0;i<a.extraEyes;i++) eye(c,(i-(a.extraEyes-1)*.5f)*16,-31+(i%2)*5,.56f,blink,eyeLook,pigment,light);
        detail.reset();detail.moveTo(-6,15);
        detail.quadTo(0,a.health<35||a.hunger<30?11:20,7,14);
        b.stroke(c,detail,1.15f,ink);
        c.restore();
    }
    private static float abs(float x){return Math.abs(x);}
    private void eye(Canvas c,float x,float y,float s,boolean blink,float look,int pigment,int light){
        c.save();c.translate(x,y);c.scale(s,s);
        b.oval(c,0,0,12.2f,9.3f,ink);
        b.oval(c,0,-1,10.9f,8.5f,mix(pigment,0xff60423b,.22f));
        if(!blink){
            b.oval(c,0,0,8.8f,6.2f,0xffecd6a1);
            b.oval(c,look,0,5.0f,4.2f,0xffa78253);
            b.oval(c,look,.05f,6.3f,2.35f,0xff222d2d);
            b.oval(c,look-2.5f,-2.0f,1.6f,.85f,0xfffaf2d5);
        }else{
            detail.reset();detail.moveTo(-8,0);detail.quadTo(0,4,8,-1);
            b.stroke(c,detail,1.8f,ink);
        }
        detail.reset();detail.moveTo(-9,-3);detail.quadTo(-3,-11,8,-5);
        b.stroke(c,detail,1.5f,light);
        c.restore();
    }
    private void arm(Canvas c,int i,int n,float t,float speed,float swim,float vx,float vy,float length,float pulse,
                     int pigment,int light,int shade,boolean front,boolean sleep){
        float a=(i/(float)(n-1)-.5f)*2;
        float phase=t*speed+i*.93f;
        float spread=sleep?.77f:1;
        float rootX=a*(front?29:25),rootY=12+4*cos(a*1.6f);
        float reach=(65+8*sin(i*4.1f))*length;
        float endX=(a*reach*spread+sin(phase)*10)-vx*.16f;
        float endY=(44+25*(1-abs(a))+8*cos(phase))*length-vy*.16f;
        float curl=sin(phase*.67f+i*1.5f)*(14+swim*11)*length;
        float turn=a==0?(i%2==0?1:-1):Math.signum(a);
        for(int k=0;k<=SAMPLES;k++){
            float u=k/(float)SAMPLES;
            // Four smooth waves incorporated into a cubic backbone, with a curved tip.
            float v=1-u;
            float c1x=rootX+a*36-vx*.07f,c1y=31+pulse*2;
            float c2x=endX+turn*17+curl,c2y=endY+14;
            px[k]=v*v*v*rootX+3*v*v*u*c1x+3*v*u*u*c2x+u*u*u*endX
                    +sin(u*5.1f-phase)*7*u*(1-u)*3;
            py[k]=v*v*v*rootY+3*v*v*u*c1y+3*v*u*u*c2y+u*u*u*endY
                    +sin(u*7.2f-phase)*4*u;
            radius[k]=(.58f+(front?8.2f:7f)*(float)Math.pow(1-u,.85))*(1+.055f*sin(i*5+u*21));
        }
        for(int k=0;k<=SAMPLES;k++){
            int j=Math.max(0,k-1),l=Math.min(SAMPLES,k+1);
            float dx=px[l]-px[j],dy=py[l]-py[j];
            float len=(float)Math.hypot(dx,dy);if(len<.001f)len=1;
            nx[k]=-dy/len;ny[k]=dx/len;
        }
        silhouette.reset();
        for(int k=0;k<=SAMPLES;k++){
            float xx=px[k]+nx[k]*radius[k], yy=py[k]+ny[k]*radius[k];
            if(k==0)silhouette.moveTo(xx,yy);else silhouette.lineTo(xx,yy);
        }
        for(int k=SAMPLES;k>=0;k--)silhouette.lineTo(px[k]-nx[k]*radius[k],py[k]-ny[k]*radius[k]);
        silhouette.close();
        b.fill(c,silhouette,front?pigment:mix(pigment,shade,.39f));
        // Underside ribbon, carved highlight and outer ink edge.
        detail.reset();
        for(int k=0;k<=SAMPLES;k++){
            float xx=px[k]+nx[k]*radius[k]*.84f,yy=py[k]+ny[k]*radius[k]*.84f;
            if(k==0)detail.moveTo(xx,yy);else detail.lineTo(xx,yy);
        }
        for(int k=SAMPLES;k>=0;k--)detail.lineTo(px[k]+nx[k]*radius[k]*.08f,py[k]+ny[k]*radius[k]*.08f);
        detail.close();b.fill(c,detail,front?light:mix(light,shade,.36f));
        b.stroke(c,silhouette,front?1.3f:1.02f,ink);
        for(int k=5;k<SAMPLES-3;k+=3){
            float r=radius[k]*.44f;
            float xx=px[k]+nx[k]*radius[k]*.49f,yy=py[k]+ny[k]*radius[k]*.49f;
            c.save();c.translate(xx,yy);
            c.rotate((float)Math.toDegrees(Math.atan2(ny[k],nx[k])));
            b.oval(c,0,0,r*1.06f,r*.86f,ink);
            b.oval(c,0,0,r*.82f,r*.64f,front?0xffe9c59a:mix(light,shade,.3f));
            b.oval(c,0,0,r*.41f,r*.27f,shade);
            c.restore();
        }
        for(int k=3;k<SAMPLES-2;k+=2){
            float rr=radius[k];
            b.line(c,px[k]-nx[k]*rr*.89f,py[k]-ny[k]*rr*.89f,
                    px[k]-nx[k]*rr*.46f,py[k]-ny[k]*rr*.46f,.45f,alpha(ink,125));
        }
    }
}
