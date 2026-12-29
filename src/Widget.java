package app.mission.grid416;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.widget.*;

public class Widget extends AppWidgetProvider {
    static final String TAP="app.mission.grid416.TAP";
    public void onReceive(Context c,Intent i){
        if(TAP.equals(i.getAction())){
            Board b=new Board(c,i.getStringExtra("board"));
            if(b.id.equals(i.getStringExtra("board")))b.toggle(c,i.getIntExtra("pos",-1));
        }
        else if(Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())) refresh(c,null);
        else super.onReceive(c,i);
    }
    public void onDeleted(Context c,int[] ids){
        for(int id:ids) Progress.prefs(c).edit().remove("pin"+id).apply();
    }
    public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,android.os.Bundle options){
        render(c,m,new int[]{id});
    }
    static void refresh(Context c,String board){
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        for(Class<?> type:new Class<?>[]{Widget.class,CustomWidget.class})
            for(int id:m.getAppWidgetIds(new ComponentName(c,type)))
                if(board==null || board.equals(Progress.prefs(c).getString("pin"+id,"original"))) render(c,m,new int[]{id});
    }
    public void onUpdate(Context c,AppWidgetManager m,int[] ids){render(c,m,ids);}
    static void render(Context c,AppWidgetManager m,int[] ids){

        for(int id:ids){
            Board b=new Board(c,Progress.prefs(c).getString("pin"+id,"original"));
            boolean inline=android.os.Build.VERSION.SDK_INT>=31 && b.values.length<=416;
            RemoteViews v=frame(c,m,id,b,inline);
            m.updateAppWidget(id,v);
            if(!inline){
                m.notifyAppWidgetViewDataChanged(id,R.id.grid);
                RemoteViews header=new RemoteViews(c.getPackageName(),R.layout.widget);
                header.setTextViewText(R.id.sum,b.amount());
                header.setTextViewText(R.id.count,b.count());
                header.setTextViewText(R.id.balance,b.balance());
                header.setTextViewText(R.id.left,b.left());
                m.partiallyUpdateAppWidget(id,header);
            }
        }
    }
    static RemoteViews frame(Context c,AppWidgetManager m,int id,Board b,boolean inline){
            RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
            v.setTextViewText(R.id.sum,b.amount());
            v.setTextViewText(R.id.count,b.count());
            v.setTextViewText(R.id.title,b.title()+"  ↗");
            v.setTextViewText(R.id.balance,b.balance());
            v.setTextViewText(R.id.left,b.left());
            v.setTextViewText(R.id.percent,b.percent());
            v.setProgressBar(R.id.meter,10000,(int)Math.round(10000*b.fraction()),false);
            for(int field:new int[]{R.id.title,R.id.percent,R.id.count,R.id.left})v.setTextColor(field,b.accent(c));
            int width=m.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
            v.setViewVisibility(R.id.remaining,width>0 && width<300*c.getResources().getConfiguration().fontScale?8:0);
            v.setOnClickPendingIntent(R.id.header,PendingIntent.getActivity(c,id,new Intent(c,Main.class).putExtra("board",b.id),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
            // Send the header and every cell in one launcher update on Android 12+.

            if(inline){
                RemoteViews.RemoteCollectionItems.Builder items=new RemoteViews.RemoteCollectionItems.Builder()
                    .setHasStableIds(true).setViewTypeCount(1);
                for(int p=0;p<b.values.length;p++) items.addItem(p,Cells.tile(c,p,b));
                v.setRemoteAdapter(R.id.grid,items.build());
            }else{
                v.setRemoteAdapter(R.id.grid,new Intent(c,Cells.class).putExtra("board",b.id).setData(Uri.parse("mission://grid/"+id+"/"+b.id)));
            }
            v.setPendingIntentTemplate(R.id.grid,PendingIntent.getBroadcast(c,id,new Intent(c,Widget.class).setAction(TAP).putExtra("board",b.id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_MUTABLE));
            return v;
    }
}
