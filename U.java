package com.me.island;
import android.content.*;import android.graphics.Color;import android.graphics.drawable.GradientDrawable;
import android.view.*;import android.widget.*;
import java.security.MessageDigest;import java.util.function.Consumer;
class U{
 static SharedPreferences p(Context c){return c.getSharedPreferences("p",0);}
 static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
 static GradientDrawable round(int color,int r){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(r);return g;}
 static String hash(String s){try{StringBuilder b=new StringBuilder();for(byte x:MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8")))b.append(String.format("%02x",x));return b.toString();}catch(Exception e){throw new RuntimeException(e);}}
 static Button button(Context c,String t,Runnable r){Button b=new Button(c);b.setText(t);b.setAllCaps(false);b.setOnClickListener(v->r.run());return b;}
 static TextView text(Context c,String t,int size){TextView v=new TextView(c);v.setText(t);v.setTextSize(size);v.setTextColor(Color.WHITE);v.setGravity(Gravity.CENTER);return v;}
 /* black keypad for type pin, pattern or password; done gets the entry */
 static LinearLayout pad(Context c,String title,String type,Consumer<String> done){
  LinearLayout l=new LinearLayout(c);l.setOrientation(1);l.setGravity(Gravity.CENTER);l.setBackgroundColor(Color.BLACK);
  l.addView(text(c,title,20));TextView dots=text(c," ",28);l.addView(dots);
  StringBuilder in=new StringBuilder();
  boolean word=type.equals("password");
  String keys=word?"abcdefghijklmnopqrstuvwxyz0123456789":type.equals("pin")?"1234567890":"123456789";
  GridLayout g=new GridLayout(c);g.setColumnCount(word?6:3);
  for(char k:keys.toCharArray()){
   Button b=button(c,""+k,()->{});
   b.setTextColor(Color.WHITE);b.setTextSize(word?16:24);b.setBackground(round(0xff1d1f25,dp(c,40)));
   b.setOnClickListener(v->{in.append(k);dots.setText("•".repeat(in.length()));});
   GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.width=dp(c,word?48:72);lp.height=dp(c,word?48:72);lp.setMargins(dp(c,4),dp(c,4),dp(c,4),dp(c,4));g.addView(b,lp);
  }
  l.addView(g,new LinearLayout.LayoutParams(-2,-2));
  l.addView(button(c,"OK",()->{String s=in.toString();in.setLength(0);dots.setText(" ");done.accept(s);}),new LinearLayout.LayoutParams(-2,-2));
  l.addView(button(c,"Clear",()->{in.setLength(0);dots.setText(" ");}),new LinearLayout.LayoutParams(-2,-2));
  return l;
 }
}
