package app.mission.grid416;
import android.content.*;
import java.util.*;

final class Board {
    final String id,name,key;
    final Numbers values;
    final Set<String> marks;
    final long total,sum;
    static List<String> ids(Context c){
        List<String> ids=new ArrayList<>(Progress.prefs(c).getStringSet("ids",Collections.emptySet()));
        Collections.sort(ids);
        ids.add(0,"original");
        return ids;
    }
    static int[] parse(String input){
        String[] parts=input.trim().split("[,;\\s]+");
        if(parts.length==0)throw new IllegalArgumentException();
        int[] a=new int[parts.length];
        for(int i=0;i<a.length;i++){
            a[i]=Integer.parseInt(parts[i]);
            if(a[i]<1)throw new IllegalArgumentException();
        }
        return a;
    }
    static String csv(int[] a){
        StringJoiner j=new StringJoiner(",");
        for(int n:a)j.add(""+n);
        return j.toString();
    }
    static String create(Context c,String name,Numbers values){
        String id="g"+System.currentTimeMillis();
        Set<String> ids=new HashSet<>(ids(c));
        ids.remove("original");
        ids.add(id);
        Progress.prefs(c).edit().putStringSet("ids",ids).putString(id,name)
            .putString(id+".values",values.encode()).apply();
        return id;
    }
    Board(Context c,String requested){
        SharedPreferences prefs=Progress.prefs(c);
        id=requested!=null && prefs.contains(requested+".values")?requested:"original";
        boolean original=id.equals("original");
        key=original?"marks":id+".marks";
        name=original?"Mission 416":prefs.getString(id,"Grid");
        values=original?new Numbers(Progress.order):Numbers.decode(prefs.getString(id+".values",""));
        marks=prefs.getStringSet(key,Collections.emptySet());
        total=values.total;sum=markedSum();
    }
    Board(int[] a,Set<String> s,boolean original){
        values=new Numbers(a);marks=s;id=original?"original":"test";key=name=id;
        total=values.total;sum=markedSum();
    }
    long markedSum(){
        long t=0;
        for(String mark:marks){
            int n=Integer.parseInt(mark);
            t+=id.equals("original")?n:values.at(n);
        }
        return t;
    }
    void edit(Context c,String title,Numbers next,Set<String> kept){
        if(id.equals("original"))return;
        Progress.prefs(c).edit().putString(id,title).putString(id+".values",next.encode())
            .putStringSet(key,kept).apply();
        Widget.refresh(c,id);
    }
    void delete(Context c){
        if(id.equals("original"))return;
        SharedPreferences prefs=Progress.prefs(c);
        Set<String> ids=new HashSet<>(ids(c));
        ids.remove("original");ids.remove(id);
        SharedPreferences.Editor e=prefs.edit().putStringSet("ids",ids).remove(id).remove(id+".values").remove(key);
        for(Map.Entry<String,?> entry:prefs.getAll().entrySet())
            if(entry.getKey().startsWith("pin")&&id.equals(entry.getValue()))e.putString(entry.getKey(),"original");
        e.apply();
        Widget.refresh(c,"original");
    }
    String token(int i){return ""+(id.equals("original")?values.at(i):i);}
    boolean done(int i){return marks.contains(token(i));}
    void toggle(Context c,int pos){
        if(pos<0||pos>=values.length)return;
        Set<String> s=new HashSet<>(marks);
        if(!s.add(token(pos)))s.remove(token(pos));
        save(c,s);
    }
    void save(Context c,Set<String> s){
        Progress.prefs(c).edit().putStringSet(key,s).apply();
        Widget.refresh(c,id);
    }
    String amount(){return String.format(Locale.US,"%,d / %,d",sum,total);}
    String count(){return marks.size()+" / "+values.length+" completed";}
    String balance(){return String.format(Locale.US,"%,d",total-sum);}
    String left(){return (values.length-marks.size())+" left";}
}


