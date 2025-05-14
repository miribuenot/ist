//package Ejercicio1;
//
//import Ejercicio1.Figuras.*;
//import Ejercicio1.Usuarios.Usr;
//import org.junit.Test;
//
//public class TestWriteTo {
//
//    @Test
//    public void test() {
//        // Creamos un objeto Draw
//        Usr user = new Usr("pepe");
//        Draw draw = new Draw(1,  "prueba", user);
//
//        // Creamos un objeto Figura
//        Figura figura = new Circ(new Cord(10, 20), 5);
//        Figura figura2 = new Elipse(new Cord(0, 0), 3, 4);
//
//        // Creamos un objeto Figuras
//        GrupoFiguras figuras = new GrupoFiguras();
//        figuras.agregarFigura(figura);
//        draw.addFig(figuras);
//        draw.addFig(figura2);
//
//        // Escribimos el contenido de figuras en un archivo
//        String path = "prueba.txt";
//        draw.writeTo(path);
//
//        // Leemos el contenido del archivo
//        draw.readFrom(path);
//        draw.mostrarInfo();
//    }
//}