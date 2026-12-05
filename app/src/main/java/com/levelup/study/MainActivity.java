package com.levelup.study;
import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.webkit.*;
import android.widget.Toast;
import org.json.JSONObject;
import java.net.*;
import java.io.*;

public class MainActivity extends Activity {
  private static final String MANIFEST = "https://raw.githubusercontent.com/Indrajeet-Badhel/Level-up/main/update.json";
  private long downloadId = -1;
  private Uri pendingInstall;
  private final BroadcastReceiver complete = new BroadcastReceiver() {
    @Override public void onReceive(Context context, Intent intent) {
      if (DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(intent.getAction()) && intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1) == downloadId) {
        DownloadManager manager = (DownloadManager)getSystemService(DOWNLOAD_SERVICE);
        try (Cursor c = manager.query(new DownloadManager.Query().setFilterById(downloadId))) {
          if (c != null && c.moveToFirst() && c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)) == DownloadManager.STATUS_SUCCESSFUL) { pendingInstall = manager.getUriForDownloadedFile(downloadId); installDownloaded(); }
          else toast("Download failed. Please try again.");
        }
      }
    }
  };
  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
    if (Build.VERSION.SDK_INT >= 33) registerReceiver(complete, filter, Context.RECEIVER_EXPORTED); else registerReceiver(complete, filter);
    WebView web = new WebView(this);
    web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true);
    web.addJavascriptInterface(new Updates(), "LevelUpUpdates");
    web.setWebViewClient(new WebViewClient(){ @Override public boolean shouldOverrideUrlLoading(WebView view, String url) { if (url.startsWith("https://")) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); return true; } return false; }});
    setContentView(web); web.loadUrl("file:///android_asset/index.html");
  }
  @Override protected void onDestroy(){ unregisterReceiver(complete); super.onDestroy(); }
  @Override protected void onResume(){ super.onResume(); if (pendingInstall != null && (Build.VERSION.SDK_INT < 26 || getPackageManager().canRequestPackageInstalls())) installDownloaded(); }
  private void toast(String text){ runOnUiThread(() -> Toast.makeText(this,text,Toast.LENGTH_LONG).show()); }
  private class Updates { @JavascriptInterface public void check(){ runOnUiThread(() -> { toast("Checking for updates…"); new Thread(() -> checkUpdate()).start(); }); } }
  private void checkUpdate(){
    try {
      HttpURLConnection c = (HttpURLConnection)new URL(MANIFEST).openConnection(); c.setConnectTimeout(12000); c.setReadTimeout(12000); c.setRequestProperty("Accept", "application/json");
      if(c.getResponseCode()!=200) throw new Exception("Update information is unavailable");
      ByteArrayOutputStream out = new ByteArrayOutputStream(); try(InputStream in=c.getInputStream()){ byte[] buf=new byte[2048]; int n; while((n=in.read(buf))!=-1){out.write(buf,0,n); if(out.size()>32768) throw new Exception("Invalid update file");} } finally {c.disconnect();}
      JSONObject data = new JSONObject(out.toString("UTF-8")); int version=data.getInt("versionCode"); String versionName=data.getString("versionName"), url=data.getString("apkUrl");
      Uri parsed=Uri.parse(url);
      if(!"https".equals(parsed.getScheme()) || !"raw.githubusercontent.com".equals(parsed.getHost()) || !parsed.getPath().startsWith("/Indrajeet-Badhel/Level-up/main/releases/") || !parsed.getPath().endsWith(".apk")) throw new Exception("Invalid APK address");
      int current=getPackageManager().getPackageInfo(getPackageName(),0).versionCode;
      if(version<=current){toast("You already have the latest version.");return;}
      runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("Update available: " + versionName).setMessage("Download and install the latest Level Up update? Android will ask you to confirm installation.").setNegativeButton("Later",null).setPositiveButton("Download",(dialog,which)->startDownload(url)).show());
    } catch(Exception e){toast("Could not check for updates. Check your internet connection and try again.");}
  }
  private void startDownload(String url){
    try { DownloadManager.Request req=new DownloadManager.Request(Uri.parse(url)); req.setTitle("Level Up update"); req.setDescription("Downloading the latest version"); req.setMimeType("application/vnd.android.package-archive"); req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED); downloadId=((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(req); toast("Downloading update…"); }
    catch(Exception e){toast("Could not start download.");}
  }
  private void installDownloaded(){
    if(pendingInstall==null){toast("Downloaded update not found.");return;}
    if(Build.VERSION.SDK_INT>=26 && !getPackageManager().canRequestPackageInstalls()){
      new AlertDialog.Builder(this).setTitle("Allow app updates").setMessage("Allow Level Up to install updates, then return to the app to continue.").setNegativeButton("Later",null).setPositiveButton("Open settings",(d,w)->startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())))).show(); return;
    }
    try {Intent intent=new Intent(Intent.ACTION_VIEW);intent.setDataAndType(pendingInstall,"application/vnd.android.package-archive");intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);pendingInstall=null;startActivity(intent);} catch(Exception e){toast("Could not open the Android installer.");}
  }
}
