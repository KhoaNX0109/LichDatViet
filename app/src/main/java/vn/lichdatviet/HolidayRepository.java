package vn.lichdatviet;

import java.util.*;
import static vn.lichdatviet.LunarConverter.*;

public final class HolidayRepository {
    public static final class Event {
        public final int day;
        public final String name;
        public final boolean off, lunarDate;
        Event(int j,String n,boolean o,boolean l){day=j;name=n;off=o;lunarDate=l;}
    }
    private static final String[] SUN={"1/1 Tết Dương lịch","30/4 Ngày Giải phóng miền Nam","1/5 Quốc tế Lao động","2/9 Quốc khánh","27/7 Ngày Thương binh – Liệt sĩ","24/11 Ngày Văn hóa Việt Nam","8/3 Quốc tế Phụ nữ","20/10 Ngày Phụ nữ Việt Nam","20/11 Ngày Nhà giáo Việt Nam","22/12 Ngày thành lập Quân đội nhân dân Việt Nam"};
    private static final String[] MOON={"1/1 Tết Nguyên đán","10/3 Giỗ Tổ Hùng Vương","15/1 Rằm tháng Giêng","5/5 Tết Đoan Ngọ","15/7 Lễ Vu Lan","15/8 Tết Trung thu","23/12 Tết ông Công ông Táo"};
    public static List<Event> on(int j){
        List<Event> out=new ArrayList<>();
        for(String[] names:new String[][]{SUN,MOON}){
            boolean moon=names==MOON;
            LunarConverter.Date d=moon?lunar(j):gregorian(j);
            if(d.leap)continue;
            String key=d.d+"/"+d.m+" ";
            for(int i=0;i<names.length;i++)if(names[i].startsWith(key)){
                boolean off=moon?i<2:i<4 || (i==4 && d.y>=2027) || (i==5 && d.y>=2026);
                out.add(new Event(j,names[i].substring(key.length()),off,moon));
            }
        }
        return out;
    }
}
