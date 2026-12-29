package app.mission.grid416;
import java.util.*;
import java.time.*;

final class Positions {
    final Board b;
    final int mode;
    int[] index;
    static final String[] names={"Original order","Completed","Remaining","Completed today","Ascending","Descending"};
    Positions(Board board,int filter){
        b=board;mode=filter;
        if(mode>=1&&mode<=3){
            long start=LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
            index=b.marks.stream().filter(k->mode!=3||b.time(k)>=start).mapToInt(k->position(b,k)).sorted().toArray();
        }else if(mode>=4&&b.values.list!=null){
            Integer[] a=new Integer[b.values.length];
            for(int i=0;i<a.length;i++)a[i]=i;
            Arrays.sort(a,Comparator.comparingInt(i->b.values.at(i)));
            index=Arrays.stream(a).mapToInt(i->i).toArray();
        }
    }
    static int position(Board b,String k){
        int n=Integer.parseInt(k);
        if(!b.id.equals("original"))return n;
        for(int i=0;i<b.values.length;i++)if(b.values.at(i)==n)return i;
        throw new IllegalArgumentException();
    }
    int size(){return mode==2?b.values.length-index.length:index==null?b.values.length:index.length;}
    int at(int i){
        if(mode==2){
            int l=0,r=index.length;
            while(l<r){int m=(l+r)>>>1;if(index[m]-m<=i)l=m+1;else r=m;}
            return i+l;
        }
        if(mode==5)i=size()-1-i;
        if(index!=null)return index[i];
        return mode>=4?b.values.permute(i,true):i;
    }
    static List<Integer> find(Board b,String q){
        List<Integer> hits=new ArrayList<>();
        Numbers a=b.values;
        if(a.list==null&&b.labels==null){
            try{int n=Integer.parseInt(q);if(n>=a.lo&&n<=a.hi)hits.add(a.permute(n-a.lo,true));}
            catch(NumberFormatException ignored){}
        }else for(int i=0;i<a.length;i++)if(b.labels==null?b.label(i).equals(q):b.label(i).toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT)))hits.add(i);
        return hits;
    }
}
