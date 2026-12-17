package com.example.slot;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Random;
import java.util.function.IntConsumer;

public class MainActivity extends Activity {
    private static final long DAUER = 2000; // pro Kästchen in ms

    private static final String[] FARBEN =
        {"Hellblau", "Grün", "Blau", "Lila", "Rot", "Gelb", "Türkis"};
    private static final int[] WERTE =
        {0xFF81D4FA, 0xFF2E7D32, 0xFF1E56D6, 0xFF8E24AA, 0xFFD32F2F, 0xFFFDD835, 0xFF00BFA5};
    // gleiche Reihenfolge wie FARBEN
    private static final String[] NAMEN = {
        "Shelly",
        "Barley,Brock,Bull,Colt,El Primo,Nita,Poco,Rosa",
        "8-Bit,Carl,Darryl,Dynamike,Gus,Jacky,Jessie,Penny,Rico,Tick",
        "Angelo,Ash,Bea,Belle,Berry,Bibi,Bo,Bolt,Bonnie,Colette,Edgar,Emz,Frank,Gale,Griff,Grom,Hank,Larry & Lawrie,Lola,Maisie,Mandy,Meeple,Nani,Pam,Pearl,Piper,Sam,Shade,Stu,Trunk",
        "Alli,Buster,Buzz,Byron,Charlie,Chuck,Clancy,Cosmo,Damian,Doug,Eve,Fang,Finx,Gene,Gigi,Glowy,Gray,Jae-Yong,Janet,Juju,Lily,Lou,Lumi,Max,Melodie,Mico,Mina,Moe,Mr. P,Mortis,Najia,Ollie,Otis,R-T,Rey,Ruby,Ruffs,Sprout,Squeak,Starr Nova,Tara,Vince,Wendy,Willow,Ziggy",
        "Amber,Chester,Cordelius,Crow,Draco,Kenji,Kit,Leon,Meg,Nori,Pierce,Sandy,Spike,Surge,Thunder Frogs",
        "Kaze,Sirius"
    };

    private final Random zufall = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final TextView[] texte = new TextView[3];
    private final FrameLayout[] kaesten = new FrameLayout[3];
    private Button knopf;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout seite = new LinearLayout(this);
        seite.setOrientation(LinearLayout.VERTICAL);
        seite.setGravity(Gravity.CENTER);
        seite.setPadding(dp(12), dp(12), dp(12), dp(12));
        seite.setBackgroundColor(0xFF2B0A12);

        LinearLayout reihe = new LinearLayout(this);
        for (int k = 0; k < 3; k++) {
            kaesten[k] = new FrameLayout(this);
            texte[k] = new TextView(this);
            texte[k].setGravity(Gravity.CENTER);
            texte[k].setTypeface(Typeface.DEFAULT_BOLD);
            texte[k].setPadding(dp(8), dp(8), dp(8), dp(8));
            texte[k].setAutoSizeTextTypeUniformWithConfiguration(8, 32, 1, TypedValue.COMPLEX_UNIT_SP);
            kaesten[k].addView(texte[k], new FrameLayout.LayoutParams(-1, -1));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(150), 1);
            p.setMargins(dp(4), 0, dp(4), 0);
            reihe.addView(kaesten[k], p);
            zeige(k, "?", -1);
        }
        seite.addView(reihe, new LinearLayout.LayoutParams(-1, -2));

        knopf = new Button(this);
        knopf.setText("START");
        knopf.setTextSize(26);
        knopf.setOnClickListener(v -> starten());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(200), dp(80));
        p.topMargin = dp(40);
        seite.addView(knopf, p);
        setContentView(seite);
    }

    private void starten() {
        knopf.setEnabled(false);
        int f = zufall.nextInt(FARBEN.length);
        String[] namen = NAMEN[f].split(",");
        int n = zufall.nextInt(namen.length);
        int z = zufall.nextInt(2);
        zeige(1, "?", -1);
        zeige(2, "?", -1);

        drehen(0, FARBEN.length, f, i -> zeige(0, FARBEN[i], i), () ->
            drehen(1, namen.length, n, i -> zeige(1, namen[i], f), () ->
                drehen(2, 2, z, i -> zeige(2, String.valueOf(i + 1), -1), () ->
                    knopf.setEnabled(true))));
    }

    private void drehen(int k, int anzahl, int ergebnis, IntConsumer zeigen, Runnable danach) {
        long start = SystemClock.uptimeMillis();
        handler.post(new Runnable() {
            int i = zufall.nextInt(anzahl);

            public void run() {
                long t = SystemClock.uptimeMillis() - start;
                texte[k].animate().cancel();
                if (t >= DAUER) {
                    texte[k].setTranslationY(0);
                    zeigen.accept(ergebnis);
                    danach.run();
                    return;
                }
                i = (i + 1) % anzahl;
                zeigen.accept(i);
                float x = t / (float) DAUER;
                // wird zum Ende hin langsamer
                long pause = Math.min(60 + (long) (220 * x * x), DAUER - t);
                texte[k].setTranslationY(-dp(70));
                texte[k].animate().translationY(0).setDuration(pause);
                handler.postDelayed(this, pause);
            }
        });
    }

    private void zeige(int k, String text, int farbe) {
        texte[k].setMaxLines(text.split(" ").length);
        texte[k].setText(text.replace(" ", "\n"));
        boolean hell = farbe == 0 || farbe >= 5;
        texte[k].setTextColor(hell ? Color.BLACK : Color.WHITE);
        GradientDrawable g = new GradientDrawable();
        g.setColor(farbe < 0 ? 0xFF333333 : WERTE[farbe]);
        g.setCornerRadius(dp(14));
        g.setStroke(dp(4), 0xFFFFC107);
        kaesten[k].setBackground(g);
    }

    private int dp(int wert) {
        return Math.round(wert * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
