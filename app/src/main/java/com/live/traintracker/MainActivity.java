package com.live.traintracker;
import android.app.Activity;
import android.os.*;
import android.Manifest;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.*;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
 final int navy=0xff20242A, teal=0xffB84412, mint=0xffFF9B54, muted=0xff65615D, pale=0xffF5F1EA;
 LinearLayout root; TextView gps, speed, gpsStatus, station; Button toggle; volatile org.json.JSONArray stations; LocationManager lm; boolean tracking=false; String recent="";
 final LocationListener listener=new LocationListener(){
 public void onLocationChanged(Location l){if(speed!=null) speed.setText(l.hasSpeed()?String.format(Locale.US,"%.1f km/h",l.getSpeed()*3.6):"— km/h"); if(gpsStatus!=null){gpsStatus.setText("● GPS ACTIVE");gpsStatus.setTextColor(0xff82E5A4);} nearest(l); if(gps!=null)gps.setText(String.format(Locale.US,"Your device location\n%.5f, %.5f\nSpeed: %s\nAccuracy: %.0f m\nUpdated: %s",l.getLatitude(),l.getLongitude(),l.hasSpeed()?String.format(Locale.US,"%.1f km/h",l.getSpeed()*3.6):"Unavailable",l.getAccuracy(),new java.text.SimpleDateFormat("HH:mm:ss",Locale.US).format(new java.util.Date(l.getTime()))));}
 public void onProviderEnabled(String p){} public void onProviderDisabled(String p){if(gps!=null)gps.setText("GPS disabled. Enable location and try again.");} public void onStatusChanged(String p,int s,Bundle b){}
 };
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
 TextView txt(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 void add(LinearLayout l,View v,int m){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(m);l.addView(v,p);}
 LinearLayout panel(int c){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(18),dp(18),dp(18),dp(18));l.setBackground(bg(c,20));return l;}
 Button btn(String s,int c,int fg){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(fg);b.setTextSize(15);b.setMinHeight(dp(48));b.setBackground(bg(c,12));return b;}
 ImageView logo(){ImageView i=new ImageView(this);i.setImageResource(com.live.traintracker.R.drawable.ic_train);return i;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(navy);getWindow().setNavigationBarColor(navy);lm=(LocationManager)getSystemService(LOCATION_SERVICE);recent=getPreferences(0).getString("recent","");if(b==null) splash(); else home();}
 void splash(){
 LinearLayout screen=new LinearLayout(this);screen.setOrientation(1);screen.setGravity(Gravity.CENTER);screen.setBackgroundColor(navy);
 ImageView mark=logo();screen.addView(mark,new LinearLayout.LayoutParams(dp(104),dp(104)));
 TextView name=txt("Rail Tracker",26,Color.WHITE,true);name.setGravity(Gravity.CENTER);name.setLetterSpacing(.025f);add(screen,name,8);
 setContentView(screen);
 mark.setAlpha(0f);mark.setScaleX(.92f);mark.setScaleY(.92f);
 mark.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(420).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
 name.setAlpha(0f);name.setTranslationY(dp(5));name.animate().alpha(1f).translationY(0).setStartDelay(120).setDuration(360).start();
 new Handler(Looper.getMainLooper()).postDelayed(()->{if(!isFinishing()&&!isDestroyed()){home();root.setAlpha(0);root.animate().alpha(1).setDuration(180).start();}},1150);
 }
 View routeArt(){return new View(this){android.graphics.Paint p=new android.graphics.Paint(3);protected void onDraw(android.graphics.Canvas c){float w=getWidth(),h=getHeight();p.setColor(0xff66615B);p.setStrokeWidth(dp(2));p.setStyle(android.graphics.Paint.Style.STROKE);android.graphics.Path path=new android.graphics.Path();path.moveTo(w*.08f,h*.68f);path.cubicTo(w*.35f,h*.68f,w*.30f,h*.25f,w*.55f,h*.25f);path.lineTo(w*.91f,h*.25f);c.drawPath(path,p);p.setStyle(android.graphics.Paint.Style.FILL);for(float x:new float[]{.08f,.55f,.91f}){p.setColor(x==.55f?mint:0xffA39B90);c.drawCircle(w*x,h*(x==.08f?.68f:.25f),dp(5),p);}p.setColor(mint);p.setTextSize(dp(11));c.drawText("JOURNEY",w*.08f,h*.40f,p);}};}
 void home(){ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(pale);root=new LinearLayout(this);root.setOrientation(1);root.setFocusableInTouchMode(true);root.setPadding(dp(18),dp(18),dp(18),dp(24));sc.addView(root);setContentView(sc);
 LinearLayout hero=panel(navy);add(root,hero,0);LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);brand.addView(logo(),new LinearLayout.LayoutParams(dp(44),dp(44)));brand.addView(txt("  RAIL TRACKER",16,Color.WHITE,true));add(hero,brand,0);add(hero,txt("Your next stop\nstarts here.",30,Color.WHITE,true),14);add(hero,txt("Explore. Track. Travel.",14,mint,false),8);View art=routeArt();hero.addView(art,new LinearLayout.LayoutParams(-1,dp(65)));
 LinearLayout online=panel(Color.WHITE);add(root,online,16);add(online,txt("ONLINE RAIL SERVICES",12,teal,true),0);Button live=btn("Live train & station enquiry",teal,Color.WHITE);add(online,live,10);live.setOnClickListener(v->open("https://enquiry.indianrail.gov.in/ntes/"));LinearLayout crowd=panel(Color.WHITE);add(root,crowd,16);add(crowd,txt("COMMUNITY TRACKING • BETA",12,teal,true),0);Button lookup=btn("View shared train location",teal,Color.WHITE);add(crowd,lookup,10);lookup.setOnClickListener(v->community(false));Button share=btn("Share my train location",pale,navy);add(crowd,share,8);share.setOnClickListener(v->community(true));shareState=txt("Sharing off",13,muted,false);add(crowd,shareState,8);Button end=btn("Stop sharing",pale,navy);add(crowd,end,8);end.setOnClickListener(v->endShare());Button setup=btn("Configure Firebase (testing)",pale,navy);add(crowd,setup,8);setup.setOnClickListener(v->configureCloud());add(root,txt("PLAN YOUR JOURNEY",12,muted,true),20);LinearLayout search=panel(Color.WHITE);add(root,search,8);add(search,txt("Find your train",22,navy,true),0);add(search,txt("Find offline train routes and scheduled timings",14,muted,false),6);EditText input=new EditText(this);input.setSingleLine(true);input.setInputType(2);input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(5)});input.setHint("5-digit train number");input.setText(recent);input.setPadding(dp(14),dp(12),dp(14),dp(12));input.setBackground(bg(pale,12));add(search,input,14);Button go=btn("Find train",teal,Color.WHITE);add(search,go,12);TextView hint=txt(recent.isEmpty()?"No recent searches":"Recent: "+recent,13,muted,false);add(search,hint,10);go.setOnClickListener(v->{String n=input.getText().toString().trim();if(!n.matches("[0-9]{5}")){input.setError("Enter 5 digits");return;}recent=n;getPreferences(0).edit().putString("recent",n).apply();hint.setText("Recent: "+n);((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);root.requestFocus();findTrain(n);});
 add(root,txt("TRAVEL TOOLS",12,muted,true),20);LinearLayout onboard=panel(Color.WHITE);add(root,onboard,8);add(onboard,txt("ONBOARD MODE",12,teal,true),0);add(onboard,txt("I'm on the train",22,navy,true),8);add(onboard,txt("Use your phone GPS to see your location and speed. Works without mobile data when GPS is available.",14,muted,false),8);LinearLayout meter=panel(navy);add(onboard,meter,14);gpsStatus=txt("● GPS OFF",12,mint,true);add(meter,gpsStatus,0);speed=txt("— km/h",40,Color.WHITE,true);add(meter,speed,12);gps=txt("Start tracking to get your location",13,Color.WHITE,false);add(meter,gps,8);station=txt("Nearest station: waiting for GPS",14,mint,false);add(meter,station,12);toggle=btn("Start GPS tracking",teal,Color.WHITE);add(onboard,toggle,12);toggle.setOnClickListener(v->{((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(),0);root.requestFocus();if(tracking)stopGps();else startGps();});loadStations();Button map=btn("Open live GPS map",pale,navy);add(onboard,map,8);map.setOnClickListener(v->{if(last==null){Toast.makeText(this,"Wait for a GPS fix",0).show();return;}showLiveMap();});
 add(root,txt("GPS stays on this device until you choose to open a map. No crowdsourced coverage yet. v2.9",12,muted,false),18);
 }
 void loadStations(){new Thread(()->{try(java.io.InputStream in=getAssets().open("stations.json");java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);stations=new org.json.JSONArray(out.toString("UTF-8"));}catch(Exception e){}}).start();}
 void nearest(Location l){org.json.JSONArray data=stations;if(station==null)return;if(data==null){station.setText("Station database unavailable or loading");return;}double best=Double.MAX_VALUE;String name="";float[] d=new float[1];for(int i=0;i<data.length();i++){org.json.JSONObject a=data.optJSONObject(i);if(a==null)continue;org.json.JSONObject c=a.optJSONObject("coordinates");if(c==null)continue;double lat=c.optDouble("latitude"),lon=c.optDouble("longitude");if(Double.isNaN(lat)||Double.isNaN(lon)||lat<6||lat>38||lon<67||lon>98)continue;Location.distanceBetween(l.getLatitude(),l.getLongitude(),lat,lon,d);if(d[0]<best){best=d[0];name=a.optString("name")+" ("+a.optString("code")+")";}}station.setText(name.isEmpty()?"Nearest station unavailable":String.format(Locale.US,"Nearest station: %s\n%.2f km straight-line distance",name,best/1000));}
 void findTrain(String number){
 Toast.makeText(this,"Loading offline timetable...",Toast.LENGTH_SHORT).show();
 new Thread(()->{try{
 java.io.File file=new java.io.File(getFilesDir(),"trains-v26.db");
 if(!file.exists()){java.io.File tmp=new java.io.File(getFilesDir(),"trains-v26.tmp");try(java.io.InputStream in=getAssets().open("trains.db");java.io.FileOutputStream out=new java.io.FileOutputStream(tmp)){byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);}if(!tmp.renameTo(file))throw new java.io.IOException("Database copy failed");}
 org.json.JSONObject train=null;
 try(android.database.sqlite.SQLiteDatabase db=android.database.sqlite.SQLiteDatabase.openDatabase(file.getPath(),null,android.database.sqlite.SQLiteDatabase.OPEN_READONLY);android.database.Cursor c=db.rawQuery("SELECT payload FROM trains WHERE number=?",new String[]{number})){if(c.moveToFirst())train=new org.json.JSONObject(c.getString(0));}
 final org.json.JSONObject result=train;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;if(result==null)new android.app.AlertDialog.Builder(this).setTitle("Train not found").setMessage("Not present in offline dataset.").setPositiveButton("OK",null).show();else showTrain(result);});
 }catch(Exception e){runOnUiThread(()->Toast.makeText(this,"Offline database unavailable",Toast.LENGTH_LONG).show());}}).start();
 }
 String timing(org.json.JSONObject o,String key){return o.isNull(key)?"—":o.optString(key,"—");}
 String endpoint(org.json.JSONObject t,String key){org.json.JSONObject o=t.optJSONObject(key);return o==null?"—":o.optString("name","—");}
 void showTrain(org.json.JSONObject t){
 ScrollView sc=new ScrollView(this);LinearLayout content=panel(Color.WHITE);sc.addView(content);
 add(content,txt(t.optString("trainNumber")+" • "+t.optString("trainName"),22,navy,true),0);
 add(content,txt(endpoint(t,"source")+" → "+endpoint(t,"destination"),16,navy,true),10);
 add(content,txt(t.optString("overallDistanceKm","—")+" km • OFFLINE SCHEDULE",13,teal,true),10);
 add(content,txt("Scheduled times only. Not live status; verify with NTES.",13,muted,false),10);
 org.json.JSONObject days=t.optJSONObject("runningDays");StringBuilder runs=new StringBuilder();if(days!=null)for(String d:new String[]{"MON","TUE","WED","THU","FRI","SAT","SUN"})if(days.optBoolean(d))runs.append(d).append(" ");add(content,txt("Runs: "+(runs.length()==0?"Unknown":runs.toString()),14,navy,false),8);
 org.json.JSONArray route=t.optJSONArray("completeOrderedRoute");if(route!=null)for(int i=0;i<route.length();i++){org.json.JSONObject stop=route.optJSONObject(i);if(stop==null)continue;LinearLayout card=panel(pale);add(content,card,10);add(card,txt("● "+stop.optString("stationName")+" ("+stop.optString("stationCode")+")",16,navy,true),0);add(card,txt("Arr "+timing(stop,"arrivalTime")+"   Dep "+timing(stop,"departureTime"),14,navy,false),6);add(card,txt("Day "+stop.optString("journeyDay","—")+" • "+stop.optString("distance","—")+" km",12,muted,false),5);}
 new android.app.AlertDialog.Builder(this).setView(sc).setNegativeButton("Close",null).setPositiveButton("Live status (NTES)",(d,v)->open("https://enquiry.indianrail.gov.in/ntes/")).show();
 }
 void open(String url){
 if(!online()){Toast.makeText(this,"No internet connection. Offline train search is still available.",Toast.LENGTH_LONG).show();return;}
 android.app.Dialog dialog=new android.app.Dialog(this);LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setBackgroundColor(pale);
 LinearLayout bar=panel(navy);add(page,bar,0);add(bar,txt(url.contains("openstreetmap")?"Location map":"Official railway enquiry",20,Color.WHITE,true),0);
 add(bar,txt(url.contains("openstreetmap")?"OpenStreetMap • location at time of opening":"NTES • official website",12,mint,false),5);
 android.webkit.WebView web=new android.webkit.WebView(this);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);web.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
 android.widget.ProgressBar progress=new android.widget.ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);page.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
 web.setWebChromeClient(new android.webkit.WebChromeClient(){public void onProgressChanged(android.webkit.WebView v,int n){progress.setProgress(n);progress.setVisibility(n==100?View.GONE:View.VISIBLE);}});
 web.setWebViewClient(new android.webkit.WebViewClient(){public boolean shouldOverrideUrlLoading(android.webkit.WebView v,android.webkit.WebResourceRequest req){Uri u=req.getUrl();String h=u.getHost();if("https".equals(u.getScheme())&&h!=null&&(h.equals("enquiry.indianrail.gov.in")||h.equals("www.openstreetmap.org")||h.equals("openstreetmap.org")))return false;return true;}});
 page.addView(web,new LinearLayout.LayoutParams(-1,0,1));LinearLayout actions=new LinearLayout(this);Button close=btn("Close",navy,Color.WHITE),refresh=btn("Refresh",teal,Color.WHITE),browser=btn("Browser",pale,navy);for(Button b:new Button[]{close,refresh,browser})actions.addView(b,new LinearLayout.LayoutParams(0,dp(52),1));page.addView(actions);close.setOnClickListener(v->dialog.dismiss());refresh.setOnClickListener(v->web.reload());browser.setOnClickListener(v->external(url));dialog.setContentView(page);dialog.setOnDismissListener(d->{web.stopLoading();web.destroy();});dialog.show();dialog.getWindow().setLayout(-1,-1);web.loadUrl(url);
 }
 android.webkit.WebView liveMap; long lastMapRefresh=0;
 void showLiveMap(){
 if(!online()){Toast.makeText(this,"Internet required for map. GPS still works offline.",Toast.LENGTH_LONG).show();return;}
 if(last==null){Toast.makeText(this,"Start GPS and wait for a location fix",0).show();return;}
 android.app.Dialog dialog=new android.app.Dialog(this);LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setBackgroundColor(pale);
 LinearLayout bar=panel(navy);add(page,bar,0);add(bar,txt("Live GPS map",22,Color.WHITE,true),0);TextView status=txt("Updates every 15 seconds while tracking",13,mint,false);add(bar,status,6);
 android.webkit.WebView web=new android.webkit.WebView(this);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);web.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
 web.setWebViewClient(new android.webkit.WebViewClient(){public boolean shouldOverrideUrlLoading(android.webkit.WebView v,android.webkit.WebResourceRequest req){Uri u=req.getUrl();return !"https".equals(u.getScheme())||!"www.openstreetmap.org".equals(u.getHost());}public void onReceivedError(android.webkit.WebView v,android.webkit.WebResourceRequest req,android.webkit.WebResourceError e){if(req.isForMainFrame())status.setText("Map unavailable. Check internet and retry.");}});
 page.addView(web,new LinearLayout.LayoutParams(-1,0,1));Button close=btn("Close map",navy,Color.WHITE);add(page,close,0);close.setOnClickListener(v->dialog.dismiss());dialog.setContentView(page);dialog.setOnDismissListener(d->{liveMap=null;web.stopLoading();web.destroy();});dialog.show();dialog.getWindow().setLayout(-1,-1);liveMap=web;lastMapRefresh=0;refreshLiveMap(last);
 }
 void refreshLiveMap(Location l){if(liveMap==null||l==null)return;long now=SystemClock.elapsedRealtime();if(lastMapRefresh!=0&&now-lastMapRefresh<15000)return;lastMapRefresh=now;liveMap.loadUrl("https://www.openstreetmap.org/?mlat="+l.getLatitude()+"&mlon="+l.getLongitude()+"#map=15/"+l.getLatitude()+"/"+l.getLongitude());}
 TextView shareState; String sharedTrain=""; long lastShare=0; boolean sending=false;
 com.google.firebase.FirebaseApp cloud;
 void configureCloud(){
 LinearLayout fields=panel(Color.WHITE);EditText url=new EditText(this),key=new EditText(this),app=new EditText(this);url.setHint("Realtime Database HTTPS URL");key.setHint("Firebase Web API key");app.setHint("Firebase App ID");add(fields,url,0);add(fields,key,8);add(fields,app,8);
 new android.app.AlertDialog.Builder(this).setTitle("Firebase test configuration").setView(fields).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,v)->{String u=url.getText().toString().trim(),k=key.getText().toString().trim(),a=app.getText().toString().trim();if(!u.matches("https://[a-zA-Z0-9-]+(\\.firebaseio\\.com|\\.[a-zA-Z0-9-]+\\.firebasedatabase\\.app)/?")||k.isEmpty()||a.isEmpty()){Toast.makeText(this,"Invalid Firebase configuration",1).show();return;}endShare();getPreferences(0).edit().putString("cloudUrl",u).putString("cloudKey",k).putString("cloudApp",a).apply();Toast.makeText(this,"Saved. Restart app to apply.",1).show();}).show();
 }
 void connectCloud(Runnable action){
 try{if(cloud==null){String u=getPreferences(0).getString("cloudUrl","");if(u.isEmpty()){configureCloud();return;}cloud=com.google.firebase.FirebaseApp.initializeApp(this,new com.google.firebase.FirebaseOptions.Builder().setDatabaseUrl(u).setApiKey(getPreferences(0).getString("cloudKey","")).setApplicationId(getPreferences(0).getString("cloudApp","")).build(),"rail-community");}
 com.google.firebase.auth.FirebaseAuth auth=com.google.firebase.auth.FirebaseAuth.getInstance(cloud);if(auth.getCurrentUser()!=null){action.run();return;}auth.signInAnonymously().addOnSuccessListener(x->{if(!isFinishing()&&!isDestroyed())action.run();}).addOnFailureListener(e->Toast.makeText(this,"Cloud sign-in failed. Check Firebase setup.",1).show());
 }catch(Exception e){Toast.makeText(this,"Cloud setup unavailable",1).show();}
 }
 com.google.firebase.database.DatabaseReference report(String n){return com.google.firebase.database.FirebaseDatabase.getInstance(cloud).getReference("reports").child(n);}
 void community(boolean share){
 EditText number=new EditText(this);number.setInputType(2);number.setHint("5-digit train number");number.setText(recent);
 new android.app.AlertDialog.Builder(this).setTitle(share?"Share approximate location?":"Find community report").setMessage(share?"Only share while aboard the selected train. Approximate location and speed will be visible to other app users. Reports expire from public view after 2 minutes. Stop sharing at any time.":"Reports are passenger submitted and not verified railway data.").setView(number).setNegativeButton("Cancel",null).setPositiveButton(share?"Agree and share":"Find",(d,v)->{String n=number.getText().toString().trim();if(!n.matches("[0-9]{5}")){Toast.makeText(this,"Enter valid train number",0).show();return;}if(share&&(!tracking||last==null)){Toast.makeText(this,"Start GPS tracking first",1).show();return;}connectCloud(()->{if(share){if(!tracking||last==null)return;endShare();sharedTrain=n;lastShare=0;shareState.setText("Sharing requested: "+n);publish(last);}else readReport(n);});}).show();
 }
 void publish(Location l){if(sharedTrain.isEmpty()||cloud==null||sending||l.getAccuracy()>100||SystemClock.elapsedRealtimeNanos()-l.getElapsedRealtimeNanos()>30000000000L)return;long now=SystemClock.elapsedRealtime();if(lastShare!=0&&now-lastShare<30000)return;lastShare=now;String n=sharedTrain;String uid=com.google.firebase.auth.FirebaseAuth.getInstance(cloud).getUid();if(uid==null)return;
 java.util.Map<String,Object> m=new java.util.HashMap<>();m.put("uid",uid);m.put("lat",Math.round(l.getLatitude()*1000)/1000.0);m.put("lon",Math.round(l.getLongitude()*1000)/1000.0);m.put("speed",l.hasSpeed()?Math.round(l.getSpeed()*3.6):0);m.put("time",com.google.firebase.database.ServerValue.TIMESTAMP);sending=true;
 report(n).setValue(m).addOnCompleteListener(t->{sending=false;if(n.equals(sharedTrain))shareState.setText(t.isSuccessful()?"Sharing approximate location: "+n:"Report rejected or offline");else if(t.isSuccessful())removeReport(n);});
 }
 void removeReport(String n){if(cloud!=null&&!n.isEmpty())report(n).removeValue();}
 void endShare(){String n=sharedTrain;sharedTrain="";removeReport(n);if(shareState!=null)shareState.setText("Sharing off");}
 void readReport(String n){report(n).get().addOnSuccessListener(d->{Long time=d.child("time").getValue(Long.class);Double lat=d.child("lat").getValue(Double.class),lon=d.child("lon").getValue(Double.class);if(time==null||lat==null||lon==null||Math.abs(System.currentTimeMillis()-time)>120000){Toast.makeText(this,"No fresh community report",1).show();return;}new android.app.AlertDialog.Builder(this).setTitle("Train "+n+" • Community report").setMessage("Unverified passenger report\\nSpeed: "+d.child("speed").getValue()+" km/h\\nUpdated: "+new java.util.Date(time)).setNegativeButton("Close",null).setPositiveButton("Map",(x,y)->open("https://www.openstreetmap.org/?mlat="+lat+"&mlon="+lon+"#map=15/"+lat+"/"+lon)).show();}).addOnFailureListener(e->Toast.makeText(this,"No accessible fresh report or cloud unavailable",1).show());}
 Location last;
 final LocationListener capture=new LocationListener(){public void onLocationChanged(Location l){last=l;listener.onLocationChanged(l);refreshLiveMap(l);publish(l);}public void onProviderEnabled(String p){listener.onProviderEnabled(p);}public void onProviderDisabled(String p){listener.onProviderDisabled(p);}public void onStatusChanged(String p,int s,Bundle b){}};
 boolean online(){android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);android.net.Network n=cm.getActiveNetwork();android.net.NetworkCapabilities c=n==null?null:cm.getNetworkCapabilities(n);return c!=null&&c.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET);}
 void external(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){Toast.makeText(this,"No browser available",0).show();}}
 void startGps(){if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},7);return;}if(!lm.isProviderEnabled(LocationManager.GPS_PROVIDER)){gps.setText("Enable GPS in phone settings.");startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));return;}try{lm.removeUpdates(capture);last=null;lm.requestLocationUpdates(LocationManager.GPS_PROVIDER,2000,0,capture);tracking=true;toggle.setText("Stop tracking");gpsStatus.setText("● ACQUIRING GPS");gpsStatus.setTextColor(mint);gps.setText("Waiting for satellite location...");}catch(Exception e){gps.setText("GPS unavailable.");}}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==7){if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED)startGps();else gps.setText("Precise location permission required.");}}
 void stopGps(){endShare();if(lm!=null)lm.removeUpdates(capture);tracking=false;last=null;if(gps!=null)gps.setText("Tracking stopped");if(toggle!=null)toggle.setText("Start GPS tracking");if(speed!=null)speed.setText("— km/h");if(gpsStatus!=null){gpsStatus.setText("● GPS OFF");gpsStatus.setTextColor(mint);}if(station!=null)station.setText("Nearest station: waiting for GPS");}
 @Override protected void onStop(){super.onStop();if(tracking)stopGps();}
}
