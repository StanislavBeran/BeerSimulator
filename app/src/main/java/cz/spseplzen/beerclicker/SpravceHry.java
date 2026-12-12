package cz.spseplzen.beerclicker;

import android.content.Context;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
public class SpravceHry {
    private static final String SOUBOR_CONFIG = "config.cfg";
    private static final String SOUBOR_SAVE = "ulozena_hra.txt";
    public long penize = 0;
    public int aktualniLevel = 1;
    public long celkemKliknuti = 0;
    public long celkemVydelano = 0;

    public List<Pivo> piva = new ArrayList<>();

    public void nactiConfig(Context context) {
        piva.clear();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(context.getAssets().open(SOUBOR_CONFIG)))) {

            String radek;
            while ((radek = br.readLine()) != null) {
                radek = radek.trim();
                if (radek.isEmpty() || radek.startsWith("#")) continue;

                String[] casti = radek.split(";");
                if (casti[0].equals("PIVO")) {
                    int level = Integer.parseInt(casti[1]);
                    String nazev = casti[2];
                    String cesta = casti[3];
                    long cena = Long.parseLong(casti[4]);
                    long zakladKlik = Long.parseLong(casti[5]);
                    piva.add(new Pivo(level, nazev, cesta, cena, zakladKlik));
                } else if (casti[0].equals("VYLEPSENI")) {
                    int level = Integer.parseInt(casti[1]);
                    Pivo pivo = najdiPivo(level);
                    if (pivo != null) {
                        pivo.vylepseni.add(new Vylepseni(
                                casti[2],
                                casti[3],
                                Long.parseLong(casti[4]),
                                Long.parseLong(casti[5]),
                                Double.parseDouble(casti[6])
                        ));
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void ulozHru(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append("penize=").append(penize).append("\n");
        sb.append("aktualniLevel=").append(aktualniLevel).append("\n");
        sb.append("celkemKliknuti=").append(celkemKliknuti).append("\n");
        sb.append("celkemVydelano=").append(celkemVydelano).append("\n");

        // Uložení počtu koupených vylepšení (např. upgrade_1_KLIK=3)
        for (Pivo p : piva) {
            for (Vylepseni v : p.vylepseni) {
                sb.append("upgrade_").append(p.level).append("_").append(v.typ)
                        .append("=").append(v.pocetKoupenych).append("\n");
            }
        }

        try (FileOutputStream fos = new FileOutputStream(getSaveSoubor(context))) {
            fos.write(sb.toString().getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void nactiHru(Context context) {
        try (FileInputStream fis = new FileInputStream(getSaveSoubor(context));
             BufferedReader br = new BufferedReader(new InputStreamReader(fis))) {

            String radek;
            while ((radek = br.readLine()) != null) {
                String[] casti = radek.split("=");
                if (casti.length != 2) continue;

                String klic = casti[0];
                String hodnota = casti[1];

                if (klic.equals("penize")) {
                    penize = Long.parseLong(hodnota);
                } else if (klic.equals("aktualniLevel")) {
                    aktualniLevel = Integer.parseInt(hodnota);
                } else if (klic.equals("celkemKliknuti")) {
                    celkemKliknuti = Long.parseLong(hodnota);
                } else if (klic.equals("celkemVydelano")) {
                    celkemVydelano = Long.parseLong(hodnota);
                } else if (klic.startsWith("upgrade_")) {
                    String[] castiKlice = klic.split("_");
                    int level = Integer.parseInt(castiKlice[1]);
                    String typ = castiKlice[2];
                    Pivo p = najdiPivo(level);
                    if (p != null) {
                        for (Vylepseni v : p.vylepseni) {
                            if (v.typ.equals(typ)) {
                                v.pocetKoupenych = Math.min(Integer.parseInt(hodnota), Vylepseni.MAX_UROVEN);
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {

        }
    }
    public long getVydelekZaKlik() {
        Pivo aktualni = najdiPivo(aktualniLevel);
        long soucet = (aktualni != null) ? aktualni.zakladZaKlik : 1;
        for (Pivo p: piva) {
            if (p.level <= aktualniLevel){
                for(Vylepseni v : p.vylepseni){
                    if(v.typ.equals("KLIK")) {
                        soucet += v.pocetKoupenych * v.hodnota;
                    }
                }
            }
        }
        return soucet;
    }
    public long getAutomatickyVydelekZaSekundu(){
        long soucet = 0;
        for (Pivo p : piva){
            if(p.level <= aktualniLevel) {
                for (Vylepseni v : p.vylepseni){
                    if(v.typ.equals("AUTO")){
                        soucet += v.pocetKoupenych * v.hodnota;
                    }
                }
            }
        }
        return soucet;
    }
    public long getSanceNaCritical() {
        long sance = 0;
        for (Pivo p : piva){
            for (Vylepseni v : p.vylepseni) {
                if (v.typ.equals("CRIT")){
                    sance += v.pocetKoupenych * v.hodnota;
                }
            }
        }
        return Math.min (sance, 100);
    }
    private File getSaveSoubor(Context context) {
        return new File(context.getExternalFilesDir(null), SOUBOR_SAVE);
    }
    public Pivo najdiPivo(int level) {
        for (Pivo p : piva) {
            if (p.level == level) return p;
        }
        return null;
    }
}