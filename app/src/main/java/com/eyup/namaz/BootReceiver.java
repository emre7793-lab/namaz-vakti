package com.eyup.namaz;
import android.content.*;
public class BootReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i){ Vakitler.sonrakiniKur(c); }
}
