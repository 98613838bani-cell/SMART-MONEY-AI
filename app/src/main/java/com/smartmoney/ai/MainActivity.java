package com.smartmoney.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;

public class MainActivity extends Activity {
    private int bg = Color.rgb(7, 10, 22);
    private int panel = Color.rgb(19, 25, 45);
    private int cyan = Color.rgb(67, 220, 255);
    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(color); t.setPadding(18, 14, 18, 14);
        return t;
    }
    private void card(LinearLayout root, String title, String value, String note) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(8, 8, 8, 8); box.setBackgroundColor(panel);
        TextView a=text(title,14,Color.LTGRAY), b=text(value,25,Color.WHITE), c=text(note,12,cyan);
        b.setTypeface(null, Typeface.BOLD); box.addView(a); box.addView(b); box.addView(c);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,8,0,8); root.addView(box,p);
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(bg);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(18,24,18,24);
        TextView brand=text("SMART MONEY AI",24,cyan); brand.setTypeface(null,Typeface.BOLD); root.addView(brand);
        root.addView(text("Your money, clearly organised",14,Color.LTGRAY));
        card(root,"TOTAL BALANCE","₹ 25,000","Demo balance • sample data only");
        card(root,"MONTHLY INCOME","₹ 18,000","Example income");
        card(root,"MONTHLY EXPENSES","₹ 7,500","Example expenses");
        TextView section=text("QUICK TOOLS",18,Color.WHITE); section.setTypeface(null,Typeface.BOLD); root.addView(section);
        card(root,"Money Manager","Income • Expenses","Track sample entries locally in this demo");
        card(root,"Savings Goals","Emergency fund • Travel","Set goals and monitor progress");
        card(root,"Investments Tracker","SIP • RD • FD • PF","Manual demo tracking only; no live prices or advice");
        card(root,"AI Money Insights","Spend thoughtfully","Demo insights based on sample figures");
        TextView disclaimer=text("DEMO APP: No real UPI payments, bank connection, or investment transactions are available.",12,Color.LTGRAY);
        root.addView(disclaimer);
        scroll.addView(root); setContentView(scroll);
    }
}
