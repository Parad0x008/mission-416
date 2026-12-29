package app.mission.grid416;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.time.*;
import java.util.function.*;

final class Tools {
    final Main a;
    final SharedPreferences prefs;
    final LinearLayout bar;
    int filter,focus=-1,match;
    List<Integer> hits;
    Set<Integer> bulk;
    int dp(int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    int width(){return a.board.density==0?40:a.board.density==2?72:a.board.labels!=null?88:48;}
    Tools(Main activity){
        a=activity;prefs=Progress.prefs(a);
        bar=new LinearLayout(a);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout panel=(LinearLayout)a.grid.getParent();
        panel.addView(bar,panel.indexOfChild(a.grid));
        a.findViewById(R.id.progressRow).setOnClickListener(v->Stats.show(a,false));
    }
    void remember(){
        if(filter!=0||a.grid.getChildCount()==0)return;
        prefs.edit().putInt(a.board.id+".scroll",a.grid.getFirstVisiblePosition())
            .putInt(a.board.id+".offset",a.grid.getChildAt(0).getTop()).apply();
    }
    void restoreScroll(){
        a.grid.setSelectionFromTop(Math.min(a.board.values.length-1,prefs.getInt(a.board.id+".scroll",0)),prefs.getInt(a.board.id+".offset",0));
    }
    void clear(){filter=0;focus=-1;hits=null;bulk=null;}
    void button(String label,Runnable act){
        TextView t=new TextView(a);t.setText(label);t.setTextColor(a.board.accent(a));
        t.setGravity(Gravity.CENTER);t.setTextSize(14);t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setOnClickListener(v->act.run());bar.addView(t,new LinearLayout.LayoutParams(0,dp(44),1));
    }
    void render(){
        Board b=a.board;
        ProgressBar meter=a.findViewById(R.id.meter);
        meter.setProgressTintList(android.content.res.ColorStateList.valueOf(b.accent(a)));
        meter.setProgress((int)Math.round(b.fraction()*10000),true);
        ((TextView)a.findViewById(R.id.percent)).setText(b.percent());
        for(int i:new int[]{R.id.title,R.id.percent,R.id.count,R.id.left})((TextView)a.findViewById(i)).setTextColor(b.accent(a));
        a.grid.setColumnWidth(dp(width()));
        bar.removeAllViews();
        if(bulk!=null){
            button("Mark "+bulk.size(),()->commit(true));button("Clear marks",()->commit(false));button("Cancel",()->{bulk=null;a.update();});
        }else if(hits!=null){
            button("‹ Prev",()->jump(match-1));button((match+1)+" / "+hits.size(),this::search);
            button("Next ›",()->jump(match+1));button("Close",()->{hits=null;focus=-1;a.update();});
        }else if(filter!=0){
            button(Positions.names[filter]+" · "+a.view.size(),this::filters);
            button("Show all",()->{filter=0;a.update();restoreScroll();});
        }
    }
    boolean blocked(){if(!a.board.locked)return false;a.toast("Grid locked · Settings to unlock");return true;}
    void tap(View v,int pos){
        if(blocked())return;
        if(bulk!=null){if(!bulk.add(pos))bulk.remove(pos);render();a.adapter.notifyDataSetChanged();return;}
        Board b=a.board;
        if(prefs.getBoolean("haptic",true))v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        boolean cross=!b.done(pos);
        b.toggle(a,pos);
        if(cross&&filter==0){
            View x=v.findViewById(R.id.cross);
            x.setScaleX(.4f);x.setScaleY(.4f);
            x.animate().scaleX(1).scaleY(1).setDuration(170).start();
        }
        celebrate(b);
    }
    void celebrate(Board old){
        int step=(int)(a.board.fraction()*4);
        if(step>(int)(old.fraction()*4)){
            View v=a.findViewById(R.id.percent);
            v.setScaleX(1.35f);v.setScaleY(1.35f);
            v.animate().scaleX(1).scaleY(1).setDuration(450).start();
            a.toast(step==4?"Mission complete!":step*25+"% reached!");
        }
    }
    void commit(boolean mark){
        if(blocked())return;
        Board b=a.board;Set<String> next=new HashSet<>(b.marks);
        for(int p:bulk)if(mark)next.add(b.token(p));else next.remove(b.token(p));
        bulk=null;b.save(a,next);a.update();celebrate(b);
    }
    void list(String title,String[] items,IntConsumer action){
        new AlertDialog.Builder(a).setTitle(title).setItems(items,(d,i)->action.accept(i)).show();
    }
    void prompt(String title,String hint,String value,Consumer<String> done){
        EditText field=new EditText(a);field.setHint(hint);field.setText(value);field.setSelectAllOnFocus(true);
        field.setMaxLines(6);
        AlertDialog d=new AlertDialog.Builder(a).setTitle(title).setView(field).setPositiveButton("OK",null).setNegativeButton("Cancel",null).show();
        d.getButton(-1).setOnClickListener(v->{
            try{done.accept(field.getText().toString().trim());d.dismiss();}
            catch(IllegalArgumentException|DateTimeException error){field.setError("Check the value and try again");}
        });
    }
    void jump(int i){
        match=Math.floorMod(i,hits.size());focus=hits.get(match);filter=0;
        a.update();a.grid.setSelectionFromTop(focus,a.grid.getHeight()/3);
    }
    void search(){
        Board b=a.board;
        prompt("Find a cell",b.labels==null?"Number":"Label","",q->{
            if(q.isEmpty())throw new IllegalArgumentException();
            List<Integer> result=Positions.find(b,q);
            if(result.isEmpty()){a.toast("No matching cells");return;}
            bulk=null;hits=result;jump(0);
        });
    }
    void filters(){
        list("Show cells",Positions.names,i->{remember();clear();filter=i;a.update();if(i==0)restoreScroll();else a.grid.setSelection(0);});
    }
    void random(){
        Positions pool=new Positions(a.board,2);
        if(pool.size()==0){a.toast("All done");return;}
        clear();hits=Collections.singletonList(pool.at(new Random().nextInt(pool.size())));jump(0);
    }
    void smart(){
        if(blocked())return;
        Board b=a.board;
        if(b.hidden){a.toast("Enable sums in Settings first");return;}
        prompt("Smart Sum","Enter a positive amount","",q->{
            long goal=Long.parseLong(q.replace(",",""));
            if(goal<=0)throw new IllegalArgumentException();
            list("Find "+b.fmt(goal),Sums.modes,mode->solve(b,goal,mode));
        });
    }
    void solve(Board b,long goal,int mode){
        new Thread(()->{
            Sums result=new Sums(b,goal,mode);
            a.runOnUiThread(()->{
                if(a.isFinishing()||a.isDestroyed()||!b.id.equals(a.board.id))return;
                if(result.cells.isEmpty()){a.toast("No available combination found");return;}
                StringJoiner j=new StringJoiner(" + ");
                for(int i:result.cells.subList(0,Math.min(30,result.cells.size())))j.add(""+b.values.at(i));
                String text=j.toString()+(result.cells.size()>30?" + …":"")+"\n\n"+result.cells.size()+" cells · "+b.fmt(goal-result.sum)+" left";
                if(result.limited)text+="\nLarge search · approximate result";
                new AlertDialog.Builder(a).setTitle(b.fmt(result.sum)+" / "+b.fmt(goal)).setMessage(text)
                    .setNegativeButton("Cancel",null).setNeutralButton("Try random",(d,i)->solve(b,goal,2))
                    .setPositiveButton("Mark cells",(d,i)->{
                        if(!a.board.marks.equals(b.marks)||blocked()){a.toast("Grid changed. Try again.");return;}
                        bulk=new HashSet<>(result.cells);commit(true);
                    }).show();
            });
        }).start();
    }
    void menu(int action){
        Board b=a.board;
        switch(action){
            case 10:list("Manage grids",new String[]{"Edit grid","Duplicate without marks","Reorder grids","Archive grid","Restore archived grid","Reset marks","Delete grid"},i->{
                if((i==0||i==3||i==6)&&b.id.equals("original")){a.toast("Original grid protected");return;}
                if(i==0){if(b.labels!=null)editLabels(b);else a.action(7);}
                if(i==1)prompt("Duplicate grid","New name",b.name+" copy",name->{
                    valid(name);
                    String id=Board.create(a,name,b.values);
                    prefs.edit().putString(id+".kind",b.kind).putString(id+".labels",prefs.getString(b.id+".labels",""))
                        .putString(id+".unit",b.unit).putBoolean(id+".hide",b.hidden).putBoolean(id+".sum",b.bySum)
                        .putInt(id+".color",b.color).putInt(id+".density",b.density).apply();
                    a.select(id);
                });
                if(i==2){
                    List<String> ids=Board.ids(a);
                    list("Move "+b.name+" to position",names(ids),j->{
                        ids.remove(b.id);ids.add(j,b.id);
                        prefs.edit().putString("order",String.join(",",ids)).apply();a.toast("Swipe order updated");
                    });
                }
                if(i==3&&!blocked()){
                    prefs.edit().putBoolean(b.id+".archive",true).apply();
                    Widget.refresh(a,b.id);a.select("original");
                }
                if(i==4){
                    List<String> ids=Board.all(a);ids.removeAll(Board.ids(a));
                    if(ids.isEmpty()){a.toast("No archived grids");return;}
                    list("Restore grid",names(ids),j->{
                        String id=ids.get(j);prefs.edit().remove(id+".archive").apply();a.select(id);Widget.refresh(a,id);
                    });
                }
                if(i==5)a.action(6);
                if(i==6)a.action(8);
            });break;
            case 11:search();break;
            case 12:smart();break;
            case 13:Stats.show(a,false);break;
            case 14:list("Export & restore",new String[]{"Progress PDF","Blank PDF","CSV spreadsheet","Share progress image","Save marks (legacy)","Restore marks (legacy)","Backup all grids","Restore all grids"},i->{
                if(i==0||i==1)a.action(i+2);
                else if(i==4||i==5)a.action(i);
                else FilesIO.open(a,new int[]{0,0,20,21,0,0,22,23}[i]);
            });break;
            case 15:settings();break;
            case 16:list(b.name,new String[]{"Undo last change","Filter & sort","Random remaining cell","Bulk selection","Completion history","Grid colour",b.locked?"Unlock grid":"Lock grid"},i->{
                if(i==0&&!blocked()&&!b.undo(a))a.toast("Nothing to undo");
                if(i==1)filters();
                if(i==2)random();
                if(i==3&&!blocked()){hits=null;focus=-1;bulk=new HashSet<>();a.update();}
                if(i==4)Stats.show(a,true);
                if(i==5)colour();
                if(i==6)lock();
            });break;
        }
    }
    String[] names(List<String> ids){
        String[] result=new String[ids.size()];
        for(int i=0;i<ids.size();i++)result[i]=prefs.getString(ids.get(i),"Mission 416");
        return result;
    }
    void apply(SharedPreferences.Editor e){e.apply();a.update();Widget.refresh(a,a.board.id);}
    void colour(){
        list("Grid colour",new String[]{"Base green","Blue","Orange","Purple","Red","Monochrome"},i->apply(prefs.edit().putInt(a.board.id+".color",i)));
    }
    void lock(){bulk=null;apply(prefs.edit().putBoolean(a.board.id+".lock",!a.board.locked));}
    void settings(){
        Board b=a.board;String k=b.id+".";
        list("Settings · "+b.name,new String[]{"Colour","Progress by "+(b.bySum?"amount":"count"),"Unit or currency · "+(b.unit.isEmpty()?"None":b.unit),
            b.hidden?"Show sum":"Hide sum","Target date · "+(b.deadline.isEmpty()?"None":b.deadline),"Cell size in app",b.locked?"Unlock grid":"Lock grid",
            prefs.getBoolean("haptic",true)?"Turn off haptics":"Turn on haptics","Daily reminder · "+prefs.getString("alarm","Off")},i->{
                if(i==0)colour();
                if(i==1)list("Measure progress",new String[]{"Completed cells","Total amount"},j->{
                    SharedPreferences.Editor e=prefs.edit().putBoolean(k+"sum",j==1);
                    if(j==1)e.putBoolean(k+"hide",false);
                    apply(e);
                });
                if(i==2)prompt("Unit · clear to remove","₹, $, pages, km",b.unit,u->{
                    if(u.length()>12||u.contains("\n"))throw new IllegalArgumentException();apply(prefs.edit().putString(k+"unit",u));
                });
                if(i==3)apply(prefs.edit().putBoolean(k+"hide",!b.hidden));
                if(i==4){
                    LocalDate date=b.deadline.isEmpty()?LocalDate.now():LocalDate.parse(b.deadline);
                    DatePickerDialog d=new DatePickerDialog(a,(v,y,m,day)->apply(prefs.edit().putString(k+"deadline",LocalDate.of(y,m+1,day).toString())),
                        date.getYear(),date.getMonthValue()-1,date.getDayOfMonth());
                    d.setButton(-3,"Clear",(dlg,j)->apply(prefs.edit().remove(k+"deadline")));d.show();
                }
                if(i==5)list("Cell size",new String[]{"Compact","Default","Large"},j->apply(prefs.edit().putInt(k+"density",j)));
                if(i==6)lock();
                if(i==7)prefs.edit().putBoolean("haptic",!prefs.getBoolean("haptic",true)).apply();
                if(i==8)Reminder.configure(a);
            });
    }
    void valid(String name){
        if(name.isEmpty()||name.length()>24||name.contains("\n"))throw new IllegalArgumentException();
        for(String s:names(Board.all(a)))if(s.equalsIgnoreCase(name))throw new IllegalArgumentException();
    }
    void editLabels(Board b){
        if(blocked())return;
        prompt("Edit name","Grid name",b.name,name->{
            if(!name.equals(b.name))valid(name);
            prompt("Edit labels · one per line","Labels",String.join("\n",b.labels),text->{
                String[] labels=labels(text);
                if(labels.length!=b.labels.length&&!b.marks.isEmpty())throw new IllegalArgumentException();
                new AlertDialog.Builder(a).setTitle("Keep marks by position?").setMessage("Changing a label keeps its cell’s existing completion.")
                    .setPositiveButton("Save",(d,i)->{
                        prefs.edit().putString(b.id+".labels",String.join("\n",labels)).apply();
                        b.edit(a,name,new Numbers(1,labels.length,0),b.marks);a.select(b.id);
                    }).setNegativeButton("Cancel",null).show();
            });
        });
    }
    String[] labels(String text){
        String[] labels=text.split("\\r?\\n");
        for(int i=0;i<labels.length;i++){
            labels[i]=labels[i].trim();
            if(labels[i].isEmpty()||labels[i].length()>24)throw new IllegalArgumentException();
        }
        return labels;
    }
    void create(){
        String[] kinds={"Numbers","Savings","Days","Calendar","Chapters","Text tasks","Countdown","Percentage","Repeated amount","Alphabet"};
        list("New grid",kinds,i->{
            if(i==0){a.edit(false);return;}
            String kind=kinds[i];
            prompt("Name your grid","Unique name · up to 24 characters","",name->{
                valid(name);
                if(i==7||i==9){preset(i,kind,name,"");return;}
                String[] hints={"","Comma-separated amounts","Number of days","Year-month","Number of chapters","One short task per line","Count down from","","Amount, repetitions",""};
                String[] defaults={"","10,20,30,40,50","30",YearMonth.now().toString(),"12","","100","","500,200",""};
                prompt(kind+" · "+hints[i],hints[i],defaults[i],raw->preset(i,kind,name,raw));
            });
        });
    }
    void preset(int i,String kind,String name,String raw){
        Numbers values;String[] text=null;
        if(i==1)values=new Numbers(Board.parse(raw));
        else if(i==3){
            YearMonth m=YearMonth.parse(raw);text=new String[m.lengthOfMonth()];
            for(int j=0;j<text.length;j++)text[j]=m.atDay(j+1).format(java.time.format.DateTimeFormatter.ofPattern("d MMM EEE",Locale.ENGLISH));
            values=new Numbers(1,text.length,0);
        }else if(i==5||i==9){
            if(i==9){text=new String[26];for(int j=0;j<26;j++)text[j]=""+(char)(65+j);}
            else text=labels(raw);
            values=new Numbers(1,text.length,0);
        }else if(i==8){
            int[] pair=Board.parse(raw);
            if(pair.length!=2||pair[1]>1000000)throw new IllegalArgumentException();
            int[] nums=new int[pair[1]];Arrays.fill(nums,pair[0]);values=new Numbers(nums);
        }else if(i==6){
            int n=Integer.parseInt(raw);
            if(n<1||n>1000000)throw new IllegalArgumentException();
            int[] nums=new int[n];for(int j=0;j<n;j++)nums[j]=n-j;values=new Numbers(nums);
        }else values=new Numbers(1,i==7?100:Integer.parseInt(raw),0);
        String id=Board.create(a,name,values);
        boolean cash=i==1||i==8;
        prefs.edit().putString(id+".kind",kind).putString(id+".unit",cash?"₹":i==7?"%":"")
            .putBoolean(id+".sum",cash).putBoolean(id+".hide",!cash)
            .putString(id+".labels",text==null?"":String.join("\n",text)).apply();
        a.select(id);
    }
}
