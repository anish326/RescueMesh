package org.rescuemesh.app;

import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.*;
import java.text.DateFormat;

public class MainActivity extends Activity {
    static final int INK=0xff10323b, GREEN=0xff006958, MINT=0xff94f1d3,
        PAPER=0xfff1f6f5, WHITE=Color.WHITE, GRAY=0xff49646a;
    SQLiteDatabase db;
    LinearLayout page;
    CountDownTimer timer;
    long deadline;
    int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    void style(View v,int color,int radius){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color); bg.setCornerRadius(dp(radius)); v.setBackground(bg);
    }
    LinearLayout panel(int color){
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20),dp(18),dp(20),dp(18));
        style(box,color,22);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.topMargin=dp(14); page.addView(box,p); return box;
    }
    TextView label(LinearLayout box,String s,int size,int color,boolean bold){
        TextView t=new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0,dp(4),0,dp(4)); box.addView(t); return t;
    }
    void action(LinearLayout box,String title,int bg,int fg,View.OnClickListener click){
        Button b=new Button(this); b.setAllCaps(false); b.setText(title);
        b.setTextColor(fg); b.setTextSize(16); b.setMinHeight(dp(54));
        style(b,bg,15); b.setOnClickListener(click);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.topMargin=dp(12); box.addView(b,p);
    }
    public void onCreate(Bundle state){
        super.onCreate(state);
        db=openOrCreateDatabase("demo.db",MODE_PRIVATE,null);
        db.execSQL("CREATE TABLE IF NOT EXISTS alerts(id TEXT PRIMARY KEY, created INTEGER, kind TEXT)");
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(PAPER);
        scroll.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom()); return i;
        });
        page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20),dp(20),dp(20),dp(32)); scroll.addView(page);
        setContentView(scroll);
        if(state!=null)deadline=state.getLong("deadline");
        render();
    }
    void save(String kind){
        deadline=0;
        db.execSQL("INSERT INTO alerts VALUES(?,?,?)",new Object[]{UUID.randomUUID().toString(),System.currentTimeMillis(),kind});
        render();
    }
    void render(){
        page.removeAllViews();
        label(page,"RescueMesh",29,INK,true);
        label(page,"TEST MODE   /   This app cannot contact help.",14,0xff993a22,true);
        LinearLayout hero=panel(INK);
        if(deadline!=0){
            label(hero,"SIMULATED CRASH",13,MINT,true);
            TextView time=label(hero,"",34,WHITE,true);
            label(hero,"A test alert will be saved on this phone when the countdown ends.",16,WHITE,false);
            action(hero,"I'm OK · Cancel test",MINT,INK,v->{timer.cancel();deadline=0;render();});
            action(hero,"Save test now",WHITE,INK,v->{timer.cancel();save("Crash simulation");});
            timer=new CountDownTimer(deadline-SystemClock.elapsedRealtime(),200){
                public void onTick(long ms){time.setText("Saving in "+((ms+999)/1000)+" s");}
                public void onFinish(){save("Crash simulation");}
            };
            timer.start(); return;
        }
        label(hero,"●   LOCAL ONLY",13,MINT,true);
        label(hero,"Test an offline alert",25,WHITE,true);
        label(hero,"Start a 15-second crash drill or save a manual test alert immediately.",16,WHITE,false);
        action(hero,"Simulate a crash",MINT,INK,v->{deadline=SystemClock.elapsedRealtime()+15000;render();});
        action(hero,"Save manual test alert",WHITE,INK,v->save("Manual test"));
        try(Cursor c=db.rawQuery("SELECT * FROM alerts ORDER BY created DESC",null)){
            label(page,"\nOffline queue  ·  "+c.getCount(),21,INK,true);
            label(page,"Relay unavailable. No alerts have been sent.",14,GRAY,false);
            if(c.getCount()==0)label(panel(WHITE),"Your saved tests will appear here.",16,GRAY,false);
            while(c.moveToNext()){
                String id=c.getString(0), kind=c.getString(2);
                String date=DateFormat.getDateTimeInstance(2,2).format(new Date(c.getLong(1)));
                LinearLayout card=panel(WHITE);
                label(card,kind+"   ·   "+id.substring(0,8),16,INK,true);
                label(card,date,14,GRAY,false);
                action(card,"Queued locally   ·   View details",PAPER,GREEN,v->
                    new AlertDialog.Builder(this).setTitle(kind).setMessage(date+"\n\nID\n"+id+"\n\nSaved on this phone\nRelay pending\nNo receipt\n\nNo location or sensor data collected.")
                    .setPositiveButton("Close",null).setNegativeButton("Delete test",(d,w)->{
                        db.delete("alerts","id=?",new String[]{id});render();
                    }).show());
            }
        }
    }
    protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putLong("deadline",deadline);}
    protected void onDestroy(){if(timer!=null)timer.cancel();db.close();super.onDestroy();}
}
