package ejercicios_1_8.figuras;

public abstract class Figura {
    public int id;

    public abstract void move(int dx, int dy);

    public abstract double area();

    public abstract double perimetro();

    public abstract String mostrarInfo();

    public abstract boolean cont(Cord cord);
}
