package app.mission.grid416;
import java.util.*;

// Explicit lists keep duplicate positions. Ranges only store bounds and a shuffle seed.
final class Numbers {
    final int length,lo,hi,seed;
    final int[] list;
    final long total;
    Numbers(int[] a){
        if(a.length==0)throw new IllegalArgumentException();
        list=a;length=a.length;lo=hi=seed=0;
        long t=0;
        for(int n:a){if(n<1)throw new IllegalArgumentException();t+=n;}
        total=t;
    }
    Numbers(int first,int last,int shuffle){
        if(first<1||first>last)throw new IllegalArgumentException();
        lo=first;hi=last;seed=shuffle;list=null;
        length=last-first+1;
        total=((long)first+last)*length/2;
    }
    static Numbers decode(String text){
        if(text.startsWith("R:")){
            String[] a=text.split(":",-1);
            if(a.length!=4)throw new IllegalArgumentException();
            return new Numbers(Integer.parseInt(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3]));
        }
        return new Numbers(Board.parse(text));
    }
    String encode(){return list==null?"R:"+lo+":"+hi+":"+seed:Board.csv(list);}
    // Each round pairs positions and swaps both or neither. Reverse the rounds to locate a value.
    int permute(int x,boolean reverse){
        if(seed==0)return x;
        for(int i=0;i<32;i++){
            int round=reverse?31-i:i;
            int k=seed+0x9e3779b9*round;
            k=(k^(k>>>16))*0x45d9f3b;
            int y=(int)(((k&0xffffffffL)+length-x)%length);
            int h=(Math.min(x,y)^k)*0x85ebca6b;
            h=(h^(h>>>13))*0xc2b2ae35;
            if(h<0)x=y;
        }
        return x;
    }
    int at(int pos){return list!=null?list[pos]:lo+permute(pos,false);}
    Set<String> transfer(Numbers next,Set<String> marks){
        if(encode().equals(next.encode()))return new HashSet<>(marks);
        Map<Integer,Integer> counts=new HashMap<>();
        for(String token:marks)counts.merge(at(Integer.parseInt(token)),1,Integer::sum);
        Set<String> result=new HashSet<>();
        if(next.list==null){
            for(int n:counts.keySet())if(n>=next.lo&&n<=next.hi)
                result.add(""+next.permute(n-next.lo,true));
        }else{
            // Keep unchanged duplicate cells in place before matching moved values.
            for(String token:marks){
                int i=Integer.parseInt(token);
                if(i<next.length && at(i)==next.at(i)){
                    result.add(token);
                    counts.put(at(i),counts.get(at(i))-1);
                }
            }
            for(int i=0;i<next.length;i++){
                if(result.contains(""+i))continue;
                int n=next.at(i),count=counts.getOrDefault(n,0);
                if(count>0){result.add(""+i);counts.put(n,count-1);}
            }
        }
        return result;
    }
}
