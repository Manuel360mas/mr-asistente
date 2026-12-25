package com.manuel.mrasistente;
import android.app.Activity;import android.content.*;import android.os.Bundle;import android.widget.*;
public class MainActivity extends Activity{
 EditText nombre,segundos,mensaje;CheckBox activo;SharedPreferences p;
 protected void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("mr",MODE_PRIVATE);
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(40,40,40,40);
  TextView t=new TextView(this);t.setText("MR Asistente de llamadas");t.setTextSize(24);l.addView(t);
  activo=new CheckBox(this);activo.setText("Asistente activado");activo.setChecked(p.getBoolean("activo",true));l.addView(activo);
  nombre=new EditText(this);nombre.setHint("Tu nombre");nombre.setText(p.getString("nombre","Manuel Rincones"));l.addView(nombre);
  segundos=new EditText(this);segundos.setHint("Segundos antes del SMS");segundos.setInputType(2);segundos.setText(""+p.getInt("segundos",10));l.addView(segundos);
  mensaje=new EditText(this);mensaje.setHint("Mensaje SMS");mensaje.setText(p.getString("mensaje","Hola, soy {nombre}. No pude contestar tu llamada. Dejame un mensaje por WhatsApp a este mismo numero y te respondo."));l.addView(mensaje);
  Button g=new Button(this);g.setText("Guardar y pedir permisos");l.addView(g);
  TextView info=new TextView(this);info.setText("Al entrar una llamada dire en voz alta quien llama. Si no contestas en el tiempo elegido, enviare el SMS automaticamente.");l.addView(info);
  setContentView(l);
  g.setOnClickListener(v->{int s=10;try{s=Integer.parseInt(segundos.getText().toString());}catch(Exception e){}
   p.edit().putBoolean("activo",activo.isChecked()).putString("nombre",nombre.getText().toString()).putInt("segundos",s).putString("mensaje",mensaje.getText().toString()).apply();
   requestPermissions(new String[]{"android.permission.READ_PHONE_STATE","android.permission.READ_CALL_LOG","android.permission.READ_CONTACTS","android.permission.SEND_SMS"},1);
   Toast.makeText(this,"Guardado",Toast.LENGTH_SHORT).show();});
 }
}
