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
import android.content.Intent;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(5, 7, 12);
    private final int panel = Color.rgb(18, 21, 29);
    private final int cyan = Color.rgb(245, 190, 70);
    private final int purple = Color.rgb(198, 142, 58);
    private final int muted = Color.rgb(157, 169, 190);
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
        TextView b = label(value, 23, Color.rgb(245, 247, 255), true);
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

    private void showMarketingKit() {
        String post = "✨ Welcome to SMART MONEY AI!\\n\\nA simple demo app to explore money tracking, savings goals and monthly overviews.\\n\\nTry the demo and share your feedback. This is not a bank, UPI or investment service. No real payments or guaranteed returns.\\n\\n#SmartMoneyAI #MoneyManagement";
        new AlertDialog.Builder(this)
            .setTitle("Marketing Starter Kit")
            .setMessage(post + "\\n\\nShare this draft only with people who may genuinely find it useful. Avoid spam or misleading income claims.")
            .setPositiveButton("Share draft", (d, w) -> {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT, post);
                startActivity(Intent.createChooser(share, "Share SMART MONEY AI post"));
            })
            .setNegativeButton("Close", null)
            .show();
    }

    private void showDemo(String feature) {
        Toast.makeText(this, feature + " — demo feature", Toast.LENGTH_SHORT).show();
    }

    private TextView action(String title) {
        TextView t = label(title, 13, Color.rgb(245, 190, 70), true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(12), dp(14), dp(12));
        t.setBackground(shape(Color.rgb(31, 29, 24), 14));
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
        TextView logo = label("S", 25, Color.WHITE, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(shape(Color.rgb(145, 100, 28), 15));
        header.addView(logo, params(48, 48));
        LinearLayout brandBox = column();
        brandBox.setPadding(dp(10), 0, 0, 0);
        brandBox.addView(label("SMART MONEY AI", 19, Color.rgb(245, 247, 255), true));
        addSpace(brandBox, 3);
        brandBox.addView(label("TRACKING  •  GOALS  •  INSIGHTS", 9, muted, true));
        header.addView(brandBox, new LinearLayout.LayoutParams(0, -2, 1));
        TextView profile = label("●", 18, cyan, true);
        profile.setGravity(Gravity.CENTER);
        profile.setBackground(shape(Color.rgb(31, 29, 24), 24));
        header.addView(profile, params(42, 42));
        root.addView(header);

        addSpace(root, 18);
        root.addView(label("Hello! Welcome back", 13, muted, false));
        addSpace(root, 3);
        root.addView(label("A smarter way to track your money", 21, Color.rgb(245, 247, 255), true));

        addSpace(root, 16);
        LinearLayout balance = column();
        balance.setPadding(dp(19), dp(19), dp(19), dp(19));
        GradientDrawable heroBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{Color.rgb(92, 65, 20), Color.rgb(42, 34, 22), Color.rgb(12, 15, 22)});
        heroBg.setCornerRadius(dp(23));
        heroBg.setStroke(dp(1), Color.rgb(245, 190, 70));
        balance.setBackground(heroBg);
        LinearLayout balanceTop = new LinearLayout(this);
        balanceTop.setGravity(Gravity.CENTER_VERTICAL);
        balanceTop.addView(label("OVERVIEW BALANCE  •  DEMO", 12, Color.rgb(224, 231, 255), true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView demo = label("● DEMO", 10, Color.WHITE, true);
        demo.setPadding(dp(9), dp(5), dp(9), dp(5));
        demo.setBackground(shape(Color.rgb(37, 33, 25), 18));
        balanceTop.addView(demo);
        balance.addView(balanceTop);
        addSpace(balance, 10);
        balance.addView(label("₹25,000", 34, Color.WHITE, true));
        addSpace(balance, 4);
        balance.addView(label("Sample balance • Not linked to a bank account", 10, Color.rgb(224, 231, 255), false));
        addSpace(balance, 17);
        TextView summary = label("VIEW SUMMARY  →", 11, Color.rgb(245, 190, 70), true);
        summary.setGravity(Gravity.CENTER);
        summary.setPadding(dp(13), dp(11), dp(13), dp(11));
        summary.setBackground(shape(Color.WHITE, 12));
        summary.setOnClickListener(v -> showMoneyManager());
        balance.addView(summary);
        root.addView(balance);

        addSpace(root, 20);
        LinearLayout bankHeader = new LinearLayout(this);
        bankHeader.setGravity(Gravity.CENTER_VERTICAL);
        bankHeader.addView(label("My Bank Accounts", 17, Color.rgb(245, 247, 255), true), new LinearLayout.LayoutParams(0, -2, 1));
        bankHeader.addView(label("DEMO VIEW", 10, cyan, true));
        root.addView(bankHeader);
        addSpace(root, 9);
        LinearLayout bankPanel = column();
        bankPanel.setPadding(dp(14), dp(14), dp(14), dp(14));
        bankPanel.setBackground(shape(panel, 19));
        LinearLayout bankTop = new LinearLayout(this);
        bankTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView bankGlyph = label("🏦", 25, cyan, true);
        bankGlyph.setGravity(Gravity.CENTER);
        bankGlyph.setBackground(shape(Color.rgb(37, 33, 25), 14));
        bankTop.addView(bankGlyph, params(50, 50));
        LinearLayout bankCopy = column();
        bankCopy.setPadding(dp(11), 0, 0, 0);
        bankCopy.addView(label("Bank discovery", 14, Color.WHITE, true));
        addSpace(bankCopy, 3);
        bankCopy.addView(label("Banks linked to your mobile number", 10, muted, false));
        bankTop.addView(bankCopy);
        bankPanel.addView(bankTop);
        addSpace(bankPanel, 12);
        bankPanel.addView(bankCard("State Bank of India", "SBI", cyan));
        addSpace(bankPanel, 7);
        bankPanel.addView(bankCard("HDFC Bank", "HDFC", purple));
        addSpace(bankPanel, 7);
        bankPanel.addView(bankCard("ICICI Bank", "ICICI", cyan));
        addSpace(bankPanel, 7);
        bankPanel.addView(bankCard("Axis Bank", "AXIS", purple));
        addSpace(bankPanel, 7);
        bankPanel.addView(bankCard("Punjab National Bank", "PNB", cyan));
        addSpace(bankPanel, 10);
        TextView discover = label("CHECK BANKS  →", 11, Color.rgb(5, 7, 12), true);
        discover.setGravity(Gravity.CENTER);
        discover.setPadding(dp(12), dp(12), dp(12), dp(12));
        discover.setBackground(shape(cyan, 12));
        discover.setOnClickListener(v -> showBankDiscoveryInfo());
        bankPanel.addView(discover);
        root.addView(bankPanel);

        addSpace(root, 20);
        LinearLayout section = new LinearLayout(this);
        section.setGravity(Gravity.CENTER_VERTICAL);
        section.addView(label("Money transfers", 17, Color.rgb(245, 247, 255), true), new LinearLayout.LayoutParams(0, -2, 1));
        section.addView(label("Demo mode", 10, muted, false));
        root.addView(section);
        addSpace(root, 10);
        LinearLayout transferRow = new LinearLayout(this);
        transferRow.setOrientation(LinearLayout.HORIZONTAL);
        transferRow.addView(serviceTile("➤", "Send Money", cyan), new LinearLayout.LayoutParams(0, -2, 1));
        transferRow.addView(serviceTile("▣", "Receive", purple), new LinearLayout.LayoutParams(0, -2, 1));
        transferRow.addView(serviceTile("▦", "Scan QR", cyan), new LinearLayout.LayoutParams(0, -2, 1));
        transferRow.addView(serviceTile("▤", "History", purple), new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(transferRow);

        addSpace(root, 18);
        root.addView(label("Recharge & bill payments", 17, Color.rgb(245, 247, 255), true));
        addSpace(root, 10);
        LinearLayout bills = new LinearLayout(this);
        bills.setOrientation(LinearLayout.HORIZONTAL);
        bills.addView(serviceTile("📱", "Mobile", cyan), new LinearLayout.LayoutParams(0, -2, 1));
        bills.addView(serviceTile("💡", "Electricity", purple), new LinearLayout.LayoutParams(0, -2, 1));
        bills.addView(serviceTile("📺", "DTH", cyan), new LinearLayout.LayoutParams(0, -2, 1));
        bills.addView(serviceTile("⋯", "More", purple), new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(bills);

        addSpace(root, 18);
        root.addView(label("Monthly overview", 17, Color.rgb(245, 247, 255), true));
        addSpace(root, 9);
        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout income = card("INCOME", "₹18,000", "This month", cyan);
        LinearLayout expense = card("EXPENSES", "₹7,500", "This month", purple);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, -2, 1);
        half.setMargins(0, 0, dp(6), 0);
        stats.addView(income, half);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, -2, 1);
        half2.setMargins(dp(6), 0, 0, 0);
        stats.addView(expense, half2);
        root.addView(stats);

        addSpace(root, 18);
        root.addView(label("Cash flow", 17, Color.rgb(245, 247, 255), true));
        addSpace(root, 9);
        LinearLayout chartCard = column();
        chartCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        chartCard.setBackground(shape(panel, 17));
        LinearLayout chartLegend = new LinearLayout(this);
        chartLegend.setOrientation(LinearLayout.HORIZONTAL);
        chartLegend.addView(label("● Income", 11, cyan, true));
        LinearLayout.LayoutParams legendGap = params(-2, -2);
        legendGap.setMargins(dp(16), 0, 0, 0);
        chartLegend.addView(label("● Expense", 11, purple, true), legendGap);
        chartCard.addView(chartLegend);
        addSpace(chartCard, 6);
        chartCard.addView(label("Monthly trend • sample data", 10, muted, false));
        addSpace(chartCard, 4);
        chartCard.addView(new CashFlowChart(this), params(-1, 150));
        root.addView(chartCard);

        addSpace(root, 18);
        root.addView(label("Manage your money", 17, Color.rgb(245, 247, 255), true));
        addSpace(root, 9);
        addTool(root, "Money Manager", "Income and expense tracking", cyan);
        addTool(root, "Savings Goals", "Plan goals and follow progress", purple);
        addTool(root, "Mutual Fund Tracker", "Manual investment notes • Demo only", cyan);
        addTool(root, "SIP Tracker", "Installment amount and next date notes", purple);
        addTool(root, "PF Tracker", "Manual PF balance and deposit notes", cyan);
        addTool(root, "RD Tracker", "Recurring deposit notes and maturity date", purple);
        addTool(root, "FD Tracker", "Deposit, interest and maturity notes", cyan);
        addTool(root, "Insurance Tracker", "Premium and renewal date notes • No policy lookup", purple);
        addTool(root, "Payment Voice Demo", "Test a simulated received announcement", cyan);
        addTool(root, "AI Money Insights", "Simple insights from demo figures", purple);
        addTool(root, "Marketing Starter Kit", "Review and share an honest promo draft", cyan);

        TextView note = label("SAFE DEMO • No real UPI payments, bank connections, live investments or financial advice. All amounts shown are sample data.", 10, muted, false);
        note.setGravity(Gravity.CENTER);
        root.addView(note);

        LinearLayout appShell = column();
        appShell.setBackgroundColor(bg);
        appShell.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout bottomNav = new LinearLayout(this);
        bottomNav.setGravity(Gravity.CENTER);
        bottomNav.setBackgroundColor(Color.rgb(10, 12, 17));
        bottomNav.setPadding(dp(5), dp(9), dp(5), dp(9));
        bottomNav.addView(navItem("⌂", "Home", true), new LinearLayout.LayoutParams(0, -2, 1));
        bottomNav.addView(navItem("▤", "History", false), new LinearLayout.LayoutParams(0, -2, 1));
        bottomNav.addView(navItem("▣", "Profile", false), new LinearLayout.LayoutParams(0, -2, 1));
        appShell.addView(bottomNav);
        scroll.addView(root);
        setContentView(appShell);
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
        icon.setBackground(shape(Color.rgb(37, 33, 25), 13));
        item.addView(icon, params(46, 46));

        LinearLayout words = column();
        words.addView(label(title, 15, Color.rgb(245, 247, 255), true));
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
            else if (title.equals("Marketing Starter Kit")) showMarketingKit();
            else if (title.equals("Send Money") || title.equals("Receive Money") || title.equals("Scan QR") || title.equals("Transaction History")) showPaymentDemo(title);
            else if (title.endsWith("Tracker")) showTrackerDialog(title);
            else showDemo(title);
        });
        LinearLayout.LayoutParams p = params(-1, -2);
        p.setMargins(0, 0, 0, dp(9));
        root.addView(item, p);
    }


    private View bankCard(String bankName, String shortName, int accent) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(9), dp(10), dp(9));
        row.setBackground(shape(Color.rgb(29, 28, 25), 13));
        TextView badge = label(shortName, 10, accent, true);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(shape(Color.rgb(48, 41, 29), 10));
        row.addView(badge, params(48, 38));
        TextView name = label(bankName, 12, Color.rgb(240, 244, 255), true);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, -2, 1);
        nameParams.setMargins(dp(10), 0, dp(4), 0);
        row.addView(name, nameParams);
        TextView status = label("DEMO", 9, cyan, true);
        row.addView(status);
        row.setOnClickListener(v -> showBankDiscoveryInfo());
        return row;
    }

    private void showBankDiscoveryInfo() {
        new AlertDialog.Builder(this)
            .setTitle("Bank discovery • Demo")
            .setMessage("These are sample bank names only. SMART MONEY AI is not connected to NPCI, UPI or any bank service, so it cannot detect which accounts are actually linked to your mobile number. No account number, OTP, UPI PIN or password is requested.")
            .setPositiveButton("OK", null)
            .show();
    }

    private View serviceTile(String symbol, String title, int accent) {
        LinearLayout tile = column();
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(3), dp(10), dp(3), dp(8));
        TextView icon = label(symbol, 21, accent, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(Color.rgb(37, 33, 25), 16));
        tile.addView(icon, params(48, 48));
        addSpace(tile, 6);
        TextView name = label(title, 10, Color.rgb(235, 241, 255), true);
        name.setGravity(Gravity.CENTER);
        tile.addView(name);
        tile.setOnClickListener(v -> {
            if (title.equals("Send Money")) showPaymentDemo("Send Money");
            else if (title.equals("Receive")) showPaymentDemo("Receive Money");
            else if (title.equals("Scan QR")) showPaymentDemo("Scan QR");
            else if (title.equals("History")) showPaymentDemo("Transaction History");
            else showDemo(title + " • Demo");
        });
        return tile;
    }

    private View navItem(String symbol, String title, boolean selected) {
        LinearLayout item = column();
        item.setGravity(Gravity.CENTER);
        TextView icon = label(symbol, 20, selected ? cyan : muted, true);
        icon.setGravity(Gravity.CENTER);
        item.addView(icon);
        TextView text = label(title, 10, selected ? cyan : muted, selected);
        item.addView(text);
        item.setOnClickListener(v -> {
            if (title.equals("History")) showPaymentDemo("Transaction History");
            else if (title.equals("Profile")) showDemo("Profile");
            else Toast.makeText(this, "Home", Toast.LENGTH_SHORT).show();
        });
        return item;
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
            paint.setColor(Color.rgb(48, 59, 82));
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
