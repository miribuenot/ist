package ejercicios_1_8.figuras;

import java.io.BufferedReader;

public class Tri extends Figura {
    Cord p1, p2, p3;

    public Tri(Cord p1, Cord p2, Cord p3) {
        this.p1 = new Cord(p1.x, p1.y);
        this.p2 = new Cord(p2.x, p2.y);
        this.p3 = new Cord(p3.x, p3.y);
    }

    @Override
    public void move(int dx, int dy) {
        p1.move(dx, dy);
        p2.move(dx, dy);
        p3.move(dx, dy);
    }

    public double lado(Cord p1, Cord p2) {
        return Math.sqrt(Math.pow(p1.x - p2.x, 2) + Math.pow(p1.y - p2.y, 2));
    }

    @Override
    public double area() {
        double base = lado(p1, p2);
        double altura = Math.sqrt(Math.pow(base/2, 2) - Math.pow(lado(p1, p3), 2));
        return base * altura / 2;
    }

    @Override
    public double perimetro() {
        return lado(p1, p2) + lado(p1, p3) + lado(p2, p3);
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
        double areaTotal = this.area();

        Tri t1 = new Tri(cord, p2, p3);
        Tri t2 = new Tri(p1, cord, p3);
        Tri t3 = new Tri(p1, p2, cord);
        double area1 = t1.area();
        double area2 = t2.area();
        double area3 = t3.area();

        return (areaTotal == area1 + area2 + area3);
    }

    @Override
    public String toString() {
        return "Triangulo " + p1 + " " + p2 + " " + p3 + "\n";
    }

    public static Figura parse(BufferedReader reader, String... s) {
        if (s.length != 6) {
            throw new RuntimeException("necesitamos 6 argumentos para triángulo");
        }
        var x1 = Integer.parseInt(s[0]);
        var y1 = Integer.parseInt(s[1]);
        var x2 = Integer.parseInt(s[2]);
        var y2 = Integer.parseInt(s[3]);
        var x3 = Integer.parseInt(s[4]);
        var y3 = Integer.parseInt(s[5]);
        var cord1 = new Cord(x1, y1);
        var cord2 = new Cord(x2, y2);
        var cord3 = new Cord(x3, y3);
        return new Tri(cord1, cord2, cord3);
    }
}
