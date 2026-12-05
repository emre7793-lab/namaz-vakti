package com.eyup.namaz;
import android.app.*; import android.content.*; import android.media.*; import android.os.*;

public class VakitReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i){
    final PendingResult pr=goAsync();
    String ad=i.getStringExtra("ad"); if(ad==null) ad="Namaz";
    bildir(c, ad);
    MediaPlayer mp=sesCal(c);
    final String sehir=Vakitler.sp(c).getString("sehir","Yalova");
    new Thread(()->{
      try{ if(Vakitler.gun(c,new java.util.Date(System.currentTimeMillis()+20L*86400000))==null) Vakitler.indir(c,sehir);}catch(Exception e){}
      Vakitler.sonrakiniKur(c);
      try{Thread.sleep(6000);}catch(Exception e){}
      if(mp!=null) mp.release();
      pr.finish();
    }).start();
  }
  static MediaPlayer sesCal(Context c){
    try{
      MediaPlayer mp=new MediaPlayer();
      mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
      android.content.res.AssetFileDescriptor afd=c.getResources().openRawResourceFd(R.raw.ezan_hatirlatma);
      mp.setDataSource(afd.getFileDescriptor(),afd.getStartOffset(),afd.getLength()); afd.close();
      mp.prepare(); mp.start(); return mp;
    }catch(Exception e){ return null; }
  }
  static void bildir(Context c, String ad){
    NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
    if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(new NotificationChannel("vakit","Namaz vakti",NotificationManager.IMPORTANCE_HIGH));
    PendingIntent ac=PendingIntent.getActivity(c,3,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
    Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"vakit"):new Notification.Builder(c);
    b.setSmallIcon(R.drawable.ic_cami).setContentTitle(ad+" vakti geldi").setContentText("Eyüp, git abdest al. Namaz vakti geldi.").setContentIntent(ac).setAutoCancel(true);
    try{ nm.notify(7,b.build()); }catch(Exception e){}
  }
}
