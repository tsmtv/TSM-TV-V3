package com.tsmtv.downloader;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class MainActivity extends Activity {
 static class App {String name,url;App(String n,String u){name=n;url=u;}}
 ArrayList<App> apps=new ArrayList<>();GridView grid;TextView status;ProgressBar bar;Button install;File apk;long downloadId=-1;Handler handler=new Handler(Looper.getMainLooper());BaseAdapter adapter;
 String catalog="https://raw.githubusercontent.com/tsmtv/TSM-TV-V3/main/catalog/apps.json";
 @Override public void onCreate(Bundle state){super.onCreate(state);
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,14,24,14);root.setBackgroundColor(0xff101827);setContentView(root);
 TextView title=new TextView(this);title.setText("TSM-TV App Store");title.setTextColor(Color.WHITE);title.setTextSize(27);title.setTypeface(null,Typeface.BOLD);root.addView(title);
 status=new TextView(this);status.setTextColor(0xffd3e4fa);status.setTextSize(16);status.setPadding(0,10,0,10);root.addView(status);
 LinearLayout buttons=new LinearLayout(this);buttons.setOrientation(0);root.addView(buttons);
 Button reload=new Button(this);reload.setText("Muat ulang");reload.setOnClickListener(v->load());buttons.addView(reload);
 install=new Button(this);install.setText("Install APK");install.setVisibility(View.GONE);install.setOnClickListener(v->install());buttons.addView(install);
 bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setVisibility(View.GONE);root.addView(bar,new LinearLayout.LayoutParams(-1,20));
 grid=new GridView(this);grid.setNumColumns(4);grid.setHorizontalSpacing(16);grid.setVerticalSpacing(16);grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);grid.setSelector(android.R.color.holo_blue_light);grid.setFocusable(true);grid.setFocusableInTouchMode(true);grid.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
 adapter=new BaseAdapter(){public int getCount(){return apps.size();}public Object getItem(int p){return apps.get(p);}public long getItemId(int p){return p;}public View getView(int p,View old,ViewGroup parent){LinearLayout card=new LinearLayout(MainActivity.this);card.setOrientation(1);card.setGravity(Gravity.CENTER);card.setPadding(10,15,10,15);card.setMinimumHeight(170);GradientDrawable bg=new GradientDrawable();bg.setColor(0xff263953);bg.setCornerRadius(16);card.setBackground(bg);TextView icon=new TextView(MainActivity.this);icon.setText("APK");icon.setTextColor(0xff7bd1ff);icon.setTypeface(null,Typeface.BOLD);icon.setTextSize(32);icon.setGravity(Gravity.CENTER);card.addView(icon,new LinearLayout.LayoutParams(-1,95));TextView name=new TextView(MainActivity.this);name.setText(apps.get(p).name);name.setTextColor(-1);name.setTextSize(17);name.setGravity(Gravity.CENTER);card.addView(name);return card;}};
 grid.setAdapter(adapter);grid.setOnItemClickListener((a,v,p,id)->choose(apps.get(p)));
 grid.setOnKeyListener((v,key,e)->{if(e.getAction()==KeyEvent.ACTION_DOWN&&(key==KeyEvent.KEYCODE_DPAD_CENTER||key==KeyEvent.KEYCODE_ENTER||key==KeyEvent.KEYCODE_NUMPAD_ENTER)){int p=grid.getSelectedItemPosition();if(p>=0&&p<apps.size())choose(apps.get(p));return true;}return false;});load();}
 void load(){status.setText("Memuat katalog...");new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL(catalog).openConnection();c.setConnectTimeout(15000);c.setReadTimeout(20000);if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode()+". Upload catalog/apps.json ke branch main.");ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}c.disconnect();JSONArray data=new JSONObject(out.toString("UTF-8")).getJSONArray("apps");ArrayList<App> result=new ArrayList<>();for(int i=0;i<data.length();i++){JSONObject o=data.getJSONObject(i);String name=o.optString("name");String url=o.optString("apkUrl");if(url.startsWith("https://")&&name.length()>0)result.add(new App(name,url));}handler.post(()->{apps.clear();apps.addAll(result);adapter.notifyDataSetChanged();status.setText(apps.size()+" aplikasi. Pilih dengan arah remote lalu OK.");grid.requestFocus();if(!apps.isEmpty())grid.setSelection(0);});}catch(Exception e){handler.post(()->status.setText("Katalog gagal: "+e.getMessage()));}}).start();}
 void choose(App app){new AlertDialog.Builder(this).setTitle(app.name).setMessage("Download APK dari GitHub Releases?").setPositiveButton("Download",(d,w)->download(app.url)).setNegativeButton("Batal",null).show();}
 void download(String url){if(downloadId!=-1){status.setText("Tunggu unduhan sebelumnya selesai");return;}File dir=getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);if(dir==null){status.setText("Penyimpanan tidak tersedia");return;}apk=null;install.setVisibility(View.GONE);bar.setProgress(0);bar.setVisibility(View.VISIBLE);File file=new File(dir,"tsmtv-"+System.currentTimeMillis()+".apk");try{DownloadManager.Request req=new DownloadManager.Request(Uri.parse(url));req.setTitle("TSM-TV APK");req.setDestinationUri(Uri.fromFile(file));req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);DownloadManager dm=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);downloadId=dm.enqueue(req);poll(dm,downloadId,file);}catch(Exception e){downloadId=-1;bar.setVisibility(View.GONE);status.setText("Download gagal: "+e.getMessage());}}
 void poll(DownloadManager dm,long id,File file){handler.postDelayed(()->{if(downloadId!=id)return;try(Cursor c=dm.query(new DownloadManager.Query().setFilterById(id))){if(c==null||!c.moveToFirst()){finish(false,file);return;}int s=c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));long total=c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));long done=c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));if(total>0){int pct=(int)Math.min(100,done*100/total);bar.setProgress(pct);status.setText("Mengunduh "+pct+"%");}else status.setText("Mengunduh "+done/1024+" KB");if(s==DownloadManager.STATUS_SUCCESSFUL){finish(true,file);return;}if(s==DownloadManager.STATUS_FAILED){finish(false,file);return;}}catch(Exception e){finish(false,file);return;}poll(dm,id,file);},700);}
 void finish(boolean ok,File file){downloadId=-1;bar.setVisibility(View.GONE);if(ok&&file.exists()&&file.length()>0){apk=file;status.setText("Download selesai. Tekan Install.");install.setVisibility(View.VISIBLE);install.requestFocus();}else status.setText("Download gagal. Periksa link dan koneksi.");}
 void install(){if(apk==null||!apk.exists()){status.setText("File APK belum ada");return;}if(Build.VERSION.SDK_INT>=26&&!getPackageManager().canRequestPackageInstalls()){new AlertDialog.Builder(this).setMessage("Izinkan instalasi dari TSM-TV App Store di pengaturan, kemudian tekan Install lagi.").setPositiveButton("Pengaturan",(d,w)->{try{startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));}catch(Exception e){status.setText("Pengaturan tidak tersedia");}}).setNegativeButton("Batal",null).show();return;}try{Uri uri=FileProvider.getUriForFile(this,getPackageName()+".files",apk);Intent intent=new Intent(Intent.ACTION_VIEW);intent.setDataAndType(uri,"application/vnd.android.package-archive");intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(intent);}catch(Exception e){status.setText("Installer gagal: "+e.getMessage());}}
}
