package app.mission.grid416;
import android.app.Activity;
import android.appwidget.*;
import android.content.*;
import android.os.Bundle;
import android.widget.*;
import android.util.Log;

// Included only by the emulator workflow. This test activity is never shipped.
public class WidgetCheck extends Activity implements SharedPreferences.OnSharedPreferenceChangeListener {
    AppWidgetHostView host;
    AppWidgetManager manager;
    public void onCreate(Bundle state){
        super.onCreate(state);
        manager=AppWidgetManager.getInstance(this);
        host=new AppWidgetHostView(this);
        for(AppWidgetProviderInfo info:manager.getInstalledProviders())
            if(info.provider.equals(new ComponentName(this,Widget.class)))host.setAppWidget(42,info);
        setContentView(host);
        Board board=new Board(this,"original");
        if(!board.marks.isEmpty())throw new AssertionError("Use a clean emulator");
        long started=System.nanoTime();
        for(int i=0;i<40;i++){
            Board b=new Board(this,"original");
            b.toggle(this,i);
            if(new Board(this,"original").time(b.token(i))==0)throw new AssertionError("timestamp missing");
        }
        Log.i("MissionCheck","Mark and timestamp average (ms): "+(System.nanoTime()-started)/40000000d);
        new Board(this,"original").save(this,new java.util.HashSet<>());
        Progress.prefs(this).registerOnSharedPreferenceChangeListener(this);
        render();
    }
    void render(){
        Board b=new Board(this,"original");
        host.updateAppWidget(Widget.frame(this,manager,42,b,true));
    }
    public void onSharedPreferenceChanged(SharedPreferences p,String key){
        if(key.equals("marks"))render();
    }
    public void onDestroy(){
        Progress.prefs(this).unregisterOnSharedPreferenceChangeListener(this);
        super.onDestroy();
    }
}
