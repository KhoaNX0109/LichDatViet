package vn.lichdatviet;

import android.os.Bundle;
import static vn.lichdatviet.LunarConverter.*;

public class HolidaysActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);header("Ngày lễ sắp tới");
        label(body,"Trong 12 tháng tới · Chạm để xem ngày",size,false);
        int now=today();
        Date d=gregorian(now);
        int end=Math.min(MAX+1,solar(d.d,d.m,d.y+1));
        for(int j=now;j<end;j++){
            for(HolidayRepository.Event e:HolidayRepository.on(j)){
                String when=j==now?"Hôm nay":"Còn "+(j-now)+" ngày";
                String date=gregorian(j)+(e.lunarDate?"\nÂm lịch "+lunar(j):"");
                button(body,date+"\n"+e.name+"\n"+when+(e.off?" · Được nghỉ":""),R.drawable.star,false,v->choose(e.day));
            }
        }
        label(body,"Nhãn nghỉ chỉ ghi ngày lễ chính. Lịch nghỉ kéo dài và nghỉ bù tùy từng năm.",size,false);
    }
}
