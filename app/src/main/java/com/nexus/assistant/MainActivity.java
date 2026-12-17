package com.nexus.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(9, 13, 22);
    private final int PANEL = Color.rgb(17, 24, 38);
    private final int PANEL2 = Color.rgb(22, 31, 47);
    private final int TEXT = Color.rgb(239, 245, 250);
    private final int MUTED = Color.rgb(137, 153, 172);
    private final int ACCENT = Color.rgb(105, 230, 208);
    private final int BLUE = Color.rgb(105, 164, 255);
    private static final String PREFS = "nexus_link";
    private LinearLayout root, content, nav;
    private int selected = 0;
    private final Handler main = new Handler(Looper.getMainLooper());
    private ExecutorService network;
    private volatile boolean destroyed = false;
    private SharedPreferences prefs;
    private volatile String serverUrl = "";
    private volatile String token = "";
    private volatile boolean connected = false;
    private boolean doMode = false;
    private StringBuilder conversation = new StringBuilder();
    private TextView chatLog;
    private EditText chatInput;
    private EditText addressInput, codeInput;
    private TextView computerState, computerAddress, computerAgent;
    private TextView headerStatus, homeHeroStatus, homePcStatus;
    private TextView computerConnectionPill;
    private volatile String agentStatus = "غیرفعال";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        network = Executors.newFixedThreadPool(2);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        serverUrl = prefs.getString("server_url", "");
        token = prefs.getString("token", "");
        connected = !token.isEmpty() && !serverUrl.isEmpty();
        agentStatus = connected ? "در انتظار بررسی" : "غیرفعال";
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        showPage(0);
        if (connected) refreshStatus();
    }

    private GradientDrawable shape(int color, int radius, int strokeColor) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius));
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor); return d;
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL); if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h)); }
    private void pad(View v, int a, int b, int c, int d) { v.setPadding(dp(a),dp(b),dp(c),dp(d)); }
    private TextView pill(String value, int color) {
        TextView t = text(value, 11, color, true); t.setGravity(Gravity.CENTER); pad(t,11,6,11,6);
        t.setBackground(shape(Color.rgb(26,39,54),30,0)); return t;
    }
    private LinearLayout card() { LinearLayout c=column(); pad(c,16,15,16,15); c.setBackground(shape(PANEL,19,Color.rgb(34,46,63))); return c; }

    private void showPage(int page) {
        headerStatus=null;homeHeroStatus=null;homePcStatus=null;computerState=null;computerAddress=null;computerAgent=null;computerConnectionPill=null;
        selected=page; root=column(); root.setBackgroundColor(BG); setContentView(root);
        LinearLayout top=row(); pad(top,20,12,20,10);
        TextView brand=text("NEXUS",20,TEXT,true); brand.setLetterSpacing(0.13f);
        top.addView(brand,new LinearLayout.LayoutParams(0,dp(42),1));
        headerStatus=pill(connected ? "●  PC CONNECTED" : "●  LOCAL MODE",connected ? ACCENT : MUTED);
        top.addView(headerStatus); root.addView(top);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); content=column(); pad(content,20,10,20,22); scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        if(page==0) home(); else if(page==1) chat(); else if(page==2) computer(); else if(page==3) phone(); else memory();
        buildNav();
    }

    private void home() {
        TextView eyebrow=text("PERSONAL AI WORKSPACE",10,ACCENT,true); eyebrow.setLetterSpacing(0.15f); content.addView(eyebrow);
        TextView title=text("سلام، آماده‌ای؟",27,TEXT,true); LinearLayout.LayoutParams tp=lp(-1,-2); tp.topMargin=dp(8); content.addView(title,tp);
        TextView subtitle=text("فضای شخصی تو برای گفتگو، ابزارها و مدیریت دستگاه‌ها.",13,MUTED,false); LinearLayout.LayoutParams sp=lp(-1,-2); sp.topMargin=dp(5); content.addView(subtitle,sp);
        LinearLayout hero=card(); hero.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(24,54,67),Color.rgb(19,31,50),Color.rgb(20,27,43)}));
        LinearLayout.LayoutParams hp=lp(-1,-2); hp.topMargin=dp(22); content.addView(hero,hp);
        LinearLayout hrow=row(); TextView orb=text("✦",29,ACCENT,true); orb.setGravity(Gravity.CENTER); orb.setBackground(shape(Color.rgb(35,77,82),17,0)); hrow.addView(orb,lp(54,54));
        LinearLayout htxt=column(); pad(htxt,12,0,0,0); htxt.addView(text("NEXUS Assistant",16,TEXT,true)); homeHeroStatus=text(connected?"اتصال به کامپیوتر برقرار است":"برای شروع، کامپیوتر را متصل کن",12,MUTED,false); htxt.addView(homeHeroStatus);
        hrow.addView(htxt,new LinearLayout.LayoutParams(0,-2,1)); hero.addView(hrow);
        TextView hint=text("گفتگو و اجرای وظایف از طریق سرور NEXUS روی کامپیوتر انجام می‌شود.",12,Color.rgb(190,207,218),false); LinearLayout.LayoutParams hip=lp(-1,-2); hip.topMargin=dp(15); hero.addView(hint,hip);
        Button start=actionButton("رفتن به گفتگو  →",ACCENT,Color.rgb(8,24,29)); LinearLayout.LayoutParams bp=lp(-1,48); bp.topMargin=dp(15); hero.addView(start,bp); start.setOnClickListener(v->showPage(1));
        TextView section=text("دسترسی سریع",16,TEXT,true); LinearLayout.LayoutParams secp=lp(-1,-2); secp.topMargin=dp(25); secp.bottomMargin=dp(12); content.addView(section,secp);
        LinearLayout quick=row(); quick.addView(quickCard("⌘","کامپیوتر","وضعیت اتصال",BLUE,2),new LinearLayout.LayoutParams(0,dp(112),1));
        View gap=new View(this); quick.addView(gap,lp(10,1)); quick.addView(quickCard("▣","گوشی","اطلاعات دستگاه",ACCENT,3),new LinearLayout.LayoutParams(0,dp(112),1)); content.addView(quick);
        TextView devices=text("دستگاه‌های من",16,TEXT,true); LinearLayout.LayoutParams dlp=lp(-1,-2); dlp.topMargin=dp(24); dlp.bottomMargin=dp(12); content.addView(devices,dlp);
        LinearLayout pc=card(); content.addView(pc,lp(-1,-2)); LinearLayout pr=row(); TextView icon=text("⌘",22,BLUE,true); icon.setGravity(Gravity.CENTER); icon.setBackground(shape(Color.rgb(29,45,68),13,0)); pr.addView(icon,lp(43,43));
        LinearLayout pct=column(); pad(pct,12,0,0,0); pct.addView(text("Windows PC",14,TEXT,true)); pct.addView(text("ویندوز ۷ · سرور NEXUS",11,MUTED,false)); pr.addView(pct,new LinearLayout.LayoutParams(0,-2,1)); homePcStatus=pill(connected?"CONNECTED":"OFFLINE",connected?ACCENT:MUTED); pr.addView(homePcStatus); pc.addView(pr);
    }
    private View quickCard(String icon,String name,String desc,int color,int target) {
        LinearLayout c=card(); c.addView(text(icon,22,color,true)); TextView n=text(name,14,TEXT,true); LinearLayout.LayoutParams np=lp(-1,-2); np.topMargin=dp(7); c.addView(n,np); c.addView(text(desc,10,MUTED,false)); c.setOnClickListener(v->showPage(target)); return c;
    }

    private void chat() {
        pageTitle("گفتگو",connected?"پیام‌ها از طریق کامپیوتر پردازش می‌شوند.":"ابتدا کامپیوتر را از بخش اتصال جفت‌سازی کن.");
        LinearLayout modeRow=row(); LinearLayout.LayoutParams mr=lp(-1,38); mr.topMargin=dp(14); content.addView(modeRow,mr);
        TextView chatMode=pill(doMode?"گفتگو":"● گفتگو",doMode?MUTED:ACCENT); TextView agentMode=pill(doMode?"● اجرای وظیفه":"اجرای وظیفه",doMode?ACCENT:MUTED);
        LinearLayout.LayoutParams m1=lp(-2,-2); m1.rightMargin=dp(8); modeRow.addView(chatMode,m1); modeRow.addView(agentMode,lp(-2,-2));
        chatMode.setOnClickListener(v->{doMode=false;showPage(1);}); agentMode.setOnClickListener(v->{doMode=true;showPage(1);});
        LinearLayout transcript=card(); LinearLayout.LayoutParams trp=lp(-1,-2); trp.topMargin=dp(12); content.addView(transcript,trp);
        chatLog=text(conversation.length()==0?"NEXUS آماده دریافت پیام است.":conversation.toString(),13,TEXT,false); chatLog.setGravity(Gravity.TOP|Gravity.START); chatLog.setLineSpacing(dp(4),1); transcript.addView(chatLog);
        LinearLayout composer=row(); pad(composer,12,7,7,7); composer.setBackground(shape(PANEL2,17,Color.rgb(45,59,76))); LinearLayout.LayoutParams cp=lp(-1,56); cp.topMargin=dp(14); content.addView(composer,cp);
        chatInput=new EditText(this); chatInput.setSingleLine(true); chatInput.setTextColor(TEXT); chatInput.setHintTextColor(MUTED); chatInput.setHint(doMode?"وظیفه را برای کامپیوتر بنویس...":"پیامت را بنویس..."); chatInput.setTextSize(13); chatInput.setBackgroundColor(Color.TRANSPARENT); chatInput.setPadding(dp(7),0,dp(7),0); composer.addView(chatInput,new LinearLayout.LayoutParams(0,-1,1));
        TextView send=text("↑",23,BG,true); send.setGravity(Gravity.CENTER); send.setBackground(shape(ACCENT,13,0)); composer.addView(send,lp(42,42)); send.setOnClickListener(v->sendTask());
        if(!connected){TextView tip=text("اتصال فعال نیست. از تب کامپیوتر، آدرس و کد جفت‌سازی را وارد کن.",11,MUTED,false); LinearLayout.LayoutParams p=lp(-1,-2); p.topMargin=dp(12); content.addView(tip,p);}
    }

    private void computer() {
        pageTitle("کامپیوتر","اتصال جفت‌شده در شبکه Wi-Fi محلی.");
        LinearLayout c=card(); LinearLayout.LayoutParams p=lp(-1,-2); p.topMargin=dp(22); content.addView(c,p);
        LinearLayout r=row(); TextView ic=text("⌘",22,BLUE,true); ic.setGravity(Gravity.CENTER); ic.setBackground(shape(Color.rgb(29,45,68),13,0)); r.addView(ic,lp(43,43));
        LinearLayout t=column(); pad(t,12,0,0,0); t.addView(text("Windows 7 PC",16,TEXT,true)); computerState=text(connected?"جفت‌سازی انجام شده":"منتظر اتصال",11,MUTED,false); t.addView(computerState); r.addView(t,new LinearLayout.LayoutParams(0,-2,1)); computerConnectionPill=pill(connected?"PAIRED":"DISCONNECTED",connected?ACCENT:MUTED); r.addView(computerConnectionPill); c.addView(r);
        computerAddress=text("آدرس: "+(serverUrl.isEmpty()?"تنظیم نشده":serverUrl),11,MUTED,false); LinearLayout.LayoutParams ap=lp(-1,-2); ap.topMargin=dp(14); c.addView(computerAddress,ap);
        computerAgent=text("وضعیت عامل: "+(connected?agentStatus:"غیرفعال"),11,MUTED,false); LinearLayout.LayoutParams agp=lp(-1,-2); agp.topMargin=dp(6); c.addView(computerAgent,agp);
        TextView lab=text("آدرس سرور کامپیوتر",12,TEXT,true); LinearLayout.LayoutParams l1=lp(-1,-2); l1.topMargin=dp(18); c.addView(lab,l1);
        addressInput=field("مثلاً http://192.168.1.10:8765"); if(!serverUrl.isEmpty())addressInput.setText(serverUrl); c.addView(addressInput,lp(-1,48));
        TextView codeLabel=text("کد شش‌رقمی نمایش‌داده‌شده روی کامپیوتر",12,TEXT,true); LinearLayout.LayoutParams l2=lp(-1,-2); l2.topMargin=dp(12); c.addView(codeLabel,l2);
        codeInput=field("کد جفت‌سازی"); codeInput.setInputType(2); c.addView(codeInput,lp(-1,48));
        Button pair=actionButton(connected?"بررسی اتصال":"اتصال و جفت‌سازی",ACCENT,BG); LinearLayout.LayoutParams bp=lp(-1,48); bp.topMargin=dp(15); c.addView(pair,bp); pair.setOnClickListener(v->pairDevice());
        Button unpair=actionButton("قطع اتصال از این گوشی",PANEL2,TEXT); LinearLayout.LayoutParams up=lp(-1,44); up.topMargin=dp(9); c.addView(unpair,up); unpair.setOnClickListener(v->{token="";connected=false;prefs.edit().remove("token").apply();showPage(2);Toast.makeText(this,"اتصال از این گوشی پاک شد.",Toast.LENGTH_SHORT).show();});
        TextView note=text("گوشی و کامپیوتر باید به یک شبکه Wi-Fi وصل باشند. ابتدا در کنسول کامپیوتر دستور /serve و سپس /pair را اجرا کن.",11,MUTED,false); note.setLineSpacing(dp(3),1); LinearLayout.LayoutParams np=lp(-1,-2); np.topMargin=dp(13); c.addView(note,np);
    }
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(TEXT);e.setHintTextColor(MUTED);e.setHint(hint);e.setTextSize(13);e.setPadding(dp(12),0,dp(12),0);e.setBackground(shape(PANEL2,12,Color.rgb(45,59,76)));return e;}

    private void pairDevice() {
        final String base=normalizeUrl(addressInput.getText().toString());
        final String code=codeInput.getText().toString().trim();
        if(base.isEmpty()){toast("آدرس سرور را وارد کن.");return;}
        network.execute(()->{
            if(!token.isEmpty() && base.equals(serverUrl)){
                try {
                    JSONObject status=request("GET",base+"/status",null,token);
                    connected=true;
                    agentStatus=status.optBoolean("busy")?"مشغول":"آماده";
                    main.post(()->{if(destroyed)return;updateConnectionUi();toast("اتصال به NEXUS برقرار است.");});
                    return;
                } catch(Exception expired) {
                    token="";
                    connected=false;agentStatus="غیرفعال";
                    prefs.edit().remove("token").apply();
                    main.post(()->{if(!destroyed)updateConnectionUi();});
                }
            }
            if(code.length()!=6){main.post(()->{if(!destroyed)toast("توکن قبلی معتبر نبود. کد شش‌رقمی جدید را وارد کن.");});return;}
            try {
                JSONObject ping=request("GET",base+"/ping",null,null);
                if(!ping.optBoolean("ok"))throw new Exception("پاسخ سرور معتبر نیست");
                String pairUrl=base+"/pair?code="+enc(code)+"&name="+enc("Android phone");
                JSONObject result=request("GET",pairUrl,null,null);
                String newToken=result.optString("token","");
                if(newToken.isEmpty())throw new Exception("سرور توکن برنگرداند");
                JSONObject status=request("GET",base+"/status",null,newToken);
                token=newToken;serverUrl=base;connected=true;agentStatus=status.optBoolean("busy")?"مشغول":"آماده";
                prefs.edit().putString("server_url",serverUrl).putString("token",token).apply();
                main.post(()->{if(destroyed)return;updateConnectionUi();toast("گوشی با موفقیت به NEXUS متصل شد.");showPage(2);});
            } catch(Exception e){main.post(()->{if(!destroyed)toast("خطا در اتصال: "+e.getMessage());});}
        });
    }

    private void refreshStatus(){
        if(serverUrl.isEmpty()||token.isEmpty())return;
        final String url=serverUrl, auth=token;
        network.execute(()->{
            try {
                JSONObject status=request("GET",url+"/status",null,auth);
                if(!auth.equals(token))return;
                connected=true;agentStatus=status.optBoolean("busy")?"مشغول":"آماده";
                main.post(()->{if(destroyed)return;updateConnectionUi();});
            } catch(Exception e) {
                if(!auth.equals(token))return;
                connected=false;agentStatus="غیرفعال";
                main.post(()->{if(!destroyed)updateConnectionUi();});
            }
        });
    }

    private void updateConnectionUi(){
        if(destroyed)return;
        if(headerStatus!=null){headerStatus.setText(connected?"●  PC CONNECTED":"●  LOCAL MODE");headerStatus.setTextColor(connected?ACCENT:MUTED);}
        if(homeHeroStatus!=null)homeHeroStatus.setText(connected?"اتصال به کامپیوتر برقرار است":"برای شروع، کامپیوتر را متصل کن");
        if(homePcStatus!=null){homePcStatus.setText(connected?"CONNECTED":"OFFLINE");homePcStatus.setTextColor(connected?ACCENT:MUTED);}
        if(computerState!=null)computerState.setText(connected?"جفت‌سازی انجام شده":"منتظر اتصال");
        if(computerAgent!=null)computerAgent.setText("وضعیت عامل: "+(connected?agentStatus:"غیرفعال"));
        if(computerConnectionPill!=null){computerConnectionPill.setText(connected?"PAIRED":"DISCONNECTED");computerConnectionPill.setTextColor(connected?ACCENT:MUTED);}
    }

    private void sendTask(){
        if(!connected||token.isEmpty()){toast("ابتدا کامپیوتر را متصل کن.");return;}
        final String message=chatInput.getText().toString().trim();
        if(message.isEmpty())return;
        chatInput.setText("");appendConversation("شما: "+message+"\n");
        final String mode=doMode?"do":"chat";
        final String url=serverUrl, auth=token;
        network.execute(()->{
            final long startedAt=System.currentTimeMillis();
            try {
                JSONObject body=new JSONObject();body.put("mode",mode);body.put("text",message);
                JSONObject start=request("POST",url+"/task",body,auth);
                String id=start.optString("job","");
                if(id.isEmpty())throw new Exception("شناسه کار دریافت نشد");
                int since=0;boolean done=false;
                while(!done){
                    if(Thread.currentThread().isInterrupted())throw new InterruptedException("درخواست متوقف شد");
                    if(System.currentTimeMillis()-startedAt>600000L)throw new Exception("مهلت انتظار کار تمام شد. وضعیت سرور را بررسی کن.");
                    Thread.sleep(900);
                    String jobUrl=url+"/job?id="+enc(id)+"&since="+since;
                    JSONObject job=request("GET",jobUrl,null,auth);
                    JSONArray logs=job.optJSONArray("log");
                    if(logs!=null){for(int i=0;i<logs.length();i++)appendConversation("[NEXUS] "+logs.optString(i)+"\n");}
                    since=job.optInt("next",since);
                    String status=job.optString("status","running");
                    if("done".equals(status)){appendConversation("NEXUS: "+job.optString("reply","")+"\n\n");done=true;}
                    else if("error".equals(status)){appendConversation("خطا: "+job.optString("error","نامشخص")+"\n\n");done=true;}
                }
            } catch(InterruptedException e){Thread.currentThread().interrupt();}
              catch(Exception e){appendConversation("خطای ارتباط: "+e.getMessage()+"\n\n");}
        });
    }
    private void appendConversation(String line){main.post(()->{if(destroyed)return;conversation.append(line);if(conversation.length()>24000)conversation.delete(0,conversation.length()-18000);if(chatLog!=null)chatLog.setText(conversation.toString());});}
    private JSONObject request(String method,String url,JSONObject body,String auth)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        try {
            c.setRequestMethod(method);c.setConnectTimeout(7000);c.setReadTimeout(20000);c.setUseCaches(false);
            c.setRequestProperty("Accept","application/json");c.setRequestProperty("Connection","close");
            if(auth!=null&&!auth.isEmpty())c.setRequestProperty("x-nexus-token",auth);
            if(body!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json; charset=utf-8");byte[] data=body.toString().getBytes(StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(data.length);try(OutputStream os=c.getOutputStream()){os.write(data);}}
            int status=c.getResponseCode();InputStream in=status>=200&&status<400?c.getInputStream():c.getErrorStream();
            StringBuilder raw=new StringBuilder();
            if(in!=null){try(BufferedReader br=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){String line;while((line=br.readLine())!=null)raw.append(line);}}
            JSONObject result=new JSONObject(raw.toString().isEmpty()?"{}":raw.toString());
            if(status<200||status>=300)throw new Exception(result.optString("error","HTTP "+status));
            return result;
        } finally {c.disconnect();}
    }
    private String normalizeUrl(String s){s=s==null?"":s.trim();while(s.endsWith("/"))s=s.substring(0,s.length()-1);if(s.endsWith("/ping"))s=s.substring(0,s.length()-5);if(s.matches("^[0-9.]+:[0-9]+$"))s="http://"+s;if(s.matches("^[0-9.]+$"))s="http://"+s+":8765";return s;}
    private String enc(String s)throws Exception{return URLEncoder.encode(s,"UTF-8");}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}

    private void phone(){pageTitle("گوشی","نمای کلی دستگاهی که NEXUS روی آن اجرا می‌شود.");LinearLayout c=card();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(22);content.addView(c,p);infoRow(c,"دستگاه","Android phone");infoRow(c,"نقش","رابط کاربری NEXUS");infoRow(c,"وضعیت",connected?"متصل به کامپیوتر":"فعال");infoRow(c,"همگام‌سازی",connected?"از طریق شبکه محلی":"هنوز راه‌اندازی نشده");TextView note=text("ارتباط با کامپیوتر از طریق شبکه Wi-Fi محلی انجام می‌شود.",12,MUTED,false);LinearLayout.LayoutParams np=lp(-1,-2);np.topMargin=dp(17);c.addView(note,np);}
    private void memory(){pageTitle("حافظه","مدیریت تاریخچه و اطلاعات ذخیره‌شده.");LinearLayout c=card();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(22);content.addView(c,p);TextView i=text("◷",32,ACCENT,true);i.setGravity(Gravity.CENTER);c.addView(i,lp(-1,62));TextView title=text("حافظه گفتگو در حال حاضر محلی است",15,TEXT,true);title.setGravity(Gravity.CENTER);c.addView(title);TextView desc=text("تاریخچه این نشست تا زمان بسته‌شدن برنامه نگه داشته می‌شود.",12,MUTED,false);desc.setGravity(Gravity.CENTER);desc.setLineSpacing(dp(4),1);pad(desc,8,8,8,4);c.addView(desc);}
    private void infoRow(LinearLayout parent,String key,String value){LinearLayout r=row();r.setLayoutParams(lp(-1,42));TextView a=text(key,12,MUTED,false);r.addView(a,new LinearLayout.LayoutParams(0,-2,1));TextView b=text(value,12,TEXT,true);r.addView(b);parent.addView(r);View line=new View(this);line.setBackgroundColor(Color.rgb(36,48,64));parent.addView(line,lp(-1,1));}
    private void pageTitle(String title,String subtitle){content.addView(text(title,25,TEXT,true));TextView s=text(subtitle,12,MUTED,false);LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(7);content.addView(s,p);}
    private Button actionButton(String label,int bg,int fg){Button b=new Button(this);b.setText(label);b.setTextColor(fg);b.setTextSize(13);b.setAllCaps(false);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(shape(bg,14,0));return b;}
    private void buildNav(){nav=row();nav.setGravity(Gravity.CENTER);nav.setBackgroundColor(Color.rgb(12,17,28));pad(nav,8,8,8,10);String[] names={"خانه","گفتگو","کامپیوتر","گوشی","حافظه"};String[] icons={"⌂","✦","⌘","▣","◷"};for(int i=0;i<names.length;i++){final int index=i;LinearLayout item=column();item.setGravity(Gravity.CENTER);int color=(i==selected)?ACCENT:MUTED;TextView ic=text(icons[i],19,color,true);ic.setGravity(Gravity.CENTER);item.addView(ic,lp(-1,25));TextView tx=text(names[i],9,color,i==selected);tx.setGravity(Gravity.CENTER);item.addView(tx,lp(-1,18));nav.addView(item,new LinearLayout.LayoutParams(0,dp(47),1));item.setOnClickListener(v->showPage(index));}root.addView(nav);}
    @Override protected void onDestroy(){destroyed=true;if(network!=null)network.shutdownNow();main.removeCallbacksAndMessages(null);super.onDestroy();}
}
