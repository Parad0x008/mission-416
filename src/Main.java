package app.mission.grid416;
import android.app.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import android.content.*;
import java.util.*;
import java.io.*;

public class Main extends Activity implements SharedPreferences.OnSharedPreferenceChangeListener {
    Set<String> marks;
    GridView grid;
    BaseAdapter adapter=new BaseAdapter(){
        public int getCount(){return Progress.order.length;}
        public Integer getItem(int p){return Progress.order[p];}
        public long getItemId(int p){return getItem(p);}
        public View getView(int p,View v,ViewGroup parent){
            if(v==null)v=getLayoutInflater().inflate(R.layout.cell,parent,false);
            int n=getItem(p);
            boolean done=marks.contains(""+n);
            TextView t=v.findViewById(R.id.number);
            t.setText(""+n);
            t.setBackgroundResource(done?R.drawable.done:R.drawable.plain);
            v.findViewById(R.id.cross).setVisibility(done?View.VISIBLE:View.GONE);
            v.setContentDescription(Progress.label(n,done));
            return v;
        }
    };
    public void onCreate(Bundle b){
        super.onCreate(b);
        if((getResources().getConfiguration().uiMode&48)==32)setTheme(android.R.style.Theme_Material_NoActionBar);
        setContentView(R.layout.widget);
        View root=findViewById(R.id.header).getRootView();
        View panel=(View)findViewById(R.id.header).getParent();
        panel.setBackgroundColor(getColor(R.color.panel));
        if(android.os.Build.VERSION.SDK_INT>=35){
            panel.setOnApplyWindowInsetsListener((v,i)->{
                android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                int d=(int)(10*getResources().getDisplayMetrics().density);
                v.setPadding(d+a.left,d+a.top,d+a.right,d+a.bottom);
                return i;
            });
        }
        LinearLayout header=findViewById(R.id.header);
        ((TextView)header.getChildAt(0)).setText("MISSION 416    •    MENU  ⋮");
        header.setOnClickListener(v->menu());
        grid=findViewById(R.id.grid);
        update();
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((a,v,p,id)->Progress.toggle(this,(int)id));
        Progress.prefs(this).registerOnSharedPreferenceChangeListener(this);
    }
    public void onDestroy(){
        Progress.prefs(this).unregisterOnSharedPreferenceChangeListener(this);
        super.onDestroy();
    }
    public void onSharedPreferenceChanged(SharedPreferences p,String key){update();}
    void update(){
        marks=Progress.read(this);
        ((TextView)findViewById(R.id.sum)).setText(Progress.sum(marks));
        ((TextView)findViewById(R.id.count)).setText(Progress.count(marks));
        adapter.notifyDataSetChanged();
    }
    void menu(){
        int left=86736;
        for(String n:marks)left-=Integer.parseInt(n);
        new AlertDialog.Builder(this).setTitle(String.format(Locale.US,"%d left  ·  %,d remaining",416-marks.size(),left))
        .setItems(new String[]{"Save backup","Restore backup","Reset mission"},(d,i)->{
            if(i==2)confirm(new HashSet<>());
            else startActivityForResult(new Intent(i==0?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT)
                .setType("text/plain").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"Mission416.txt"),i);
        }).show();
    }
    void confirm(Set<String> s){
        new AlertDialog.Builder(this).setTitle("Replace current progress?")
        .setMessage("This will leave "+s.size()+" completed numbers.").setNegativeButton("Cancel",null)
        .setPositiveButton("Replace",(d,i)->{
            Progress.prefs(this).edit().putStringSet(Progress.KEY,s).apply();
            Widget.refresh(this);
        }).show();
    }
    protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(result!=RESULT_OK||data==null)return;
        try{
            if(code==0){
                try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
                    out.write(("Mission416\n"+String.join("\n",marks)).getBytes("UTF-8"));
                }
                Toast.makeText(this,"Backup saved",Toast.LENGTH_SHORT).show();
            }else{
                try(BufferedReader in=new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(data.getData())))){
                    if(!"Mission416".equals(in.readLine()))throw new IOException();
                    Set<String> s=new HashSet<>();
                    String line;
                    while((line=in.readLine())!=null){
                        int n=Integer.parseInt(line);
                        if(n<1||n>416||!s.add(""+n))throw new IOException();
                    }
                    confirm(s);
                }
            }
        }catch(Exception e){Toast.makeText(this,"Could not save or read backup",Toast.LENGTH_LONG).show();}
    }
}
