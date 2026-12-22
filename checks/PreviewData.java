import static vn.lichdatviet.LunarConverter.*;
import java.nio.file.*;
import java.util.StringJoiner;

public class PreviewData {
    public static void main(String[] args)throws Exception{
        StringJoiner dates=new StringJoiner(",");
        for(int j=MIN-40;j<=MAX+420;j++){
            Date a=lunar(j);
            if(a.d==1)dates.add("["+(j-EPOCH)+","+a.m+","+a.y+","+a.leap+"]");
        }
        Files.writeString(Path.of("LichDatViet.html"),Files.readString(Path.of("checks/preview.in")).replace("/*MONTHS*/",dates.toString()).replace("/*SCENE*/",java.util.Base64.getEncoder().encodeToString(Files.readAllBytes(Path.of("app/src/main/res/drawable-nodpi/halong.png")))));
    }
}
