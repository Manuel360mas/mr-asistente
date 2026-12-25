package com.manuel.mrasistente;
import android.content.*;import android.database.Cursor;import android.net.Uri;import android.os.*;import android.provider.ContactsContract;import android.speech.tts.TextToSpeech;import android.telephony.*;
import java.util.Locale;
public class CallReceiver extends BroadcastReceiver{
 static Handler h=new Handler(Looper.getMainLooper());static Runnable tarea;static TextToSpeech tts;static String ultimo="";static long ultimoTiempo=0;
 static volatile boolean contestada=false;static volatile int tokenActual=0;
 public void onReceive(Context c,Intent i){
  String estado=i.getStringExtra(TelephonyManager.EXTRA_STATE);
  SharedPreferences p=c.getSharedPreferences("mr",Context.MODE_PRIVATE);
  if(!p.getBoolean("activo",true))return;
  if(TelephonyManager.EXTRA_STATE_IDLE.equals(estado)){ultimo="";return;}
  if(TelephonyManager.EXTRA_STATE_OFFHOOK.equals(estado)){contestada=true;if(tarea!=null)h.removeCallbacks(tarea);return;}
  if(!TelephonyManager.EXTRA_STATE_RINGING.equals(estado))return;
  String numero=i.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
  if(numero==null||numero.isEmpty())return;
  long ahora=System.currentTimeMillis();
  if(numero.equals(ultimo)&&ahora-ultimoTiempo<20000)return;
  ultimo=numero;ultimoTiempo=ahora;contestada=false;
  final int miToken=++tokenActual;
  hablar(c,"Te está llamando "+buscar(c,numero));
  final PendingResult pr=goAsync();
  final Context ctx=c.getApplicationContext();
  new Thread(()->{
   try{Thread.sleep(Math.max(1,p.getInt("segundos",5))*1000L);
    if(miToken==tokenActual&&!contestada)enviarSms(ctx,p,numero);
   }catch(Exception e){}finally{try{pr.finish();}catch(Exception e){}}
  }).start();
 }
 void enviarSms(Context c,SharedPreferences p,String numero){
  String m=p.getString("mensaje","");
  if(m==null||m.trim().isEmpty())m="Hola, soy {nombre}. No pude contestar tu llamada. Déjame un mensaje por WhatsApp a este mismo número y te respondo.";
  m=m.replace("{nombre}",p.getString("nombre","Manuel Rincones"));
  SmsManager sm=null;
  try{int sub=SubscriptionManager.getDefaultSmsSubscriptionId();
   if(sub!=SubscriptionManager.INVALID_SUBSCRIPTION_ID)sm=c.getSystemService(SmsManager.class).createForSubscriptionId(sub);
  }catch(Exception e){}
  if(sm==null)sm=c.getSystemService(SmsManager.class);
  sm.sendMultipartTextMessage(numero,null,sm.divideMessage(m),null,null);
 }
 String buscar(Context c,String n){try{Uri u=Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI,Uri.encode(n));
  Cursor cur=c.getContentResolver().query(u,new String[]{ContactsContract.PhoneLookup.DISPLAY_NAME},null,null,null);
  if(cur!=null&&cur.moveToFirst()){String s=cur.getString(0);cur.close();if(s!=null&&!s.trim().isEmpty())return s.trim().toLowerCase(new Locale("es","ES"));}}catch(Exception e){}
  StringBuilder d=new StringBuilder();
  for(int k=0;k<n.length();k++){char ch=n.charAt(k);if(Character.isDigit(ch)){if(d.length()>0)d.append(", ");d.append(ch);}}
  return "un número desconocido. El número es "+d.toString();}
 void hablar(Context c,String texto){
  if(tts==null){tts=new TextToSpeech(c.getApplicationContext(),st->{if(st==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("es","ES"));tts.speak(texto,TextToSpeech.QUEUE_FLUSH,null,"mr");}});}
  else tts.speak(texto,TextToSpeech.QUEUE_FLUSH,null,"mr");
 }
}
