package ejercicios_1_8.figuras;

public class Cord {
    public int x;
    public int y;

    public Cord(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void move(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }

    @Override
    public String toString() {
        return x + " " + y;
    }
}
