package app.mission.grid416;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import java.io.*;
import java.util.*;
import org.json.*;

final class FilesIO {
    static final String[] STR={"kind","unit","labels","deadline"};
    static final String[] BOOL={"hide","sum","lock","archive"};
    static void open(Main a,int code){
        String ext=code==20?"csv":code==21?"png":"json";
        Intent i=new Intent(code==23?Intent.ACTION_OPEN_DOCUMENT:Intent.ACTION_CREATE_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE).setType(code==20?"text/csv":code==21?"image/png":code==23?"*/*":"application/json")
            .putExtra(Intent.EXTRA_TITLE,"Mission416-"+(code==22?"all":a.board.id)+"."+ext);
        a.startActivityForResult(i,code);
    }
    static JSONObject pack(Main a,Board b)throws Exception{
        JSONObject obj=new JSONObject().put("name",b.name).put("original",b.id.equals("original"))
            .put("numbers",b.values.encode()).put("density",b.density).put("color",b.color);
        for(String k:STR)obj.put(k,b.prefs.getString(b.id+"."+k,""));
        for(String k:BOOL)obj.put(k,b.prefs.getBoolean(b.id+"."+k,false));
        JSONObject times=new JSONObject();
        for(String k:b.marks)times.put(k,b.time(k));
        return obj.put("marks",times);
    }
    static void restore(Main a,JSONArray all)throws Exception{
        if(all.length()==0)throw new IOException();
        SharedPreferences p=Progress.prefs(a);
        SharedPreferences.Editor e=p.edit();
        Set<String> ids=new HashSet<>(p.getStringSet("ids",Collections.emptySet()));
        List<String> order=new ArrayList<>();
        boolean hasOriginal=false;
        for(int i=0;i<all.length();i++){
            JSONObject obj=all.getJSONObject(i);
            boolean original=obj.getBoolean("original");
            if(original&&hasOriginal)throw new IOException();
            hasOriginal|=original;
            String id=original?"original":"g"+UUID.randomUUID();
            order.add(id);
            String name=obj.getString("name"),spec=obj.getString("numbers");
            Numbers values=Numbers.decode(spec);
            if(original){
                if(!spec.equals(Board.csv(Progress.order))||obj.getBoolean("archive"))throw new IOException();
                for(String key:p.getAll().keySet())if(key.startsWith("original.at.")||key.equals("original.undo"))e.remove(key);
            }else{
                ids.add(id);e.putString(id,name).putString(id+".values",spec);
            }
            int color=obj.getInt("color"),density=obj.getInt("density");
            if(color<0||color>5||density<0||density>2||name.isEmpty())throw new IOException();
            e.putInt(id+".color",color).putInt(id+".density",density);
            for(String k:STR)e.putString(id+"."+k,obj.getString(k));
            for(String k:BOOL)e.putBoolean(id+"."+k,obj.getBoolean(k));
            if(!obj.getString("deadline").isEmpty())java.time.LocalDate.parse(obj.getString("deadline"));
            String labels=obj.getString("labels");
            if(!labels.isEmpty()&&labels.split("\n").length!=values.length)throw new IOException();
            JSONObject times=obj.getJSONObject("marks");
            Set<String> marks=new HashSet<>();
            Iterator<String> keys=times.keys();
            while(keys.hasNext()){
                String k=keys.next();int n=Integer.parseInt(k);
                if(!k.equals(""+n)||n<(original?1:0)||n>=(original?417:values.length))throw new IOException();
                marks.add(k);long ms=times.getLong(k);
                if(ms<0||ms>System.currentTimeMillis()+86400000L)throw new IOException();
                if(ms>0)e.putLong(id+".at."+k,ms);
            }
            e.putStringSet(original?"marks":id+".marks",marks);
        }
        if(!hasOriginal)throw new IOException();
        for(String id:Board.all(a))if(!order.contains(id))order.add(id);
        e.putStringSet("ids",ids).putString("order",String.join(",",order)).apply();
        a.select("original");Widget.refresh(a,null);
    }
    static void result(Main a,int code,Uri uri){
        Board b=a.board;
        new Thread(()->{
            try{
                if(code==23){
                    StringBuilder text=new StringBuilder();
                    try(Reader in=new InputStreamReader(a.getContentResolver().openInputStream(uri),"UTF-8")){
                        char[] buf=new char[8192];int n;
                        while((n=in.read(buf))!=-1){if(text.length()>16000000)throw new IOException();text.append(buf,0,n);}
                    }
                    JSONArray data=new JSONObject(text.toString()).getJSONArray("mission416");
                    a.runOnUiThread(()->{
                        if(a.isDestroyed()||a.isFinishing())return;
                        if(new Board(a,"original").locked){a.toast("Unlock Mission 416 before restoring");return;}
                        new AlertDialog.Builder(a).setTitle("Restore "+data.length()+" grids?")
                        .setMessage("This replaces Mission 416 progress and settings. Custom grids are imported as copies. Existing custom grids stay intact.")
                        .setNegativeButton("Cancel",null).setPositiveButton("Restore",(d,i)->{
                            try{restore(a,data);a.toast("Grids restored");}catch(Exception ex){a.toast("Invalid backup");}
                        }).show();
                    });return;
                }
                try(OutputStream out=a.getContentResolver().openOutputStream(uri,"wt")){
                    if(code==21)image(a,b,out);
                    else if(code==20){
                        BufferedWriter w=new BufferedWriter(new OutputStreamWriter(out,"UTF-8"));
                        w.write("\ufeffPosition,Label,Completed,Completed at\r\n");
                        for(int i=0;i<b.values.length;i++){
                            String label=b.label(i).replace("\"","\"\"");
                            if(label.matches("^[=+@\\-\\t\\r].*"))label="'"+label;
                            w.write((i+1)+",\""+label+"\","+b.done(i)+","+(b.done(i)?Stats.stamp(b.time(b.token(i))):"")+"\r\n");
                        }
                        w.flush();
                    }else{
                        JSONArray data=new JSONArray();
                        for(String id:Board.all(a))data.put(pack(a,new Board(a,id)));
                        out.write(new JSONObject().put("mission416",data).toString().getBytes("UTF-8"));
                    }
                }
                a.runOnUiThread(()->{
                    if(a.isDestroyed()||a.isFinishing())return;
                    if(code!=21){a.toast("File saved");return;}
                    Intent share=new Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM,uri)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    a.startActivity(Intent.createChooser(share,"Share progress"));
                });
            }catch(Exception ex){a.runOnUiThread(()->a.toast("Could not read or save file"));}
        }).start();
    }
    static void image(Main a,Board b,OutputStream out)throws IOException{
        Bitmap bitmap=Bitmap.createBitmap(1080,640,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bitmap);c.drawColor(a.getColor(R.color.panel));
        Paint p=new Paint(1);p.setColor(b.accent(a));p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(30);
        c.drawText("MISSION 416     /     "+java.time.LocalDate.now(),70,85,p);
        p.setColor(a.getColor(R.color.ink));p.setTextSize(60);
        p.setTextSize(Math.min(60,60*940/Math.max(1,p.measureText(b.name))));
        c.drawText(b.name,70,183,p);p.setColor(b.accent(a));p.setTextSize(128);
        c.drawText(b.percent(),64,343,p);
        p.setColor(a.getColor(R.color.plain));c.drawRoundRect(70,395,1010,423,14,14,p);
        p.setColor(b.accent(a));c.drawRoundRect(70,395,70+940*(float)b.fraction(),423,14,14,p);
        p.setTextSize(44);p.setColor(a.getColor(R.color.ink));
        p.setTextSize(Math.min(44,44*940/Math.max(1,p.measureText(b.amount()))));
        c.drawText(b.amount(),70,518,p);p.setTextSize(30);c.drawText(b.count()+"   ·   "+b.left(),70,580,p);
        bitmap.compress(Bitmap.CompressFormat.PNG,100,out);bitmap.recycle();
    }
}
