package org.nuentoter.forest;
import android.graphics.*;
import java.util.*;
/** Cached pixel sprites, generated once per season. */
final class PixelArt {
 static Bitmap tree(int species, boolean snow, boolean autumn){
 int w=96,h=128; Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888); Random r=new Random(191+species);
 int[] palette=species==0?new int[]{0xff193d36,0xff285b49,0xff3e7656,0xff65936b}:autumn?new int[]{0xff683b2d,0xffa35a36,0xffcf8745,0xffe6b966}:new int[]{0xff254331,0xff416b3d,0xff72934c,0xffa1b76b};
 for(int y=24;y<124;y++){int center=48+(int)(3*Math.sin(y*.06));int width=3+(y-24)/18;for(int x=center-width;x<=center+width;x++){int v=r.nextInt(4);b.setPixel(x,y,species==1?new int[]{0xff766e60,0xffa99f8b,0xffd2c8b2,0xffe4dac5}[v]:new int[]{0xff49372c,0xff644832,0xff866044,0xffa17a51}[v]);}}
 for(int k=0;k<8;k++){int yy=45+k*8;int dir=k%2==0?-1:1;for(int j=0;j<23;j++){int x=48+dir*j,y=yy-j/2;if(x>=0&&x<w&&y>=0)b.setPixel(x,y,0xff74523c);}}
 for(int y=4;y<100;y++)for(int x=2;x<94;x++){double dx=x-48,dy=y-49;double edge;
 if(species==0){double span=5+(y-4)*.43;edge=Math.abs(dx)-span+(y%18)*.55;}else{double rx=species==1?24:species==2?43:35,ry=species==1?45:36;edge=(dx*dx/(rx*rx)+dy*dy/(ry*ry)-1)*18+3*Math.sin(x*.31)+2*Math.cos(y*.43);}
 if(edge+r.nextDouble()*5<0){int shade=Math.max(0,Math.min(3,(int)(1.7+Math.sin(x*.22)*.7+Math.cos(y*.29)*.7-dx*.018+r.nextDouble())));int color=palette[shade];if(snow&&(Math.sin(x*.18)+Math.cos(y*.37)>1.1||edge>-3&&y<55))color=shade>1?0xffe0e8df:0xffa7c2c4;b.setPixel(x,y,color);}}
 return b;
 }
 static Bitmap ground(boolean snow){Bitmap b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);Random r=new Random(81);int[] p=snow?new int[]{0xffa5b8b7,0xffb8ccca,0xffc9d9d4,0xffdbe4dd}:new int[]{0xff344b32,0xff415a37,0xff52683d,0xff657a48};for(int y=0;y<128;y++)for(int x=0;x<128;x++){int i=(int)(1.5+Math.sin(x*.12)*.7+Math.cos(y*.16)*.7+r.nextDouble());b.setPixel(x,y,p[Math.max(0,Math.min(3,i))]);}return b;}
}