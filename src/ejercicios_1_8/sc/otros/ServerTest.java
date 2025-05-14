package ejercicios_1_8.sc.otros;

import ejercicios_1_8.msg.*;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;

import static ejercicios_1_8.msg.Msg.getStr;
import static org.junit.jupiter.api.Assertions.*;

public class ServerTest {
    private static Server server;
    private static Thread serverThread;
    private static final int PORT = 12345;
    private SocketChannel client;

    @BeforeAll
    public static void startServer() throws IOException {
        server = new Server(PORT);
        serverThread = new Thread(() -> {
            server.start();
        });
        serverThread.start();
    }

    @AfterAll
    public static void stopServer() throws IOException {
        if (server != null) {
            server.cerrarServidor();
        }
        serverThread.interrupt();
    }

    @BeforeEach
    public void connectClient() throws IOException {
        client = SocketChannel.open();
        client.connect(new InetSocketAddress("localhost", PORT));
    }

    @AfterEach
    public void closeClient() throws IOException {
        if (client != null) {
            client.close();
        }
    }

    @Test
    public void testLogin() throws IOException {
        Msg.LoginMsg loginMsg = new Msg.LoginMsg("usuario", new byte[]{1, 2, 3, 4});
        loginMsg.writeTo(client);

        Msg.ReadResult response = Msg.readFrom(client);
        assertNotNull(response, "No hay respuesta del servidor");
        assertEquals(Msg.LOGIN_R, response.kind, "Respuesta incorrecta para LOGIN");
    }

    @Test
    public void testCreateDraw() throws IOException {
        Msg.CreateDrawMsg createDrawMsg = new Msg.CreateDrawMsg("Dibujo1");
        createDrawMsg.writeTo(client);

        Msg.ReadResult response = Msg.readFrom(client);
        assertNotNull(response, "No hay respuesta del servidor");
        assertEquals(Msg.CREATE_DRAW_R, response.kind, "Respuesta incorrecta para CREATE_DRAW");
    }

    @Test
    public void testMoveShape() throws IOException {
        int drawId = 1;
        int shapeId = 1;
        Msg.MoveShapeMsg moveShapeMsg = new Msg.MoveShapeMsg(drawId, shapeId, 50, 100);
        moveShapeMsg.writeTo(client);

        Msg.ReadResult response = Msg.readFrom(client);
        if (response.kind == Msg.ERROR) {
            System.out.println("Error: " + getStr(response.buf));
        }
        assertEquals(Msg.ERROR, response.kind, "Respuesta incorrecta para MOVE_SHAPE");
        assertNotNull(response, "No hay respuesta del servidor");

    }
}