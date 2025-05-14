package ejercicios_1_8.figuras;


import java.io.BufferedReader;

public class Cuad extends Rect {
    public Cuad(Cord p, int lado) {
        super(p, p);
        this.p2.move(lado, lado);
    }

    @Override
    public String toString() {
        return "Cuadrado " + p1 + " " + Math.abs(p1.x - p2.x) + "\n";
    }
    public static Figura parse(BufferedReader reader, String... s) {
        if (s.length != 3) {
            throw new RuntimeException("necesitamos 3 argumentos para cuadrado");
        }
        var x = Integer.parseInt(s[0]);
        var y = Integer.parseInt(s[1]);
        var lado = Integer.parseInt(s[2]);
        var cord = new Cord(x, y);
        return new Cuad(cord, lado);
    }
}
