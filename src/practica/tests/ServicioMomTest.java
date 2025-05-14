package practica.tests;

import org.junit.jupiter.api.*;
import practica.sc.ClienteMom;
import practica.sc.Server;
import practica.sc.ServicioMom;

import java.io.IOException;
import java.util.concurrent.*;

public class ServicioMomTest {

    private static final int PUERTO = 12345;
    private static Thread serverThread;

    @BeforeAll
    public static void iniciarServidor() {
        serverThread = new Thread(() -> {
            try {
                Server server = new Server(PUERTO, new ServicioMom());
                server.start();
            } catch (IOException e) {
                throw new RuntimeException("No se pudo iniciar el servidor", e);
            }
        });
        serverThread.start();

        // Esperar a que el servidor esté listo
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {}
    }

    @Test
    public void testVariosClientes() throws InterruptedException, IOException {
        int numeroClientes = 5;
        ExecutorService executor = Executors.newFixedThreadPool(numeroClientes);
        CountDownLatch latch = new CountDownLatch(numeroClientes);


        ClienteMom client = new ClienteMom(PUERTO);
        client.open("yo");
        client.mk("canal");
        client.write("canal", "hola1");
        client.write("canal", "hola2");
        client.write("canal", "hola3");
        client.write("canal", "hola4");

        ClienteMom client2 = new ClienteMom(PUERTO);
        client2.open("tu");
        String recibido = client2.read("canal", true);
        System.out.println("yo: " + recibido);
        String recibido2 = client2.read("canal", true);
        System.out.println("yo: " + recibido2);
        String recibido3 = client2.read("canal", true);
        System.out.println("yo: " + recibido3);
        String recibido4 = client2.read("canal", true);
        System.out.println("yo: " + recibido4);
        String recibido5 = client2.read("canal", true);
        System.out.println("yo: " + recibido5);
        client.write("canal", "hola5");
        String recibido6 = client2.read("canal", true);
        System.out.println("yo: " + recibido6);
        client.close();
        client.cerrarCliente();
        client2.close();
        client2.cerrarCliente();

        executor.shutdown();
    }

    @AfterAll
    public static void detenerServidor() throws IOException {
        // No hay una forma directa de cerrar el servidor en este diseño,
        // puedes forzarlo desde consola con "salir" si has mantenido eso en el código,
        // o modificar el servidor para permitir shutdown programático.
    }
}
