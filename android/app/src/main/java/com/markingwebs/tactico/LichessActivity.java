package com.markingwebs.tactico;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.util.Base64;
import android.webkit.*;
import android.view.WindowManager;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.concurrent.*;
import org.json.*;

public final class LichessActivity extends Activity {
 private WebView web;
 static LichessActivity current;
 private boolean overlayRequested=false;
 private boolean launchTrainingAfterOverlay=false;
 private static final int OVERLAY_REQUEST=701;
 private volatile String token="";
 private long retryAt=0;
 private final ExecutorService executor=Executors.newSingleThreadExecutor();
 private final ExecutorService loginExecutor=Executors.newSingleThreadExecutor();
 private volatile ServerSocket listener;
 private static final String HOME="https://appassets.androidplatform.net/lichess3.html";
 private static final String CLIENT="markingwebs-tactico-android";
 @Override public void onCreate(Bundle state){
  super.onCreate(state);current=this;getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  web=new WebView(this);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);
  web.setWebChromeClient(new WebChromeClient());
  web.addJavascriptInterface(new Bridge(),"Android");
  web.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){if(HOME.equals(r.getUrl().toString()))try{return new WebResourceResponse("text/html","UTF-8",getAssets().open("lichess3.html"));}catch(IOException e){return null;}return null;}
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(HOME.equals(r.getUrl().toString()))return false;openUrl(r.getUrl().toString());return true;}
  });
  setContentView(web);web.loadUrl(HOME);
 }
 private void openUrl(String value){Uri u=Uri.parse(value);if(!"https".equals(u.getScheme()))return;runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}});}
 private void openAuthorization(String value){Uri u=Uri.parse(value);runOnUiThread(()->{try{Intent browser=new Intent(Intent.ACTION_VIEW,u);Bundle extras=new Bundle();extras.putBinder("android.support.customtabs.extra.SESSION",null);browser.putExtras(extras);browser.putExtra("android.support.customtabs.extra.TITLE_VISIBILITY",1);browser.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);startActivity(browser);}catch(Exception e){openUrl(value);}});}
 private void returnAfterLogin(){runOnUiThread(()->{if(isDestroyed())return;try{startActivity(new Intent(this,LichessActivity.class).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT|Intent.FLAG_ACTIVITY_SINGLE_TOP));}catch(Exception ignored){}});}
 private void reply(int id,JSONObject out){runOnUiThread(()->{if(!isDestroyed())web.evaluateJavascript("window.nativeReply("+id+","+JSONObject.quote(out.toString())+")",null);});}
 private JSONObject result(boolean ok,String key,String value){JSONObject j=new JSONObject();try{j.put("ok",ok);j.put(key,value);}catch(JSONException ignored){}return j;}
 private static String enc(String s)throws Exception{return URLEncoder.encode(s,"UTF-8");}
 private static String random(){byte[] b=new byte[32];new SecureRandom().nextBytes(b);return Base64.encodeToString(b,Base64.URL_SAFE|Base64.NO_WRAP|Base64.NO_PADDING);}
 private static String read(InputStream in)throws IOException{try(InputStream x=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=x.read(b))!=-1){out.write(b,0,n);if(out.size()>64*1024*1024)throw new IOException("Respuesta demasiado grande");}return out.toString("UTF-8");}}
 private String callHttp(String path,String accept,String bearer,String body)throws Exception{
  if(System.currentTimeMillis()<retryAt)throw new IOException("Límite de Lichess; espera un minuto.");
  HttpURLConnection c=(HttpURLConnection)new URL("https://lichess.org"+path).openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(45000);c.setRequestProperty("Accept",accept);c.setRequestProperty("Cache-Control","no-cache");c.setRequestProperty("User-Agent","Markingwebs-Tactico-Android/3.0");if(!bearer.isEmpty())c.setRequestProperty("Authorization","Bearer "+bearer);
  try{if(body!=null){c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/x-www-form-urlencoded");try(OutputStream o=c.getOutputStream()){o.write(body.getBytes(StandardCharsets.UTF_8));}}int status=c.getResponseCode();if(status==429)retryAt=System.currentTimeMillis()+60000;if(status<200||status>=300)throw new IOException("Lichess HTTP "+status);return read(c.getInputStream());}finally{c.disconnect();}
 }
 private static final String SESSION_KEY="lichess3-session-v1";
 private javax.crypto.SecretKey sessionKey()throws Exception{
  KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
  if(ks.containsAlias(SESSION_KEY))return (javax.crypto.SecretKey)ks.getKey(SESSION_KEY,null);
  javax.crypto.KeyGenerator kg=javax.crypto.KeyGenerator.getInstance("AES","AndroidKeyStore");
  kg.init(new android.security.keystore.KeyGenParameterSpec.Builder(SESSION_KEY,android.security.keystore.KeyProperties.PURPOSE_ENCRYPT|android.security.keystore.KeyProperties.PURPOSE_DECRYPT).setBlockModes("GCM").setEncryptionPaddings("NoPadding").build());return kg.generateKey();
 }
 private void saveSession(String value)throws Exception{
  javax.crypto.Cipher c=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");c.init(javax.crypto.Cipher.ENCRYPT_MODE,sessionKey());
  String encrypted=Base64.encodeToString(c.getIV(),Base64.NO_WRAP)+":"+Base64.encodeToString(c.doFinal(value.getBytes(StandardCharsets.UTF_8)),Base64.NO_WRAP);
  if(!getSharedPreferences("lichess_session",MODE_PRIVATE).edit().putString("encrypted",encrypted).commit())throw new IOException("No se pudo guardar la sesión.");
 }
 private void forgetSession()throws Exception{if(!getSharedPreferences("lichess_session",MODE_PRIVATE).edit().remove("encrypted").commit())throw new IOException("No se pudo cerrar la sesión guardada.");token="";}
 private synchronized JSONObject restoreSession()throws Exception{
  String value=getSharedPreferences("lichess_session",MODE_PRIVATE).getString("encrypted","");
  if(value.isEmpty())return result(false,"message","");
  try{String[] parts=value.split(":",2);javax.crypto.Cipher c=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");c.init(javax.crypto.Cipher.DECRYPT_MODE,sessionKey(),new javax.crypto.spec.GCMParameterSpec(128,Base64.decode(parts[0],Base64.NO_WRAP)));String saved=new String(c.doFinal(Base64.decode(parts[1],Base64.NO_WRAP)),StandardCharsets.UTF_8);
   JSONObject account=new JSONObject(callHttp("/api/account","application/json",saved,null));token=saved;return result(true,"user",account.getString("username"));
  }catch(IOException e){if("Lichess HTTP 401".equals(e.getMessage())){forgetSession();return result(false,"message","Autorización vencida. Inicia sesión nuevamente.");}throw e;}
 }
 private synchronized JSONObject login()throws Exception{
  JSONObject restored=restoreSession();if(restored.optBoolean("ok"))return restored;
  String verifier=random(),state=random();String challenge=Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)),Base64.URL_SAFE|Base64.NO_WRAP|Base64.NO_PADDING);
  try(ServerSocket server=new ServerSocket(0,4,InetAddress.getByName("127.0.0.1"))){listener=server;server.setSoTimeout(180000);String redirect="http://127.0.0.1:"+server.getLocalPort()+"/callback";
   openAuthorization("https://lichess.org/oauth?response_type=code&client_id="+enc(CLIENT)+"&redirect_uri="+enc(redirect)+"&scope="+enc("puzzle:read board:play")+"&state="+enc(state)+"&code_challenge="+enc(challenge)+"&code_challenge_method=S256");
   String code=null;long deadline=System.currentTimeMillis()+180000;
   while(code==null&&System.currentTimeMillis()<deadline){try(Socket socket=server.accept()){socket.setSoTimeout(5000);BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream(),StandardCharsets.US_ASCII));String line=in.readLine();if(line==null)continue;String[] parts=line.split(" ");if(parts.length<2)continue;Uri u=Uri.parse("http://127.0.0.1"+parts[1]);boolean valid="/callback".equals(u.getPath())&&state.equals(u.getQueryParameter("state"));if(valid)code=u.getQueryParameter("code");String msg=code!=null?"Autorización recibida. Regresa a Entrenamiento Táctico.":"Autorización no válida.";
    byte[] html=("<html><meta charset='utf-8'><meta name='viewport' content='width=device-width'><body>"+msg+(code!=null?"<p><a href='markingwebs-tactico-lichess3://return'>Volver a Entrenamiento Táctico</a></p>":"")+"</body></html>").getBytes(StandardCharsets.UTF_8);OutputStream out=socket.getOutputStream();out.write(("HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\nCache-Control: no-store\r\nContent-Length: "+html.length+"\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));out.write(html);out.flush();if(valid&&u.getQueryParameter("error")!=null)throw new IOException("Autorización cancelada.");}}
   if(code==null)throw new IOException("Autorización no completada.");
   String next=new JSONObject(callHttp("/api/token","application/json","","grant_type=authorization_code&code="+enc(code)+"&client_id="+enc(CLIENT)+"&redirect_uri="+enc(redirect)+"&code_verifier="+enc(verifier))).getString("access_token");
   JSONObject profile=new JSONObject(callHttp("/api/account","application/json",next,null));saveSession(next);token=next;returnAfterLogin();return result(true,"user",profile.getString("username"));
  }finally{listener=null;}
 }
 private void overlayReady(boolean ok,String message){if(isDestroyed())return;boolean training=launchTrainingAfterOverlay;launchTrainingAfterOverlay=false;web.evaluateJavascript("window.androidOverlayReady("+ok+","+JSONObject.quote(message)+","+training+")",null);}
 private void showOverlay(boolean training){runOnUiThread(()->{if(isDestroyed())return;launchTrainingAfterOverlay=training;if(!android.provider.Settings.canDrawOverlays(this)){overlayRequested=true;try{startActivityForResult(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())),OVERLAY_REQUEST);}catch(Exception e){overlayRequested=false;overlayReady(false,"No se pudo abrir el permiso de superposición.");}return;}startOverlay();});}
 private void startOverlay(){try{startForegroundService(new Intent(this,LichessOverlayService.class));}catch(Exception e){overlayReady(false,"No se pudo iniciar la burbuja: "+e.getMessage());}}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==OVERLAY_REQUEST&&overlayRequested){overlayRequested=false;if(android.provider.Settings.canDrawOverlays(this))startOverlay();else overlayReady(false,"Activa Mostrar sobre otras aplicaciones para usar la burbuja.");}}
 void overlayRead(ValueCallback<String> callback){if(!isDestroyed())web.evaluateJavascript("JSON.stringify(window.androidOverlayState())",callback);}
 void overlayAction(String action){if(!isDestroyed())web.evaluateJavascript("window.androidOverlayAction("+JSONObject.quote(action)+")",null);}
 void overlayStatus(boolean ok,String message){overlayReady(ok,message);}
 private final class Bridge {
  @JavascriptInterface public void showOverlay(){LichessActivity.this.showOverlay(false);}
  @JavascriptInterface public void startTrainingOverlay(){LichessActivity.this.showOverlay(true);}
  @JavascriptInterface public void hideOverlay(){runOnUiThread(()->stopService(new Intent(LichessActivity.this,LichessOverlayService.class)));}
  @JavascriptInterface public void open(String url){openUrl(url);}
  @JavascriptInterface public void call(int id,String method,String args){
   (method.equals("login")?loginExecutor:executor).execute(()->{try{
    JSONObject out;switch(method){case "login":out=login();break;case "restore":out=restoreSession();break;case "logout":forgetSession();out=result(true,"message","Sesión cerrada");break;case "request":JSONObject q=new JSONObject(args);String p=q.getString("path"),accept=q.getString("accept");if(!p.matches("/api/(account|puzzle/activity(?:\\?.*)?|games/user/[A-Za-z0-9_-]+(?:\\?.*)?)")||token.isEmpty())throw new IOException("Solicitud no autorizada");out=result(true,"body",callHttp(p,accept,token,null));break;default:throw new IOException("Acción desconocida");}reply(id,out);
   }catch(Exception e){reply(id,result(false,"message",e.getMessage()==null?"Error de conexión":e.getMessage()));}});
  }
 }
 @Override protected void onDestroy(){stopService(new Intent(this,LichessOverlayService.class));if(current==this)current=null;try{if(listener!=null)listener.close();}catch(IOException ignored){}executor.shutdownNow();loginExecutor.shutdownNow();token="";if(web!=null){web.removeJavascriptInterface("Android");web.destroy();}super.onDestroy();}
}