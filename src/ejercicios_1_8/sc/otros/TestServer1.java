//package Ejercicio1.SC;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//import java.io.IOException;
//import java.net.InetSocketAddress;
//import java.nio.channels.SocketChannel;
//import java.util.concurrent.TimeUnit;
//
//import Ejercicio1.Msg.Msg;
//import org.junit.jupiter.api.*;
//
//class TestServer1 {
//    private static final String HOST = "localhost";
//    private static final int PUERTO = 12345; // Puerto corregido
//    private static Thread servidorThread;
//    private static Server servidor;
//
//    @BeforeAll
//    static void iniciarServidor() {
//        servidor = new Server();
//        servidorThread = new Thread(servidor::start);
//        servidorThread.start();
//
//        // Esperar hasta que el servidor esté listo
//        try {
//            TimeUnit.SECONDS.sleep(2);
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
//    }
//
//    @AfterAll
//    static void detenerServidor() {
//        servidorThread.interrupt(); // Método mejorable si el servidor soporta apagado limpio
//    }
//
//    @Test
//    void testConexionServidor() throws Exception {
//        try (SocketChannel cliente = SocketChannel.open(new InetSocketAddress(HOST, PUERTO))) {
//            assertTrue(cliente.isConnected(), "El cliente debería haberse conectado al servidor");
//        }
//    }
//
//    @Test
//    void testLoginMessage() throws Exception {
//        try (SocketChannel cliente = SocketChannel.open(new InetSocketAddress(HOST, PUERTO))) {
//            String username = "testUser";
//            byte[] password = "password123".getBytes();
//
//            Msg.LoginMsg loginMsg = new Msg.LoginMsg(username, password);
//            loginMsg.writeTo(cliente);
//
//            Msg.ReadResult response = Msg.readFrom(cliente);
//            assertNotNull(response, "La respuesta del servidor no debe ser nula");
//
//            Msg respuestaMsg = Msg.unpack(response);
//            assertInstanceOf(Msg.LoginMsg_R.class, respuestaMsg, "Debe recibir un LoginMsg_R como respuesta");
//        }
//    }
//
//    @Test
//    void testCreateDrawingMessage() throws Exception {
//        try (SocketChannel cliente = SocketChannel.open(new InetSocketAddress(HOST, PUERTO))) {
//            String drawingName = "MiDibujo";
//
//            Msg.CreateDrawMsg createMsg = new Msg.CreateDrawMsg(drawingName);
//            createMsg.writeTo(cliente);
//
//            Msg.ReadResult response = Msg.readFrom(cliente);
//            assertNotNull(response, "La respuesta del servidor no debe ser nula");
//
//            Msg respuestaMsg = Msg.unpack(response);
//            assertInstanceOf(Msg.CreateDrawMsg_R.class, respuestaMsg, "Debe recibir un CreateDrawMsg_R como respuesta");
//        }
//    }
//}