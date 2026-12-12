package cz.spseplzen.beerclicker;

public class Vylepseni {
    public String typ;
    public String nazev;
    public long zakladniCena;
    public long hodnota;
    public double nasobitelCeny;
    public int pocetKoupenych = 0;
    public static final int MAX_UROVEN = 10;

    public Vylepseni(String typ, String nazev, long zakladniCena, long hodnota, double nasobitelCeny) {
        this.typ = typ;
        this.nazev = nazev;
        this.zakladniCena = zakladniCena;
        this.hodnota = hodnota;
        this.nasobitelCeny = nasobitelCeny;
    }
    public long getAktualniCena() {
        return Math.round(zakladniCena * Math.pow(nasobitelCeny, pocetKoupenych));
    }
    public boolean jeNaMaximu(){
        return pocetKoupenych >= MAX_UROVEN;
    }
}