package cz.spseplzen.beerclicker;

import java.util.ArrayList;
import java.util.List;

public class Pivo {
    public int level;
    public String nazev;
    public String cestaObrazku;
    public long cenaOdemceni;
    public long zakladZaKlik;
    public List<Vylepseni> vylepseni = new ArrayList<>();

    public Pivo(int level, String nazev, String cestaObrazku, long cenaOdemceni, long zakladZaKlik) {
        this.level = level;
        this.nazev = nazev;
        this.cestaObrazku = cestaObrazku;
        this.cenaOdemceni = cenaOdemceni;
        this.zakladZaKlik = zakladZaKlik;
    }
}