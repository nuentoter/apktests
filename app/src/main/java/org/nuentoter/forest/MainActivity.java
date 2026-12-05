package org.nuentoter.forest;
import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity {
 SharedPreferences save; float water=65, soil=60, growth=20; int trees=4; long last; TextView stats; Woods woods; String note="A quiet clearing awaits.";
 final android.os.Handler handler=new android.os.Handler();
 final Runnable tick=new Runnable(){public void run(){advance(); refresh(); handler.postDelayed(this,30000);}};
 @Override public void onCreate(Bundle b){super.onCreate(b);save=getSharedPreferences("forest",0);water=save.getFloat("water",65);soil=save.getFloat("soil",60);growth=save.getFloat("growth",20);trees=save.getInt("trees",4);last=save.getLong("last",System.currentTimeMillis());advance();
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff172b23);
 stats=new TextView(this);stats.setTextColor(0xffe3e8bd);stats.setTextSize(17);stats.setPadding(20,20,20,20);root.addView(stats);
 woods=new Woods();root.addView(woods,new LinearLayout.LayoutParams(-1,0,1));
 for(String[] labels:new String[][]{{"Water","Plant"},{"Compost","Observe"}}){LinearLayout row=new LinearLayout(this);for(String label:labels){Button button=new Button(this);button.setText(label);row.addView(button,new LinearLayout.LayoutParams(0,-2,1));button.setOnClickListener(v->{advance();switch(label){case "Water":water=Math.min(100,water+18);note="Rain sinks into the earth.";break;case "Plant":if(trees<24&&soil>=8){trees++;soil-=8;note="A new sapling takes root.";}else note="The clearing needs space or richer soil.";break;case "Compost":soil=Math.min(100,soil+12);note="Leaf litter feeds the soil.";break;default:note=growth>55?"A deer moves between the trees.":growth>30?"Birdsong fills the clearing.":"Beetles explore the leaf litter.";}persist();refresh();});}root.addView(row);}setContentView(root);refresh();}
 void advance(){long now=System.currentTimeMillis();float hours=Math.min(168,Math.max(0,now-last)/3600000f);water=Math.max(5,water-hours*0.65f);soil=Math.max(5,soil-hours*0.12f);growth=Math.max(0,Math.min(100,growth+hours*(water>25&&soil>20?0.7f:-0.15f)));last=now;persist();}
 void persist(){save.edit().putFloat("water",water).putFloat("soil",soil).putFloat("growth",growth).putInt("trees",trees).putLong("last",last).apply();}
 void refresh(){stats.setText("FOREST   •   "+trees+" trees\nMoisture "+(int)water+"%   Soil "+(int)soil+"%\n"+note);woods.invalidate();}
 @Override protected void onResume(){super.onResume();handler.post(tick);}
 @Override protected void onPause(){handler.removeCallbacks(tick);advance();super.onPause();}
 class Woods extends View {
 Paint p=new Paint(); Canvas c; Woods(){super(MainActivity.this);}
 void rect(int x,int y,int w,int h,int color){p.setColor(color);c.drawRect(x,y,x+w,y+h,p);}
 @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);c=canvas;c.save();c.scale(getWidth()/160f,getHeight()/180f);int hour=Calendar.getInstance().get(Calendar.HOUR_OF_DAY);boolean night=hour<6||hour>=19;rect(0,0,160,180,night?0xff14243b:0xff91b8ad);rect(0,55,160,125,night?0xff233d32:0xff55774b);rect(122,12,12,12,night?0xffdce4cd:0xffffdc86);
 Random r=new Random(734);for(int i=0;i<220;i++){int x=r.nextInt(160),y=55+r.nextInt(125);rect(x,y,2,1,i%2==0?0xff45613e:0xff6c8950);}
 for(int i=0;i<trees;i++){int x=10+r.nextInt(140),y=65+r.nextInt(105),h=12+(int)(growth/4)+r.nextInt(12);rect(x-2,y-h/2,4,h/2+5,0xff79583d);rect(x-8,y-h,16,h/2+4,night?0xff294c42:0xff285b38);rect(x-5,y-h-5,10,8,night?0xff365e50:0xff427a45);rect(x-10,y-h+6,20,8,night?0xff294c42:0xff326b3c);}
 if(growth>30){rect(40,115,5,3,0xffe3c58d);rect(44,113,2,3,0xffe3c58d);}if(growth>55){rect(108,145,12,5,0xffa98157);rect(118,139,3,8,0xffa98157);rect(110,150,2,5,0xffa98157);rect(117,150,2,5,0xffa98157);}c.restore();}
 }
}