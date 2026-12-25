package com.me.island;
import android.content.*;
public class Secret extends BroadcastReceiver{
 public void onReceive(Context c,Intent i){c.startActivity(new Intent(c,Vault.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
}
