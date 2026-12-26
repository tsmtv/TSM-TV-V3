package com.tsmtv.downloader;

import android.app.*;
import android.database.Cursor;
import android.provider.Settings;
import androidx.core.content.FileProvider;
import java.io.File;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.regex.*;

public class MainActivity extends Activity {
 static class AppItem { String title, link; AppItem(String t,String l){title=t;link=l;} }
 final ArrayList<AppItem> apps=new ArrayList<>();
 GridView grid; TextView status; ProgressBar progress; Button installButton; File readyFile; long downloadId=-1; Handler polling=new Handler(Looper.getMainLooper()); BaseAdapter adapter; Handler ui=new Handler(Looper.getMainLooper());
 int navy=Color.rgb(14,22,38);
 @Override public void onCreate(Bundle state){super.onCreate(state);
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(28,20,28,12);root.setBackgroundColor(navy);setContentView(root);
 TextView heading=new TextView(this);heading.setText("TSM-TV  |  Aplikasi Android TV");heading.setTextColor(Color.WHITE);heading.setTextSize(26);heading.setTypeface(null,Typeface.BOLD);root.addView(heading);
 status=new TextView(this);status.setTextColor(0xffb6c9e1);status.setTextSize(15);status.setPadding(0,10,0,10);root.addView(status);
 Button refresh=new Button(this);refresh.setText("Muat Ulang Katalog");refresh.setAllCaps(false);root.addView(refresh);refresh.setOnClickListener(v->load());
 progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(100);progress.setVisibility(View.GONE);root.addView(progress,new LinearLayout.LayoutParams(-1,20));
 installButton=new Button(this);installButton.setText("Install APK yang Diunduh");installButton.setVisibility(View.GONE);root.addView(installButton);installButton.setOnClickListener(v->install());
 grid=new GridView(this);grid.setNumColumns(4);grid.setHorizontalSpacing(16);grid.setVerticalSpacing(16);grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);grid.setFocusable(true);grid.setClipToPadding(false);grid.setPadding(0,10,0,10);root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
 adapter=new BaseAdapter(){public int getCount(){return apps.size();}public Object getItem(int p){return apps.get(p);}public long getItemId(int p){return p;}public View getView(int p,View old,android.view.ViewGroup parent){
 LinearLayout card=new LinearLayout(MainActivity.this);card.setOrientation(1);card.setGravity(Gravity.CENTER);card.setPadding(12,18,12,18);GradientDrawable shape=new GradientDrawable();shape.setColor(0xff243550);shape.setCornerRadius(18);card.setBackground(shape);card.setMinimumHeight(170);card.setFocusable(false);
 TextView icon=new TextView(MainActivity.this);icon.setText("APK");icon.setTextSize(30);icon.setTypeface(null,Typeface.BOLD);icon.setTextColor(0xff74c8ff);icon.setGravity(Gravity.CENTER);card.addView(icon,new LinearLayout.LayoutParams(-1,80));
 TextView name=new TextView(MainActivity.this);name.setText(apps.get(p).title);name.setTextColor(Color.WHITE);name.setTextSize(17);name.setMaxLines(2);name.setGravity(Gravity.CENTER);name.setEllipsize(android.text.TextUtils.TruncateAt.END);card.addView(name);return card;}};
 grid.setAdapter(adapter);grid.setOnItemClickListener((parent,view,pos,id)->showApp(apps.get(pos)));grid.setOnFocusChangeListener((v,has)->{if(has&&apps.size()>0)grid.setSelection(0);});load();}
 void showApp(AppItem app){String link=app.link;boolean direct=link.toLowerCase(Locale.ROOT).matches(".*\\.apk(?:[?#].*)?$");
 if(direct){new AlertDialog.Builder(this).setTitle(app.title).setMessage("Unduh APK dan tampilkan progres?").setPositiveButton("Download",(d,w)->download(link)).setNegativeButton("Batal",null).show();}
 else new AlertDialog.Builder(this).setTitle(app.title).setMessage("Link ini adalah halaman unduhan (misalnya MediaFire), bukan URL APK langsung. Buka browser untuk mengunduh. File dari browser perlu diinstal melalui pengelola berkas.").setPositiveButton("Buka Browser",(d,w)->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(link)));}catch(Exception e){status.setText("Browser tidak tersedia");}}).setNegativeButton("Batal",null).show();}
 void download(String link){
 if(downloadId!=-1){status.setText("Tunggu unduhan sebelumnya selesai.");return;}
 readyFile=null;installButton.setVisibility(View.GONE);progress.setProgress(0);progress.setVisibility(View.VISIBLE);
 File dir=getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);if(dir==null){status.setText("Penyimpanan tidak tersedia");progress.setVisibility(View.GONE);return;}
 File file=new File(dir,"tsmtv-"+System.currentTimeMillis()+".apk");
 try{DownloadManager.Request req=new DownloadManager.Request(Uri.parse(link));req.setTitle("TSM-TV APK");req.setDescription("Mengunduh aplikasi");req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);req.setDestinationUri(Uri.fromFile(file));DownloadManager dm=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);downloadId=dm.enqueue(req);status.setText("Mengunduh APK...");poll(dm,downloadId,file);}catch(Exception e){downloadId=-1;progress.setVisibility(View.GONE);status.setText("Gagal mulai download: "+e.getMessage());}}
 void poll(DownloadManager dm,long id,File file){polling.postDelayed(()->{
 if(downloadId!=id)return;
 try(Cursor c=dm.query(new DownloadManager.Query().setFilterById(id))){if(c==null||!c.moveToFirst()){finishDownload("Unduhan tidak ditemukan",false,file);return;}
 int state=c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));long total=c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));long done=c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
 if(total>0){int percent=(int)Math.min(100,done*100/total);progress.setProgress(percent);status.setText("Mengunduh: "+percent+"% ("+(done/1024)+" KB)");}else status.setText("Mengunduh: "+(done/1024)+" KB");
 if(state==DownloadManager.STATUS_SUCCESSFUL){finishDownload("Download selesai. Tekan Install.",true,file);return;}
 if(state==DownloadManager.STATUS_FAILED){finishDownload("Download gagal. Periksa link APK.",false,file);return;}
 }catch(Exception e){finishDownload("Gagal membaca progres: "+e.getMessage(),false,file);return;}
 poll(dm,id,file);
 },700);}
 void finishDownload(String msg,boolean success,File file){downloadId=-1;status.setText(msg);progress.setVisibility(View.GONE);if(success&&file.exists()&&file.length()>0){readyFile=file;installButton.setVisibility(View.VISIBLE);}else installButton.setVisibility(View.GONE);}
 void install(){if(readyFile==null||!readyFile.exists()){status.setText("Unduh APK terlebih dahulu");return;}
 if(Build.VERSION.SDK_INT>=26&&!getPackageManager().canRequestPackageInstalls()){new AlertDialog.Builder(this).setMessage("Izinkan pemasangan dari TSM-TV Downloader di pengaturan, lalu kembali dan tekan Install.").setPositiveButton("Pengaturan",(d,w)->{try{startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));}catch(Exception e){status.setText("Tidak dapat membuka pengaturan");}}).setNegativeButton("Batal",null).show();return;}
 try{Uri uri=FileProvider.getUriForFile(this,getPackageName()+".files",readyFile);Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(uri,"application/vnd.android.package-archive");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(i);}catch(Exception e){status.setText("Installer gagal dibuka: "+e.getMessage());}}
 void load(){status.setText("Mengambil katalog Blogger...");new Thread(()->{try{
 URL u=new URL("https://benqiu09.blogspot.com/feeds/posts/default?alt=json&max-results=100");HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setConnectTimeout(15000);c.setReadTimeout(20000);ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)bytes.write(b,0,n);}c.disconnect();JSONObject feed=new JSONObject(bytes.toString("UTF-8")).getJSONObject("feed");JSONArray entries=feed.optJSONArray("entry");ArrayList<AppItem> result=new ArrayList<>();if(entries!=null)for(int i=0;i<entries.length();i++){JSONObject e=entries.getJSONObject(i);String title=e.getJSONObject("title").optString("$t");JSONObject content=e.optJSONObject("content");String html=content==null?"":content.optString("$t");Matcher m=Pattern.compile("href\\s*=\\s*['\"]([^'\"]+)['\"]",Pattern.CASE_INSENSITIVE).matcher(html);while(m.find()){String link=m.group(1).replace("&amp;","&");String low=link.toLowerCase(Locale.ROOT);if(link.startsWith("https://")&&(low.contains(".apk")||low.contains("mediafire.com/file/"))){result.add(new AppItem(title,link));break;}}}
 ui.post(()->{apps.clear();apps.addAll(result);adapter.notifyDataSetChanged();status.setText(apps.size()+" aplikasi ditemukan. Pilih dengan remote TV.");grid.requestFocus();});
 }catch(Exception ex){ui.post(()->status.setText("Gagal memuat katalog: "+ex.getMessage()));}}).start();}
}
