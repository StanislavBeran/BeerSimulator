package cz.spseplzen.beerclicker;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.io.IOException;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    private SpravceHry hra;
    private TextView textPenize, textCelkemKliknuti, textVydelekZaKlik;
    private ImageView obrazekPivo;
    private LinearLayout sekceVylepseni;
    private View sekceStatistiky;
    private Button tlacitkoVylepseni, tlacitkoStatistiky;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        hra = new SpravceHry();
        hra.nactiConfig(this);
        hra.nactiHru(this);

        textPenize = findViewById(R.id.textPenize);
        textCelkemKliknuti = findViewById(R.id.textCelkemKliknuti);
        textVydelekZaKlik = findViewById(R.id.textVydelekZaKlik);
        obrazekPivo = findViewById(R.id.obrazekPivo);
        sekceVylepseni = findViewById(R.id.sekceVylepseni);
        sekceStatistiky = findViewById(R.id.sekceStatistiky);
        tlacitkoVylepseni = findViewById(R.id.tlacitkoVylepseni);
        tlacitkoStatistiky = findViewById(R.id.tlacitkoStatistiky);
        ImageButton tlacitkoOdchod = findViewById(R.id.tlacitkoOdchod);

        obrazekPivo.setOnClickListener(v -> {
            Pivo aktualni = hra.najdiPivo(hra.aktualniLevel);
            long vydelek = (aktualni != null) ? aktualni.zakladZaKlik : 1;
            hra.penize += vydelek;
            hra.celkemVydelano += vydelek;
            hra.celkemKliknuti++;
            aktualizujTexty();
        });

        tlacitkoVylepseni.setOnClickListener(v -> {
            sekceVylepseni.setVisibility(View.VISIBLE);
            sekceStatistiky.setVisibility(View.GONE);
            tlacitkoVylepseni.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D97706")));
            tlacitkoVylepseni.setTextColor(Color.WHITE);
            tlacitkoStatistiky.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EFE0CB")));
            tlacitkoStatistiky.setTextColor(Color.parseColor("#5D4037"));
        });

        tlacitkoStatistiky.setOnClickListener(v -> {
            sekceVylepseni.setVisibility(View.GONE);
            sekceStatistiky.setVisibility(View.VISIBLE);
            tlacitkoStatistiky.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D97706")));
            tlacitkoStatistiky.setTextColor(Color.WHITE);
            tlacitkoVylepseni.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EFE0CB")));
            tlacitkoVylepseni.setTextColor(Color.parseColor("#5D4037"));
        });

        tlacitkoOdchod.setOnClickListener(v -> {
            hra.ulozHru(this);
            finish();
        });

        nastavObrazekPiva();
        aktualizujTexty();
        vykresliVylepseni();
    }
    private void vykresliVylepseni() {
        sekceVylepseni.removeAllViews();

        for (Pivo pivo : hra.piva) {
            MaterialCardView karta = new MaterialCardView(this);
            LinearLayout.LayoutParams kartaParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            kartaParams.setMargins(0, 0, 0, dp(12));
            karta.setLayoutParams(kartaParams);
            karta.setCardBackgroundColor(Color.WHITE);
            karta.setRadius(dp(16));
            karta.setCardElevation(dp(2));
            karta.setStrokeColor(Color.parseColor("#E8D8C3"));
            karta.setStrokeWidth(dp(1));

            LinearLayout obsahKarty = new LinearLayout(this);
            obsahKarty.setOrientation(LinearLayout.VERTICAL);
            obsahKarty.setPadding(dp(12), dp(12), dp(12), dp(12));

            boolean odemceno = pivo.level <= hra.aktualniLevel;
            MaterialButton btnLevel = new MaterialButton(this);
            btnLevel.setCornerRadius(dp(12));
            btnLevel.setTextColor(Color.WHITE);

            if (odemceno) {
                btnLevel.setText("Level " + pivo.level + ": " + pivo.nazev + " ✓");
                btnLevel.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#5D4037")));
            } else {
                btnLevel.setText("Level " + pivo.level + ": " + pivo.nazev + "  •  " + pivo.cenaOdemceni + " Kč");
                btnLevel.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#B45309")));
                btnLevel.setOnClickListener(v -> {
                    if (hra.penize >= pivo.cenaOdemceni && pivo.level == hra.aktualniLevel + 1) {
                        hra.penize -= pivo.cenaOdemceni;
                        hra.aktualniLevel = pivo.level;
                        nastavObrazekPiva();
                        aktualizujTexty();
                        vykresliVylepseni();
                    }
                });
            }
            obsahKarty.addView(btnLevel);

            if (odemceno) {
                for (Vylepseni vylep : pivo.vylepseni) {
                    MaterialButton btnVylep = new MaterialButton(this);
                    LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    btnParams.setMargins(0, dp(4), 0, 0);
                    btnVylep.setLayoutParams(btnParams);
                    btnVylep.setCornerRadius(dp(10));
                    btnVylep.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF3DC")));
                    btnVylep.setTextColor(Color.parseColor("#3E2723"));
                    btnVylep.setText(vylep.nazev + " (" + vylep.pocetKoupenych + "x)  •  " + vylep.getAktualniCena() + " Kč");

                    btnVylep.setOnClickListener(v -> {
                        long cena = vylep.getAktualniCena();
                        if (hra.penize >= cena) {
                            hra.penize -= cena;
                            vylep.pocetKoupenych++;
                            aktualizujTexty();
                            vykresliVylepseni();
                        }
                    });
                    obsahKarty.addView(btnVylep);
                }
            }

            karta.addView(obsahKarty);
            sekceVylepseni.addView(karta);
        }
    }

    private void nastavObrazekPiva() {
        Pivo aktualni = hra.najdiPivo(hra.aktualniLevel);
        if (aktualni == null) return;
        try (InputStream is = getAssets().open(aktualni.cestaObrazku)) {
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            obrazekPivo.setImageBitmap(bitmap);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void aktualizujTexty() {
        textPenize.setText(hra.penize + " Kč");
        textCelkemKliknuti.setText("Celkem kliknutí: " + hra.celkemKliknuti);
        textVydelekZaKlik.setText("Celkem vyděláno: " + hra.celkemVydelano + " Kč");
    }

    private int dp(int hodnota) {
        return Math.round(hodnota * getResources().getDisplayMetrics().density);
    }
}