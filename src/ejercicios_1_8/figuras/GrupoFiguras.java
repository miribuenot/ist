package ejercicios_1_8.figuras;

import ejercicios_1_8.Draw;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

public class GrupoFiguras extends Figura {
    public ArrayList<Figura> figuras;

    public GrupoFiguras() {
        this.figuras = new ArrayList<>();
    }

    public void agregarFigura(Figura figura) {
        figuras.add(figura);
    }

    public void eliminarFigura(Figura figura) {
        figuras.remove(figura);
    }

    public void eliminarFigura(int index) {
        Iterator<Figura> iterator = figuras.iterator();
        while (iterator.hasNext()) {
            Figura figura = iterator.next();
            if (figura.id == index) {
                iterator.remove();
            }
        }
    }

    @Override
    public void move(int dx, int dy) {
        for (Figura figura : figuras) {
            figura.move(dx, dy);
        }
    }

    @Override
    public double area() {
        double areaTotal = 0;
        for (Figura figura : figuras) {
            areaTotal += figura.area();
        }
        return areaTotal;
    }

    @Override
    public double perimetro() {
        double perimetroTotal = 0;
        for (Figura figura : figuras) {
            perimetroTotal += figura.perimetro();
        }
        return perimetroTotal;
    }

    @Override
    public String mostrarInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Grupo de figuras: \n");
        sb.append("Id: ").append(id).append("\n");
        for (Figura figura : figuras) {
            sb.append(figura.mostrarInfo());
            sb.append("---------------------- \n");
        }
        sb.append("Área total: ").append(area()).append("\n");
        sb.append("Perímetro total: ").append(perimetro()).append("\n");
        return sb.toString();
    }

    public boolean contains(Figura figura) {
        return figuras.contains(figura);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("Grupo ").append(figuras.size()).append("\n");
        for (Figura figura : figuras) {
            sb.append(figura.toString());
        }

        return sb.toString();
    }

    public boolean cont(Cord cord) {
        for (Figura figura : figuras) {
            if (figura.cont(cord)) {
                return true;
            }
        }
        return false;
    }

    public static GrupoFiguras parse(BufferedReader reader, String ...s){
        var n = Integer.parseInt(s[0]);
        GrupoFiguras grupo = new GrupoFiguras();
        for (int i = 0; i < n; i++) {
            try {
                String linea;
                if ((linea = reader.readLine()) !=null){
                    var figura = Draw.parse(reader, linea);
                    grupo.agregarFigura(figura);
                }
            } catch (IOException e) {
                System.err.println("Error al leer el archivo: " + e.getMessage());
            }
        }
        return grupo;
    }
}
