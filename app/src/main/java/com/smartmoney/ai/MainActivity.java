package com.smartmoney.ai;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.speech.tts.TextToSpeech;
import java.util.Locale;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(246, 243, 250);
    private final int panel = Color.rgb(255, 255, 255);
    private final int cyan = Color.rgb(95, 37, 159);
    private final int purple = Color.rgb(142, 68, 173);
    private final int muted = Color.rgb(112, 105, 120);
    private SharedPreferences recordsStore;
    private final List<String> records = new ArrayList<>();
    private final List<String> trackerRecords = new ArrayList<>();
    private TextToSpeech voice;
    private boolean voiceReady = false;

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams params(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }

    private void addSpace(LinearLayout root, int height) {
        root.addView(new View(this), params(1, height));
    }

    private LinearLayout card(String title, String value, String detail, int accent) {
        LinearLayout box = column();
        box.setPadding(dp(16), dp(15), dp(16), dp(15));
        box.setBackground(shape(panel, 18));
        TextView a = label(title, 12, muted, true);
        TextView b = label(value, 23, Color.rgb(39, 31, 48), true);
        TextView c = label(detail, 11, accent, false);
        box.addView(a);
        addSpace(box, 7);
        box.addView(b);
        addSpace(box, 5);
        box.addView(c);
        return box;
    }

    private void saveRecord(String kind, String amount) {
        String entry = kind + " | ₹" + amount;
        records.add(0, entry);
        StringBuilder saved = new StringBuilder();
        for (String item : records) saved.append(item.replace("\n", " ")).append("\n");
        recordsStore.edit().putString("records", saved.toString()).apply();
        Toast.makeText(this, entry + " saved on this device (Demo)", Toast.LENGTH_LONG).show();
    }

    private void showMoneyManager() {
        StringBuilder history = new StringBuilder();
        if (records.isEmpty()) history.append("No saved records yet.\nAdd a sample income or expense to begin.");
        else for (String item : records) history.append("• ").append(item).append("\n");
        new AlertDialog.Builder(this)
            .setTitle("Money Manager • Saved on this device")
            .setMessage(history.toString())
            .setPositiveButton("Add Income", (d, w) -> showAmountDialog("Add Income", "Income"))
            .setNeutralButton("Add Expense", (d, w) -> showAmountDialog("Add Expense", "Expense"))
            .setNegativeButton("Close", null)
            .show();
    }

    private void showAmountDialog(String heading, String kind) {
        EditText input = new EditText(this);
        input.setHint("Enter sample amount (₹)");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        new AlertDialog.Builder(this)
            .setTitle(heading + " (Demo)")
            .setMessage("Enter a sample amount. This stays on this demo screen only.")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (dialog, which) -> {
                String amount = input.getText().toString().trim();
                if (amount.isEmpty()) {
                    Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
                } else {
                    saveRecord(kind, amount);
                }
            }).show();
    }

    private void showTrackerDialog(String tracker) {
        EditText input = new EditText(this);
        input.setHint("Example: Monthly amount ₹500 • Notes • Next date");
        input.setMinLines(2);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        new AlertDialog.Builder(this)
            .setTitle(tracker + " • Manual Demo Tracker")
            .setMessage("Add non-sensitive sample notes only. Do not enter policy numbers, account numbers, passwords or OTPs. No live account lookup is connected.")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save Note", (d, w) -> {
                String value = input.getText().toString().trim();
                if (!value.isEmpty()) {
                    String entry = tracker + ": " + value.replace("\\n", " ");
                    trackerRecords.add(0, entry);
                    StringBuilder all = new StringBuilder();
                    for (String item : trackerRecords) all.append(item).append("\\n");
                    recordsStore.edit().putString("trackers", all.toString()).apply();
                    Toast.makeText(this, "Demo tracking note saved on this device", Toast.LENGTH_LONG).show();
                }
            }).show();
    }

    private void showPaymentDemo(String mode) {
        String message;
        if (mode.equals("Send Money")) {
            message = "Demo screen only. Choose a sample amount to preview a payment. No money will be sent and no UPI ID or bank details are collected.";
        } else if (mode.equals("Receive Money")) {
            message = "Demo receive screen. This does not create a real payment request or receive money.";
        } else if (mode.equals("Scan QR")) {
            message = "QR scanning is a visual demo placeholder. No QR code is scanned and no payment is made.";
        } else {
            StringBuilder history = new StringBuilder("DEMO TRANSACTION HISTORY\\n\\n");
            if (records.isEmpty()) history.append("No demo transactions yet.");
            else for (String item : records) history.append("• ").append(item).append(" (Demo)\\n");
            message = history.toString();
        }
        new AlertDialog.Builder(this)
            .setTitle(mode + " • Demo")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show();
    }

    private void showVoiceDemo() {
        new AlertDialog.Builder(this)
            .setTitle("Payment Voice • Demo")
            .setMessage("This is only a simulated announcement. It does not confirm a real UPI payment.")
            .setPositiveButton("Test Received Voice", (d, w) -> speakReceived())
            .setNegativeButton("Close", null)
            .show();
    }

    private void speakReceived() {
        if (voiceReady && voice != null) {
            int result = voice.setLanguage(new Locale("en", "IN"));
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                voice.setLanguage(Locale.ENGLISH);
            }
            voice.speak("Demo. Five hundred rupees received. This is not a real payment.", TextToSpeech.QUEUE_FLUSH, null, "demo-payment-received");
        } else {
            Toast.makeText(this, "Voice engine is getting ready. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showGoalDialog() {
        EditText input = new EditText(this);
        input.setHint("Example: Save for a bicycle");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        new AlertDialog.Builder(this)
            .setTitle("Create Savings Goal")
            .setMessage("Add a sample goal name. No money is transferred or stored.")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Create", (dialog, which) -> {
                String goal = input.getText().toString().trim();
                if (goal.isEmpty()) goal = "My savings goal";
                Toast.makeText(this, "Goal created: " + goal + " (Demo)", Toast.LENGTH_LONG).show();
            }).show();
    }

    private void showDemo(String feature) {
        Toast.makeText(this, feature + " — demo feature", Toast.LENGTH_SHORT).show();
    }

    private TextView action(String title) {
        TextView t = label(title, 13, Color.WHITE, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(12), dp(14), dp(12));
        t.setBackground(shape(Color.rgb(241, 233, 249), 14));
        t.setOnClickListener(v -> {
            if (title.contains("Income")) showAmountDialog("Add Income", "Income");
            else if (title.contains("Expense")) showAmountDialog("Add Expense", "Expense");
            else showDemo(title);
        });
        return t;
    }

    private String iconFor(String title) {
        if (title.equals("Money Manager")) return "💼";
        if (title.equals("Savings Goals")) return "🎯";
        if (title.equals("Mutual Fund Tracker")) return "📊";
        if (title.equals("SIP Tracker")) return "📅";
        if (title.equals("PF Tracker")) return "🏦";
        if (title.equals("RD Tracker")) return "🔁";
        if (title.equals("FD Tracker")) return "💰";
        if (title.equals("Insurance Tracker")) return "🛡️";
        if (title.equals("Send Money")) return "➤";
        if (title.equals("Receive Money")) return "⬇";
        if (title.equals("Scan QR")) return "▦";
        if (title.equals("Transaction History")) return "🧾";
        if (title.equals("Payment Voice Demo")) return "🔊";
        if (title.equals("AI Money Insights")) return "✨";
        return "●";
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        recordsStore = getSharedPreferences("smart_money_demo_records", MODE_PRIVATE);
        String savedTrackers = recordsStore.getString("trackers", "");
        if (savedTrackers != null && !savedTrackers.isEmpty()) {
            for (String line : savedTrackers.split("\\n")) if (!line.trim().isEmpty()) trackerRecords.add(line.trim());
        }
        voice = new TextToSpeech(this, status -> {
            voiceReady = status == TextToSpeech.SUCCESS;
            if (voiceReady) voice.setLanguage(Locale.ENGLISH);
        });
        String savedRecords = recordsStore.getString("records", "");
        if (savedRecords != null && !savedRecords.isEmpty()) {
            for (String line : savedRecords.split("\\n")) if (!line.trim().isEmpty()) records.add(line.trim());
        }
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);

        LinearLayout root = column();
        root.setPadding(dp(16), dp(16), dp(16), dp(24));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout brandBox = column();
        TextView brand = label("SMART MONEY AI", 22, cyan, true);
        TextView subtitle = label("PAYMENTS  •  MONEY  •  SAVINGS", 9, muted, true);
        brandBox.addView(brand);
        addSpace(brandBox, 3);
        brandBox.addView(subtitle);
        header.addView(brandBox, new LinearLayout.LayoutParams(0, -2, 1));
        TextView demo = label("● DEMO", 11, Color.WHITE, true);
        demo.setPadding(dp(12), dp(7), dp(12), dp(7));
        demo.setBackground(shape(Color.rgb(103, 61, 168), 20));
        header.addView(demo);
        root.addView(header);

        addSpace(root, 22);
        LinearLayout balance = column();
        balance.setPadding(dp(19), dp(19), dp(19), dp(19));
        GradientDrawable heroBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{Color.rgb(111, 49, 171), Color.rgb(91, 37, 145), Color.rgb(68, 28, 111)});
        heroBg.setCornerRadius(dp(24));
        heroBg.setStroke(dp(1), Color.rgb(180, 140, 211));
        balance.setBackground(heroBg);
        balance.addView(label("MY BALANCE  •  DEMO", 12, Color.rgb(199, 222, 242), true));
        addSpace(balance, 8);
        balance.addView(label("₹25,000", 36, Color.WHITE, true));
        addSpace(balance, 5);
        balance.addView(label("↗  Sample demo balance  •  Not real account data", 11, Color.rgb(238, 222, 255), false));
        addSpace(balance, 15);
        TextView viewDetails = action("VIEW MONEY SUMMARY  →");
        balance.addView(viewDetails);
        root.addView(balance);

        addSpace(root, 20);
        root.addView(label("MONTHLY SUMMARY", 16, Color.WHITE, true));
        addSpace(root, 10);

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout income = card("INCOME", "₹18,000", "This month", cyan);
        LinearLayout expense = card("EXPENSES", "₹7,500", "This month", purple);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, -2, 1);
        half.setMargins(0, 0, dp(7), 0);
        stats.addView(income, half);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, -2, 1);
        half2.setMargins(dp(7), 0, 0, 0);
        stats.addView(expense, half2);
        root.addView(stats);

        addSpace(root, 20);
        root.addView(label("CASH FLOW", 16, Color.WHITE, true));
        addSpace(root, 8);
        LinearLayout chartCard = column();
        chartCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        chartCard.setBackground(shape(panel, 18));
        LinearLayout chartLegend = new LinearLayout(this);
        chartLegend.setOrientation(LinearLayout.HORIZONTAL);
        chartLegend.addView(label("● Income", 11, cyan, true));
        LinearLayout.LayoutParams legendGap = params(-2, -2);
        legendGap.setMargins(dp(16), 0, 0, 0);
        chartLegend.addView(label("● Expense", 11, purple, true), legendGap);
        chartCard.addView(chartLegend);
        addSpace(chartCard, 6);
        chartCard.addView(label("Monthly trend • sample figures", 10, muted, false));
        addSpace(chartCard, 4);
        chartCard.addView(new CashFlowChart(this), params(-1, 164));
        root.addView(chartCard);

        addSpace(root, 20);
        root.addView(label("QUICK ACTIONS", 16, Color.WHITE, true));
        addSpace(root, 10);
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        TextView addIncome = action("+  Add Income");
        TextView addExpense = action("−  Add Expense");
        LinearLayout.LayoutParams act1 = new LinearLayout.LayoutParams(0, -2, 1);
        act1.setMargins(0, 0, dp(6), 0);
        LinearLayout.LayoutParams act2 = new LinearLayout.LayoutParams(0, -2, 1);
        act2.setMargins(dp(6), 0, 0, 0);
        actions.addView(addIncome, act1);
        actions.addView(addExpense, act2);
        root.addView(actions);

        addSpace(root, 20);
        root.addView(label("YOUR TOOLS", 16, Color.WHITE, true));
        addSpace(root, 10);
        addTool(root, "Money Manager", "Income and expense tracking", cyan);
        addTool(root, "Savings Goals", "Plan goals and follow progress", purple);
        addTool(root, "Mutual Fund Tracker", "Manual investment notes • Demo only", cyan);
        addTool(root, "SIP Tracker", "Installment amount and next date notes", purple);
        addTool(root, "PF Tracker", "Manual PF balance and deposit notes", cyan);
        addTool(root, "RD Tracker", "Recurring deposit notes and maturity date", purple);
        addTool(root, "FD Tracker", "Deposit, interest and maturity notes", cyan);
        addTool(root, "Insurance Tracker", "Premium and renewal date notes • No policy lookup", purple);
        addTool(root, "Send Money", "PhonePe-style payment preview • Demo only", cyan);
        addTool(root, "Receive Money", "Simulated receive screen • No real payment", purple);
        addTool(root, "Scan QR", "QR scan preview • Demo only", cyan);
        addTool(root, "Transaction History", "View locally saved demo entries", purple);
        addTool(root, "Payment Voice Demo", "Test a simulated payment received announcement", cyan);
        addTool(root, "AI Money Insights", "Simple insights from demo figures", purple);

        addSpace(root, 18);
        TextView note = label("SAFE DEMO • No real UPI payments, bank connections, live investments or financial advice. All amounts shown are sample data.", 10, muted, false);
        note.setGravity(Gravity.CENTER);
        root.addView(note);

        scroll.addView(root);
        setContentView(scroll);
    }

    @Override protected void onDestroy() {
        if (voice != null) {
            voice.stop();
            voice.shutdown();
        }
        super.onDestroy();
    }

    private void addTool(LinearLayout root, String title, String detail, int accent) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(13), dp(13), dp(13), dp(13));
        item.setBackground(shape(panel, 16));

        TextView icon = label(iconFor(title), 21, accent, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(Color.rgb(245, 238, 250), 13));
        item.addView(icon, params(46, 46));

        LinearLayout words = column();
        words.addView(label(title, 15, Color.WHITE, true));
        addSpace(words, 4);
        words.addView(label(detail, 11, muted, false));
        LinearLayout.LayoutParams wordParams = new LinearLayout.LayoutParams(0, -2, 1);
        wordParams.setMargins(dp(12), 0, dp(6), 0);
        item.addView(words, wordParams);

        TextView arrow = label("›", 26, accent, true);
        item.addView(arrow);
        item.setOnClickListener(v -> {
            if (title.equals("Money Manager")) showMoneyManager();
            else if (title.equals("Savings Goals")) showGoalDialog();
            else if (title.equals("Payment Voice Demo")) showVoiceDemo();
            else if (title.equals("Send Money") || title.equals("Receive Money") || title.equals("Scan QR") || title.equals("Transaction History")) showPaymentDemo(title);
            else if (title.endsWith("Tracker")) showTrackerDialog(title);
            else showDemo(title);
        });
        LinearLayout.LayoutParams p = params(-1, -2);
        p.setMargins(0, 0, 0, dp(9));
        root.addView(item, p);
    }

    private class CashFlowChart extends View {
        private final Paint paint = new Paint(3);
        CashFlowChart(Activity context) { super(context); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            float left = dp(25), right = w - dp(12), top = dp(12), bottom = h - dp(25);
            paint.setStrokeWidth(dp(1));
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(Color.rgb(230, 224, 235));
            for (int i = 0; i < 4; i++) {
                float y = top + (bottom - top) * i / 3f;
                canvas.drawLine(left, y, right, y, paint);
            }
            float[] income = {0.48f,0.64f,0.57f,0.79f,0.68f,0.92f};
            float[] expense = {0.26f,0.34f,0.31f,0.45f,0.38f,0.43f};
            float gap = (right - left) / (income.length - 1);
            Path incomePath = new Path(), expensePath = new Path();
            for (int i = 0; i < income.length; i++) {
                float x = left + gap * i;
                float iy = bottom - (bottom - top) * income[i];
                float ey = bottom - (bottom - top) * expense[i];
                if (i == 0) { incomePath.moveTo(x, iy); expensePath.moveTo(x, ey); }
                else { incomePath.lineTo(x, iy); expensePath.lineTo(x, ey); }
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(3));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(cyan);
            canvas.drawPath(incomePath, paint);
            paint.setColor(purple);
            canvas.drawPath(expensePath, paint);
            paint.setStyle(Paint.Style.FILL);
            String[] months = {"JUL","AUG","SEP","OCT","NOV","DEC"};
            paint.setTextSize(dp(9));
            paint.setTextAlign(Paint.Align.CENTER);
            for (int i = 0; i < months.length; i++) {
                float x = left + gap * i;
                float iy = bottom - (bottom - top) * income[i];
                float ey = bottom - (bottom - top) * expense[i];
                paint.setColor(cyan); canvas.drawCircle(x, iy, dp(3), paint);
                paint.setColor(purple); canvas.drawCircle(x, ey, dp(3), paint);
                paint.setColor(muted); canvas.drawText(months[i], x, h - dp(6), paint);
            }
        }
    }
}
