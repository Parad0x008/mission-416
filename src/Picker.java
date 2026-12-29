package app.mission.grid416;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import java.util.*;

public class Picker extends Activity {
    public void onCreate(android.os.Bundle state){
        super.onCreate(state);
        setResult(RESULT_CANCELED);
        int id=getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);
        AppWidgetManager m=AppWidgetManager.getInstance(this);
        AppWidgetProviderInfo info=m.getAppWidgetInfo(id);
        if(info==null||!info.provider.equals(new ComponentName(this,CustomWidget.class))
           ||Progress.prefs(this).contains("pin"+id)){finish();return;}
        List<String> ids=Board.ids(this);
        String[] names=new String[ids.size()];
        for(int i=0;i<ids.size();i++) names[i]=new Board(this,ids.get(i)).name;
        new AlertDialog.Builder(this).setTitle("Choose a grid").setItems(names,(d,i)->{
            Progress.prefs(this).edit().putString("pin"+id,ids.get(i)).apply();
            Widget.render(this,m,new int[]{id});
            setResult(RESULT_OK,new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id));
            finish();
        }).setOnCancelListener(d->finish()).show();
    }
}
