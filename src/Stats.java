package app.mission.grid416;
import android.app.*;
import android.graphics.Typeface;
import android.widget.*;
import java.time.*;
import java.time.temporal.*;
import java.time.format.*;
import java.util.*;

final class Stats {
    static LocalDate date(long ms){return Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate();}
    static String stamp(long ms){
        return ms==0?"Undated":Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm:ss"));
    }
    static void line(Main a,LinearLayout box,String label,boolean title){
        TextView t=new TextView(a);t.setText(label);t.setTextSize(title?18:14);
        t.setTextColor(title?a.board.accent(a):a.getColor(R.color.ink));
        if(title)t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0,a.tools.dp(title?14:6),0,a.tools.dp(3));box.addView(t);
    }
    static void show(Main a,boolean history){
        Board b=a.board;
        if(history){
            List<String> marks=new ArrayList<>(b.marks);
            marks.sort(Comparator.comparingLong(b::time).reversed());
            if(marks.isEmpty()){a.toast("No completed cells yet");return;}
            String[] rows=new String[marks.size()];
            for(int i=0;i<rows.length;i++){
                String k=marks.get(i);int p=Positions.position(b,k);
                rows[i]=b.label(p)+"   ·   "+stamp(b.time(k));
            }
            new AlertDialog.Builder(a).setTitle("Completion history").setItems(rows,(d,i)->{
                a.tools.clear();a.tools.hits=Collections.singletonList(Positions.position(b,marks.get(i)));a.tools.jump(0);
            }).show();return;
        }
        TreeMap<LocalDate,long[]> days=new TreeMap<>();
        LocalDate today=LocalDate.now();
        int unknown=0,run=0,best=0,current=0;
        for(String k:b.marks){
            long ms=b.time(k);
            if(ms==0){unknown++;continue;}
            long[] day=days.computeIfAbsent(date(ms),d->new long[2]);
            day[0]++;day[1]+=b.values.at(Positions.position(b,k));
        }
        LocalDate prev=null;
        for(LocalDate d:days.keySet()){
            run=prev!=null&&prev.plusDays(1).equals(d)?run+1:1;
            best=Math.max(run,best);prev=d;
        }
        if(prev!=null&&!prev.isBefore(today.minusDays(1)))current=run;
        ScrollView scroll=new ScrollView(a);LinearLayout box=new LinearLayout(a);
        scroll.addView(box);box.setOrientation(LinearLayout.VERTICAL);
        int pad=a.tools.dp(20);box.setPadding(pad,0,pad,pad);
        box.setBackgroundColor(a.getColor(R.color.panel));
        line(a,box,b.percent()+"   ·   "+b.left(),true);
        line(a,box,b.count()+(b.hidden?"":"\n"+b.amount()),false);
        line(a,box,"Last seven days",true);
        long weekly=0,monthly=0,weekSum=0,monthSum=0,peak=1;
        for(LocalDate d:days.keySet()){
            long[] row=days.get(d);
            if(YearMonth.from(d).equals(YearMonth.from(today))){monthly+=row[0];monthSum+=row[1];}
            if(d.isAfter(today.minusDays(7))&&!d.isAfter(today)){weekly+=row[0];weekSum+=row[1];peak=Math.max(peak,row[0]);}
        }
        for(int i=6;i>=0;i--){
            LocalDate d=today.minusDays(i);
            long[] row=days.getOrDefault(d,new long[2]);
            LinearLayout strip=new LinearLayout(a);strip.setGravity(16);
            TextView day=new TextView(a);day.setText(d.format(DateTimeFormatter.ofPattern("EEE")));day.setTextColor(a.getColor(R.color.ink));
            strip.addView(day,a.tools.dp(45),-2);
            ProgressBar meter=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);
            meter.setMax((int)peak);meter.setProgress((int)row[0]);meter.setProgressTintList(android.content.res.ColorStateList.valueOf(b.accent(a)));
            strip.addView(meter,new LinearLayout.LayoutParams(0,a.tools.dp(20),1));
            TextView n=new TextView(a);n.setText("  "+row[0]);n.setTextColor(a.getColor(R.color.ink));strip.addView(n);box.addView(strip);
        }
        line(a,box,"7 days   "+weekly+(b.hidden?"":"  ·  "+b.fmt(weekSum))+"\nThis month   "+monthly+(b.hidden?"":"  ·  "+b.fmt(monthSum))+
            "\nStreak   "+current+" days   ·   Best   "+best,false);
        if(unknown>0)line(a,box,unknown+" undated marks excluded from activity.",false);
        line(a,box,"Pace",true);
        long distance=b.bySum?b.total-b.sum:b.values.length-b.marks.size();
        long recent=b.bySum?weekSum:weekly;
        double rate=recent/7d;
        line(a,box,String.format(Locale.US,"%.2f %s per day over 7 days",rate,b.bySum?(b.unit.isEmpty()?"units":b.unit):"cells"),false);
        double estimate=rate==0?Double.POSITIVE_INFINITY:Math.ceil(distance/rate);
        if(distance==0)line(a,box,"Complete",false);
        else if(estimate<365000)line(a,box,"Projected finish   "+today.plusDays((long)estimate),false);
        if(!b.deadline.isEmpty()&&distance>0){
            long left=ChronoUnit.DAYS.between(today,LocalDate.parse(b.deadline))+1;
            line(a,box,"Target   "+b.deadline+(left<=0?" · Past due":"\n"+left+" days including today · "+(estimate<=left?"On pace":recent==0?"No recent activity":"Behind pace")+
                "\nRequired per day   "+(b.bySum?b.fmt((long)Math.ceil(distance/(double)left)):((long)Math.ceil(distance/(double)left))+" cells")+
                "\nRequired this week   "+(b.bySum?b.fmt((long)Math.ceil(distance/(double)left*Math.min(7,left))):((long)Math.ceil(distance/(double)left*Math.min(7,left)))+" cells")),false);
        }
        new AlertDialog.Builder(a).setTitle(b.name).setView(scroll).setPositiveButton("Done",null)
            .setNeutralButton("History",(d,i)->show(a,true)).show();
    }
}
