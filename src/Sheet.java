package app.mission.grid416;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import java.io.*;


final class Sheet {
    static final int BATCH=416*100;
    static void write(OutputStream out, Board board, boolean progress,int offset) throws IOException {
        Numbers values=board.values;
        PdfDocument doc=new PdfDocument();
        try{
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            int cols=Math.min(board.labels==null?16:5,(int)Math.ceil(Math.sqrt(values.length*0.615)));
            int rows=1+(values.length-1)/cols;
            int perPage=cols*26;
            int end=offset+Math.min(BATCH,values.length-offset);
            for(int start=offset;start<end;){
                int limit=start+Math.min(perPage,end-start);
                PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,start/perPage+1).create());
                Canvas c=page.getCanvas();
                p.setTextAlign(Paint.Align.LEFT);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setColor(0xff134838);
                p.setTextSize(20);
                c.drawText(board.name,34,49,p);
                p.setTextSize(11);
                c.drawText("Completed   "+(progress?board.marks.size():0)+" / "+values.length+(board.hidden?"":"       Sum   "+board.fmt(progress?board.sum:0)+" / "+board.fmt(board.total)),34,70,p);
                p.setTextAlign(Paint.Align.CENTER);
                float w=527f/cols,h=Math.min(64,702f/Math.min(rows,26));
                p.setTextSize(11);
                p.setStrokeWidth(0.65f);
                for(int i=start;i<limit;i++){
                    float x=34+(i-start)%cols*w,y=86+(i-start)/cols*h;
                    p.setStyle(Paint.Style.STROKE);
                    p.setColor(0xff52665e);
                    c.drawRect(x,y,x+w,y+h,p);
                    if(progress&&board.done(i)){
                        p.setColor(0xff70a58b);
                        p.setStrokeWidth(2);
                        c.drawLine(x+3,y+3,x+w-3,y+h-3,p);
                        c.drawLine(x+3,y+h-3,x+w-3,y+3,p);
                        p.setStrokeWidth(0.65f);
                    }
                    p.setColor(Color.BLACK);
                    p.setStyle(Paint.Style.FILL);
                    String number=board.label(i);
                    p.setTextSize(Math.min(11,(w-3)/(number.length()*.6f)));
                    c.drawText(number,x+w/2,y+h/2+4,p);
                }
                p.setTextSize(10);
                c.drawText("Date  ___________________          Page "+(1+start/perPage),297,811,p);
                doc.finishPage(page);
                start=limit;
            }
            doc.writeTo(out);
        }finally{
            doc.close();
        }
    }
}

