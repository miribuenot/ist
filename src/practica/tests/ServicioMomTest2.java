package practica.tests;

import org.junit.jupiter.api.*;
import practica.sc.ClienteMom;
import practica.sc.Server;
import practica.sc.ServicioMom;

import java.io.IOException;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

public class ServicioMomTest2 {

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
    public void testEsperaDeClientesHastaQueSeEscribaUnMensaje() throws InterruptedException, IOException {
        int numeroClientes = 3;
        ExecutorService executor = Executors.newFixedThreadPool(numeroClientes);
        CountDownLatch latch = new CountDownLatch(numeroClientes);
        String canal = "canal1";

        // Los clientes intentarán leer pero inicialmente no hay mensajes
        for (int i = 0; i < numeroClientes; i++) {
            int id = i;
            executor.submit(() -> {
                try {
                    ClienteMom cliente = new ClienteMom(PUERTO);
                    String usuario = "usuario" + id;

                    cliente.open(usuario);
                    cliente.mk(canal);

                    // Intentar leer antes de que se haya escrito ningún mensaje
                    String recibido = cliente.read(canal, false);
                    System.out.println("usuario " + id + " leyó: " + recibido); // Debería ser null inicialmente

                    cliente.close();
                    cliente.cerrarCliente();
                } catch (IOException e) {
                    fail("Error en cliente " + id + ": " + e.getMessage());
                }
            });
        }

        // Escribimos el mensaje después de que los clientes hayan intentado leer
        // Esto debería desbloquear a los clientes que estaban esperando
        Thread.sleep(1000); // Esperar un momento para asegurar que los clientes se hayan bloqueado
        ClienteMom clienteEscritor = new ClienteMom(PUERTO);
        clienteEscritor.open("escritor");
        clienteEscritor.write(canal, "mensaje de prueba");
        clienteEscritor.close();
        clienteEscritor.cerrarCliente();

        // Esperar a que todos los clientes lean el mensaje
        executor.shutdown();
    }

    @AfterAll
    public static void detenerServidor() throws IOException {
        // No hay una forma directa de cerrar el servidor en este diseño,
        // puedes forzarlo desde consola con "salir" si has mantenido eso en el código,
        // o modificar el servidor para permitir shutdown programático.
    }
}
