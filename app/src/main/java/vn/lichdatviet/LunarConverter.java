package vn.lichdatviet;

import java.util.*;
import static java.lang.Math.*;

// Julian day numbers at local noon. Vietnamese calendar rules per Hồ Ngọc Đức,
// https://www.xemamlich.uhm.vn/calrules.html, fixed UTC+7.
public final class LunarConverter {
    public static final int EPOCH = 2440588;
    public static int today() { return EPOCH+(int)((System.currentTimeMillis()+25200000L)/86400000L); }

    public static final class Date {
        public final int d,m,y;
        public final boolean leap;
        Date(int d,int m,int y,boolean leap){this.d=d;this.m=m;this.y=y;this.leap=leap;}
        public String month(){return "Tháng "+m+(leap?" nhuận":"");}
        public String toString(){return d+"/"+m+(leap?" nhuận":"")+"/"+y;}
    }
    public static int solar(int d,int m,int y){
        int a=(14-m)/12, b=y+4800-a;
        return d+(153*(m+12*a-3)+2)/5+365*b+b/4-b/100+b/400-32045;
    }
    public static Date gregorian(int j){
        int a=j+32044,b=(4*a+3)/146097,c=a-146097*b/4;
        int e=(4*c+3)/1461,f=c-1461*e/4,g=(5*f+2)/153;
        return new Date(f-(153*g+2)/5+1,g+3-12*(g/10),100*b+e-4800+g/10,false);
    }
    private static double s(double deg){return sin(toRadians(deg));}
    private static int moon(int k){
        double t=k/1236.85,q=t*t,r=q*t;
        double mean=2415020.75933+29.53058868*k+.0001178*q-.000000155*r
                +.00033*s(166.56+132.87*t-.009173*q);
        double a=359.2242+29.10535608*k-.0000333*q-.00000347*r;
        double b=306.0253+385.81691806*k+.0107306*q+.00001236*r;
        double f=2*(21.2964+390.67050646*k-.0016528*q-.00000239*r);
        double correction=(.1734-.000393*t)*s(a)+.0021*s(2*a)-.4068*s(b)
                +.0161*s(2*b)-.0004*s(3*b)+.0104*s(f)-.0051*s(a+b)
                -.0074*s(a-b)+.0004*s(f+a)-.0004*s(f-a)-.0006*s(f+b)
                +.001*s(f-b)+.0005*s(a+2*b);
        return (int)floor(mean+correction-(.000265+.000262*t+.000265*q)+.5+7./24);
    }
    private static int sector(int j){
        double t=(j-2451545.5-7./24)/36525,q=t*t;
        double a=357.52910+35999.05030*t-.0001559*q-.00000048*q*t;
        double l=280.46645+36000.76983*t+.0003032*q
                +(1.9146-.004817*t-.000014*q)*s(a)+(.019993-.000101*t)*s(2*a)+.00029*s(3*a);
        return (int)floor((l%360+360)%360/30);
    }
    private static int winter(int y){
        int k=(int)floor((solar(31,12,y)-2415021)/29.530588853);
        return sector(moon(k))>=9?k-1:k;
    }
    private static final TreeMap<Integer,Date> starts=new TreeMap<>();
    static {
        for(int y=1897;y<=2102;y++){
            int first=winter(y),end=winter(y+1),month=11;
            boolean extra=end-first==13;
            for(int k=first;k<end;k++){
                int j=moon(k);
                boolean leap=extra && k>first && sector(j)==sector(moon(k+1));
                if(leap) extra=false;
                else if(k>first) month++;
                starts.put(j,new Date(1,(month-1)%12+1,y+(month-1)/12,leap));
            }
        }
    }
    public static Date lunar(int j){
        Map.Entry<Integer,Date> e=starts.floorEntry(j);
        Date a=e.getValue();
        return new Date(j-e.getKey()+1,a.m,a.y,a.leap);
    }
    public static int start(int m,int y,boolean leap){
        for(Map.Entry<Integer,Date> e:starts.tailMap(solar(1,1,y)).entrySet()){
            Date a=e.getValue();
            if(a.y>y)break;
            if(a.y==y && a.m==m && a.leap==leap)return e.getKey();
        }
        return -1;
    }
    public static int days(int start){return starts.higherKey(start)-start;}
    public static final int MIN=solar(1,1,1900), MAX=solar(31,12,2100);

    public static final class Month {
        public final Date date;
        public final int first,last;
        public final boolean moon;
        public Month(int j,boolean moon){
            this.moon=moon;
            date=moon?lunar(j):gregorian(j);
            first=j-date.d+1;
            last=moon?first+days(first)-1:solar(1,date.m+1,date.y)-1;
        }
        public int select(int day){
            return Math.max(MIN,Math.min(MAX,Math.min(last,first+day-1)));
        }
        public int adjacent(int by){
            int j=by<0?first-1:last+1;
            if(j<MIN || j>MAX)return -1;
            return new Month(j,moon).select(date.d);
        }
        public static List<Month> year(int y,boolean moon){
            List<Month> list=new ArrayList<>();
            int j=Math.max(MIN,moon?start(1,y,false):solar(1,1,y));
            while(j<=MAX){
                Month month=new Month(j,moon);
                if(month.date.y!=y)break;
                list.add(month);
                j=month.last+1;
            }
            return list;
        }
        public int inYear(int year){
            int target=-1;
            for(Month m:year(year,moon)){
                if(target<0 || m.date.m==date.m)target=m.select(date.d);
                if(m.date.m==date.m && m.date.leap==date.leap)break;
            }
            return target;
        }
    }
}
