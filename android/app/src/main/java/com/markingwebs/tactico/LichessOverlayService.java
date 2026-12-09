package com.markingwebs.tactico;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import org.json.*;

public final class LichessOverlayService extends Service {
 private WindowManager wm;
 private WindowManager.LayoutParams lp;
 private LinearLayout root;
 private TextView clock,total,counts;
 private ProgressBar progress;
 private Button good,bad,pause;
 private final Handler h=new Handler(Looper.getMainLooper());
 private boolean reading=false;
 private final Runnable loop=new Runnable(){public void run(){
  LichessActivity a=LichessActivity.current;
  if(a==null||a.isDestroyed()||!Settings.canDrawOverlays(LichessOverlayService.this)){stopSelf();return;}
  if(!reading){reading=true;a.overlayRead(raw->{reading=false;try{Object value=new JSONTokener(raw).nextValue();if(!(value instanceof String))return;JSONObject j=new JSONObject((String)value);if(j.optBoolean("finished")){stopSelf();return;}if(root==null)return;clock.setText(j.optString("clock","--:--"));total.setText(j.optString("total"));counts.setText("✓ "+j.optInt("good")+"     ✗ "+j.optInt("bad"));pause.setText(j.optString("pause","▶"));good.setEnabled(!j.optBoolean("disabled"));bad.setEnabled(!j.optBoolean("disabled"));progress.setProgress((int)(10*j.optDouble("progress",0)));String c=j.optString("color");try{int color;if(c.startsWith("rgb")){String[] p=c.replaceAll("[^0-9,]","").split(",");color=Color.rgb(Integer.parseInt(p[0]),Integer.parseInt(p[1]),Integer.parseInt(p[2]));}else color=Color.parseColor(c);clock.setTextColor(color);progress.setProgressTintList(android.content.res.ColorStateList.valueOf(color));}catch(Exception ignored){} }catch(Exception ignored){} });}
  h.postDelayed(this,250);
 }};
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 @Override public void onCreate(){super.onCreate();wm=getSystemService(WindowManager.class);}
 @Override public int onStartCommand(Intent i,int flags,int id){
  NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("lichess_overlay","Reloj flotante Lichess",NotificationManager.IMPORTANCE_LOW));
  PendingIntent pi=PendingIntent.getActivity(this,0,new Intent(this,LichessActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  startForeground(32,new Notification.Builder(this,"lichess_overlay").setSmallIcon(R.drawable.ic_timer).setContentTitle("Entrenamiento Táctico 3.0").setContentText("Burbuja de entrenamiento activa").setContentIntent(pi).setOngoing(true).build());
  if(root!=null){LichessActivity a=LichessActivity.current;if(a!=null)a.overlayStatus(true,"");return START_NOT_STICKY;}
  try{if(!Settings.canDrawOverlays(this))throw new IllegalStateException("Permiso de superposición requerido");show();LichessActivity a=LichessActivity.current;if(a!=null)a.overlayStatus(true,"");h.post(loop);}catch(Exception e){LichessActivity a=LichessActivity.current;if(a!=null)a.overlayStatus(false,"No se pudo mostrar la burbuja: "+e.getMessage());stopSelf();}
  return START_NOT_STICKY;
 }
 private TextView label(String text,int size,int color){TextView v=new TextView(this);v.setText(text);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);root.addView(v,new LinearLayout.LayoutParams(-1,-2));return v;}
 private Button button(LinearLayout row,String text,Runnable action,int color){Button b=new Button(this);b.setText(text);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setPadding(0,0,0,0);b.setMinWidth(0);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));b.setOnClickListener(v->action.run());row.addView(b,new LinearLayout.LayoutParams(0,dp(42),1));return b;}
 private void action(String name){LichessActivity a=LichessActivity.current;if(a!=null)a.overlayAction(name);}
 private void returnToApp(){try{startActivity(new Intent(this,LichessActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}catch(Exception ignored){}}
 private void show(){
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(8),dp(5),dp(8),dp(5));GradientDrawable bg=new GradientDrawable();bg.setColor(0xff121a2b);bg.setCornerRadius(dp(16));bg.setStroke(dp(1),0xff34d399);root.setBackground(bg);
  TextView drag=label("⠿ Entrenamiento Táctico",11,0xff94a3b8);clock=label("--:--",34,0xff34d399);total=label("Total 00:00",12,0xff94a3b8);counts=label("✓ 0     ✗ 0",12,0xffcbd5e1);
  progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(1000);root.addView(progress,new LinearLayout.LayoutParams(-1,dp(7)));
  LinearLayout row=new LinearLayout(this);root.addView(row);good=button(row,"✓",()->action("good"),0xff145344);pause=button(row,"▶",()->action("toggle"),0xff263246);bad=button(row,"✗",()->action("bad"),0xff642d3b);
  LinearLayout controls=new LinearLayout(this);root.addView(controls);button(controls,"↗",()->returnToApp(),0xff263246);button(controls,"Terminar",()->{action("finish");returnToApp();},0xff344157);button(controls,"×",()->{action("close");stopSelf();},0xff642d3b);
  label("Michael Pérez · Markingwebs",10,0xff94a3b8);
  lp=new WindowManager.LayoutParams(Math.min(dp(260),getResources().getDisplayMetrics().widthPixels-dp(12)),-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.START;lp.x=dp(16);lp.y=dp(100);
  View.OnTouchListener move=new View.OnTouchListener(){int x,y;float rx,ry;public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:x=lp.x;y=lp.y;rx=e.getRawX();ry=e.getRawY();return true;case MotionEvent.ACTION_MOVE:lp.x=Math.max(0,Math.min(getResources().getDisplayMetrics().widthPixels-lp.width,x+(int)(e.getRawX()-rx)));lp.y=Math.max(0,Math.min(getResources().getDisplayMetrics().heightPixels-root.getHeight()-dp(32),y+(int)(e.getRawY()-ry)));try{wm.updateViewLayout(root,lp);}catch(Exception ignored){}return true;default:return true;}}};drag.setOnTouchListener(move);clock.setOnTouchListener(move);
  wm.addView(root,lp);
 }
 @Override public IBinder onBind(Intent i){return null;}
 @Override public void onDestroy(){h.removeCallbacksAndMessages(null);if(root!=null){try{wm.removeView(root);}catch(Exception ignored){}root=null;}super.onDestroy();}
}