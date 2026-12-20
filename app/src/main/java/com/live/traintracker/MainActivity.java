package com.live.traintracker;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {
 int navy=Color.rgb(18,35,59), blue=Color.rgb(24,92,213), muted=Color.rgb(91,108,130);
 LinearLayout root;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
 TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 void add(LinearLayout l,View v,int margin){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(margin);l.addView(v,p);}
 LinearLayout panel(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(20),dp(20),dp(20),dp(20));l.setBackground(bg(Color.WHITE,20));return l;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(navy);getWindow().setNavigationBarColor(navy);
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xffeef3fa);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(24),dp(20),dp(24));scroll.addView(root);setContentView(scroll);
 add(root,text("RAIL  /  TRACKER",13,blue,true),0);add(root,text("Track your train",30,navy,true),12);add(root,text("Your railway journey, simplified.",16,muted,false),6);
 LinearLayout card=panel();add(root,card,24);add(card,text("Find a train",22,navy,true),0);add(card,text("Enter a 5-digit train number",14,muted,false),8);
 EditText input=new EditText(this);input.setSingleLine(true);input.setInputType(InputType.TYPE_CLASS_NUMBER);input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(5)});input.setHint("e.g. 12810");input.setTextColor(navy);input.setPadding(dp(16),dp(14),dp(16),dp(14));input.setBackground(bg(0xffeef3fa,12));add(card,input,16);
 Button search=new Button(this);search.setText("Check train status");search.setAllCaps(false);search.setTextColor(Color.WHITE);search.setBackground(bg(blue,12));add(card,search,16);
 LinearLayout status=panel();add(root,status,20);TextView heading=text("Train status",20,navy,true),detail=text("Search by train number to get started.",15,muted,false);add(status,heading,0);add(status,detail,12);
 search.setOnClickListener(v->{String n=input.getText().toString().trim();if(!n.matches("[0-9]{5}")){input.setError("Enter a valid 5-digit train number");return;}heading.setText("Train "+n);detail.setText("Live data unavailable. A verified railway data provider has not been connected yet.");});
 add(root,text("DEVELOPMENT PREVIEW  •  v1.0",12,muted,true),24);
 }
}