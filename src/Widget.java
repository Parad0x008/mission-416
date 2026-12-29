package app.mission.grid416;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.widget.*;

public class Widget extends AppWidgetProvider {
    static final String TAP="app.mission.grid416.TAP";
    public void onReceive(Context c,Intent i){
        if(TAP.equals(i.getAction())) Progress.toggle(c,i.getIntExtra("number",0));
        else if(Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())) refresh(c);
        else super.onReceive(c,i);
    }
    static void refresh(Context c){
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        render(c,m,m.getAppWidgetIds(new ComponentName(c,Widget.class)));
    }
    public void onUpdate(Context c,AppWidgetManager m,int[] ids){render(c,m,ids);}
    static void render(Context c,AppWidgetManager m,int[] ids){
        java.util.Set<String> s=Progress.read(c);
        for(int id:ids){
            RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
            v.setTextViewText(R.id.sum,Progress.sum(s));
            v.setTextViewText(R.id.count,Progress.count(s));
            v.setOnClickPendingIntent(R.id.header,PendingIntent.getActivity(c,0,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE));
            // Send the header and every cell in one launcher update on Android 12+.
            if(android.os.Build.VERSION.SDK_INT>=31){
                RemoteViews.RemoteCollectionItems.Builder items=new RemoteViews.RemoteCollectionItems.Builder()
                    .setHasStableIds(true).setViewTypeCount(1);
                for(int n:Progress.order) items.addItem(n,Cells.tile(c,n,s));
                v.setRemoteAdapter(R.id.grid,items.build());
            }else{
                v.setRemoteAdapter(R.id.grid,new Intent(c,Cells.class).setData(Uri.parse("mission://grid/"+id)));
            }
            v.setPendingIntentTemplate(R.id.grid,PendingIntent.getBroadcast(c,id,new Intent(c,Widget.class).setAction(TAP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_MUTABLE));
            m.updateAppWidget(id,v);
            if(android.os.Build.VERSION.SDK_INT<31){
                m.notifyAppWidgetViewDataChanged(id,R.id.grid);
                RemoteViews header=new RemoteViews(c.getPackageName(),R.layout.widget);
                header.setTextViewText(R.id.sum,Progress.sum(s));
                header.setTextViewText(R.id.count,Progress.count(s));
                m.partiallyUpdateAppWidget(id,header);
            }
        }
    }
}
