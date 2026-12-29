package app.mission.grid416;
import java.util.*;

final class Sums {
    static final String[] modes={"Fewest cells","Most cells","Random combination","Closest without going over"};
    final List<Integer> cells=new ArrayList<>();
    long sum;
    boolean limited;
    void add(Board b,int p){cells.add(p);sum+=b.values.at(p);}
    Sums(Board b,long target,int mode){
        Numbers a=b.values;
        if(target<=0)throw new IllegalArgumentException();
        if(target>=b.total-b.sum&&a.length<=100000){
            for(int i=0;i<a.length;i++)if(!b.done(i))add(b,i);
            return;
        }
        if(a.list==null&&target>=a.lo&&target<=a.hi&&mode!=1&&mode!=2){
            int p=a.permute((int)target-a.lo,true);
            if(!b.done(p)){add(b,p);return;}
        }
        List<Integer> pool=new ArrayList<>();
        long end=a.list==null?Math.min(a.hi,target)-a.lo+1:a.length;
        boolean descending=mode!=1;
        for(long i=0;i<end;i++){
            int p=a.list==null?a.permute((int)(descending?end-1-i:i),true):(int)i;
            if(!b.done(p)&&a.at(p)<=target)pool.add(p);
            if(pool.size()==50000){limited=true;break;}
        }
        if(pool.isEmpty())return;
        if(mode==2)Collections.shuffle(pool);
        if(limited||target>300000||pool.size()*target>50000000L){
            limited=true;
            if(mode!=2)pool.sort(Comparator.comparingInt(i->descending?-a.at(i):a.at(i)));
            for(int p:pool)if(a.at(p)<=target-sum){add(b,p);if(sum==target)break;}
            return;
        }
        int goal=(int)target;
        int[] best=new int[goal+1];
        Arrays.fill(best,-1);best[0]=0;
        BitSet[] choose=new BitSet[pool.size()];
        int max=0;
        for(int i=0;i<pool.size();i++){
            int n=a.at(pool.get(i));
            choose[i]=new BitSet();
            max=Math.min(goal,max+n);
            for(int v=max;v>=n;v--){
                int prior=best[v-n];
                if(prior<0)continue;
                if(best[v]<0||(mode==1?prior+1>best[v]:mode!=2&&prior+1<best[v])){
                    best[v]=prior+1;choose[i].set(v);
                }
            }
        }
        while(best[max]<0)max--;
        for(int i=pool.size()-1;i>=0&&max>0;i--)if(choose[i].get(max)){
            int p=pool.get(i);add(b,p);max-=a.at(p);
        }
    }
}
