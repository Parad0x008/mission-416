package app.mission.grid416;
import android.content.*;
import java.util.*;

final class Board {
    final String id,name,key;
    final Numbers values;
    final Set<String> marks;
    final long total,sum;
    SharedPreferences prefs;
    String unit="",kind="Numbers",deadline="";
    String[] labels;
    boolean hidden,bySum,locked;
    int color,density;
    static List<String> ids(Context c){
        List<String> list=all(c);
        list.removeIf(id->Progress.prefs(c).getBoolean(id+".archive",false));
        return list;
    }
    static List<String> all(Context c){
        List<String> ids=new ArrayList<>(Progress.prefs(c).getStringSet("ids",Collections.emptySet()));
        Collections.sort(ids);
        ids.add(0,"original");
        List<String> order=Arrays.asList(Progress.prefs(c).getString("order","").split(","));
        ids.sort(Comparator.comparingInt(x->order.contains(x)?order.indexOf(x):Integer.MAX_VALUE));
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
        Set<String> ids=new HashSet<>(all(c));
        ids.remove("original");
        ids.add(id);
        Progress.prefs(c).edit().putStringSet("ids",ids).putString(id,name)
            .putString(id+".values",values.encode()).apply();
        return id;
    }
    Board(Context c,String requested){
        prefs=Progress.prefs(c);
        id=requested!=null && prefs.contains(requested+".values")?requested:"original";
        unit=prefs.getString(id+".unit","");
        kind=prefs.getString(id+".kind","Numbers");
        deadline=prefs.getString(id+".deadline","");
        hidden=prefs.getBoolean(id+".hide",false);
        bySum=!hidden&&prefs.getBoolean(id+".sum",false);
        locked=prefs.getBoolean(id+".lock",false)||prefs.getBoolean(id+".archive",false);
        color=prefs.getInt(id+".color",0);
        density=prefs.getInt(id+".density",1);
        String raw=prefs.getString(id+".labels","");
        if(!raw.isEmpty())labels=raw.split("\n");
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
        SharedPreferences.Editor e=prefs.edit().putString(id,title).putString(id+".values",next.encode())
            .putStringSet(key,kept).remove(id+".undo");
        Map<Integer,Deque<Long>> dates=new HashMap<>();
        for(String k:marks){
            int i=Integer.parseInt(k);
            e.remove(id+".at."+k);
            if(!(kept.contains(k)&&next.at(i)==values.at(i)))
                dates.computeIfAbsent(values.at(i),v->new ArrayDeque<>()).add(time(k));
        }
        for(String k:kept){
            int i=Integer.parseInt(k);
            long t=marks.contains(k)&&next.at(i)==values.at(i)?time(k):dates.get(next.at(i)).remove();
            if(t>0)e.putLong(id+".at."+k,t);
        }
        e.apply();
        Widget.refresh(c,id);
    }
    void delete(Context c){
        if(id.equals("original"))return;
        SharedPreferences prefs=Progress.prefs(c);
        Set<String> ids=new HashSet<>(all(c));
        ids.remove("original");ids.remove(id);
        SharedPreferences.Editor e=prefs.edit().putStringSet("ids",ids).remove(id).remove(id+".values").remove(key);
        for(Map.Entry<String,?> entry:prefs.getAll().entrySet())
            if(entry.getKey().startsWith("pin")&&id.equals(entry.getValue()))e.putString(entry.getKey(),"original");
        for(String k:prefs.getAll().keySet())if(k.startsWith(id+"."))e.remove(k);
        e.apply();
        Widget.refresh(c,"original");
    }
    String token(int i){return ""+(id.equals("original")?values.at(i):i);}
    boolean done(int i){return marks.contains(token(i));}
    void toggle(Context c,int pos){
        if(pos<0||pos>=values.length)return;
        Set<String> s=new HashSet<>(marks);
        if(!s.add(token(pos)))s.remove(token(pos));
        if(locked)return;
        String k=token(pos);
        boolean add=s.contains(k);
        SharedPreferences.Editor e=prefs.edit();
        if(add)e.putLong(id+".at."+k,System.currentTimeMillis());else e.remove(id+".at."+k);
        e.putStringSet(id+".undo",Collections.singleton(k+":"+(add?-1:time(k)))).putStringSet(key,s).apply();
        Widget.refresh(c,id);
    }
    long time(String k){return prefs.getLong(id+".at."+k,0);}
    String label(int i){return labels!=null&&i<labels.length?labels[i]:""+values.at(i);}
    String title(){return (locked?"▣ ":"")+name;}
    double fraction(){return bySum?(double)sum/total:(double)marks.size()/values.length;}
    String percent(){return String.format(Locale.US,"%.2f%%",fraction()*100);}
    int accent(Context c){
        if(color==0)return c.getColor(R.color.accent);
        boolean dark=(c.getResources().getConfiguration().uiMode&48)==32;
        return (dark?new int[]{0,0xff8acaff,0xffffbd85,0xffd4afff,0xffff9999,0xffe0e0e0}
            :new int[]{0,0xff1256a0,0xff9a4900,0xff7233ae,0xffaa2b35,0xff414549})[color];
    }
    void save(Context c,Set<String> s){change(c,s,true);}
    void change(Context c,Set<String> s,boolean stamp){
        if(locked||s.equals(marks))return;
        SharedPreferences.Editor e=prefs.edit();
        long now=System.currentTimeMillis();
        Set<String> undo=new HashSet<>();
        for(String k:marks)if(!s.contains(k)){
            undo.add(k+":"+time(k));e.remove(id+".at."+k);
        }
        for(String k:s)if(!marks.contains(k)){
            undo.add(k+":-1");
            if(stamp)e.putLong(id+".at."+k,now);
        }
        e.putStringSet(id+".undo",undo).putStringSet(key,s).apply();
        Widget.refresh(c,id);
    }
    boolean undo(Context c){
        Set<String> delta=prefs.getStringSet(id+".undo",Collections.emptySet());
        if(locked||delta.isEmpty())return false;
        Set<String> s=new HashSet<>(marks);
        SharedPreferences.Editor e=prefs.edit().remove(id+".undo");
        for(String line:delta){
            String[] a=line.split(":");long t=Long.parseLong(a[1]);
            if(t<0){s.remove(a[0]);e.remove(id+".at."+a[0]);}
            else {s.add(a[0]);if(t>0)e.putLong(id+".at."+a[0],t);}
        }
        e.putStringSet(key,s).apply();Widget.refresh(c,id);return true;
    }
    String fmt(long n){
        String value=String.format(Locale.US,"%,d",n);
        if(unit.isEmpty())return value;
        return "₹$£€¥₩".contains(unit)?unit+value:value+" "+unit;
    }
    String amount(){return hidden?marks.size()+" / "+values.length:fmt(sum)+" / "+fmt(total);}
    String count(){return hidden?(unit.isEmpty()?kind:unit)+" completed":marks.size()+" / "+values.length+" completed";}
    String balance(){return hidden?""+(values.length-marks.size()):fmt(total-sum);}
    String left(){return hidden?"left":(values.length-marks.size())+" left";}
}
