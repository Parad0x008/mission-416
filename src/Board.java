package app.mission.grid416;
import android.content.*;
import java.util.*;

final class Board {
    final String id,name,key;
    final int[] values;
    final Set<String> marks;
    final int total,sum;
    static List<String> ids(Context c){
        List<String> ids=new ArrayList<>(Progress.prefs(c).getStringSet("ids",Collections.emptySet()));
        Collections.sort(ids);
        ids.add(0,"original");
        return ids;
    }
    static int[] parse(String input){
        String[] parts=input.trim().split("[,;\\s]+");
        if(parts.length>416)throw new IllegalArgumentException();
        int[] a=new int[parts.length];
        for(int i=0;i<a.length;i++){
            a[i]=Integer.parseInt(parts[i]);
            if(a[i]<1||a[i]>9999)throw new IllegalArgumentException();
        }
        return a;
    }
    static String csv(int[] a){
        StringJoiner j=new StringJoiner(",");
        for(int n:a)j.add(""+n);
        return j.toString();
    }
    static String create(Context c,String name,int[] values){
        String id="g"+System.currentTimeMillis();
        Set<String> ids=new HashSet<>(ids(c));
        ids.remove("original");
        ids.add(id);
        Progress.prefs(c).edit().putStringSet("ids",ids).putString(id,name)
            .putString(id+".values",csv(values)).apply();
        return id;
    }
    Board(Context c,String requested){
        SharedPreferences prefs=Progress.prefs(c);
        id=requested!=null && prefs.contains(requested+".values")?requested:"original";
        boolean original=id.equals("original");
        key=original?"marks":id+".marks";
        name=original?"Mission 416":prefs.getString(id,"Grid");
        values=original?Progress.order:parse(prefs.getString(id+".values",""));
        marks=prefs.getStringSet(key,Collections.emptySet());
        total=calculate(false);sum=calculate(true);
    }
    Board(int[] a,Set<String> s,boolean original){
        values=a;marks=s;id=original?"original":"test";key=name=id;
        total=calculate(false);sum=calculate(true);
    }
    int calculate(boolean markedOnly){
        int t=0;
        for(int i=0;i<values.length;i++){
            if(!markedOnly||done(i))t+=values[i];
        }
        return t;
    }
    String token(int i){return ""+(id.equals("original")?values[i]:i);}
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

