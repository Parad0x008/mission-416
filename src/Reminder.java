package app.mission.grid416;
import android.app.*;
import android.content.*;
import android.os.Build;
import java.time.*;
import java.util.Locale;

public class Reminder extends BroadcastReceiver {
    static final String FIRE="app.mission.grid416.REMIND";
    static final String PERMISSION="android.permission.POST_NOTIFICATIONS";
    static void configure(Main a){
        new TimePickerDialog(a,(v,h,m)->{
            Progress.prefs(a).edit().putString("alarm",String.format(Locale.US,"%02d:%02d",h,m)).apply();
            if(Build.VERSION.SDK_INT>=33&&a.checkSelfPermission(PERMISSION)!=0)
                a.requestPermissions(new String[]{PERMISSION},70);
            schedule(a);
        },19,0,true){{
            setButton(-3,"Turn off",(d,i)->{
                Progress.prefs(a).edit().remove("alarm").apply();schedule(a);
            });
        }}.show();
    }
    static void schedule(Context c){
        AlarmManager alarm=c.getSystemService(AlarmManager.class);
        String time=Progress.prefs(c).getString("alarm","");
        PendingIntent event=PendingIntent.getBroadcast(c,0,new Intent(c,Reminder.class).setAction(FIRE),PendingIntent.FLAG_IMMUTABLE);
        if(time.isEmpty()){alarm.cancel(event);return;}
        ZonedDateTime now=ZonedDateTime.now(),next=now.with(LocalTime.parse(time));
        if(!next.isAfter(now))next=next.plusDays(1);
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.toInstant().toEpochMilli(),event);
    }
    public void onReceive(Context c,Intent intent){
        if(!Progress.prefs(c).contains("alarm"))return;
        schedule(c);
        if(!FIRE.equals(intent.getAction()))return;
        NotificationManager manager=c.getSystemService(NotificationManager.class);
        if(!manager.areNotificationsEnabled())return;
        for(String id:Board.ids(c)){
            Board b=new Board(c,id);
            if(b.locked||b.marks.size()==b.values.length)continue;
            manager.createNotificationChannel(new NotificationChannel("daily","Daily reminder",NotificationManager.IMPORTANCE_DEFAULT));
            PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,Main.class).putExtra("board",id),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            manager.notify(416,new Notification.Builder(c,"daily").setContentTitle("Mission 416")
                .setContentText("Ready to cross off another cell?").setSmallIcon(R.drawable.action0)
                .setAutoCancel(true).setContentIntent(open).build());
            break;
        }
    }
}
