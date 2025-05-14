package ejercicios_1_8.sc.tests;

import ejercicios_1_8.sc.Client_S;
import ejercicios_1_8.sc.Server_S;
import ejercicios_1_8.sc.ServicioDibujo;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

public class S_Test {
    private Server_S server;
    private Client_S client;
    private final int PORT = 12345; // Puerto para el servidor

    @Before
    public void setUp() throws IOException {
        // Iniciar el servidor en un hilo separado
        server = new Server_S(PORT, new ServicioDibujo("dibujos.txt"));
        new Thread(() -> server.start()).start();

        // Iniciar el cliente
        client = new Client_S(PORT);
    }

    @After
    public void tearDown() throws IOException {
        // Cerrar el cliente y el servidor
        server.cerrarServidor();
        client.cerrarCliente();

    }

    @Test
    public void testLogin() throws IOException {
        // Probar el inicio de sesión
        String username = "testUser ";
        client.login(username);
    }

    @Test
    public void testCrearDibujo() throws IOException {
        // Primero, iniciar sesión
        String username = "testUser ";
        client.login(username);

        // Probar la creación de un dibujo
        int n = client.crearDibujo("Dibujo de prueba");

        // Verificar que el ID del dibujo sea mayor que 0
        assertEquals("El ID del dibujo debe ser mayor que 0", true, n > 0);
    }

    @Test
    public void testBorrarDibujo() throws IOException {
        // Primero, iniciar sesión
        String username = "testUser ";
        client.login(username);

        // Probar la creación de un dibujo
        int n = client.crearDibujo("Dibujo de prueba");

        // Probar la eliminación del dibujo
        client.borrarDibujo(n);
    }

    @Test
    public void testMoverFigura() throws IOException {
        // Primero, iniciar sesión
        String username = "testUser ";
        client.login(username);

        // Probar la creación de un dibujo
        int n = client.crearDibujo("Dibujo de prueba");

        // Probar la creación de una figura
        int m = client.crearFigura(n, "Circulo 1 1 1 ");

        // Probar la mover una figura
        client.moverFigura(n, m, 10, 10);
    }

    @Test
    public void eliminarFigura() throws IOException {
        // Primero, iniciar sesión
        String username = "testUser ";
        client.login(username);

        int n = client.crearDibujo("Dibujo de prueba");

        int m = client.crearFigura(n, "Circulo 1 1 1 ");

        client.borrarFigura(n, m);
    }

    @Test
    public void obtenerFiguras() throws IOException {
        // Primero, iniciar sesión
        String username = "testUser ";
        client.login(username);

        int n = client.crearDibujo("Dibujo de prueba");

        int m = client.crearFigura(n, "Circulo 1 1 1 ");
        int l = client.crearFigura(n, "Circulo 2 2 2 ");

        System.out.println(client.obtenerFiguras(n));
    }
}