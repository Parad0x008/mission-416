package app.mission.grid416;
import android.app.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

final class Actions {
    static void show(Main a,Board b){
        float scale=a.getResources().getDisplayMetrics().density;
        int gap=Math.round(scale*4);
        Dialog dialog=new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ScrollView scroll=new ScrollView(a);
        scroll.setBackground(a.getDrawable(R.drawable.panel));
        LinearLayout box=new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(4*gap,4*gap,4*gap,4*gap);
        scroll.addView(box);
        TextView title=new TextView(a);
        title.setText(b.name);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextSize(21);
        title.setTextColor(a.getColor(R.color.ink));
        title.setPadding(gap,gap,gap,4*gap);
        box.addView(title);
        String[] names={"Switch grid","New grid","Edit grid","Progress PDF","Blank PDF","Backup","Restore","Reset","Delete"};
        int[] icons={R.drawable.action0,R.drawable.action1,R.drawable.action2,R.drawable.action3,R.drawable.action4,R.drawable.action5,R.drawable.action6,R.drawable.action7,R.drawable.action8};
        int[] actions={0,1,7,2,3,4,5,6,8};
        LinearLayout row=null;
        for(int i=0;i<actions.length;i++){
            if(i%3==0){row=new LinearLayout(a);box.addView(row);}
            int action=actions[i];
            TextView tile=new TextView(a);
            tile.setText(names[i]);
            tile.setGravity(Gravity.CENTER);
            tile.setTextSize(13);
            tile.setMinHeight(22*gap);
            tile.setPadding(gap,3*gap,gap,3*gap);
            Drawable icon=a.getDrawable(icons[i]).mutate();
            int ink=a.getColor(R.color.ink);
            if(action==8){
                ink=(a.getResources().getConfiguration().uiMode&48)==32?0xffffa599:0xffb33226;
                icon.setTint(ink);
            }
            tile.setTextColor(ink);
            tile.setCompoundDrawablesWithIntrinsicBounds(null,icon,null,null);
            tile.setCompoundDrawablePadding(2*gap);
            tile.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33009966),a.getDrawable(R.drawable.plain),null));
            if(b.id.equals("original")&&(action==7||action==8)){
                tile.setAlpha(.38f);tile.setEnabled(false);
            }else tile.setOnClickListener(v->{dialog.dismiss();a.action(action);});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
            lp.setMargins(gap,gap,gap,gap);
            row.addView(tile,lp);
        }
        dialog.setContentView(scroll);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();
        dialog.getWindow().setLayout(Math.min(a.getResources().getDisplayMetrics().widthPixels-6*gap,120*gap),-2);
    }
}
