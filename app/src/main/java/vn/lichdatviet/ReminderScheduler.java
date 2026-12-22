package vn.lichdatviet;

import android.app.*;
import android.content.*;
import android.os.Build;
import android.content.pm.PackageManager;
import java.util.*;
import static vn.lichdatviet.LunarConverter.*;

public class ReminderScheduler extends BroadcastReceiver {
    static final String ACTION="vn.lichdatviet.REMIND", CHANNEL="holidays";
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("calendar",Context.MODE_PRIVATE);}
    static PendingIntent alarm(Context c){
        return PendingIntent.getBroadcast(c,0,new Intent(c,ReminderScheduler.class).setAction(ACTION),PendingIntent.FLAG_IMMUTABLE);
    }
    static void schedule(Context c){
        AlarmManager manager=c.getSystemService(AlarmManager.class);
        SharedPreferences p=prefs(c);
        if(!p.getBoolean("enabled",false)){manager.cancel(alarm(c));return;}
        long time=(today()-EPOCH)*86400000L-25200000L+p.getInt("minutes",420)*60000L;
        if(time<=System.currentTimeMillis())time+=86400000L;
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,alarm(c));
    }
    @Override public void onReceive(Context c,Intent intent){
        schedule(c);
        SharedPreferences p=prefs(c);
        if(!ACTION.equals(intent.getAction()) || !p.getBoolean("enabled",false))return;
        if(Build.VERSION.SDK_INT>=33 && c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)return;
        ArrayList<String> lines=new ArrayList<>();
        for(int offset=0;offset<2;offset++){
            int j=today()+offset;
            if(j<MIN || j>MAX)continue;
            String prefix=offset==0?"Hôm nay · ":"Ngày mai · ";
            for(HolidayRepository.Event e:HolidayRepository.on(j))lines.add(prefix+e.name);
            LunarConverter.Date a=lunar(j);
            if(p.getBoolean("phases",false) && (a.d==1 || a.d==15))
                lines.add(prefix+(a.d==1?"Mùng 1":"Rằm")+" tháng "+a.m+(a.leap?" nhuận":""));
        }
        if(lines.isEmpty())return;
        NotificationManager manager=c.getSystemService(NotificationManager.class);
        Notification.Builder b;
        if(Build.VERSION.SDK_INT>=26){
            manager.createNotificationChannel(new NotificationChannel(CHANNEL,"Nhắc ngày lễ",NotificationManager.IMPORTANCE_DEFAULT));
            b=new Notification.Builder(c,CHANNEL);
        }else b=new Notification.Builder(c);
        Notification.InboxStyle style=new Notification.InboxStyle();
        for(String line:lines)style.addLine(line);
        PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
        manager.notify(1,b.setSmallIcon(R.drawable.date).setContentTitle("Lịch Đất Việt")
            .setContentText(lines.get(0)).setStyle(style).setContentIntent(open).setAutoCancel(true).build());
    }
}
