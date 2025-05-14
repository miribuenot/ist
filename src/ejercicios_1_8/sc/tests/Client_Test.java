package ejercicios_1_8.sc.tests;

import static org.junit.jupiter.api.Assertions.*;

import ejercicios_1_8.sc.Client_S;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class Client_Test {

    private static Client_S cliente;
    private static final int PUERTO = 12345;  // Puerto donde tu servidor está corriendo
    private static final String NOMBRE_USUARIO = "testUser";
    private static final String NOMBRE_DIBUJO = "testDrawing";
    private static final String DATOS_FIGURA = "Elipsee 1 1 1 1";  // Datos para crear un Triangulo

    @BeforeAll
    public static void setUp() {
        try {
            cliente = new Client_S(PUERTO);
            cliente.login(NOMBRE_USUARIO);  // Iniciar sesión
        } catch (IOException e) {
            e.printStackTrace();
            fail("Error al conectar al servidor: " + e.getMessage());
        }
    }

    @Test
    public void testCrearDibujo() {
        int idDibujo = cliente.crearDibujo(NOMBRE_DIBUJO);
        assertTrue(idDibujo > 0, "El dibujo debería haberse creado correctamente con un ID mayor que 0.");
    }

    @Test
    public void testCrearFigura() {
        // Primero, crear un dibujo
        int idDibujo = cliente.crearDibujo(NOMBRE_DIBUJO);
        assertTrue(idDibujo > 0, "El dibujo debería haberse creado correctamente con un ID mayor que 0.");

        // Luego, crear una figura dentro de ese dibujo
        int idFigura = cliente.crearFigura(idDibujo, DATOS_FIGURA);
        assertTrue(idFigura > 0, "La figura debería haberse creado correctamente con un ID mayor que 0.");
    }

    @Test
    public void testObtenerFiguras() {
        // Crear dibujo
        int idDibujo = cliente.crearDibujo(NOMBRE_DIBUJO);
        assertTrue(idDibujo > 0, "El dibujo debería haberse creado correctamente con un ID mayor que 0.");

        // Crear figura
        int idFigura = cliente.crearFigura(idDibujo, DATOS_FIGURA);
        assertTrue(idFigura > 0, "La figura debería haberse creado correctamente con un ID mayor que 0.");

        // Obtener figuras del dibujo
        String figuras = cliente.obtenerFiguras(idDibujo);
        assertNotNull(figuras, "Las figuras no deberían ser nulas.");
    }

    @Test
    public void testBuscarFigura() {
        // Crear dibujo
        int idDibujo = cliente.crearDibujo(NOMBRE_DIBUJO);
        assertTrue(idDibujo > 0, "El dibujo debería haberse creado correctamente con un ID mayor que 0.");

        // Crear figura
        int idFigura = cliente.crearFigura(idDibujo, DATOS_FIGURA);
        assertTrue(idFigura > 0, "La figura debería haberse creado correctamente con un ID mayor que 0.");

        // Buscar figura por posición
        String resultadoBusqueda = cliente.buscarFigura(idDibujo, 1, 1);
        assertNotNull(resultadoBusqueda, "La búsqueda de la figura no debería ser nula.");
    }

    @Test
    public void testCerrarCliente() {
        try {
            cliente.cerrarCliente();
            // Si no hay excepciones, el cliente se cerró correctamente.
        } catch (IOException e) {
            e.printStackTrace();
            fail("Error al cerrar el cliente: " + e.getMessage());
        }
    }
}
