package vn.lichdatviet;

import android.speech.tts.*;
import android.widget.*;
import android.graphics.drawable.Drawable;
import java.util.Set;

final class VoiceControls {
    private final MainActivity a;
    private TextToSpeech speech;
    private boolean ready,available,closed,playing;
    private String pending;
    private int generation;
    private Button speaker;
    VoiceControls(MainActivity activity){a=activity;}
    void attach(LinearLayout parent){
        speaker=a.button(parent,"Đọc lịch",R.drawable.speaker,false,v->{
            if(playing){stop();return;}
            mark(true);
            String text=CalendarQuestions.read(a.day,a.moon,a.mode);
            localRead(text);
        });
        mark(false);
    }
    private void mark(boolean active){
        playing=active;
        if(speaker==null)return;
        speaker.setContentDescription(active?"Dừng đọc lịch":"Đọc lịch");
        Drawable icon=a.getDrawable(R.drawable.speaker).mutate();
        icon.setTint(active?(a.theme==2?0xff80ffcf:a.lunarColors()?0xff006751:0xffa52016):a.ink);
        int side=a.dp(30);
        icon.setBounds(0,0,side,side);
        speaker.setCompoundDrawables(icon,null,null,null);
        speaker.setCompoundDrawablePadding(a.dp(5));
        speaker.setSelected(active);
    }
    private boolean offlineVietnamese(Voice voice){
        return voice!=null && "vi".equals(voice.getLocale().getLanguage())
            && !voice.isNetworkConnectionRequired()
            && !voice.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED);
    }
    private boolean chooseVoice(){
        if(offlineVietnamese(speech.getVoice()))return true;
        Set<Voice> installed=speech.getVoices();
        if(installed!=null)for(Voice voice:installed){
            if(offlineVietnamese(voice) && speech.setVoice(voice)==TextToSpeech.SUCCESS
                    && offlineVietnamese(speech.getVoice()))return true;
        }
        return false;
    }
    private void localRead(String text){
        pending=text;
        if(speech==null){
            speech=new TextToSpeech(a,status->a.handler.post(()->{
                if(closed)return;
                ready=true;
                available=status==TextToSpeech.SUCCESS && chooseVoice();
                speech.setOnUtteranceProgressListener(new UtteranceProgressListener(){
                    public void onStart(String id){}
                    public void onDone(String id){end(id,false);}
                    public void onError(String id){end(id,true);}
                });
                play();
            }));
        }else play();
    }
    private void end(String id,boolean error){
        a.handler.post(()->{
            if(closed||speech==null||!id.equals(String.valueOf(generation)))return;
            mark(false);
            if(error){
                Toast.makeText(a,available?"Không phát được giọng đọc":"Hãy cài giọng tiếng Việt ngoại tuyến trong cài đặt Android",Toast.LENGTH_LONG).show();
                speech.shutdown();speech=null;ready=false;available=false;
            }
        });
    }
    private void play(){
        if(!ready||pending==null)return;
        String message=pending;pending=null;
        String id=String.valueOf(++generation);
        if(available){
            int rate=a.prefs.getInt("speechRate",1);
            speech.setSpeechRate(rate==0?.8f:rate==2?1.15f:1f);
        }
        if(!available || !offlineVietnamese(speech.getVoice()) || speech.speak(message,TextToSpeech.QUEUE_FLUSH,null,id)==TextToSpeech.ERROR)end(id,true);
    }
    void stop(){generation++;pending=null;if(speech!=null)speech.stop();mark(false);}
    void close(){closed=true;stop();if(speech!=null)speech.shutdown();}
}
