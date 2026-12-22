import vn.lichdatviet.*;
import java.time.LocalDate;
import static vn.lichdatviet.LunarConverter.*;

public class CalendarCheck {
    static void check(boolean ok,Object info){if(!ok)throw new AssertionError(info);}
    public static void main(String[] args){
        int leapCount=0,tetCount=0;
        int last=0;
        for(int j=MIN;j<=MAX;j++){
            Date s=gregorian(j),a=lunar(j);
            check(LocalDate.of(s.y,s.m,s.d).toEpochDay()+EPOCH==j && solar(s.d,s.m,s.y)==j,s);
            if(a.d==1 || j==MIN){
                last=start(a.m,a.y,a.leap);
                check(days(last)==29 || days(last)==30,a);
                if(a.leap)leapCount++;
                if(a.m==1&&!a.leap)tetCount++;
            }
            check(last+a.d-1==j && a.d<=days(last),a);
            if(s.d==1)check(solar(1,s.m+1,s.y)-j==LocalDate.of(s.y,s.m,1).lengthOfMonth(),s);
        }
        for(int y=1900;y<=2100;y++){
            int n=0;
            for(int m=1;m<=12;m++){
                check(start(m,y,false)>0,y);
                if(start(m,y,true)>0)n++;
            }
            check(n<=1,y);
        }
        for(boolean moon:new boolean[]{false,true}){
            int cursor=MIN;
            for(int y=moon?1899:1900;y<=2100;y++){
                for(Month m:Month.year(y,moon)){
                    check(m.select(1)==cursor && m.date.y==y,cursor);
                    check(m.first%7==LocalDate.ofEpochDay(m.first-EPOCH).getDayOfWeek().getValue()-1,y);
                    if(m.last<MAX)check(new Month(m.adjacent(1),moon).first==m.last+1,m.date);
                    if(m.first>MIN)check(new Month(m.adjacent(-1),moon).last==m.first-1,m.date);
                    check(m.inYear(y)==cursor,m.date);
                    cursor=m.select(31)+1;
                }
            }
            check(cursor==MAX+1,cursor);
        }
        check(Month.year(2025,true).size()==13,"13 months");
        check(new Month(solar(31,1,2024),false).adjacent(1)==solar(29,2,2024),"February");
        check(new Month(solar(25,6,2025),true).adjacent(1)==solar(25,7,2025),"leap");
        int reference=solar(22,12,2026);
        check(CalendarQuestions.read(reference,true,1).contains("30 ngày"),"November lunar");
        check(CalendarQuestions.read(reference,false,0).contains("22 tháng 12"),"Read day");
        check(CalendarQuestions.read(solar(25,7,2025),true,2).contains("6 nhuận"),"Read year");
        int[] tet={131,219,208,128,216,205,125,212,201,122,210,129,217,206,126,213,202,123};
        for(int i=0;i<tet.length;i++){
            int year=2014+i;
            check(start(1,year,false)==solar(tet[i]%100,tet[i]/100,year),year);
        }
        check(start(2,2023,true)==solar(22,3,2023),"2023");
        check(start(6,2025,true)==solar(25,7,2025),"2025");
        check(!HolidayRepository.on(solar(27,7,2026)).get(0).off,"2026");
        check(HolidayRepository.on(solar(27,7,2027)).get(0).off,"2027");
        System.out.println((MAX-MIN+1)+" days, "+leapCount+" leap months, "+tetCount+" Tet. 22/12/2026 = "+lunar(solar(22,12,2026)));
    }
}



