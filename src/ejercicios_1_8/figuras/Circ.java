package ejercicios_1_8.figuras;

import java.io.BufferedReader;

public class Circ extends Elipse{
    public Circ(Cord p, int r) {
        super(p, r, r);
    }

    @Override
    public String toString() {
        return "Circulo " + p + " " + r1 + "\n";
    }
    public static Figura parse(BufferedReader reader, String... s) {
        if (s.length != 3) {
            throw new RuntimeException("necesitamos 3 argumentos para circulo");
        }
        var x = Integer.parseInt(s[0]);
        var y = Integer.parseInt(s[1]);
        var radio = Integer.parseInt(s[2]);
        var cord = new Cord(x, y);
        return new Circ(cord, radio);
    }
}
