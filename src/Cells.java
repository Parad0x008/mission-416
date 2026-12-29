package app.mission.grid416;
import android.content.*;
import android.widget.*;
import android.view.View;
public class Cells extends RemoteViewsService {
    static RemoteViews tile(Context c,int n,java.util.Set<String> marks){
        boolean done=marks.contains(""+n);
        RemoteViews r=new RemoteViews(c.getPackageName(),R.layout.cell);
        r.setTextViewText(R.id.number,""+n);
        r.setInt(R.id.number,"setBackgroundResource",done?R.drawable.done:R.drawable.plain);
        r.setViewVisibility(R.id.cross,done?View.VISIBLE:View.GONE);
        r.setContentDescription(R.id.tile,Progress.label(n,done));
        r.setOnClickFillInIntent(R.id.tile,new Intent().putExtra("number",n));
        return r;
    }
    public RemoteViewsFactory onGetViewFactory(Intent intent){
        return new RemoteViewsFactory(){
            public void onCreate(){}
            public void onDestroy(){}
            public void onDataSetChanged(){}
            public int getCount(){return Progress.order.length;}
            public int getViewTypeCount(){return 1;}
            public long getItemId(int p){return Progress.order[p];}
            public boolean hasStableIds(){return true;}
            public RemoteViews getLoadingView(){return null;}
            public RemoteViews getViewAt(int p){
                if(p<0||p>=getCount())return null;
                int n=Progress.order[p];
                return tile(Cells.this,n,Progress.read(Cells.this));
            }
        };
    }
}

