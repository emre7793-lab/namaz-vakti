package com.eyup.namaz;
import android.app.*; import android.content.pm.PackageManager; import android.graphics.*; import android.os.*;
import android.view.*; import android.widget.*; import java.util.*;

public class MainActivity extends Activity {
  LinearLayout liste; TextView durum, sonraki; EditText sehirKutu;
  static final int YESIL=0xFF0F3D2E, ALTIN=0xFFE8C26A;

  @Override protected void onCreate(Bundle b){
    super.onCreate(b);
    if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)
      requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
    ScrollView sv=new ScrollView(this); sv.setBackgroundColor(YESIL);
    LinearLayout k=new LinearLayout(this); k.setOrientation(LinearLayout.VERTICAL); k.setPadding(dp(20),dp(36),dp(20),dp(20)); sv.addView(k);
    TextView baslik=yazi("🕌 Namaz Vakitleri",26,ALTIN,true); k.addView(baslik);
    durum=yazi("",14,0xFFBFD8CC,false); k.addView(durum);
    sonraki=yazi("",18,Color.WHITE,true); sonraki.setPadding(0,dp(14),0,dp(10)); k.addView(sonraki);
    liste=new LinearLayout(this); liste.setOrientation(LinearLayout.VERTICAL); k.addView(liste);

    LinearLayout satir=new LinearLayout(this); satir.setPadding(0,dp(18),0,0);
    sehirKutu=new EditText(this); sehirKutu.setText(Vakitler.sp(this).getString("sehir","Yalova"));
    sehirKutu.setTextColor(Color.WHITE); sehirKutu.setHint("Şehir"); sehirKutu.setHintTextColor(0xFF88A89A);
    satir.addView(sehirKutu,new LinearLayout.LayoutParams(0,-2,1));
    Button guncelle=dugme("Güncelle"); satir.addView(guncelle); k.addView(satir);
    guncelle.setOnClickListener(v->indir(sehirKutu.getText().toString().trim()));

    Button test=dugme("🔊 Sesi dene"); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(14); k.addView(test,lp);
    test.setOnClickListener(v->VakitReceiver.sesCal(this));
    k.addView(yazi("Vakit gelince telefon \"Eyüp, git abdest al. Namaz vakti geldi.\" der. Uygulamayı kapatsanız da çalışır.",13,0xFFBFD8CC,false));
    setContentView(sv);

    if(Vakitler.gun(this,new Date())==null) indir(sehirKutu.getText().toString()); else goster();
  }

  void indir(String sehir){
    if(sehir.isEmpty()) sehir="Yalova";
    final String s=sehir; durum.setText("Vakitler indiriliyor…");
    new Thread(()->{ String hata=null;
      try{ Vakitler.indir(this,s);}catch(Exception e){ hata="İnternet yok ya da şehir bulunamadı."; }
      final String h=hata; runOnUiThread(()->{ if(h!=null) durum.setText(h); else goster(); });
    }).start();
  }

  void goster(){
    liste.removeAllViews();
    String[] v=Vakitler.gun(this,new Date());
    durum.setText(Vakitler.sp(this).getString("sehir","Yalova")+" • Diyanet hesabı");
    if(v==null) return;
    for(int i=0;i<6;i++){
      LinearLayout r=new LinearLayout(this); r.setPadding(dp(16),dp(14),dp(16),dp(14));
      r.setBackgroundColor(0x22FFFFFF); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(6);
      TextView a=yazi(Vakitler.ADLAR[i],18,Color.WHITE,false); r.addView(a,new LinearLayout.LayoutParams(0,-2,1));
      r.addView(yazi(v[i],20,ALTIN,true)); liste.addView(r,lp);
    }
    String[] s=Vakitler.sonrakiniKur(this);
    sonraki.setText(s==null?"":"Sıradaki: "+s[0]+" • "+s[1]);
  }

  TextView yazi(String t,int sp,int renk,boolean kalin){ TextView tv=new TextView(this); tv.setText(t); tv.setTextSize(sp); tv.setTextColor(renk); if(kalin) tv.setTypeface(Typeface.DEFAULT_BOLD); return tv; }
  Button dugme(String t){ Button b=new Button(this); b.setText(t); b.setAllCaps(false); b.setBackgroundColor(ALTIN); b.setTextColor(YESIL); return b; }
  int dp(int x){ return (int)(x*getResources().getDisplayMetrics().density); }
}
