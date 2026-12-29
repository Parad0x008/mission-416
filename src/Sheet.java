package app.mission.grid416;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import java.io.*;
import java.util.Set;

final class Sheet {
    static void write(OutputStream out, String title, int[] values, Set<Integer> crossed) throws IOException {
        PdfDocument doc=new PdfDocument();
        try{
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            int cols=Math.min(16,(int)Math.ceil(Math.sqrt(values.length*0.615)));
            int rows=(values.length+cols-1)/cols;
            int perPage=cols*26;
            for(int start=0;start<values.length;start+=perPage){
                PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,start/perPage+1).create());
                Canvas c=page.getCanvas();
                p.setTextAlign(Paint.Align.LEFT);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setColor(0xff134838);
                p.setTextSize(20);
                c.drawText(title,34,49,p);
                int total=0,sum=0;
                for(int i=0;i<values.length;i++){
                    total+=values[i];
                    if(crossed.contains(i))sum+=values[i];
                }
                p.setTextSize(11);
                c.drawText("Completed   "+crossed.size()+" / "+values.length+"       Sum   "+sum+" / "+total,34,70,p);
                p.setTextAlign(Paint.Align.CENTER);
                float w=527f/cols,h=Math.min(64,702f/Math.min(rows,26));
                p.setTextSize(11);
                p.setStrokeWidth(0.65f);
                for(int i=start;i<Math.min(values.length,start+perPage);i++){
                    float x=34+(i-start)%cols*w,y=86+(i-start)/cols*h;
                    p.setStyle(Paint.Style.STROKE);
                    p.setColor(0xff52665e);
                    c.drawRect(x,y,x+w,y+h,p);
                    if(crossed.contains(i)){
                        p.setColor(0xff70a58b);
                        p.setStrokeWidth(2);
                        c.drawLine(x+3,y+3,x+w-3,y+h-3,p);
                        c.drawLine(x+3,y+h-3,x+w-3,y+3,p);
                        p.setStrokeWidth(0.65f);
                    }
                    p.setColor(Color.BLACK);
                    p.setStyle(Paint.Style.FILL);
                    c.drawText(""+values[i],x+w/2,y+h/2+4,p);
                }
                p.setTextSize(10);
                c.drawText("Date  ___________________          Page "+(1+start/perPage),297,811,p);
                doc.finishPage(page);
            }
            doc.writeTo(out);
        }finally{
            doc.close();
        }
    }
}

