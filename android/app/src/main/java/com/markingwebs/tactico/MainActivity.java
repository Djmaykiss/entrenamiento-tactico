package com.markingwebs.tactico;
import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.content.Intent;
import android.provider.Settings;
import android.net.Uri;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
public class MainActivity extends Activity {
 final Session s=Session.S;
 final Handler handler=new Handler(Looper.getMainLooper());
 final int BG=0xff15191f, GREEN=0xff65d69b, RED=0xfffb8383, MUTED=0xffaab4c0;
 LinearLayout body; TextView clock,total,score,status,exercise; Button start,ok,bad; EditText mins,secs; boolean summary=false,full=false,permissionPending=false;
 final Runnable loop=new Runnable(){public void run(){s.tick();if(summary!=s.ended)render();paint();handler.postDelayed(this,100);}};
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);render();}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(loop);handler.post(loop);if(permissionPending){permissionPending=false;if(Settings.canDrawOverlays(this))floating();else Toast.makeText(this,"Permiso de superposición no concedido",Toast.LENGTH_LONG).show();}}
 @Override protected void onPause(){handler.removeCallbacks(loop);super.onPause();}
 @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);render();}
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(String text,int size,int color){TextView v=new TextView(this);v.setText(text);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);v.setPadding(dp(4),dp(5),dp(4),dp(5));body.addView(v);return v;}
 Button btn(String text,Runnable run,int color){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));b.setOnClickListener(v->run.run());body.addView(b,new LinearLayout.LayoutParams(-1,dp(48)));return b;}
 void service(String action){Intent i=new Intent(this,TimerService.class).setAction(action);startForegroundService(i);}
 void floating(){if(!Settings.canDrawOverlays(this)){permissionPending=true;startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));return;}service("FLOAT");moveTaskToBack(true);}
 void fullscreen(boolean on){full=on;if(android.os.Build.VERSION.SDK_INT>=30){WindowInsetsController c=getWindow().getInsetsController();if(c!=null){if(on){c.hide(WindowInsets.Type.systemBars());c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);}else c.show(WindowInsets.Type.systemBars());}}else getWindow().getDecorView().setSystemUiVisibility(on?5894:0);}
 void render(){summary=s.ended;ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setGravity(Gravity.CENTER_HORIZONTAL);body.setPadding(dp(18),dp(20),dp(18),dp(24));scroll.addView(body);setContentView(scroll);
 label(summary?"♞ Entrenamiento finalizado":"♞ Entrenamiento Táctico",24,Color.WHITE);
 label("TIEMPO TOTAL DE ENTRENAMIENTO",12,MUTED);total=label(s.total(),34,Color.WHITE);
 if(summary){clock=score=status=exercise=null;label(s.good+" buenas · "+s.bad+" malas",24,GREEN);label((s.good+s.bad)+" ejercicios realizados",18,Color.WHITE);label("Efectividad: "+s.accuracy()+"%\nTiempos agotados: "+s.expired+"\nTiempo activo: "+s.format(s.activeMillis,true),16,MUTED);btn("Nuevo entrenamiento",()->{s.fresh();render();},0xff206b45);}
 else{btn("Normal",()->{fullscreen(false);if(s.running)service("NORMAL");else stopService(new Intent(this,TimerService.class));},0xff303740);btn("Pantalla completa",()->fullscreen(true),0xff303740);btn("Burbuja flotante",this::floating,0xff303740);
 exercise=label("",16,MUTED);clock=label(s.countdown(),56,GREEN);
 LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);body.addView(row);mins=new EditText(this);secs=new EditText(this);for(EditText e:new EditText[]{mins,secs}){e.setInputType(2);e.setTextColor(Color.WHITE);e.setGravity(Gravity.CENTER);row.addView(e,new LinearLayout.LayoutParams(dp(80),dp(48)));}mins.setHint("Min");secs.setHint("Seg");mins.setText(""+s.duration/60000);secs.setText(""+s.duration/1000%60);btn("Aplicar minutos y segundos",()->{try{int m=Integer.parseInt(mins.getText().toString()),n=Integer.parseInt(secs.getText().toString());if(m<0||m>180||n<0||n>59||m+n==0)throw new Exception();s.duration=(m*60L+n)*1000;s.reset();paint();}catch(Exception e){Toast.makeText(this,"Tiempo inválido",Toast.LENGTH_SHORT).show();}},0xff303740);
 start=btn("Iniciar",()->{s.toggle();if(s.running)service("NORMAL");paint();},0xff303740);btn("Reiniciar reloj",()->{s.reset();paint();},0xff303740);ok=btn("✓ Resuelto",()->{s.record(true);paint();},0xff206b45);bad=btn("✗ No resuelto",()->{s.record(false);paint();},0xff852f36);score=label("",18,Color.WHITE);status=label("",13,MUTED);CheckBox cb=new CheckBox(this);cb.setText("Avisos sonoros: 60, 30 y 10 segundos");cb.setTextColor(Color.WHITE);cb.setChecked(s.sound);cb.setOnCheckedChangeListener((v,c)->s.sound=c);body.addView(cb);btn("Terminar entrenamiento",()->{s.end();stopService(new Intent(this,TimerService.class));render();},0xff344157);}
 label("Programador: Maycol Pérez",12,MUTED);paint();}
 void paint(){if(total==null)return;total.setText(s.total());if(summary||clock==null)return;clock.setText(s.countdown());clock.setTextColor(s.left<=10000?RED:s.left<=60000?0xfffbbf24:GREEN);exercise.setText("Ejercicio #"+(s.good+s.bad+1));score.setText(s.good+" buenas · "+s.bad+" malas · "+(s.good+s.bad)+" total");status.setText(s.status);start.setText(s.running?"Pausar":s.active?"Continuar":"Iniciar");ok.setEnabled(s.active);bad.setEnabled(s.active);}
}
