package vn.lichdatviet;

import static vn.lichdatviet.LunarConverter.*;

public final class CalendarQuestions {
    static final String[] WEEK={"Thứ Hai","Thứ Ba","Thứ Tư","Thứ Năm","Thứ Sáu","Thứ Bảy","Chủ Nhật"};
    static String date(Date a){
        return "ngày "+a.d+" tháng "+a.m+(a.leap?" nhuận":"")+" năm "+a.y;
    }
    public static String read(int j,boolean moon,int mode){
        Date a=moon?lunar(j):gregorian(j);
        if(mode==1){
            Month m=new Month(j,moon);
            return a.month()+(moon?" âm lịch":" dương lịch")+" năm "+a.y+" có "+(m.last-m.first+1)+" ngày. "+read(j,moon,0);
        }
        if(mode==2 && a.y>=1900)return year(a.y,moon);
        String result=(j==today()?"Hôm nay là ":"")+WEEK[j%7]+". ";
        String sun="Dương lịch "+date(gregorian(j))+". ",am="Âm lịch "+date(lunar(j))+". ";
        result+=moon?am+sun:sun+am;
        for(HolidayRepository.Event e:HolidayRepository.on(j))result+=e.name+". ";
        return result.trim();
    }
    static String year(int y,boolean moon){
        int leap=0,total=0;
        if(moon)for(int m=1;m<=12;m++){
            total+=days(start(m,y,false));
            int extra=start(m,y,true);
            if(extra>0){leap=m;total+=days(extra);}
        }
        else total=solar(1,1,y+1)-solar(1,1,y);
        return "Năm "+y+(moon?" âm lịch":" dương lịch")+" có "+total+" ngày. "+
            (moon?(leap>0?"Có tháng "+leap+" nhuận.":"Không có tháng nhuận."):(total==366?"Đây là năm nhuận.":"Đây không phải năm nhuận."));
    }
}
