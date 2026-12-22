package vn.lichdatviet;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import android.app.AlertDialog;
import static vn.lichdatviet.LunarConverter.*;

public class PickerActivity extends BaseActivity {
    boolean moon,leap;
    int d,m,y,start,count;
    TextView[] value=new TextView[3];
    TextView preview;
    Button extra;
    final String[] names={"Ngày","Tháng","Năm"};
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        moon=getIntent().getBooleanExtra("moon",false);
        int j=getIntent().getIntExtra("day",today());
        if(state!=null)j=state.getInt("day");
        Date a=moon?lunar(j):gregorian(j);
        d=a.d;m=a.m;y=a.y;leap=a.leap;
        if(y<1900){y=1900;d=m=1;leap=false;}
        header(moon?"Chọn ngày âm":"Chọn ngày dương");
        LinearLayout row=group(body,!narrow);
        for(int i=0;i<3;i++)wheel(row,i);
        if(moon)extra=button(body,"Tháng nhuận",R.drawable.swap,false,v->{leap=!leap;update();});
        preview=label(body,"",size,false);
        button(body,"Xác nhận",R.drawable.check,true,v->{
            int selected=start+d-1;
            if(selected>=MIN && selected<=MAX)choose(selected);
            else Toast.makeText(this,"Ngày dương nằm ngoài 1900–2100",Toast.LENGTH_LONG).show();
        });
        update();
    }
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);out.putInt("day",start+d-1);
    }
    void wheel(LinearLayout row,int i){
        LinearLayout col=group(row,false);
        label(col,names[i],size,true);
        LinearLayout controls=narrow?group(col,true):col;
        Button up=button(controls,"Tăng",R.drawable.plus,false,v->step(i,1));
        up.setCompoundDrawables(null,null,null,null);
        up.setContentDescription("Tăng "+names[i]);
        FitLabel field=label(controls,"",size,true);
        value[i]=field;
        field.fit(28,i==2?"2088":"88");
        field.setBackground(shape(tint,0));field.setMinHeight(dp(72));
        field.setOnClickListener(v->input(i));
        field.setOnTouchListener(new View.OnTouchListener(){
            float last;boolean moved;
            public boolean onTouch(View view,MotionEvent e){
                if(e.getAction()==MotionEvent.ACTION_DOWN){
                    view.getParent().requestDisallowInterceptTouchEvent(true);
                    last=e.getY();moved=false;
                }else if(e.getAction()==MotionEvent.ACTION_MOVE){
                    float delta=last-e.getY();
                    if(Math.abs(delta)>dp(28)){step(i,delta>0?1:-1);last=e.getY();moved=true;}
                }else if(e.getAction()==MotionEvent.ACTION_UP && !moved)view.performClick();
                return true;
            }
        });
        Button down=button(controls,"Giảm",R.drawable.minus,false,v->step(i,-1));
        down.setCompoundDrawables(null,null,null,null);
        down.setContentDescription("Giảm "+names[i]);
    }
    void input(int i){
        EditText edit=new EditText(this);
        edit.setInputType(InputType.TYPE_CLASS_NUMBER);edit.setTextSize(size);
        edit.setText(value[i].getText());edit.selectAll();
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Nhập "+names[i]).setView(edit)
                .setNegativeButton("Hủy",null).setPositiveButton("Chọn",null).show();
        dialog.getButton(-1).setOnClickListener(v->{
            int n=0;
            try{n=Integer.parseInt(edit.getText().toString());}catch(NumberFormatException ignored){}
            int low=i==2?1900:1,high=i==2?2100:i==1?12:count;
            if(n<low||n>high){edit.setError("Nhập từ "+low+" đến "+high);return;}
            if(i==0)d=n;else if(i==1)m=n;else y=n;
            update();dialog.dismiss();
        });
    }
    void step(int i,int by){
        if(i==0)d=(d-1+by+count)%count+1;
        if(i==1)m=(m-1+by+12)%12+1;
        if(i==2)y=Math.max(1900,Math.min(2100,y+by));
        update();
    }
    void update(){
        if(moon){
            boolean possible=start(m,y,true)>0;
            leap=leap && possible;
            extra.setVisibility(possible?View.VISIBLE:View.GONE);
            extra.setText(leap?"Tháng nhuận · Bật":"Tháng nhuận · Tắt");
            start=start(m,y,leap);count=days(start);
        }else{
            start=solar(1,m,y);count=solar(1,m+1,y)-start;
        }
        d=Math.min(d,count);
        int[] values={d,m,y};
        for(int i=0;i<3;i++){
            value[i].setText(""+values[i]);
            value[i].setContentDescription(names[i]+" "+values[i]+", chạm để nhập");
        }
        int j=start+d-1;
        preview.setText(moon?"Dương lịch "+gregorian(j):"Âm lịch "+lunar(j));
    }
}
