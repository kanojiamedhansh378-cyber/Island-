package com.me.island;
import android.app.Notification;import android.graphics.drawable.*;import android.media.MediaMetadata;
import android.media.session.*;import android.graphics.Bitmap;import android.service.notification.*;
public class Notes extends NotificationListenerService{
 String mediaKey;
 public void onNotificationPosted(StatusBarNotification s){
  IslandService i=IslandService.me;if(i==null||s.getPackageName().equals(getPackageName()))return;
  Notification n=s.getNotification();
  Drawable app=null;try{app=getPackageManager().getApplicationIcon(s.getPackageName());}catch(Exception e){}
  MediaSession.Token t=n.extras.getParcelable(Notification.EXTRA_MEDIA_SESSION,MediaSession.Token.class);
  if(t!=null){
   mediaKey=s.getKey();i.media=new MediaController(this,t);i.icon=app;
   MediaMetadata m=i.media.getMetadata();
   Bitmap b=m==null?null:m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
   if(b==null&&m!=null)b=m.getBitmap(MediaMetadata.METADATA_KEY_ART);
   if(b!=null)i.icon=new BitmapDrawable(getResources(),b);
   i.idle();return;
  }
  boolean call=Notification.CATEGORY_CALL.equals(n.category);
  if(!call&&(s.isOngoing()||(n.flags&Notification.FLAG_GROUP_SUMMARY)!=0))return;
  CharSequence title=n.extras.getCharSequence(Notification.EXTRA_TITLE),text=n.extras.getCharSequence(Notification.EXTRA_TEXT);
  if(title==null)return;
  i.flash(app,title.toString(),text==null?"":text.toString(),n,s.getKey());
 }
 public void onNotificationRemoved(StatusBarNotification s){
  IslandService i=IslandService.me;if(i==null)return;
  if(s.getKey().equals(mediaKey)){i.media=null;i.idle();}else if(s.getKey().equals(i.key)){i.key=null;i.idle();}
 }
}
