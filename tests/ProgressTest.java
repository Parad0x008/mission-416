package app.mission.grid416;
import java.util.*;
import java.nio.file.*;

class ProgressTest {
    public static void main(String[] args) throws Exception {
        String expected = new String(Files.readAllBytes(Paths.get("tests/sequence.txt")), "UTF-8").trim();
        assert Arrays.toString(Progress.order).equals("[" + expected.replace(",", ", ") + "]");
        Set<String> marks = new HashSet<>();
        assert Progress.sum(marks).equals("0 / 86,736");
        for(int n : Progress.order) {
            assert n >= 1 && n <= 416;
            assert marks.add(Integer.toString(n));
        }
        assert Progress.count(marks).equals("416 / 416 completed");
        assert Progress.sum(marks).equals("86,736 / 86,736");
        marks = new HashSet<>(Arrays.asList("197 270 228 23 1 117 33 413 389 331".split(" ")));
        assert Progress.sum(marks).equals("2,002 / 86,736");
        assert Progress.count(marks).equals("10 / 416 completed");
        marks.remove("197");
        assert Progress.sum(marks).equals("1,805 / 86,736");
        Board custom=new Board(Board.parse("50, 50 100"),Collections.singleton("1"),false);
        assert custom.done(1) && !custom.done(0) && custom.amount().equals("50 / 200");
        Board original=new Board(Progress.order,new HashSet<>(Arrays.asList("252 119 52 328 352 211 1 301".split(" "))),true);
        assert original.balance().equals("85,120") && original.left().equals("408 left");
        for(int size:new int[]{1,417,1000,10001,65536}){
            Numbers shuffled=new Numbers(1,size,1973);
            Numbers copy=Numbers.decode(shuffled.encode());
            boolean[] seen=new boolean[size];
            for(int p=0;p<size;p++){
                int n=shuffled.at(p);
                assert n==copy.at(p) && !seen[n-1];
                seen[n-1]=true;
                assert shuffled.permute(n-1,true)==p;
            }
        }
        Numbers huge=new Numbers(1,Integer.MAX_VALUE,0);
        assert huge.total==2305843008139952128L && huge.at(2000000000)==2000000001;
        Numbers large=new Numbers(1,100000,0);
        assert large.total==5000050000L;
        Numbers edited=new Numbers(50,100000,321);
        Set<String> moved=large.transfer(edited,new HashSet<>(Arrays.asList("0","599")));
        assert moved.size()==1 && edited.at(Integer.parseInt(moved.iterator().next()))==600;
        assert custom.values.transfer(new Numbers(new int[]{50,50,100,20}),custom.marks).equals(custom.marks);
        assert original.percent().equals("1.92%");
        original.bySum=true;
        assert original.percent().equals("1.86%");
        assert Positions.find(custom,"50").equals(Arrays.asList(0,1));
        Positions todo=new Positions(custom,2);
        assert todo.size()==2 && todo.at(0)==0 && todo.at(1)==2;
        assert new Positions(custom,1).at(0)==1;
        assert new Positions(custom,5).at(0)==2;
        assert new Positions(original,1).size()==8;
        assert new Sums(custom,100,0).cells.equals(Collections.singletonList(2));
        assert new Sums(custom,129,3).sum==100;
        assert new Sums(original,500,0).sum==500;
        Random rng=new Random(416);
        for(int trial=0;trial<200;trial++){
            int[] pool=rng.ints(10,1,45).toArray();
            int goal=1+rng.nextInt(200);
            Board test=new Board(pool,Collections.singleton("2"),false);
            int top=0,min=0,max=0;
            for(int mask=0;mask<1024;mask++){
                if((mask&4)!=0)continue;
                int sum=0;
                for(int p=0;p<10;p++)if((mask&(1<<p))!=0)sum+=pool[p];
                if(sum>goal||sum<top)continue;
                int count=Integer.bitCount(mask);
                if(sum>top){min=max=count;top=sum;}
                min=Math.min(min,count);max=Math.max(max,count);
            }
            for(int mode=0;mode<4;mode++){
                Sums result=new Sums(test,goal,mode);
                assert !result.cells.contains(2);
                assert result.sum==top && result.cells.size()==new HashSet<>(result.cells).size();
                if(mode==0)assert result.cells.size()==min;
                if(mode==1)assert result.cells.size()==max;
            }
        }
        System.out.println("Grid, progress, search, filters and 800 Smart Sum comparisons passed.");
    }
}


