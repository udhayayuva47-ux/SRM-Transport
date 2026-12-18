package com.srmtransport.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    DB db; LinearLayout root, body; int navy=Color.rgb(16,36,58), orange=Color.rgb(242,140,40);
    public void onCreate(Bundle b){super.onCreate(b); db=new DB(this); home();}
    TextView txt(String s,int size){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(Color.WHITE); t.setPadding(12,10,12,10); return t; }
    Button btn(String s){ Button b=new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(orange)); return b; }
    void shell(String title){
        root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.rgb(245,247,250));
        TextView h=txt("🚛  SRM TRANSPORT\n"+title,21); h.setBackgroundColor(navy); root.addView(h);
        ScrollView sc=new ScrollView(this); body=new LinearLayout(this); body.setPadding(14,12,14,20); body.setOrientation(1); sc.addView(body); root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=new LinearLayout(this); nav.setBackgroundColor(navy);
        String[] names={"Home","Trips","Expenses","Trucks","Reports"};
        for(String n:names){ Button x=new Button(this); x.setText(n); x.setTextSize(10); x.setTextColor(Color.WHITE); x.setBackgroundColor(navy); x.setOnClickListener(v->{ if(n.equals("Home"))home(); else if(n.equals("Trips"))trips(); else if(n.equals("Expenses"))expenses(); else if(n.equals("Trucks"))trucks(); else reports(); }); nav.addView(x,new LinearLayout.LayoutParams(0,-2,1));}
        root.addView(nav); setContentView(root);
    }
    void label(String s){TextView t=new TextView(this);t.setText(s);t.setTextColor(navy);t.setTextSize(16);t.setPadding(6,14,6,5);body.addView(t);}
    void line(String s){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.DKGRAY);t.setTextSize(15);t.setPadding(8,8,8,8);body.addView(t);}
    void action(String s,Runnable r){Button b=btn(s);body.addView(b);b.setOnClickListener(v->r.run());}
    void home(){
        shell("Truck Income & Expense Manager");
        double income=db.sum("income"), expense=db.sum("expense");
        label("BUSINESS OVERVIEW");
        line("Total Trip Income     ₹ "+money(income));
        line("Total Expenses         ₹ "+money(expense));
        TextView p=txt("NET PROFIT     ₹ "+money(income-expense),20);p.setBackgroundColor(navy);body.addView(p);
        label("QUICK ACTIONS"); action("+ Add Trip Income",()->tripForm()); action("+ Add Expense",()->expenseForm()); action("+ Add Truck",()->truckForm());
        label("RECENT ACTIVITY"); showRows("SELECT date,category,amount,kind,truck FROM entries ORDER BY id DESC LIMIT 8");
    }
    String money(double n){return String.format(Locale.US,"%,.2f",n);}
    void trips(){shell("Trip Income"); action("+ Add Trip Income",()->tripForm()); showRows("SELECT date,category,amount,kind,truck FROM entries WHERE kind='income' ORDER BY id DESC");}
    void expenses(){shell("Expenses"); action("+ Add Expense",()->expenseForm()); showRows("SELECT date,category,amount,kind,truck FROM entries WHERE kind='expense' ORDER BY id DESC");}
    void trucks(){shell("My Trucks"); action("+ Add Truck",()->truckForm()); Cursor c=db.getReadableDatabase().rawQuery("SELECT number,driver FROM trucks ORDER BY id DESC",null); while(c.moveToNext())line("🚚 "+c.getString(0)+"   | Driver: "+c.getString(1)); c.close();}
    void reports(){shell("Reports"); double i=db.sum("income"),e=db.sum("expense"); label("ALL-TIME SUMMARY"); line("Income: ₹ "+money(i));line("Expenses: ₹ "+money(e));line("Profit / Loss: ₹ "+money(i-e)); action("Export CSV report",()->exportCsv());}
    void showRows(String q){Cursor c=db.getReadableDatabase().rawQuery(q,null); while(c.moveToNext()){String date=c.getString(0),cat=c.getString(1);double a=c.getDouble(2);String kind=c.getString(3),truck=c.getString(4);line(date+" • "+cat+" • ₹"+money(a)+" • "+truck);}c.close();}
    EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);body.addView(e);return e;}
    String val(EditText e){return e.getText().toString().trim();}
    void tripForm(){
        shell("Add Trip Income"); EditText date=field("Date (YYYY-MM-DD)");date.setText(today()); EditText truck=field("Truck number");EditText from=field("From");EditText to=field("To");EditText party=field("Customer / Party");EditText amount=field("Trip income ₹");EditText note=field("Notes (optional)");
        action("SAVE TRIP",()->{if(val(truck).isEmpty()||val(amount).isEmpty()){msg("Truck number and amount required");return;} db.add("income","Trip: "+val(from)+" → "+val(to)+" / "+val(party),num(val(amount)),val(date),val(truck),val(note));msg("Trip saved");home();});
    }
    void expenseForm(){
        shell("Add Expense"); EditText date=field("Date (YYYY-MM-DD)");date.setText(today()); EditText truck=field("Truck number"); EditText cat=field("Expense type: Diesel / Toll / Bata / Repair");EditText amount=field("Amount ₹");EditText note=field("Details");
        action("SAVE EXPENSE",()->{if(val(truck).isEmpty()||val(amount).isEmpty()||val(cat).isEmpty()){msg("Truck, category and amount required");return;}db.add("expense",val(cat),num(val(amount)),val(date),val(truck),val(note));msg("Expense saved");home();});
    }
    void truckForm(){
        shell("Add Truck");EditText no=field("Truck registration number");EditText driver=field("Driver name");EditText phone=field("Driver phone");EditText model=field("Truck model");
        action("SAVE TRUCK",()->{if(val(no).isEmpty()){msg("Truck number required");return;}ContentValues v=new ContentValues();v.put("number",val(no));v.put("driver",val(driver));v.put("phone",val(phone));v.put("model",val(model));db.getWritableDatabase().insert("trucks",null,v);msg("Truck saved");trucks();});
    }
    double num(String s){try{return Double.parseDouble(s.replace(",",""));}catch(Exception e){return -1;}}
    String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
    void msg(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    void exportCsv(){
        try{
            Cursor c=db.getReadableDatabase().rawQuery("SELECT date,kind,category,amount,truck,note FROM entries ORDER BY date DESC",null);
            StringBuilder out=new StringBuilder("Date,Type,Category,Amount,Truck,Notes\n");
            while(c.moveToNext()){for(int k=0;k<6;k++){String x=c.getString(k)==null?"":c.getString(k).replace("\"","\"\"");out.append("\"").append(x).append("\"");if(k<5)out.append(",");}out.append("\n");}c.close();
            Intent in=new Intent(Intent.ACTION_SEND);in.setType("text/csv");in.putExtra(Intent.EXTRA_SUBJECT,"SRM TRANSPORT Report");in.putExtra(Intent.EXTRA_TEXT,out.toString());startActivity(Intent.createChooser(in,"Share CSV report"));
        }catch(Exception e){msg("Export failed");}
    }
    static class DB extends SQLiteOpenHelper{
        DB(Context c){super(c,"srm_transport.db",null,1);}
        public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE entries(id INTEGER PRIMARY KEY AUTOINCREMENT,date TEXT,kind TEXT,category TEXT,amount REAL,truck TEXT,note TEXT)");d.execSQL("CREATE TABLE trucks(id INTEGER PRIMARY KEY AUTOINCREMENT,number TEXT,driver TEXT,phone TEXT,model TEXT)");}
        public void onUpgrade(SQLiteDatabase d,int a,int b){}
        void add(String kind,String cat,double amount,String date,String truck,String note){ContentValues v=new ContentValues();v.put("date",date);v.put("kind",kind);v.put("category",cat);v.put("amount",amount);v.put("truck",truck);v.put("note",note);getWritableDatabase().insert("entries",null,v);}
        double sum(String kind){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(amount),0) FROM entries WHERE kind=?",new String[]{kind});c.moveToFirst();double x=c.getDouble(0);c.close();return x;}
    }
}
