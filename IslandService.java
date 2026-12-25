package com.me.island;
import android.accessibilityservice.AccessibilityService;import android.animation.ValueAnimator;
import android.app.Notification;import android.app.PendingIntent;import android.content.*;
import android.graphics.*;import android.graphics.drawable.*;import android.media.MediaMetadata;
import android.media.session.*;import android.os.*;import android.view.*;import android.view.accessibility.AccessibilityEvent;
import android.view.animation.OvershootInterpolator;import android.widget.*;
import java.util.*;
public class IslandService extends AccessibilityService{
 static IslandService me;
 WindowManager wm;LinearLayout island;WindowManager.LayoutParams lp;View lock;String lockPk,key;
 MediaController media;Drawable icon;ValueAnimator anim;
 final Set<String> unlocked=new HashSet<>();final Handler h=new Handler(Looper.getMainLooper());
 final Runnable shrink=this::idle;
 final BroadcastReceiver rx=new BroadcastReceiver(){public void onReceive(Context c,Intent i){
  if(Intent.ACTION_SCREEN_OFF.equals(i.getAction()))unlocked.clear();
  else flash(null,"Charging","Power connected",null,null);}};
 protected void onServiceConnected(){
  me=this;wm=getSystemService(WindowManager.class);
  island=new LinearLayout(this);island.setGravity(Gravity.CENTER);island.setClipToOutline(true);
  lp=params(100,30);lp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;
  wm.addView(island,lp);idle();
  IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_OFF);f.addAction(Intent.ACTION_POWER_CONNECTED);registerReceiver(rx,f);
 }
 WindowManager.LayoutParams params(int w,int ht){return new WindowManager.LayoutParams(w,ht,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
  WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);}
 int d(int v){return U.dp(this,v);}
 void shape(int w,int ht,int radius){
  lp.x=d(U.p(this).getInt("x",150)-150);lp.y=d(U.p(this).getInt("y",6));
  island.setBackground(U.round(Color.BLACK,d(radius)));
  if(anim!=null)anim.cancel();
  int w0=lp.width,h0=lp.height,w1=d(w),h1=d(ht);
  anim=ValueAnimator.ofFloat(0,1);anim.setDuration(420);anim.setInterpolator(new OvershootInterpolator(1.3f));
  anim.addUpdateListener(a->{float t=(float)a.getAnimatedValue();lp.width=w0+(int)((w1-w0)*t);lp.height=h0+(int)((h1-h0)*t);wm.updateViewLayout(island,lp);});
  anim.start();
  island.setAlpha(0.6f);island.animate().alpha(1).setDuration(300);
 }
 View img(Drawable x,int size){ImageView v=new ImageView(this);v.setImageDrawable(x);v.setLayoutParams(new LinearLayout.LayoutParams(d(size),d(size)));return v;}
 boolean playing(){return media!=null&&media.getPlaybackState()!=null&&media.getPlaybackState().getState()==PlaybackState.STATE_PLAYING;}
 /* closed form: music keeps animating here */
 void idle(){
  if(island==null)return;h.removeCallbacks(shrink);island.removeAllViews();island.setOrientation(0);island.setPadding(d(10),0,d(10),0);
  int w=U.p(this).getInt("w",125),ht=U.p(this).getInt("h",34);
  if(media!=null){
   island.addView(img(icon,ht-12));island.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));island.addView(new Wave(this),new LinearLayout.LayoutParams(d(28),d(18)));
   island.setOnClickListener(v->music());w+=60;
  }else island.setOnClickListener(null);
  shape(w,ht,ht/2);
 }
 void music(){
  if(media==null)return;island.removeAllViews();island.setOrientation(1);island.setPadding(d(18),d(20),d(18),d(8));
  MediaMetadata m=media.getMetadata();
  String title=m==null?"":String.valueOf(m.getText(MediaMetadata.METADATA_KEY_TITLE)),artist=m==null?"":String.valueOf(m.getText(MediaMetadata.METADATA_KEY_ARTIST));
  LinearLayout top=row(icon,title,artist);top.addView(new Wave(this),new LinearLayout.LayoutParams(d(30),d(22)));island.addView(top);
  LinearLayout c=new LinearLayout(this);c.setGravity(Gravity.CENTER);
  c.addView(key("⏮",()->media.getTransportControls().skipToPrevious()));
  c.addView(key(playing()?"⏸":"▶",()->{if(playing())media.getTransportControls().pause();else media.getTransportControls().play();h.postDelayed(this::music,300);}));
  c.addView(key("⏭",()->media.getTransportControls().skipToNext()));
  island.addView(c);island.setOnClickListener(v->idle());shape(340,160,42);h.removeCallbacks(shrink);h.postDelayed(shrink,6000);
 }
 Button key(String t,Runnable r){Button b=U.button(this,t,r);b.setTextColor(Color.WHITE);b.setTextSize(20);b.setBackgroundColor(0);return b;}
 LinearLayout row(Drawable x,String title,String sub){
  LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);
  if(x!=null)r.addView(img(x,44));
  TextView t=U.text(this,title+"\n"+sub,14);t.setGravity(Gravity.START);t.setMaxLines(2);t.setEllipsize(android.text.TextUtils.TruncateAt.END);t.setPadding(d(10),0,d(6),0);
  r.addView(t,new LinearLayout.LayoutParams(0,-2,1));return r;
 }
 /* notification, call or charging pop-up */
 void flash(Drawable x,String title,String sub,Notification n,String k){
  if(island==null)return;h.removeCallbacks(shrink);key=k;island.removeAllViews();island.setOrientation(1);island.setPadding(d(16),d(10),d(16),d(6));
  island.addView(row(x,title,sub));
  boolean call=n!=null&&Notification.CATEGORY_CALL.equals(n.category);
  if(call&&n.actions!=null){
   LinearLayout a=new LinearLayout(this);a.setGravity(Gravity.CENTER);
   for(Notification.Action q:n.actions)a.addView(key(String.valueOf(q.title),()->send(q.actionIntent)));
   island.addView(a);
  }
  island.setOnClickListener(v->{if(n!=null)send(n.contentIntent);idle();});
  shape(340,call?130:76,call?40:36);
  if(!call)h.postDelayed(shrink,4000);
 }
 void send(PendingIntent i){try{if(i!=null)i.send();}catch(PendingIntent.CanceledException e){}}
 public void onAccessibilityEvent(AccessibilityEvent e){
  if(e.getPackageName()==null)return;String pk=e.getPackageName().toString();
  String set=U.p(this).getString("lock."+pk,null);
  if(set==null||unlocked.contains(pk)||lock!=null)return;
  String[] s=set.split(":");lockPk=pk;
  LinearLayout l=U.pad(this,"Enter "+s[0],s[0],in->{
   if(U.hash(in).equals(s[1])){unlocked.add(pk);unlock();}else Toast.makeText(this,"Wrong, try again",0).show();});
  l.addView(U.button(this,"Close",()->{unlock();performGlobalAction(GLOBAL_ACTION_HOME);}),new LinearLayout.LayoutParams(-2,-2));
  lock=l;wm.addView(l,params(-1,-1));
 }
 void unlock(){if(lock!=null)wm.removeView(lock);lock=null;}
 public void onInterrupt(){}
 public boolean onUnbind(Intent i){me=null;unregisterReceiver(rx);unlock();wm.removeView(island);return false;}
 class Wave extends View{
  final Paint p=new Paint(1);Wave(Context c){super(c);p.setColor(0xffff8fb4);}
  protected void onDraw(Canvas c){float w=getWidth()/11f,mid=getHeight()/2f;double t=SystemClock.uptimeMillis()/140.0;
   for(int i=0;i<6;i++){float a=playing()?(float)(.25+.75*Math.abs(Math.sin(t+i*1.7))):.15f;c.drawRoundRect(i*2*w,mid-a*mid,(i*2+1)*w,mid+a*mid,w,w,p);}
   postInvalidateDelayed(playing()?60:500);}
 }
}
