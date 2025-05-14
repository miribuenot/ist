package ejercicios_1_8.figuras;

import java.io.BufferedReader;

public class Rect extends Figura {
    Cord p1, p2;

    public Rect(Cord p1, Cord p2) {
        this.p1 = new Cord(p1.x, p1.y);
        this.p2 = new Cord(p2.x, p2.y);
    }

    @Override
    public void move(int dx, int dy) {
        p1.move(dx, dy);
        p2.move(dx, dy);
    }

    @Override
    public String toString() {
        return "Rectangulo " + p1 + " " + p2 + "\n";
    }

    @Override
    public double area() {
        int ancho = Math.abs(p2.x - p1.x);
        int alto = Math.abs(p2.x - p1.x);
        return ancho * alto;
    }

    @Override
    public double perimetro() {
        int ancho = Math.abs(p2.x - p1.x);
        int alto = Math.abs(p2.x - p1.x);
        return 2 * (ancho + alto);
    }

    @Override
    public String mostrarInfo() {
        return this + "\n" +
                "Id: " + id + "\n" +
                "Area: " + area() + "\n" +
                "Perimetro: " + perimetro() + "\n";
    }

    @Override
    public boolean cont(Cord cord) {
        return (cord.x >= p1.x) && (cord.x <= p2.x) && (cord.y >= p1.y) && (cord.y <= p2.y);
    }

    public static Figura parse(BufferedReader reader, String... s) {
        if (s.length != 4) {
            throw new RuntimeException("necesitamos 4 argumentos para cuadrado");
        }
        var x1 = Integer.parseInt(s[0]);
        var y1 = Integer.parseInt(s[1]);
        var x2 = Integer.parseInt(s[2]);
        var y2 = Integer.parseInt(s[3]);
        var cord1 = new Cord(x1, y1);
        var cord2 = new Cord(x2, y2);
        return new Rect(cord1, cord2);
    }
}
