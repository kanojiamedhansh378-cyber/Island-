package com.me.island;
import android.app.*;import android.content.*;import android.net.Uri;import android.os.Bundle;
import android.provider.DocumentsContract;import android.widget.*;import java.io.*;
public class Vault extends Activity{
 File dir,picked;boolean in,away;
 public void onCreate(Bundle b){super.onCreate(b);dir=new File(getFilesDir(),"vault");dir.mkdirs();
  String code=U.p(this).getString("master",null);
  if(code==null){Toast.makeText(this,"Open the Island app and create a PIN first",1).show();finish();return;}
  setContentView(U.pad(this,"Vault PIN","pin",s->{if(code.equals(U.hash(s))){in=true;list();}}));
 }
 protected void onStop(){super.onStop();if(!away)finish();}
 void list(){
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(40,80,40,80);
  l.addView(U.button(this,"Add photos or videos",()->{away=true;startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
   .putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/*","video/*"}).putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true),1);}));
  for(File f:dir.listFiles())l.addView(U.button(this,f.getName(),()->menu(f)));
  ScrollView s=new ScrollView(this);s.addView(l);setContentView(s);
 }
 static boolean video(File f){return f.getName().matches("(?i).*\\.(mp4|mkv|webm|3gp|mov)");}
 void menu(File f){new AlertDialog.Builder(this).setTitle(f.getName()).setItems(new String[]{"View","Restore a copy","Delete from vault"},(d,w)->{
  if(w==0){Dialog x=new Dialog(this,android.R.style.Theme_Black_NoTitleBar_Fullscreen);
   if(video(f)){VideoView v=new VideoView(this);v.setVideoPath(f.getPath());x.setContentView(v);v.start();}
   else{ImageView v=new ImageView(this);v.setImageURI(Uri.fromFile(f));x.setContentView(v);}x.show();}
  else if(w==1){picked=f;away=true;startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType(video(f)?"video/*":"image/*").putExtra(Intent.EXTRA_TITLE,f.getName()),2);}
  else new AlertDialog.Builder(this).setMessage("Delete forever?").setPositiveButton("Delete",(a,b)->{f.delete();list();}).setNegativeButton("Cancel",null).show();
 }).show();}
 protected void onActivityResult(int req,int res,Intent data){
  away=false;if(!in||res!=RESULT_OK||data==null)return;
  try{
   if(req==2){try(InputStream a=new FileInputStream(picked);OutputStream o=getContentResolver().openOutputStream(data.getData())){a.transferTo(o);}}
   else{ClipData c=data.getClipData();int n=c==null?1:c.getItemCount(),kept=0;
    for(int i=0;i<n;i++){Uri u=c==null?data.getData():c.getItemAt(i).getUri();
     String name="file";try(android.database.Cursor q=getContentResolver().query(u,null,null,null,null)){if(q!=null&&q.moveToFirst())name=q.getString(q.getColumnIndexOrThrow("_display_name"));}
     File out=new File(dir,System.currentTimeMillis()+"_"+name.replace('/','_'));
     try(InputStream a=getContentResolver().openInputStream(u);OutputStream o=new FileOutputStream(out)){a.transferTo(o);}
     try{if(!DocumentsContract.deleteDocument(getContentResolver(),u))kept++;}catch(Exception e){kept++;}
    }
    if(kept>0)Toast.makeText(this,"Copied. Delete the originals yourself.",1).show();
   }
  }catch(Exception e){Toast.makeText(this,"Failed: "+e.getMessage(),1).show();}
  list();
 }
}
