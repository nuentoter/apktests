package org.nuentoter.forest;

import android.graphics.*;
import static org.nuentoter.forest.InkBrush.*;

/** Fixed parchment frame. Drawing and touch hit-testing use the same rectangles. */
final class InkInterface {
    static final float TOP=121, BOTTOM=119;
    static final int SOUND=0, BUBBLE=1, BALL=2, JOURNAL=3, TRAVEL=4, SEARCH=5,
            FEED=6, CLEAN=7, SLEEP=8, CARE=9;
    private static final int DARK=0xff233f40, SUB=0xff50635b, LINE=0xffa49879;
    private final InkBrush b=new InkBrush();
    private final Path icon=new Path();
    private final RectF[] buttons=new RectF[10];
    private final Bitmap paper;
    private final Typeface serif=Typeface.create("serif",Typeface.NORMAL);
    private final Typeface bold=Typeface.create("serif",Typeface.BOLD);
    private final Typeface sans=Typeface.create("sans-serif-medium",Typeface.NORMAL);
    InkInterface(){
        for(int i=0;i<buttons.length;i++)buttons[i]=new RectF();
        paper=Bitmap.createBitmap(320,128,Bitmap.Config.ARGB_8888);
        Canvas p=new Canvas(paper);p.drawColor(PAPER);
        java.util.Random rand=new java.util.Random(227);
        for(int i=0;i<2300;i++){
            float x=rand.nextFloat()*320,y=rand.nextFloat()*128;
            b.line(p,x,y,x+rand.nextFloat()*2.5f,y+.2f,.42f,
                    alpha(i%2==0?0xff9b815b:0xffffffff,16+rand.nextInt(24)));
        }
    }
    void layout(float h){
        float foot=h-BOTTOM;
        buttons[SOUND].set(256,6,312,49);
        for(int i=0;i<5;i++){
            float x=4+i*63;
            buttons[i+1].set(x,foot+29,x+60,foot+68);
        }
        for(int i=0;i<4;i++){
            float x=4+i*79;
            buttons[i+6].set(x,foot+73,x+75,foot+115);
        }
    }
    int hit(float x,float y){
        for(int i=0;i<buttons.length;i++)if(buttons[i].contains(x,y))return i;
        return -1;
    }
    void text(Canvas c,String txt,float x,float y,float size,int color,Typeface type,Paint.Align align){
        b.color(color);b.p.setTypeface(type);b.p.setTextSize(size);b.p.setTextAlign(align);
        c.drawText(txt,x,y,b.p);b.p.setTextAlign(Paint.Align.LEFT);
    }
    String fit(String value,float size,float width){
        b.p.setTypeface(sans);b.p.setTextSize(size);
        if(b.p.measureText(value)<=width)return value;
        int length=b.p.breakText(value,true,Math.max(0,width-b.p.measureText("…")),null);
        return value.substring(0,Math.max(0,length))+"…";
    }
    private void paper(Canvas c,float y,float h){
        b.color(PAPER);c.drawRect(0,y,320,y+h,b.p);
        c.save();c.clipRect(0,y,320,y+h);c.drawBitmap(paper,0,y,b.p);c.restore();
    }
    void draw(Canvas c,MainActivity a,float h,float depth,int pressed){
        layout(h);float foot=h-BOTTOM;
        paper(c,0,TOP);paper(c,foot,BOTTOM);
        b.line(c,0,TOP-1,320,TOP-1,2,DARK);
        b.line(c,0,foot+1,320,foot+1,2,DARK);
        b.line(c,5,TOP-4,315,TOP-4,.5f,LINE);
        b.line(c,5,foot+4,315,foot+4,.5f,LINE);
        // Small pigment seal, then title and status. No artwork or widgets obscure the water.
        b.box(c,9,10,26,33,RED);
        drawOctopusSeal(c,17.5f,21);
        text(c,"Octopus",32,30,24,DARK,bold,Paint.Align.LEFT);
        text(c,a.traits[a.personality]+"  ·  "+a.emotion(),10,46,10.3f,SUB,sans,Paint.Align.LEFT);
        button(c,SOUND,a.sound?"Sound":"Muted",pressed==SOUND,a.sound,false);
        stat(c,10,0,"Food",a.hunger);
        stat(c,88,1,"Water",a.clean);
        stat(c,166,2,"Energy",a.energy);
        stat(c,244,3,"Health",a.health);
        b.line(c,9,83,311,83,.6f,LINE);
        text(c,a.stage()+"  ·  Day "+(int)(a.ageHours/24)+"  ·  Evolved "+a.mutations,
                10,95,10.2f,SUB,sans,Paint.Align.LEFT);
        text(c,"Trust "+(int)a.trust+"%  /  Shells "+a.shells,
                310,95,10.1f,SUB,sans,Paint.Align.RIGHT);
        text(c,a.places[a.location],10,111,13,DARK,bold,Paint.Align.LEFT);
        text(c,Math.max(0,(int)depth)+" m",310,110,11,DARK,sans,Paint.Align.RIGHT);
        // The action result remains readable outside the viewport.
        text(c,fit(a.message,10.7f,302),9,foot+19,10.7f,DARK,sans,Paint.Align.LEFT);
        button(c,BUBBLE,"Bubble",pressed==BUBBLE,false,false);
        button(c,BALL,"Ball",pressed==BALL,false,false);
        button(c,JOURNAL,"Journal",pressed==JOURNAL,false,false);
        button(c,TRAVEL,"Travel",pressed==TRAVEL,false,false);
        button(c,SEARCH,a.location==0?"Decor":"Search",pressed==SEARCH,a.artifact&&a.location!=0,false);
        button(c,FEED,"Feed",pressed==FEED,a.hunger<30,true);
        button(c,CLEAN,"Clean",pressed==CLEAN,a.clean<30,true);
        button(c,SLEEP,a.sleeping?"Wake":"Sleep",pressed==SLEEP,a.sleeping||a.energy<25,true);
        button(c,CARE,"Care",pressed==CARE,a.health<35,true);
    }
    private void stat(Canvas c,float x,int type,String label,float value){
        int pigment=value<30?RED:0xff4d7771;
        text(c,label,x,60,9.9f,DARK,sans,Paint.Align.LEFT);
        text(c,Integer.toString((int)value),x+65,60,9.9f,pigment,sans,Paint.Align.RIGHT);
        b.box(c,x,64,x+65,72,0xffc9bd9f);
        b.box(c,x+1,65,x+1+63*Math.max(0,Math.min(100,value))/100,71,pigment);
        for(int i=1;i<5;i++)b.line(c,x+i*13,65,x+i*13,71,.5f,alpha(PAPER,110));
        b.line(c,x,73,x+65,73,.5f,LINE);
    }
    private void drawOctopusSeal(Canvas c,float x,float y){
        b.oval(c,x,y-3.7f,4,5.2f,PAPER);
        for(int i=0;i<4;i++){
            float off=(i-1.5f)*2.0f;
            icon.reset();icon.moveTo(x+off,y);icon.quadTo(x+off*1.4f,y+9,x+off*2,y+6);
            b.stroke(c,icon,1,PAPER);
        }
    }
    private void button(Canvas c,int id,String label,boolean pressed,boolean accent,boolean primary){
        RectF r=buttons[id];int fill=pressed?0xff355953:primary?0xffd9d6bc:0xffe8dcc0;
        if(accent&&!pressed)fill=0xffcfb18e;
        b.color(fill);c.drawRoundRect(r,3,3,b.p);
        b.color(pressed?DARK:0xff827f69);b.p.setStyle(Paint.Style.STROKE);b.p.setStrokeWidth(.7f);c.drawRoundRect(r,3,3,b.p);b.p.setStyle(Paint.Style.FILL);
        int fg=pressed?PAPER:accent?0xff843e32:DARK;
        float cy=r.top+(id==SOUND?13:13);
        drawIcon(c,id,r.centerX(),cy,fg);
        text(c,label,r.centerX(),r.bottom-6,id==SOUND?9.3f:primary?11.7f:10.3f,fg,sans,Paint.Align.CENTER);
    }
    private void drawIcon(Canvas c,int id,float x,float y,int fg){
        c.save();c.translate(x,y);
        icon.reset();
        switch(id){
            case SOUND:
                icon.moveTo(-7,-3);icon.lineTo(-4,-3);icon.lineTo(0,-6);icon.lineTo(0,6);icon.lineTo(-4,3);icon.lineTo(-7,3);icon.close();
                b.fill(c,icon,fg);
                icon.reset();icon.moveTo(3,-4);icon.quadTo(7,0,3,4);b.stroke(c,icon,1.25f,fg);
                break;
            case BUBBLE:
                b.ring(c,0,0,6,6,1.15f,fg);b.oval(c,-2,-2,1.1f,.8f,fg);
                b.ring(c,6,-6,2.2f,2.2f,.9f,fg);break;
            case BALL:
                b.ring(c,0,0,7,7,1.2f,fg);
                icon.moveTo(-5,-5);icon.quadTo(0,4,5,-5);icon.moveTo(-6,3);icon.quadTo(0,-5,6,3);b.stroke(c,icon,.85f,fg);break;
            case JOURNAL:
                icon.moveTo(0,-4);icon.quadTo(-4,-7,-8,-5);icon.lineTo(-8,5);icon.quadTo(-3,3,0,6);
                icon.quadTo(3,3,8,5);icon.lineTo(8,-5);icon.quadTo(4,-7,0,-4);icon.close();b.stroke(c,icon,1,fg);
                b.line(c,0,-4,0,6,1,fg);break;
            case TRAVEL:
                b.ring(c,0,0,7,7,1.1f,fg);icon.moveTo(3,-4);icon.lineTo(1,1);icon.lineTo(-3,4);icon.lineTo(-1,-1);icon.close();b.fill(c,icon,fg);break;
            case SEARCH:
                b.ring(c,-2,-2,4.7f,4.7f,1.35f,fg);b.line(c,2,2,7,7,1.8f,fg);break;
            case FEED:
                icon.moveTo(-8,0);icon.cubicTo(-2,-6,7,-5,9,0);icon.cubicTo(5,5,-3,6,-8,0);icon.moveTo(-8,0);icon.lineTo(-12,-4);icon.lineTo(-12,4);icon.close();
                b.stroke(c,icon,1.15f,fg);b.oval(c,5,-1,1,1,fg);break;
            case CLEAN:
                icon.moveTo(0,-8);icon.cubicTo(-4,-2,-7,0,-6,4);icon.cubicTo(-4,10,6,8,6,3);icon.cubicTo(6,-1,2,-5,0,-8);icon.close();b.stroke(c,icon,1.15f,fg);
                icon.reset();icon.moveTo(-3,1);icon.quadTo(-5,4,-1,5);b.stroke(c,icon,.8f,fg);break;
            case SLEEP:
                icon.moveTo(1,-8);icon.cubicTo(-11,-4,-8,9,3,7);icon.quadTo(7,6,8,2);icon.cubicTo(-2,5,-5,-3,1,-8);icon.close();
                b.fill(c,icon,fg);break;
            case CARE:
                icon.moveTo(0,7);icon.cubicTo(-13,-1,-8,-10,0,-4);icon.cubicTo(8,-10,13,-1,0,7);icon.close();b.stroke(c,icon,1.2f,fg);break;
        }
        c.restore();
    }
}
