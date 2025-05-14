package ejercicios_1_8.figuras;

import java.io.BufferedReader;

public class Punto extends Figura {
    Cord p;
    public Punto(Cord p) {
        this.p = new Cord(p.x, p.y);
    }

    @Override
    public void move(int dx, int dy) {
        p.move(dx, dy);
    }

    @Override
    public String toString() {
        return "Punto " + p + "\n";
    }

    @Override
    public double area() {
        return 0;
    }

    @Override
    public double perimetro() {
        return 0;
    }

    @Override
    public String mostrarInfo() {
        return this + "\n" +
                "Id: " + id + "\n" +
                "Area: " + area() + "\n" +
                "Perimetro: " + perimetro() + "\n";
    }
    public boolean cont(Cord cord) {
        return (p.x == cord.x && p.y == cord.y);
    }

    public static Figura parse(BufferedReader reader, String... s) {
        if (s.length != 2) {
            throw new RuntimeException("necesitamos 2 argumentos para punto");
        }
        var x = Integer.parseInt(s[0]);
        var y = Integer.parseInt(s[1]);
        var cord = new Cord(x, y);
        return new Punto(cord);
    }
}
