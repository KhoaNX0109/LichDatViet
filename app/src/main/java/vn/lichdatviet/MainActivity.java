package vn.lichdatviet;

import android.os.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import static vn.lichdatviet.LunarConverter.*;

public class MainActivity extends BaseActivity {
    int day=today(),lastToday=today();
    boolean moon;
    final VoiceControls voice=new VoiceControls(this);
    @Override boolean lunarColors(){return moon;}
    private android.graphics.drawable.Drawable landscape;
    @Override protected void onDestroy(){voice.close();super.onDestroy();}
    @Override protected void onStop(){voice.stop();super.onStop();}
    int mode;
    static final String[] MODES={"Ngày","Tháng","Năm"};
    static final String[] WEEK={"Thứ Hai","Thứ Ba","Thứ Tư","Thứ Năm","Thứ Sáu","Thứ Bảy","Chủ Nhật"};
    final Handler handler=new Handler(Looper.getMainLooper());
    final Runnable midnight=()->{refresh();scheduleRefresh();};
    void scheduleRefresh(){
        handler.postDelayed(midnight,86400000L-(System.currentTimeMillis()+25200000L)%86400000L+500);
    }
    @Override protected void onCreate(Bundle saved){
        super.onCreate(saved);
        if(saved!=null){
            mode=saved.getInt("mode");day=saved.getInt("day");moon=saved.getBoolean("moon");lastToday=saved.getInt("last");
        }
        ReminderScheduler.schedule(this);
    }
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        out.putInt("mode",mode);out.putInt("day",day);out.putBoolean("moon",moon);out.putInt("last",lastToday);
    }
    @Override protected void onResume(){super.onResume();refresh();scheduleRefresh();}
    @Override protected void onPause(){handler.removeCallbacks(midnight);super.onPause();}
    void refresh(){
        if(day==lastToday)day=today();
        lastToday=today();render();
    }
    @Override protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(result==RESULT_OK && data!=null){day=data.getIntExtra("day",day);mode=0;}
    }
    void go(int target){
        if(target<MIN || target>MAX){
            Toast.makeText(this,"Vui lòng chọn năm từ 1900 đến 2100",Toast.LENGTH_LONG).show();return;
        }
        day=target;render();
    }
    void render(){
        voice.stop();
        style();
        ImageView scene=new ImageView(this);
        if(landscape==null)landscape=getDrawable(R.drawable.halong);
        scene.setImageDrawable(landscape);
        scene.setScaleType(ImageView.ScaleType.CENTER_CROP);
        scene.setBackground(shape(tint,0));scene.setClipToOutline(true);
        scene.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int width=Math.min(540,getResources().getConfiguration().screenWidthDp-16);
        body.addView(scene,new LinearLayout.LayoutParams(-1,dp(width*(mode==1 ? .18f : .255f))));

        LinearLayout tabs=group(body,true);
        for(int i=0;i<3;i++){
            final int tab=i;
            FitButton b=cell(tabs,MODES[i],MODES[i],mode==i,false,v->{mode=tab;render();});
            b.fit(26,"Tháng");
            b.setSelected(mode==i);
        }
        Month m=new Month(day,moon);
        if(mode==0){
            daily();
        }else if(mode==2){
            label(body,"Năm "+m.date.y+(moon?" · Âm lịch":" · Dương lịch"),size+5,true);
        }
        LinearLayout tools=group(body,width>=280);
        button(tools,moon?"Lịch âm":"Lịch dương",R.drawable.swap,true,v->{moon=!moon;render();})
            .setContentDescription(moon?"Lịch âm, đổi sang lịch dương":"Lịch dương, đổi sang lịch âm");
        voice.attach(tools);
        LinearLayout nav=group(body,true);
        for(int by:new int[]{-1,1}){
            if(by==1 && mode==1){
                String titleText=m.date.month()+(m.date.leap?"\n":" · ")+m.date.y;
                FitLabel title=label(nav,titleText,size+2,true);
                title.fit(26,null);
                title.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
                title.setLayoutParams(new LinearLayout.LayoutParams(0,-2,3));
            }
            int target=mode==0?day+by:mode==1?m.adjacent(by):m.inYear(m.date.y+by);
            Button b;
            if(mode==1){
                b=new Button(this);b.setText(by<0?"‹":"›");
                b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,32);
                b.setTextColor(ink);b.setMinWidth(0);b.setMinimumWidth(0);b.setStateListAnimator(null);
                b.setPadding(0,0,0,0);b.setMinHeight(dp(64));b.setBackground(shape(tint,0));
                b.setOnClickListener(v->go(new Month(day,moon).adjacent(by)));nav.addView(b,slot());
            }else b=button(nav,by<0?"Trước":"Sau",by<0?R.drawable.prev:R.drawable.next,false,v->go(target));
            b.setContentDescription(MODES[mode]+(by<0?" trước":" sau"));
            if(target<MIN || target>MAX){b.setEnabled(false);b.setAlpha(.45f);}
        }
        if(mode==1){
            int now=today();
            FitLabel todayLabel=label(body,"Hôm nay · "+gregorian(now)+"\nÂm lịch · "+lunar(now),size,true);
            todayLabel.setPadding(dp(6),dp(3),dp(6),dp(3));
            todayLabel.fit(24,null);
            todayLabel.setBackground(shape(tint,0));todayLabel.setMinHeight(dp(64));
            todayLabel.setOnClickListener(v->go(today()));
            monthGrid(m);
        }
        if(mode==2)yearGrid(m);
        LinearLayout actions=group(body,!narrow);
        if(mode!=1)button(actions,"Hôm nay",R.drawable.today,false,v->go(today()));
        button(actions,"Chọn ngày",R.drawable.date,false,v->startActivityForResult(
            new Intent(this,PickerActivity.class).putExtra("day",day).putExtra("moon",moon),1));
        button(body,"Ngày lễ",R.drawable.star,false,v->startActivityForResult(new Intent(this,HolidaysActivity.class).putExtra("moon",moon),2));
        button(body,"Cài đặt",R.drawable.settings,false,v->startActivity(new Intent(this,SettingsActivity.class).putExtra("moon",moon)));
    }
    void daily(){
        Date sun=gregorian(day),am=lunar(day),main=moon?am:sun;
        LinearLayout page=group(body,false);
        page.setBackground(shape(tint,0));page.setPadding(dp(8),dp(5),dp(8),dp(14));
        page.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        label(page,(day==today()?"Hôm nay · ":"")+WEEK[day%7],size+3,true).fit(32,null);
        float scale=getResources().getConfiguration().fontScale;
        int sp=Math.max(96,Math.min(144,(int)(getResources().getConfiguration().screenWidthDp*.54/scale)));
        FitLabel number=label(page,""+main.d,sp,true);
        number.fit(150,"88");
        number.setContentDescription("Ngày "+main.d);
        label(page,main.month()+", "+main.y,size+3,true).fit(32,null);
        label(page,moon?"Dương lịch  "+sun:"Âm lịch  "+am,size,false).fit(32,null);
        for(HolidayRepository.Event e:HolidayRepository.on(day))
            label(page,"★ "+e.name+(e.off?" · Được nghỉ":""),size,true);
    }
    FitButton cell(LinearLayout row,CharSequence title,String description,boolean filled,boolean outline,View.OnClickListener click){
        FitButton b=new FitButton();
        b.setAllCaps(false);b.setText(title);b.setTextSize(size);b.setTypeface(face,android.graphics.Typeface.BOLD);
        b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(dp(64));b.setMinimumHeight(dp(64));
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf((ink&0xffffff)|0x33000000),
            shape(filled?ink:tint,outline?ink:0),null));
        b.setTextColor(filled?paper:ink);b.setPadding(0,dp(2),0,dp(2));
        b.setContentDescription(description);b.setOnClickListener(click);
        b.fit(30,null);row.addView(b,slot());return b;
    }
    LinearLayout.LayoutParams slot(){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
        p.setMargins(dp(1),0,dp(1),0);return p;
    }
    private void styleDay(Button b,int j,int now){
        boolean current=j==now,selected=j==day;
        boolean sunday=j%7==6;
        b.setSelected(selected);
        b.setContentDescription((current?"Hôm nay, ":"")+(selected?"Đang chọn, ":"")+WEEK[j%7]+
                ", dương lịch "+gregorian(j)+", âm lịch "+lunar(j));
        b.setTextColor(current?paper:sunday && theme==0 && !moon?0xff771d23:ink);
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf((ink&0xffffff)|0x33000000),
            shape(current?ink:selected||sunday?tint:paper,selected&&!current?ink:0),null));
    }
    private void describeDay(TextView details){
        StringBuilder text=new StringBuilder(WEEK[day%7]+" · "+gregorian(day)+"\nÂm lịch "+lunar(day));
        for(HolidayRepository.Event e:HolidayRepository.on(day))text.append("\n★ ").append(e.name);
        details.setText(text);
    }
    void monthGrid(Month m){
        int offset=m.first%7;
        int now=today();
        LinearLayout header=group(body,true);
        for(String name:new String[]{"T2","T3","T4","T5","T6","T7","CN"}){
            FitLabel t=label(header,name,size,true);
            t.fit(20,"CN");t.setLayoutParams(slot());
        }
        int total=offset+m.last-m.first+1;
        Button[] dates=new Button[31];
        TextView details=new TextView(this);
        details.setTextColor(ink);details.setTypeface(face,android.graphics.Typeface.BOLD);
        details.setTextSize(size);details.setGravity(Gravity.CENTER);details.setPadding(dp(6),dp(8),dp(6),dp(8));
        LinearLayout row=null;
        for(int i=0;i<(total+6)/7*7;i++){
            int j=m.first+i-offset;
            if(i%7==0){
                row=group(body,true);
                row.setBaselineAligned(false);
                ((LinearLayout.LayoutParams)row.getLayoutParams()).topMargin=dp(2);
            }
            if(j<m.first || j>m.last || j<MIN || j>MAX){
                row.addView(new Space(this),slot());
                continue;
            }
            String text=""+(j-m.first+1);

            Date other=moon?gregorian(j):lunar(j);
            String secondary=other.d==1?"1/"+other.m:String.valueOf(other.d);
            android.text.SpannableString label=new android.text.SpannableString(text+"\n"+secondary);
            float ratio=secondary.length()>3?.58f:secondary.length()==3?.67f:.74f;
            label.setSpan(new android.text.style.RelativeSizeSpan(ratio),text.length()+1,label.length(),0);
            FitButton b=cell(row,label,"",false,false,v->{
                if(j==day)return;
                voice.stop();
                int previous=day;
                body.setMinimumHeight(findViewById(R.id.scroll).getHeight()+findViewById(R.id.scroll).getScrollY());
                day=j;
                styleDay(dates[previous-m.first],previous,now);
                styleDay((Button)v,j,now);
                describeDay(details);
            });
            b.fit(24,"88");
            dates[j-m.first]=b;
            styleDay(b,j,now);
        }
        add(body,details);
        describeDay(details);
        details.setBackground(shape(tint,0));details.setMinHeight(dp(74));
        details.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        details.setOnClickListener(v->{mode=0;render();});

    }
    void yearGrid(Month m){
        button(body,"Chọn năm",R.drawable.date,false,v->{
            String[] years=new String[201];
            for(int i=0;i<years.length;i++)years[i]=""+(1900+i);
            new android.app.AlertDialog.Builder(this).setTitle("Chọn năm")
                .setSingleChoiceItems(years,m.date.y-1900,(dialog,index)->{
                    dialog.dismiss();go(m.inYear(1900+index));
                }).show();
        });
        int columns=narrow?1:2,index=0;
        LinearLayout row=null;
        for(Month item:Month.year(m.date.y,moon)){
            if(index++%columns==0)row=group(body,true);
            boolean current=today()>=item.first && today()<=item.last;
            String name=item.date.month()+(current?"\nHiện tại":"");
            cell(row,name,name,current,item.first==m.first,v->{mode=1;go(item.select(m.date.d));});
        }
    }
}
