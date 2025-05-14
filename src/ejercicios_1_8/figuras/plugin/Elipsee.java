package ejercicios_1_8.figuras.plugin;

import ejercicios_1_8.figuras.Cord;
import ejercicios_1_8.figuras.Figura;

import java.io.BufferedReader;

public class Elipsee extends Figura {
    Cord p;
    int r1, r2;

    public Elipsee(Cord p, int r1, int r2) {
        this.p = new Cord(p.x, p.y);
        this.r1 = r1;
        this.r2 = r2;
    }

    public Elipsee(BufferedReader reader, String[] s) {
        Elipsee.parse(reader, s);
    }

    @Override
    public void move(int dx, int dy) {
        p.x += dx;
        p.y += dy;
    }

    @Override
    public double area() {
        return Math.PI * r1 * r2;
    }

    @Override
    public double perimetro() {
        return 2 * Math.PI * Math.sqrt((Math.pow(r1, 2) + Math.pow(r2, 2)) / 2);
    }

    @Override
    public String mostrarInfo() {
        return this + "\n" +
                "Id: " + id + "\n" +
                "Área: " + area() + "\n" +
                "Perímetro: " + perimetro() + "\n";
    }

    public boolean cont(Cord cord) {
        double dx = (double) (cord.x - p.x) / r1;
        double dy = (double) (cord.y - p.y) / r2;

        return (dx * dx + dy * dy) <= 1;
    }

    @Override
    public String toString() {
        return "Elipse " + p + " " + r1 + " " + r2 + "\n";
    }

    public static Figura parse(BufferedReader reader, String... s) {
        if (s.length != 4) {
            throw new RuntimeException("necesitamos 4 argumentos para elipse");
        }
        var x = Integer.parseInt(s[0]);
        var y = Integer.parseInt(s[1]);
        var r1 = Integer.parseInt(s[2]);
        var r2 = Integer.parseInt(s[3]);
        var cord = new Cord(x, y);
        return new Elipsee(cord, r1, r2);
    }
}