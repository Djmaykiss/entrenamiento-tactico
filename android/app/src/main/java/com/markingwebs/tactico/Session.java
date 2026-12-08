package com.markingwebs.tactico;
import android.os.SystemClock;
import android.media.AudioManager;
import android.media.ToneGenerator;
import java.util.Locale;
final class Session {
 static final Session S=new Session();
 long duration=300000,left=300000,deadline,start=-1,finish=-1,activeMillis=0,segment;
 int good,bad,expired,warnings;
 boolean running,active,ended,sound=true;
 String status="Listo para comenzar";
 ToneGenerator tone;
 long now(){return SystemClock.elapsedRealtime();}
 String format(long ms,boolean hours){long n=Math.max(0,ms)/1000;return hours?String.format(Locale.US,"%02d:%02d:%02d",n/3600,n/60%60,n%60):String.format(Locale.US,"%02d:%02d",n/60,n%60);}
 String countdown(){return format(((left+999)/1000)*1000,false);}
 String total(){return format(start<0?0:(finish<0?now():finish)-start,true);}
 void beep(boolean alarm){if(!sound)return;try{if(tone==null)tone=new ToneGenerator(AudioManager.STREAM_MUSIC,85);tone.startTone(alarm?ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD:ToneGenerator.TONE_PROP_BEEP,alarm?1500:180);}catch(Exception ignored){}}
 void stop(){if(running)activeMillis+=Math.max(0,Math.min(now(),deadline)-segment);running=false;}
 void reset(){stop();left=duration;active=false;warnings=0;}
 void begin(){if(ended||running)return;long n=now();if(start<0)start=n;segment=n;deadline=n+left;active=running=true;status="Calculando";}
 boolean tick(){if(!running)return false;long old=left;left=Math.max(0,deadline-now());if(left==0){stop();bad++;expired++;beep(true);reset();begin();status="Tiempo agotado: no resuelto";return true;}int[] marks={60,30,10};for(int i=0;i<3;i++){long m=marks[i]*1000L;if(old>m&&left<=m&&(warnings&(1<<i))==0){warnings|=1<<i;beep(false);status="Quedan "+marks[i]+" segundos";}}return false;}
 void toggle(){if(running){if(!tick()){stop();status="En pausa";}}else begin();}
 void record(boolean ok){if(!active||ended||tick())return;stop();if(ok)good++;else bad++;reset();begin();status=ok?"Ejercicio resuelto":"Ejercicio no resuelto";}
 void end(){if(ended)return;tick();stop();finish=now();active=false;ended=true;}
 void fresh(){stop();good=bad=expired=0;start=finish=-1;activeMillis=0;ended=false;reset();status="Listo para comenzar";}
 int accuracy(){return good+bad==0?0:Math.round(good*100f/(good+bad));}
}
