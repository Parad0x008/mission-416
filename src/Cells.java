package app.mission.grid416;
import android.content.*;
import android.widget.*;
import android.view.View;
public class Cells extends RemoteViewsService {
    static RemoteViews tile(Context c,int pos,Board b){
        int n=b.values.at(pos);
        boolean done=b.done(pos);
        RemoteViews r=new RemoteViews(c.getPackageName(),R.layout.cell);
        r.setTextViewText(R.id.number,""+n);
        r.setInt(R.id.number,"setBackgroundResource",done?R.drawable.done:R.drawable.plain);
        r.setViewVisibility(R.id.cross,done?View.VISIBLE:View.GONE);
        r.setContentDescription(R.id.tile,Progress.label(n,done));
        r.setOnClickFillInIntent(R.id.tile,new Intent().putExtra("pos",pos));
        return r;
    }
    public RemoteViewsFactory onGetViewFactory(Intent intent){
        return new RemoteViewsFactory(){
            Board b=new Board(Cells.this,intent.getStringExtra("board"));
            public void onCreate(){}
            public void onDestroy(){}
            public void onDataSetChanged(){b=new Board(Cells.this,b.id);}
            public int getCount(){return b.values.length;}
            public int getViewTypeCount(){return 1;}
            public long getItemId(int p){return p;}
            public boolean hasStableIds(){return true;}
            public RemoteViews getLoadingView(){return null;}
            public RemoteViews getViewAt(int p){
                if(p<0||p>=getCount())return null;
                
                return tile(Cells.this,p,b);
            }
        };
    }
}



