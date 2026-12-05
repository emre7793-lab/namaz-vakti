package com.eyup.namaz;
import android.app.*; import android.content.*; import android.os.Build;
import org.json.*; import java.io.*; import java.net.*; import java.text.*; import java.util.*;

public class Vakitler {
  static final String[] KEYS = {"Fajr","Sunrise","Dhuhr","Asr","Maghrib","Isha"};
  static final String[] ADLAR = {"İmsak","Güneş","Öğle","İkindi","Akşam","Yatsı"};
  static final boolean[] HATIRLAT = {true,false,true,true,true,true};
  static SharedPreferences sp(Context c){ return c.getSharedPreferences("namaz", 0); }

  /** Diyanet yöntemiyle (method=13) bu ay ve gelecek ayın vakitlerini indirir. */
  static void indir(Context c, String sehir) throws Exception {
    JSONObject tum = new JSONObject();
    Calendar cal = Calendar.getInstance();
    for (int i=0;i<2;i++){
      String u = "https://api.aladhan.com/v1/calendarByCity?city="+URLEncoder.encode(sehir,"UTF-8")
        +"&country=Turkey&method=13&month="+(cal.get(Calendar.MONTH)+1)+"&year="+cal.get(Calendar.YEAR);
      HttpURLConnection h=(HttpURLConnection)new URL(u).openConnection(); h.setConnectTimeout(15000); h.setReadTimeout(15000);
      BufferedReader r=new BufferedReader(new InputStreamReader(h.getInputStream(),"UTF-8"));
      StringBuilder sb=new StringBuilder(); String l; while((l=r.readLine())!=null) sb.append(l); r.close();
      JSONArray days=new JSONObject(sb.toString()).getJSONArray("data");
      for(int d=0;d<days.length();d++){
        JSONObject o=days.getJSONObject(d); JSONObject t=o.getJSONObject("timings");
        String tarih=o.getJSONObject("date").getJSONObject("gregorian").getString("date"); // dd-MM-yyyy
        JSONArray a=new JSONArray(); for(String k:KEYS) a.put(t.getString(k).substring(0,5));
        tum.put(tarih,a);
      }
      cal.add(Calendar.MONTH,1);
    }
    sp(c).edit().putString("veri",tum.toString()).putString("sehir",sehir).apply();
  }

  static String[] gun(Context c, Date d){
    try{ JSONObject o=new JSONObject(sp(c).getString("veri","{}"));
      JSONArray a=o.optJSONArray(new SimpleDateFormat("dd-MM-yyyy",Locale.US).format(d)); if(a==null) return null;
      String[] s=new String[6]; for(int i=0;i<6;i++) s[i]=a.getString(i); return s;
    }catch(Exception e){ return null; }
  }

  /** Sıradaki namaz vaktine tam zamanlı alarm kurar. Döndürür: {ad, saat} */
  static String[] sonrakiniKur(Context c){
    long simdi=System.currentTimeMillis();
    for(int g=0; g<40; g++){
      Calendar day=Calendar.getInstance(); day.add(Calendar.DAY_OF_YEAR,g);
      String[] v=gun(c,day.getTime()); if(v==null) continue;
      for(int i=0;i<6;i++){ if(!HATIRLAT[i]) continue;
        Calendar t=(Calendar)day.clone(); String[] hm=v[i].split(":");
        t.set(Calendar.HOUR_OF_DAY,Integer.parseInt(hm[0])); t.set(Calendar.MINUTE,Integer.parseInt(hm[1])); t.set(Calendar.SECOND,0); t.set(Calendar.MILLISECOND,0);
        if(t.getTimeInMillis()>simdi+1000){
          Intent in=new Intent(c,VakitReceiver.class).putExtra("ad",ADLAR[i]);
          PendingIntent pi=PendingIntent.getBroadcast(c,1,in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
          PendingIntent ac=PendingIntent.getActivity(c,2,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
          AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
          am.setAlarmClock(new AlarmManager.AlarmClockInfo(t.getTimeInMillis(),ac),pi);
          return new String[]{ADLAR[i], v[i] + (g==0?"":" (yarın+"+(g)+")")};
        }
      }
    }
    return null;
  }
}
