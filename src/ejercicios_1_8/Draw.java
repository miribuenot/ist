package ejercicios_1_8;

import ejercicios_1_8.figuras.*;
import ejercicios_1_8.figuras.plugin.FiguraLoader;
import ejercicios_1_8.usuarios.Usr;

import java.io.*;
import java.lang.reflect.Constructor;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class Draw {
    public int id;
    public String name;
    GrupoFiguras figuras;
    private static AtomicInteger idFig = new AtomicInteger(); // Inicializar aquí
    Usr owner;
    public ArrayList<Usr> editors;
    public ArrayList<Usr> viewers;

    public Draw(int id, String name, Usr owner) {
        this.id = id;
        this.name = name;
        figuras = new GrupoFiguras();
        this.owner = owner;
        editors = new ArrayList<>();
        editors.add(owner);
        viewers = new ArrayList<>();
        viewers.add(owner);
    }

    public Draw() {
        figuras = new GrupoFiguras();
        editors = new ArrayList<>();
        viewers = new ArrayList<>();
    }


    public void setOwner(Usr owner) {
        this.owner = owner;
        editors.add(owner);
        viewers.add(owner);
    }

    @Override
    public String toString() {
        return figuras.toString();
    }

    public String mostrarInfo() {
        return "id: " + id + "\n" +
                "name: " + name + "\n" +
                figuras.mostrarInfo();
    }

    public void addFig(Figura figura) {
        figura.id = idFig.getAndIncrement(); // Asignar un ID único a la figura
        figuras.agregarFigura(figura);
    }

    public void delFig(Figura figura) {
        figuras.eliminarFigura(figura);
    }

    public void delFig(int id) {
        figuras.eliminarFigura(id);
    }

    public void sepFig(GrupoFiguras figuras) {
        for (Figura figura : figuras.figuras) {
            this.addFig(figura);
        }
        this.delFig(figuras);
    }

    public void agrFigs(Figura... figuras) {
        GrupoFiguras grupo = new GrupoFiguras();
        for (Figura figura : figuras) {
            grupo.agregarFigura(figura);
            this.delFig(figura);
        }
        this.addFig(grupo);
    }

    public Figura cont(Cord cord) {
        Figura fig = null;
        for (Figura figura : figuras.figuras) {
            if (figura.cont(cord)) {
                fig = figura;
            }
        }
        return fig;
    }

    public void moveFig(int id, int x, int y) {
        var ok = false;
        for (Figura figura : figuras.figuras) {
            if (figura.id == id) {
                figura.move(x, y);
                ok = true;
            }
        }
        if (!ok) {
            throw new IllegalArgumentException("Figura no encontrada");
        }
    }


    public void writeTo(BufferedWriter writer) throws IOException {
            writer.write(id + "\n"); // Escribir el ID
            writer.write(name + "\n"); // Escribir el name
            writer.write(owner.toString() + "\n"); // Escribir el owner
            writer.write(editors.size() + "\n"); // Escribir el número de editores
            for (Usr editor : editors) {
                writer.write(editor.toString() + "\n"); // Escribir cada editor
            }
            writer.write(viewers.size() + "\n"); // Escribir el número de viewers
            for (Usr viewer : viewers) {
                writer.write(viewer.toString() + "\n"); // Escribir cada viewer
            }
            for (Figura figura : figuras.figuras) {
                writer.write(figura.toString()); // Escribir cada figura
            }
            writer.flush();
    }

    public static Draw readFrom(BufferedReader reader) throws IOException {
            Draw draw = new Draw();
            String linea;

            if((linea = reader.readLine()) != null){
                if (linea.isEmpty()) {
                    linea = reader.readLine();
                }
                draw.id = Integer.parseInt(linea);
            } else {
                throw new RuntimeException("Error al leer el ID");
            }

            if ((linea = reader.readLine()) != null) {
                draw.name = linea;
            } else {
                throw new RuntimeException("Error al leer el name");
            }
            if ((linea = reader.readLine()) != null) {
                 draw.owner = new Usr(linea); // Asumiendo que el toString de Usr es el nombre
            } else {
                throw new RuntimeException("Error al leer el owner");
            }

            if((linea = reader.readLine()) != null){
                int numEditors = Integer.parseInt(linea);
                for (int i = 0; i < numEditors; i++) {
                    linea = reader.readLine();
                    draw.editors.add(new Usr(linea)); // Asumiendo que el toString de Usr es el nombre
                }
            } else {
                throw new RuntimeException("Error al leer los editores");
            }

            if((linea = reader.readLine()) != null){
                int numViewers = Integer.parseInt(linea);
                for (int i = 0; i < numViewers; i++) {
                    linea = reader.readLine();
                    draw.viewers.add(new Usr(linea)); // Asumiendo que el toString de Usr es el nombre
                }
            } else {
                throw new RuntimeException("Error al leer los viewers");
            }
            // Leer figuras
            while ((linea = reader.readLine()) != null)  {
                if (linea.isEmpty()) {
                    break;
                }
                draw.addFig(parse(reader, linea)); // Asumiendo que parse puede manejar la figura
            }
            return draw;
    }

    @FunctionalInterface
    public interface Parser {
        Figura parse(BufferedReader reader, String... args);
    }

    public static final Map<String, Parser> parsers;

    public static void registrarFigura(String nombre, Parser parser) {
        parsers.put(nombre, parser);
    }

    public static Figura parse(BufferedReader reader, String s) {
        int p = s.indexOf(' ');
        if (p < 0) {
            p = s.length();
        }

        String name = s.substring(0, p);
        Parser parse = parsers.get(name);

        s = s.substring(p).trim();
        String[] els;
        if (s.isEmpty()) {
            els = new String[0];
        } else {
            els = s.split("\\s+");
        }

        if (parse == null) {
            try {
                File jar = new File("/home/alumnos/miriam/IdeaProjects/Draw/src/ejercicios_1_8/figuras/plugin/" + name + ".jar");
                if (!jar.exists()) {
                    throw new RuntimeException("No se encuentra el plugin " + name);
                }
                URL url = jar.toURI().toURL();
                var ld = new FiguraLoader(url, FiguraLoader.class.getClassLoader());
                String className = "ejercicios_1_8.figuras.plugin." + name;
                Class<?> clazz = ld.loadClass(className);

                if (!Figura.class.isAssignableFrom(clazz)) {
                    throw new RuntimeException("La clase " + className + " no extiende Figura");
                }

                Constructor<?> c = clazz.getDeclaredConstructor(BufferedReader.class, String[].class);
                Object o = c.newInstance(reader, (Object) els);

                return (Figura) o;

            } catch (Exception e) {
                throw new RuntimeException("No se pudo cargar la figura dinámica: " + name + ": " + e);
            }
        }

        return parse.parse(reader, els);
    }


    static {
        parsers = new HashMap<>();
        parsers.put("Triangulo", Tri::parse);
        parsers.put("Cuadrado", Cuad::parse);
        parsers.put("Circulo", Circ::parse);
        parsers.put("Punto", Punto::parse);
        parsers.put("Rectangulo", Rect::parse);
        parsers.put("Elipse", Elipse::parse);
        parsers.put("Grupo", GrupoFiguras::parse);
    }
}