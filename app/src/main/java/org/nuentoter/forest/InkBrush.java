package org.nuentoter.forest;

import android.graphics.*;

/** The shared carved-ink drawing vocabulary. All stroke widths are in world units. */
final class InkBrush {
    static final int INK = 0xff263c3b, PAPER = 0xfff0e4c8, RED = 0xffa74735;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    final Path path = new Path();
    final RectF rect = new RectF();

    InkBrush() {
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeCap(Paint.Cap.ROUND);
    }
    void color(int col) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(col);
    }
    void fill(Canvas c, Path shape, int col) {
        color(col); c.drawPath(shape, p);
    }
    void stroke(Canvas c, Path shape, float width, int col) {
        color(col); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(width);
        c.drawPath(shape, p); p.setStyle(Paint.Style.FILL);
    }
    void line(Canvas c,float x,float y,float x2,float y2,float width,int col) {
        color(col); p.setStrokeWidth(width); c.drawLine(x,y,x2,y2,p);
    }
    void oval(Canvas c,float x,float y,float rx,float ry,int col) {
        color(col); c.drawOval(x-rx,y-ry,x+rx,y+ry,p);
    }
    void ring(Canvas c,float x,float y,float rx,float ry,float w,int col) {
        color(col); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(w);
        c.drawOval(x-rx,y-ry,x+rx,y+ry,p);p.setStyle(Paint.Style.FILL);
    }
    void box(Canvas c,float l,float t,float r,float b,int col) {
        color(col); c.drawRect(l,t,r,b,p);
    }
    static int mix(int a, int b, float f) {
        f=Math.max(0,Math.min(1,f));
        return Color.rgb((int)(Color.red(a)+(Color.red(b)-Color.red(a))*f),
                (int)(Color.green(a)+(Color.green(b)-Color.green(a))*f),
                (int)(Color.blue(a)+(Color.blue(b)-Color.blue(a))*f));
    }
    static int alpha(int rgb,int opacity) {return (rgb & 0xffffff)|(Math.max(0,Math.min(255,opacity))<<24);}
    static float sin(float a){return (float)Math.sin(a);}
    static float cos(float a){return (float)Math.cos(a);}
}
