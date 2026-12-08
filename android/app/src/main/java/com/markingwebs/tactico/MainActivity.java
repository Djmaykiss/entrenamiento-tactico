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
 final int BG=0xff0B1020, GREEN=0xff34D399, RED=0xffF87171, MUTED=0xff94A3B8;
 ProgressBar progress; TextView[] counts; LinearLayout body; TextView clock,total,score,status,exercise; Button start,ok,bad; EditText mins,secs; boolean summary=false,full=false,permissionPending=false;
 final Runnable loop=new Runnable(){public void run(){s.tick();if(summary!=s.ended)render();paint();handler.postDelayed(this,100);}};
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);render();}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(loop);handler.post(loop);if(permissionPending){permissionPending=false;if(Settings.canDrawOverlays(this))floating();else Toast.makeText(this,"Permiso de superposición no concedido",Toast.LENGTH_LONG).show();}}
 @Override protected void onPause(){handler.removeCallbacks(loop);super.onPause();}
 @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);render();}
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(String text,int size,int color){TextView v=new TextView(this);v.setText(text);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);v.setPadding(dp(4),dp(5),dp(4),dp(5));body.addView(v);return v;}
 android.graphics.drawable.GradientDrawable shape(int color,int radius){android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));g.setStroke(dp(1),0xff263246);return g;}
 Button btn(String text,Runnable run,int color){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x44ffffff),shape(color,12),null));b.setOnClickListener(v->run.run());LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(44));bp.setMargins(0,dp(3),0,dp(3));body.addView(b,bp);return b;}
 void cards(){LinearLayout row=new LinearLayout(this);body.addView(row,new LinearLayout.LayoutParams(-1,-2));counts=new TextView[3];String[] names={"BUENAS","MALAS","TOTAL"};int[] colors={GREEN,RED,Color.WHITE};for(int i=0;i<3;i++){LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setGravity(Gravity.CENTER);card.setPadding(0,dp(8),0,dp(8));card.setBackground(shape(0xff121A2B,14));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(dp(3),dp(6),dp(3),dp(6));row.addView(card,cp);TextView value=new TextView(this);value.setTextSize(25);value.setTextColor(colors[i]);card.addView(value);counts[i]=value;TextView name=new TextView(this);name.setText(names[i]);name.setTextSize(10);name.setTextColor(MUTED);card.addView(name);}}
 boolean applyTime(boolean force){try{int m=Integer.parseInt(mins.getText().toString()),n=Integer.parseInt(secs.getText().toString());if(m<0||m>180||n<0||n>59||m+n==0)throw new Exception();long d=(m*60L+n)*1000;if(force||d!=s.duration){s.duration=d;s.reset();s.status="Tiempo configurado: "+s.countdown();}paint();return true;}catch(Exception e){Toast.makeText(this,"Tiempo inválido",Toast.LENGTH_SHORT).show();return false;}}
 void service(String action){Intent i=new Intent(this,TimerService.class).setAction(action);startForegroundService(i);}
 void floating(){if(!Settings.canDrawOverlays(this)){permissionPending=true;startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));return;}service("FLOAT");moveTaskToBack(true);}
 void fullscreen(boolean on){full=on;if(android.os.Build.VERSION.SDK_INT>=30){WindowInsetsController c=getWindow().getInsetsController();if(c!=null){if(on){c.hide(WindowInsets.Type.systemBars());c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);}else c.show(WindowInsets.Type.systemBars());}}else getWindow().getDecorView().setSystemUiVisibility(on?5894:0);}
 void render(){summary=s.ended;ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setGravity(Gravity.CENTER_HORIZONTAL);body.setPadding(dp(18),dp(20),dp(18),dp(24));scroll.addView(body);setContentView(scroll);
 label(summary?"♞ Entrenamiento finalizado":"♞ Entrenamiento Táctico",24,Color.WHITE);
 if(!summary)label("Cálculo · Táctica · Concentración",12,MUTED);
 label("TIEMPO TOTAL DE ENTRENAMIENTO",12,MUTED);total=label(s.total(),34,Color.WHITE);
 if(summary){clock=score=status=exercise=null;cards();label((s.good+s.bad)+" ejercicios realizados",18,Color.WHITE);label("Efectividad: "+s.accuracy()+"%\nTiempos agotados: "+s.expired+"\nTiempo activo: "+s.format(s.activeMillis,true),16,MUTED);btn("Nuevo entrenamiento",()->{s.fresh();render();},0xff145344);}
 else{btn("Normal",()->{fullscreen(false);if(s.running)service("NORMAL");else stopService(new Intent(this,TimerService.class));},0xff121A2B);btn("Pantalla completa",()->fullscreen(true),0xff121A2B);btn("Burbuja flotante",this::floating,0xff121A2B);
 exercise=label("",16,MUTED);clock=label(s.countdown(),56,GREEN);progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(1000);body.addView(progress,new LinearLayout.LayoutParams(-1,dp(8)));
 LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);body.addView(row);mins=new EditText(this);secs=new EditText(this);for(EditText e:new EditText[]{mins,secs}){e.setInputType(2);e.setTextColor(Color.WHITE);e.setGravity(Gravity.CENTER);row.addView(e,new LinearLayout.LayoutParams(dp(80),dp(48)));}mins.setHint("Min");secs.setHint("Seg");mins.setText(""+s.duration/60000);secs.setText(""+s.duration/1000%60);btn("Aplicar tiempo",()->applyTime(true),0xff121A2B);
 start=btn("Iniciar",()->{if(!s.running&&!applyTime(false))return;s.toggle();if(s.running)service("NORMAL");paint();},0xff121A2B);btn("Reiniciar reloj",()->{s.reset();paint();},0xff121A2B);ok=btn("✓ Resuelto",()->{s.record(true);paint();},0xff145344);bad=btn("✗ No resuelto",()->{s.record(false);paint();},0xff642d3b);cards();status=label("",13,MUTED);CheckBox cb=new CheckBox(this);cb.setText("Avisos sonoros: 60, 30 y 10 segundos");cb.setTextColor(Color.WHITE);cb.setChecked(s.sound);cb.setOnCheckedChangeListener((v,c)->s.sound=c);body.addView(cb);btn("Terminar entrenamiento",()->{s.end();stopService(new Intent(this,TimerService.class));render();},0xff344157);}
 credit("Programador: Maycol Pérez","https://djmaykiss.github.io/Minuevocurriculum/");credit("© 2026 Todos los derechos reservados · Markingwebs","https://markingwebs.com/");paint();}
 void credit(String title,String url){TextView v=label(title,12,MUTED);v.setPaintFlags(v.getPaintFlags()|android.graphics.Paint.UNDERLINE_TEXT_FLAG);v.setOnClickListener(w->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){Toast.makeText(this,"No se encontró navegador",Toast.LENGTH_SHORT).show();}});}
 void credit(String title,String url){TextView v=label(title,12,MUTED);v.setPaintFlags(v.getPaintFlags()|android.graphics.Paint.UNDERLINE_TEXT_FLAG);v.setOnClickListener(w->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(android.content.ActivityNotFoundException ignored){}});}
 void paint(){if(total==null)return;total.setText(s.total());if(counts!=null){counts[0].setText(""+s.good);counts[1].setText(""+s.bad);counts[2].setText(""+(s.good+s.bad));}if(summary||clock==null)return;clock.setText(s.countdown());clock.setTextColor(s.left<=10000?RED:s.left<=60000?0xfffbbf24:GREEN);exercise.setText("Ejercicio #"+(s.good+s.bad+1));progress.setProgress((int)(1000*s.left/s.duration));progress.setProgressTintList(android.content.res.ColorStateList.valueOf(s.left<=10000?RED:s.left<=60000?0xfffbbf24:GREEN));status.setText(s.status);start.setText(s.running?"Pausar":s.active?"Continuar":"Iniciar");ok.setEnabled(s.active);bad.setEnabled(s.active);}
}
