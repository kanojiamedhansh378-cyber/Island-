package com.me.island;
import android.app.*;import android.content.*;import android.content.pm.ResolveInfo;import android.os.Bundle;
import android.provider.Settings;import android.widget.*;
public class Main extends Activity{
 boolean open;
 public void onCreate(Bundle b){super.onCreate(b);gate();}
 protected void onRestart(){super.onRestart();gate();}
 void gate(){
  String code=U.p(this).getString("master",null);
  setContentView(U.pad(this,code==null?"Create master PIN":"Master PIN","pin",s->{
   if(s.length()<4){toast("Use 4 or more digits");return;}
   if(code==null)U.p(this).edit().putString("master",U.hash(s)).apply();
   else if(!code.equals(U.hash(s))){toast("Wrong PIN");return;}
   home();}));
 }
 void toast(String s){Toast.makeText(this,s,0).show();}
 void home(){
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(40,80,40,80);
  l.addView(U.button(this,"1. Turn on Accessibility",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
  l.addView(U.button(this,"2. Allow Notification access",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))));
  slider(l,"Island width","w",125,80,200);slider(l,"Island height","h",34,26,50);
  slider(l,"Position Y","y",6,0,60);slider(l,"Position X (150 = centre)","x",150,0,300);
  l.addView(U.button(this,"App lock",this::apps));
  l.addView(U.button(this,"Secret vault",()->startActivity(new Intent(this,Vault.class))));
  ScrollView s=new ScrollView(this);s.addView(l);setContentView(s);
 }
 void slider(LinearLayout l,String name,String key,int def,int min,int max){
  TextView t=new TextView(this);t.setText(name);l.addView(t);
  SeekBar s=new SeekBar(this);s.setMin(min);s.setMax(max);s.setProgress(U.p(this).getInt(key,def));l.addView(s);
  s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar a,int v,boolean u){U.p(Main.this).edit().putInt(key,v).apply();if(IslandService.me!=null)IslandService.me.idle();}
   public void onStartTrackingTouch(SeekBar a){}public void onStopTrackingTouch(SeekBar a){}});
 }
 void apps(){
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(40,80,40,80);
  l.addView(U.button(this,"Back",this::home));
  for(ResolveInfo r:getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
   String pk=r.activityInfo.packageName;if(pk.equals(getPackageName()))continue;
   String name=r.loadLabel(getPackageManager()).toString();
   l.addView(U.button(this,name+(U.p(this).contains("lock."+pk)?"  (locked)":""),()->choose(pk,name)));
  }
  ScrollView s=new ScrollView(this);s.addView(l);setContentView(s);
 }
 void choose(String pk,String name){
  String[] o={"pin","pattern","password","Remove lock"};
  new AlertDialog.Builder(this).setTitle(name).setItems(o,(d,i)->{
   if(i==3){U.p(this).edit().remove("lock."+pk).apply();apps();return;}
   setContentView(U.pad(this,"New "+o[i]+" for "+name,o[i],s->{
    if(s.length()<4){toast("Use 4 or more");return;}
    U.p(this).edit().putString("lock."+pk,o[i]+":"+U.hash(s)).apply();apps();}));
  }).show();
 }
}
