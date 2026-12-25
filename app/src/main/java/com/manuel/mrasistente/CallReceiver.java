package com.manuel.mrasistente;
import android.content.*;import android.database.Cursor;import android.net.Uri;import android.os.*;import android.provider.ContactsContract;import android.speech.tts.TextToSpeech;import android.telephony.*;
import java.util.Locale;
public class CallReceiver extends BroadcastReceiver{
 static Handler h=new Handler(Looper.getMainLooper());static Runnable tarea;static TextToSpeech tts;static String ultimo="";
 public void onReceive(Context c,Intent i){
  String estado=i.getStringExtra(TelephonyManager.EXTRA_STATE);
  SharedPreferences p=c.getSharedPreferences("mr",Context.MODE_PRIVATE);
  if(!p.getBoolean("activo",true))return;
  if(TelephonyManager.EXTRA_STATE_OFFHOOK.equals(estado)){if(tarea!=null)h.removeCallbacks(tarea);return;}
  if(!TelephonyManager.EXTRA_STATE_RINGING.equals(estado))return;
  String numero=i.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
  if(numero==null||numero.isEmpty()||numero.equals(ultimo))return;
  ultimo=numero;
  String quien=buscar(c,numero);
  hablar(c,"Te esta llamando "+quien);
  if(tarea!=null)h.removeCallbacks(tarea);
  tarea=()->{try{String m=p.getString("mensaje","").replace("{nombre}",p.getString("nombre","Manuel Rincones"));
   SmsManager sm=c.getSystemService(SmsManager.class);
   sm.sendMultipartTextMessage(numero,null,sm.divideMessage(m),null,null);}catch(Exception e){}};
  h.postDelayed(tarea,p.getInt("segundos",10)*1000L);
 }
 String buscar(Context c,String n){try{Uri u=Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI,Uri.encode(n));
  Cursor cur=c.getContentResolver().query(u,new String[]{ContactsContract.PhoneLookup.DISPLAY_NAME},null,null,null);
  if(cur!=null&&cur.moveToFirst()){String s=cur.getString(0);cur.close();return s;}}catch(Exception e){}return "un numero desconocido, "+n;}
 void hablar(Context c,String texto){
  if(tts==null){tts=new TextToSpeech(c.getApplicationContext(),st->{if(st==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("es","ES"));tts.speak(texto,TextToSpeech.QUEUE_FLUSH,null,"mr");}});}
  else tts.speak(texto,TextToSpeech.QUEUE_FLUSH,null,"mr");
 }
}
