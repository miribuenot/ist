package ejercicios_1_8.sc.otros;

import ejercicios_1_8.msg.Msg.*;
import ejercicios_1_8.msg.Msg;
import org.junit.After;
import org.junit.Before;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.util.concurrent.CountDownLatch;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ClientsTest {
    private Server server;
    private final int PORT = 12345; // Puerto para el servidor

    @Before
    public void setUp() throws IOException {
        server = new Server(PORT);
        new Thread(() -> {
            server.start();
        }).start();

    }

    @After
    public void tearDown() throws IOException {
        server.cerrarServidor();
    }

    @Test
    public void testMultipleClients() throws Exception {
        int numberOfClients = 5;
        CountDownLatch latch = new CountDownLatch(numberOfClients);

        for (int i = 0; i < numberOfClients; i++) {
            final int clientId = i;
            new Thread(() -> {
                try {
                    SocketChannel clientChannel = SocketChannel.open(new InetSocketAddress("localhost", PORT));
                    // Simular login
                    LoginMsg loginMsg = new LoginMsg("Client" + clientId, new byte[]{});
                    loginMsg.writeTo(clientChannel);

                    // Esperar respuesta
                    Msg.ReadResult rr = Msg.readFrom(clientChannel);
                    Msg response = Msg.unpack(rr);
                    assertEquals(response.kind, Msg.LOGIN_R);

                    // Crear un dibujo
                    CreateDrawMsg createDrawMsg = new CreateDrawMsg("Dibujo de " + clientId);
                    createDrawMsg.writeTo(clientChannel);

                    // Esperar respuesta
                    rr = Msg.readFrom(clientChannel);
                    response = Msg.unpack(rr);
                    assertEquals(response.kind, Msg.CREATE_DRAW_R);

                    // Cerrar el canal
                    clientChannel.close();
                } catch (IOException e) {
                    System.err.println("Error en el cliente: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        latch.await(); // Esperar a que todos los clientes terminen
    }
}