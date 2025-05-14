//package Ejercicios_1_8.Msg.Tests;
//
//import Ejercicios_1_8.Msg.Msg;
//import org.junit.jupiter.api.Test;
//
//import java.io.IOException;
//import java.net.InetSocketAddress;
//import java.nio.channels.ServerSocketChannel;
//import java.nio.channels.SocketChannel;
//
//import static Ejercicios_1_8.Msg.Msg.unpack;
//import static org.junit.jupiter.api.Assertions.*;
//
//class TestMsg32 {
//
//    @Test
//    void testWriteToReadFromUnpack() throws IOException, InterruptedException {
//        // Configurar un servidor en localhost
//        try (ServerSocketChannel server = ServerSocketChannel.open()) {
//            server.bind(new InetSocketAddress("localhost", 5002));
//
//            // Hilo cliente que envía un mensaje
//            Thread clientThread = new Thread(() -> {
//                try (SocketChannel client = SocketChannel.open(new InetSocketAddress("localhost", 5002))) {
//                    Msg.LoginMsg sendMsg = new Msg.LoginMsg("testUser", new byte[]{1, 2, 3});
//                    System.out.println("[CLIENTE] Enviando mensaje...");
//                    sendMsg.writeTo(client);
//                    System.out.println("[CLIENTE] Mensaje enviado.");
//
//                    // Espera antes de cerrar la conexión
//                    Thread.sleep(200);
//                } catch (IOException | InterruptedException e) {
//                    e.printStackTrace();
//                }
//            });
//
//            clientThread.start(); // Iniciar cliente
//
//            // Aceptar conexión del cliente
//            try (SocketChannel serverSideClient = server.accept()) {
//                System.out.println("[SERVIDOR] Conexión aceptada.");
//
//                // Leer el mensaje con readFrom()
//                Msg.ReadResult recmsg = Msg.readFrom(serverSideClient);
//                assertNotNull(recmsg, "[ERROR] readFrom devolvió null, posible cierre prematuro.");
//
//                // Desempaquetar los datos recibidos
//                Msg receivedMsg = unpack(recmsg);
//
//                // Validar tipo de mensaje
//                assertEquals(Msg.LOGIN, receivedMsg.kind, "[ERROR] Tipo de mensaje incorrecto.");
//
//                // Leer el nombre de usuario del mensaje
//                receivedMsg.buf.position(Msg.HDRSZ);
//                String receivedUsername = Msg.getStr(receivedMsg.buf);
//                assertEquals("testUser", receivedUsername, "[ERROR] Usuario recibido incorrecto.");
//
//                // Leer los bytes enviados y comparar
//                byte[] receivedBytes = Msg.getBytes(receivedMsg.buf);
//                assertArrayEquals(new byte[]{1, 2, 3}, receivedBytes, "[ERROR] Bytes recibidos incorrectos.");
//
//                System.out.println("[SERVIDOR] Mensaje recibido correctamente: " + receivedUsername);
//            }
//        }
//    }
//}
