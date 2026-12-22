package vn.lichdatviet;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.text.Layout;
import android.text.TextPaint;
import android.util.TypedValue;
import android.graphics.drawable.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.view.*;
import android.widget.*;

public abstract class BaseActivity extends Activity {
    SharedPreferences prefs;
    LinearLayout body;
    int ink,paper,tint,size,theme;
    Typeface face;
    boolean narrow;
    static final int[] sizes={20,26,32};
    static final String[] palettes={"Kem · Xanh và đỏ son","Nền trắng","Nền tối · Chữ vàng"};

    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("calendar",MODE_PRIVATE);
        setContentView(R.layout.screen);
        body=findViewById(R.id.body);
        style();
    }
    boolean lunarColors(){return getIntent().getBooleanExtra("moon",false);}
    void style(){
        theme=prefs.getInt("theme",0);
        paper=new int[]{0xfffff8e9,Color.WHITE,Color.BLACK}[theme];
        ink=new int[]{0xff103e35,Color.BLACK,0xffffdf58}[theme];
        tint=new int[]{0xffe1eadb,0xffeeeeee,0xff24200c}[theme];
        if(lunarColors()){
            paper=new int[]{0xfffff5ed,0xfffffafa,0xff130509}[theme];
            ink=new int[]{0xff771d23,0xff480c1c,0xffffdfa1}[theme];
            tint=new int[]{0xfff7dfd0,0xfff9e9ec,0xff37131d}[theme];
        }
        size=sizes[prefs.getInt("size",0)];
        face=prefs.getBoolean("serif",false)?Typeface.SERIF:Typeface.SANS_SERIF;
        int width=getResources().getConfiguration().screenWidthDp;
        narrow=width<16*size*getResources().getConfiguration().fontScale;
        getWindow().setStatusBarColor(ink);
        getWindow().setNavigationBarColor(paper);
        getWindow().getDecorView().setSystemUiVisibility(theme==2?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR:
                (Build.VERSION.SDK_INT>=26?View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0));
        findViewById(R.id.scroll).setBackgroundColor(paper);
        int pad=dp(Math.max(width<365?8:14,(width-540)/2));
        body.setPadding(pad,dp(4),pad,dp(24));
        ScrollView scroll=findViewById(R.id.scroll);
        int previousY=scroll.getScrollY();
        body.setMinimumHeight(previousY+scroll.getHeight());
        body.removeAllViews();
        if(previousY>0)scroll.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener(){
            public boolean onPreDraw(){
                scroll.getViewTreeObserver().removeOnPreDrawListener(this);
                scroll.scrollTo(0,previousY);
                return true;
            }
        });
    }
    int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    // Fit only compact controls, using the actual measured slot, Android font and icon widths.
    // Long body text and the selected date keep the user's chosen text size.
    static void fitText(TextView view,int widthSpec,float preferred,CharSequence sample){
        if(preferred<=0 || View.MeasureSpec.getMode(widthSpec)==View.MeasureSpec.UNSPECIFIED)return;
        int width=View.MeasureSpec.getSize(widthSpec)-view.getCompoundPaddingLeft()-view.getCompoundPaddingRight();
        if(width<=0)return; // A weighted child can receive a zero-width first pass.
        TextPaint probe=new TextPaint(view.getPaint());
        probe.setTextSize(preferred);
        CharSequence text=view.getText();
        float desired=Layout.getDesiredWidth(text,probe);
        if(sample!=null)desired=Math.max(desired,Layout.getDesiredWidth(sample,probe));
        float px=preferred;
        if(desired>width*.95f){
            px=Math.max(1f,(float)Math.floor(preferred*width*.95f/desired));
            probe.setTextSize(px);
            while(px>1 && Layout.getDesiredWidth(text,probe)>width-1)probe.setTextSize(--px);
        }
        if(view.getTextSize()!=px)view.setTextSize(TypedValue.COMPLEX_UNIT_PX,px);
    }
    final class FitButton extends Button {
        float preferred;
        CharSequence sample;
        FitButton(){super(BaseActivity.this);setLetterSpacing(0);setStateListAnimator(null);}
        void fit(float maxDp,CharSequence widest){
            preferred=Math.min(getTextSize(),dp(maxDp));
            sample=widest;
            setMinWidth(0);setMinimumWidth(0);
        }
        @Override protected void onMeasure(int w,int h){
            fitText(this,w,preferred,sample);
            super.onMeasure(w,h);
        }
    }
    final class FitLabel extends TextView {
        float preferred;
        CharSequence sample;
        FitLabel(){super(BaseActivity.this);}
        void fit(float maxDp,CharSequence widest){
            preferred=Math.min(getTextSize(),dp(maxDp));
            sample=widest;
            setIncludeFontPadding(true);
        }
        @Override protected void onMeasure(int w,int h){
            fitText(this,w,preferred,sample);
            super.onMeasure(w,h);
        }
    }
    GradientDrawable shape(int color,int border){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color);bg.setCornerRadius(dp(15));
        if(border!=0)bg.setStroke(dp(1.5f),border);
        return bg;
    }
    <T extends View>T add(LinearLayout parent,T child){
        boolean row=parent.getOrientation()==LinearLayout.HORIZONTAL;
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(row?0:-1,-2,row?1:0);
        if(row && parent.getChildCount()>0)p.leftMargin=dp(8);
        p.topMargin=dp(7);
        parent.addView(child,p);
        return child;
    }
    LinearLayout group(LinearLayout parent,boolean horizontal){
        LinearLayout g=new LinearLayout(this);
        g.setOrientation(horizontal?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        g.setGravity(Gravity.CENTER);
        if(horizontal)g.setBaselineAligned(false);
        return add(parent,g);
    }
    FitLabel label(LinearLayout parent,String text,int sp,boolean bold){
        FitLabel t=new FitLabel();
        t.setText(text);t.setTextColor(ink);t.setTextSize(sp);
        t.setTypeface(face,bold?Typeface.BOLD:Typeface.NORMAL);
        t.setGravity(Gravity.CENTER);t.setIncludeFontPadding(false);
        return add(parent,t);
    }
    FitButton button(LinearLayout parent,String text,int icon,boolean primary,View.OnClickListener click){
        FitButton b=new FitButton();
        b.setAllCaps(false);b.setText(text);b.setTextSize(size);
        b.setTypeface(face,Typeface.BOLD);
        int color=primary?paper:ink;
        b.setTextColor(color);b.setMinHeight(dp(64));b.setMinimumHeight(dp(64));
        b.setBackground(new RippleDrawable(ColorStateList.valueOf((color&0xffffff)|0x45000000),
                shape(primary?ink:paper,ink),null));
        b.setPadding(dp(10),dp(8),dp(10),dp(8));
        Drawable d=getDrawable(icon).mutate();d.setTint(color);
        b.setCompoundDrawablePadding(dp(5));
        if(icon==R.drawable.next)b.setCompoundDrawablesWithIntrinsicBounds(null,null,d,null);
        else b.setCompoundDrawablesWithIntrinsicBounds(d,null,null,null);
        if(parent.getOrientation()==LinearLayout.HORIZONTAL){
            b.setPadding(dp(5),dp(6),dp(5),dp(6));
            b.fit(24,null);
        }else if(!text.contains("\n"))b.fit(32,null);
        b.setOnClickListener(click);
        return add(parent,b);
    }
    void header(String title){
        button(body,"Quay lại",R.drawable.prev,false,v->finish());
        label(body,title,size+6,true);
    }
    void choose(int j){
        setResult(RESULT_OK,new Intent().putExtra("day",j));finish();
    }
}
