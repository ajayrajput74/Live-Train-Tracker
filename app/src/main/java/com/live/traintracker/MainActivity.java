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
 LinearLayout root; TextView gps; LocationManager lm; boolean tracking=false; String recent="";
 final LocationListener listener=new LocationListener(){
 public void onLocationChanged(Location l){if(gps!=null)gps.setText(String.format(Locale.US,"Your device location\n%.5f, %.5f\nSpeed: %s\nAccuracy: %.0f m\nUpdated: %s",l.getLatitude(),l.getLongitude(),l.hasSpeed()?String.format(Locale.US,"%.1f km/h",l.getSpeed()*3.6):"Unavailable",l.getAccuracy(),new java.text.SimpleDateFormat("HH:mm:ss",Locale.US).format(new java.util.Date(l.getTime()))));}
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
 FrameLayout frame=new FrameLayout(this);frame.setBackgroundColor(navy);
 View motion=new View(this){android.graphics.Paint p=new android.graphics.Paint(3);long start=android.os.SystemClock.uptimeMillis();protected void onDraw(android.graphics.Canvas c){float w=getWidth(),h=getHeight(),t=Math.min(1f,(android.os.SystemClock.uptimeMillis()-start)/1800f);p.setStrokeWidth(dp(2));p.setColor(0xff41454B);for(int i=0;i<2;i++)c.drawLine(w*.5f+(i==0?-dp(14):dp(14)),h*.62f,w*.5f+(i==0?-w*.43f:w*.43f),h,p);for(int i=0;i<12;i++){float q=(i/12f+t*2)%1f;float y=h*.62f+h*.38f*q*q;float a=dp(14)+w*.39f*q*q;c.drawLine(w*.5f-a,y,w*.5f+a,y,p);}p.setColor(mint);c.drawCircle(w*.5f,h*.18f,dp(4),p);if(t<1)postInvalidateOnAnimation();}};frame.addView(motion,new FrameLayout.LayoutParams(-1,-1));
 LinearLayout center=new LinearLayout(this);center.setOrientation(1);center.setGravity(Gravity.CENTER);FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER);frame.addView(center,cp);
 ImageView mark=logo();center.addView(mark,new LinearLayout.LayoutParams(dp(120),dp(120)));TextView name=txt("RAIL TRACKER",30,Color.WHITE,true);name.setLetterSpacing(.10f);center.addView(name);TextView tag=txt("THE JOURNEY STARTS HERE",11,mint,true);tag.setLetterSpacing(.15f);add(center,tag,12);tag.setGravity(Gravity.CENTER);
 setContentView(frame);mark.setTranslationX(-dp(180));mark.setAlpha(0);mark.animate().translationX(0).alpha(1).setDuration(750).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();name.setAlpha(0);name.animate().alpha(1).setStartDelay(500).setDuration(450).start();tag.setAlpha(0);tag.animate().alpha(1).setStartDelay(800).setDuration(400).start();
 new Handler(Looper.getMainLooper()).postDelayed(()->{if(!isFinishing()&&!isDestroyed()){home();root.setAlpha(0);root.animate().alpha(1).setDuration(300).start();}},1800);
 }
 View routeArt(){return new View(this){android.graphics.Paint p=new android.graphics.Paint(3);protected void onDraw(android.graphics.Canvas c){float w=getWidth(),h=getHeight();p.setColor(0xff66615B);p.setStrokeWidth(dp(2));p.setStyle(android.graphics.Paint.Style.STROKE);android.graphics.Path path=new android.graphics.Path();path.moveTo(w*.08f,h*.68f);path.cubicTo(w*.35f,h*.68f,w*.30f,h*.25f,w*.55f,h*.25f);path.lineTo(w*.91f,h*.25f);c.drawPath(path,p);p.setStyle(android.graphics.Paint.Style.FILL);for(float x:new float[]{.08f,.55f,.91f}){p.setColor(x==.55f?mint:0xffA39B90);c.drawCircle(w*x,h*(x==.08f?.68f:.25f),dp(5),p);}p.setColor(mint);p.setTextSize(dp(11));c.drawText("JOURNEY",w*.08f,h*.40f,p);}};}
 void home(){ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(pale);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(18),dp(18),dp(24));sc.addView(root);setContentView(sc);
 LinearLayout hero=panel(navy);add(root,hero,0);LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);brand.addView(logo(),new LinearLayout.LayoutParams(dp(44),dp(44)));brand.addView(txt("  RAIL TRACKER",16,Color.WHITE,true));add(hero,brand,0);add(hero,txt("Your next stop\nstarts here.",30,Color.WHITE,true),14);add(hero,txt("Explore. Track. Travel.",14,mint,false),8);View art=routeArt();hero.addView(art,new LinearLayout.LayoutParams(-1,dp(65)));
 add(root,txt("PLAN YOUR JOURNEY",12,muted,true),20);LinearLayout search=panel(Color.WHITE);add(root,search,8);add(search,txt("Find your train",22,navy,true),0);add(search,txt("Check official running status via NTES",14,muted,false),6);EditText input=new EditText(this);input.setSingleLine(true);input.setInputType(2);input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(5)});input.setHint("5-digit train number");input.setText(recent);input.setPadding(dp(14),dp(12),dp(14),dp(12));input.setBackground(bg(pale,12));add(search,input,14);Button go=btn("Open official train status",teal,Color.WHITE);add(search,go,12);TextView hint=txt(recent.isEmpty()?"No recent searches":"Recent: "+recent,13,muted,false);add(search,hint,10);go.setOnClickListener(v->{String n=input.getText().toString().trim();if(!n.matches("[0-9]{5}")){input.setError("Enter 5 digits");return;}recent=n;getPreferences(0).edit().putString("recent",n).apply();hint.setText("Recent: "+n);((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Train number",n));Toast.makeText(this,"Train number copied. Enter it in NTES.",Toast.LENGTH_LONG).show();open("https://enquiry.indianrail.gov.in/ntes/");});
 add(root,txt("TRAVEL TOOLS",12,muted,true),20);LinearLayout onboard=panel(Color.WHITE);add(root,onboard,8);add(onboard,txt("ONBOARD MODE",12,teal,true),0);add(onboard,txt("I'm on the train",22,navy,true),8);add(onboard,txt("Use your phone GPS to see your location and speed. Works without mobile data when GPS is available.",14,muted,false),8);gps=txt("GPS is off",16,Color.WHITE,false);gps.setPadding(dp(16),dp(18),dp(16),dp(18));gps.setBackground(bg(navy,14));add(onboard,gps,14);Button start=btn("Start GPS tracking",navy,Color.WHITE);add(onboard,start,12);start.setOnClickListener(v->startGps());Button stop=btn("Stop tracking",pale,navy);add(onboard,stop,8);stop.setOnClickListener(v->stopGps());Button map=btn("Open my location in map",pale,navy);add(onboard,map,8);map.setOnClickListener(v->{if(last==null){Toast.makeText(this,"Wait for a GPS fix",0).show();return;}open("https://www.openstreetmap.org/?mlat="+last.getLatitude()+"&mlon="+last.getLongitude()+"#map=15/"+last.getLatitude()+"/"+last.getLongitude());});
 add(root,txt("GPS stays on this device until you choose to open a map. No crowdsourced coverage yet. v2.2",12,muted,false),18);
 }
 Location last;
 final LocationListener capture=new LocationListener(){public void onLocationChanged(Location l){last=l;listener.onLocationChanged(l);}public void onProviderEnabled(String p){listener.onProviderEnabled(p);}public void onProviderDisabled(String p){listener.onProviderDisabled(p);}public void onStatusChanged(String p,int s,Bundle b){}};
 void open(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){Toast.makeText(this,"No browser available",0).show();}}
 void startGps(){if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},7);return;}if(!lm.isProviderEnabled(LocationManager.GPS_PROVIDER)){gps.setText("Enable GPS in phone settings.");startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));return;}try{lm.removeUpdates(capture);last=null;lm.requestLocationUpdates(LocationManager.GPS_PROVIDER,2000,0,capture);tracking=true;gps.setText("Waiting for satellite location...");}catch(Exception e){gps.setText("GPS unavailable.");}}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==7){if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED)startGps();else gps.setText("Precise location permission required.");}}
 void stopGps(){if(lm!=null)lm.removeUpdates(capture);tracking=false;last=null;if(gps!=null)gps.setText("GPS is off");}
 @Override protected void onStop(){super.onStop();if(tracking)stopGps();}
}
