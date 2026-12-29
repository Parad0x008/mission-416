package app.mission.grid416;
import android.app.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import android.content.*;
import java.util.*;
import java.io.*;

public class Main extends Activity implements SharedPreferences.OnSharedPreferenceChangeListener {
    
    GridView grid;
    BaseAdapter adapter=new BaseAdapter(){
        public int getCount(){return board.values.length;}
        public Integer getItem(int p){return board.values[p];}
        public long getItemId(int p){return p;}
        public View getView(int p,View v,ViewGroup parent){
            if(v==null)v=getLayoutInflater().inflate(R.layout.cell,parent,false);
            int n=getItem(p);
            boolean done=board.done(p);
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
        board=new Board(this,b==null?getIntent().getStringExtra("board"):b.getString("board"));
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
        header.addOnLayoutChangeListener((view,l,t,r,bottom,ol,ot,or,ob)->{
            android.util.DisplayMetrics dm=getResources().getDisplayMetrics();
            findViewById(R.id.remaining).setVisibility(r-l<280*dm.scaledDensity?View.GONE:View.VISIBLE);
        });
        header.setOnClickListener(v->menu());
        grid=findViewById(R.id.grid);
        update();
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((a,v,p,id)->board.toggle(this,p));
        Progress.prefs(this).registerOnSharedPreferenceChangeListener(this);
    }
    public void onDestroy(){
        Progress.prefs(this).unregisterOnSharedPreferenceChangeListener(this);
        super.onDestroy();
    }
    Board board;
    float downX,downY;
    boolean swiping;
    public boolean dispatchTouchEvent(MotionEvent e){
        float dx=e.getX()-downX,dy=e.getY()-downY;
        int action=e.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){
            downX=e.getX();downY=e.getY();swiping=false;
        }else if(action==MotionEvent.ACTION_MOVE && !swiping && Math.abs(dx)>2*Math.abs(dy)
                && Math.abs(dx)>ViewConfiguration.get(this).getScaledTouchSlop()*2){
            swiping=true;
            MotionEvent cancel=MotionEvent.obtain(e);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            super.dispatchTouchEvent(cancel);
            cancel.recycle();
        }
        if(swiping){
            if(action==MotionEvent.ACTION_UP && Math.abs(dx)>48*getResources().getDisplayMetrics().density){
                List<String> ids=Board.ids(this);
                int next=ids.indexOf(board.id)+(dx<0?1:-1);
                if(next>=0 && next<ids.size())select(ids.get(next));
            }
            return true;
        }
        return super.dispatchTouchEvent(e);
    }
    void select(String id){
        board=new Board(this,id);
        update();
        grid.setSelection(0);
        toast(board.name);
    }
    public void onSaveInstanceState(Bundle state){
        state.putString("board",board.id);
        super.onSaveInstanceState(state);
    }
    public void onSharedPreferenceChanged(SharedPreferences p,String key){
        if(board.key.equals(key))update();
    }
    void update(){
        board=new Board(this,board.id);
        ((TextView)findViewById(R.id.title)).setText(board.name+"  ⋮");
        ((TextView)findViewById(R.id.sum)).setText(board.amount());
        ((TextView)findViewById(R.id.count)).setText(board.count());
        ((TextView)findViewById(R.id.balance)).setText(board.balance());
        ((TextView)findViewById(R.id.left)).setText(board.left());
        adapter.notifyDataSetChanged();
    }
    void toast(String text){Toast.makeText(this,text,Toast.LENGTH_SHORT).show();}
    void menu(){
        new AlertDialog.Builder(this).setTitle(board.name)
        .setItems(new String[]{"Switch grid","Create grid","A4 PDF with progress","Blank A4 PDF","Save backup","Restore backup","Reset this grid"},(d,i)->{
            if(i==0){
                List<String> ids=Board.ids(this);
                String[] names=new String[ids.size()];
                for(int j=0;j<ids.size();j++)names[j]=new Board(this,ids.get(j)).name;
                new AlertDialog.Builder(this).setTitle("Switch grid").setItems(names,(dialog,j)->select(ids.get(j))).show();
            }else if(i==1)create();
            else if(i==6)confirm(new HashSet<>());
            else startActivityForResult(new Intent(i==5?Intent.ACTION_OPEN_DOCUMENT:Intent.ACTION_CREATE_DOCUMENT)
                .setType(i<4?"application/pdf":"text/plain").addCategory(Intent.CATEGORY_OPENABLE)
                .putExtra(Intent.EXTRA_TITLE,"Mission416-"+board.id+(i==2?"-progress.pdf":i==3?"-blank.pdf":".txt")),i);
        }).show();
    }
    void create(){
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(20*getResources().getDisplayMetrics().density);
        box.setPadding(pad,0,pad,0);
        EditText name=new EditText(this),input=new EditText(this);
        name.setHint("Grid name");name.setSingleLine();
        Spinner mode=new Spinner(this);
        mode.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
            new String[]{"Shuffled range","Ascending range","Paste numbers in order"}));
        input.setHint("1-100");input.setMaxLines(5);
        mode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?> a){}
            public void onItemSelected(AdapterView<?> a,View v,int i,long id){
                input.setHint(i==2?"10, 20, 10, 50":"1-100");
            }
        });
        TextView help=new TextView(this);
        help.setText("Up to 416 cells. Use numbers from 1 to 9,999. Separate pasted values with spaces, commas or new lines.");
        box.addView(name);box.addView(mode);box.addView(input);box.addView(help);
        ScrollView scroll=new ScrollView(this);scroll.addView(box);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Create grid").setView(scroll)
            .setNegativeButton("Cancel",null).setPositiveButton("Create",null).show();
        dialog.getButton(-1).setOnClickListener(v->{
            String title=name.getText().toString().trim();
            if(title.isEmpty()||title.length()>24){name.setError("Use 1 to 24 characters");return;}
            for(String id:Board.ids(this))if(new Board(this,id).name.equalsIgnoreCase(title)){
                name.setError("Choose another name");return;
            }
            int choice=mode.getSelectedItemPosition();
            String raw=input.getText().toString().trim();
            int[] a;
            try{
                if(choice==2)a=Board.parse(raw);
                else{
                    String[] ends=raw.split("\\s*[-–]\\s*",-1);
                    if(ends.length!=2)throw new IllegalArgumentException();
                    int lo=Integer.parseInt(ends[0]),hi=Integer.parseInt(ends[1]);
                    if(lo<1||hi>9999||hi<lo||hi-lo>=416)throw new IllegalArgumentException();
                    a=new int[hi-lo+1];
                    Random random=new Random();
                    for(int i=0;i<a.length;i++){
                        int j=choice==0?random.nextInt(i+1):i;
                        a[i]=a[j];a[j]=lo+i;
                    }
                }
            }catch(IllegalArgumentException ex){input.setError("Check the format and limits");return;}
            select(Board.create(this,title,a));
            dialog.dismiss();
        });
    }
    void confirm(Set<String> s){
        new AlertDialog.Builder(this).setTitle("Replace progress on "+board.name+"?")
        .setMessage("This will leave "+s.size()+" completed numbers.").setNegativeButton("Cancel",null)
        .setPositiveButton("Replace",(d,i)->board.save(this,s)).show();
    }
    protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(result!=RESULT_OK||data==null)return;
        try{
            if(code==2||code==3){
                Set<Integer> crossed=new HashSet<>();
                if(code==2)for(int i=0;i<board.values.length;i++)if(board.done(i))crossed.add(i);
                try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
                    Sheet.write(out,board.name,board.values,crossed);
                }
                toast("A4 PDF saved");
            }else if(code==4){
                String prefix=board.id.equals("original")?"Mission416":"MissionGrid\n"+Board.csv(board.values);
                try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
                    out.write((prefix+"\n"+String.join("\n",board.marks)).getBytes("UTF-8"));
                }
                toast("Backup saved");
            }else if(code==5){
                try(BufferedReader in=new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(data.getData())))){
                    String format=in.readLine();
                    boolean custom="MissionGrid".equals(format);
                    if(!custom&&!"Mission416".equals(format))throw new IOException();
                    int[] values=custom?Board.parse(in.readLine()):Progress.order;
                    Set<String> s=new HashSet<>();
                    String line;
                    while((line=in.readLine())!=null){
                        int n=Integer.parseInt(line);
                        if(n<(custom?0:1)||n>=(custom?values.length:417)||!s.add(""+n))throw new IOException();
                    }
                    if(!custom){select("original");confirm(s);}
                    else if(!board.id.equals("original")&&Arrays.equals(values,board.values))confirm(s);
                    else new AlertDialog.Builder(this).setTitle("Restore as a new grid?")
                        .setNegativeButton("Cancel",null).setPositiveButton("Create",(d,i)->{
                            select(Board.create(this,"Restored "+System.currentTimeMillis(),values));
                            board.save(this,s);
                        }).show();
                }
            }
        }catch(Exception e){toast("Could not read or save the file");}
    }
}

