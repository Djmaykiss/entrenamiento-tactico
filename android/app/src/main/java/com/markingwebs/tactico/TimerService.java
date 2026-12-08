package com.markingwebs.tactico;
import android.app.*;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.view.*;
import android.widget.*;
public class TimerService extends Service {
 final Session s=Session.S;
 final Handler h=new Handler(Looper.getMainLooper());
 WindowManager wm; LinearLayout bubble; WindowManager.LayoutParams lp; TextView clock,total; ProgressBar progress; Button pause,ok,bad;
 final Runnable loop=new Runnable(){public void run(){s.tick();if(s.ended){stopSelf();return;}paint();h.postDelayed(this,100);}};
 @Override public void onCreate(){super.onCreate();wm=getSystemService(WindowManager.class);NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("timer","Entrenamiento Táctico",NotificationManager.IMPORTANCE_LOW));h.post(loop);}
 @Override public int onStartCommand(Intent i,int flags,int id){Notification n=new Notification.Builder(this,"timer").setSmallIcon(com.markingwebs.tactico.R.drawable.ic_timer).setContentTitle("Entrenamiento Táctico").setContentText("Reloj de entrenamiento activo").setOngoing(true).setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)).build();startForeground(1,n);if(i!=null&&"FLOAT".equals(i.getAction())&&Settings.canDrawOverlays(this))show();else hide();return START_NOT_STICKY;}
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(String t,int size,int color){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);bubble.addView(v);return v;}
 Button button(LinearLayout row,String text,Runnable r,int color){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));b.setPadding(0,0,0,0);b.setMinWidth(0);b.setOnClickListener(v->r.run());row.addView(b,new LinearLayout.LayoutParams(0,dp(42),1));return b;}
 void show(){if(bubble!=null)return;bubble=new LinearLayout(this);bubble.setOrientation(LinearLayout.VERTICAL);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xff121A2B);bg.setCornerRadius(dp(18));bg.setStroke(dp(1),0xff34D399);bubble.setBackground(bg);bubble.setPadding(dp(6),dp(6),dp(6),dp(6));
 TextView drag=label("⠿ Arrastrar · Táctico",12,0xff94A3B8);clock=label(s.countdown(),32,0xff34D399);total=label("Total "+s.total(),12,0xff94A3B8);progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(1000);bubble.addView(progress,new LinearLayout.LayoutParams(-1,dp(7)));
 LinearLayout row=new LinearLayout(this);bubble.addView(row);ok=button(row,"✓",()->s.record(true),0xff145344);pause=button(row,"▶",()->s.toggle(),0xff263246);bad=button(row,"✗",()->s.record(false),0xff642d3b);button(row,"↗",()->open(false),0xff263246);LinearLayout end=new LinearLayout(this);bubble.addView(end);button(end,"Terminar",()->open(true),0xff344157);credit("Michael Pérez","https://djmaykiss.github.io/Minuevocurriculum/");credit("Markingwebs","https://markingwebs.com/");
 lp=new WindowManager.LayoutParams(Math.min(dp(245),getResources().getDisplayMetrics().widthPixels-dp(12)),-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.START;lp.x=dp(20);lp.y=dp(100);
 View.OnTouchListener mover=new View.OnTouchListener(){int x,y;float rx,ry;public boolean onTouch(View v,android.view.MotionEvent e){if(e.getAction()==MotionEvent.ACTION_DOWN){x=lp.x;y=lp.y;rx=e.getRawX();ry=e.getRawY();return true;}if(e.getAction()==MotionEvent.ACTION_MOVE){lp.x=Math.max(0,x+(int)(e.getRawX()-rx));lp.y=Math.max(0,y+(int)(e.getRawY()-ry));wm.updateViewLayout(bubble,lp);return true;}return true;}};drag.setOnTouchListener(mover);clock.setOnTouchListener(mover);
 try{wm.addView(bubble,lp);}catch(Exception e){bubble=null;}paint();}
 void credit(String title,String url){TextView v=label(title,10,0xff94A3B8);v.setPaintFlags(v.getPaintFlags()|android.graphics.Paint.UNDERLINE_TEXT_FLAG);v.setOnClickListener(w->{try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}});}
 void paint(){if(bubble==null)return;clock.setText(s.countdown());clock.setTextColor(s.left<=10000?0xffF87171:s.left<=60000?0xfffbbf24:0xff34D399);total.setText("Total "+s.total());progress.setProgress((int)(1000*s.left/s.duration));progress.setProgressTintList(android.content.res.ColorStateList.valueOf(s.left<=10000?0xffF87171:s.left<=60000?0xfffbbf24:0xff34D399));pause.setText(s.running?"Ⅱ":"▶");ok.setEnabled(s.active);bad.setEnabled(s.active);}
 void open(boolean end){if(end)s.end();Intent i=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(i);hide();if(end)stopSelf();}
 void hide(){if(bubble!=null){try{wm.removeView(bubble);}catch(Exception ignored){}bubble=null;}}
 @Override public void onDestroy(){h.removeCallbacks(loop);hide();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
