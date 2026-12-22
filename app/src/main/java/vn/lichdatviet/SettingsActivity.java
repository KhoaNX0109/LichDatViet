package vn.lichdatviet;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.widget.*;
import java.util.Locale;

public class SettingsActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state){super.onCreate(state);}
    @Override protected void onResume(){super.onResume();render();}
    void save(SharedPreferences.Editor edit){
        edit.apply();ReminderScheduler.schedule(this);render();
    }
    void options(String key,String[] names,int selected){
        for(int i=0;i<names.length;i++){
            int n=i;
            button(body,names[i],i==selected?R.drawable.check:R.drawable.circle,i==selected,v->{
                if(key.equals("font"))save(prefs.edit().putBoolean("serif",n==1));
                else save(prefs.edit().putInt(key,n));
            }).setSelected(i==selected);
        }
    }
    void render(){
        style();header("Cài đặt");
        LinearLayout preview=group(body,false);preview.setBackground(shape(tint,0));
        preview.setPadding(dp(6),dp(8),dp(6),dp(14));
        label(preview,"Xem trước",size,false);
        label(preview,"Thứ Ba · 22/12/2026",size+2,true);
        label(body,"Cỡ chữ",size+3,true);
        options("size",new String[]{"Vừa","Lớn","Rất lớn"},prefs.getInt("size",0));
        label(body,"Phông chữ",size+3,true);
        options("font",new String[]{"Không chân","Có chân"},prefs.getBoolean("serif",false)?1:0);
        label(body,"Màu sắc",size+3,true);
        options("theme",palettes,theme);
        label(body,"Tốc độ đọc lịch",size+3,true);
        label(body,"Giọng tiếng Việt ngoại tuyến của Android",size,false);
        options("speechRate",new String[]{"Chậm","Vừa","Nhanh"},prefs.getInt("speechRate",1));
        label(body,"Nhắc lịch",size+3,true);
        boolean enabled=prefs.getBoolean("enabled",false);
        button(body,enabled?"Thông báo · Bật":"Thông báo · Tắt",enabled?R.drawable.check:R.drawable.circle,enabled,v->{
            if(!enabled && Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED){
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7);
            }else save(prefs.edit().putBoolean("enabled",!enabled));
        });
        if(!getSystemService(NotificationManager.class).areNotificationsEnabled())
            button(body,"Cho phép trong hệ thống",R.drawable.settings,false,v->startActivity(
                new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName()))));
        int minutes=prefs.getInt("minutes",420);
        button(body,String.format(Locale.ROOT,"Giờ nhắc %02d:%02d",minutes/60,minutes%60),R.drawable.time,false,v->
            new TimePickerDialog(this,(picker,h,m)->save(prefs.edit().putInt("minutes",h*60+m)),minutes/60,minutes%60,true).show());
        boolean phases=prefs.getBoolean("phases",false);
        button(body,"Mùng 1 và Rằm · "+(phases?"Bật":"Tắt"),phases?R.drawable.check:R.drawable.circle,phases,
            v->save(prefs.edit().putBoolean("phases",!phases)));
        label(body,"Nhắc trước một ngày và đúng ngày theo giờ Việt Nam. Máy có thể gửi muộn khi tiết kiệm pin.",size,false);
    }
    @Override public void onRequestPermissionsResult(int code,String[] names,int[] results){
        super.onRequestPermissionsResult(code,names,results);
        if(code==7)save(prefs.edit().putBoolean("enabled",results.length>0 && results[0]==PackageManager.PERMISSION_GRANTED));
    }
}
