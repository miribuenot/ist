
package ejercicios_1_8.sc_nio;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;

public class Server3 {
    private ServerSocketChannel serverSocket;

    public Server3(int puerto) throws IOException {
        serverSocket = ServerSocketChannel.open();
        serverSocket.bind(new InetSocketAddress(puerto));
        System.out.println("Servidor iniciado en el puerto " + puerto);
    }

    public void aceptarCliente() throws IOException {
        SocketChannel clientChannel = serverSocket.accept(); // Bloquea hasta recibir una conexión
        if (clientChannel != null) {
            System.out.println("Nuevo cliente conectado: " + clientChannel.getRemoteAddress());
            new ClienteHandler(clientChannel).start(); // Crear y ejecutar un hilo para este cliente
        }
    }

    public void start() throws IOException {
        System.out.println("Servidor en espera de conexiones...");
        while (true) {
            aceptarCliente(); // Acepta nuevos clientes y lanza hilos
        }
    }

    public void cerrarServidor() throws IOException {
        if (serverSocket != null && serverSocket.isOpen()) {
            System.out.println("Cerrando el servidor...");
            serverSocket.close();
        }
    }


    // 📌 Clase interna para manejar cada cliente en un hilo separado
    public class ClienteHandler extends Thread {
        private SocketChannel csc;

        public ClienteHandler(SocketChannel csc) {
            this.csc = csc;
        }

        @Override
        public void run() {
            try {
                manejarCliente();
            } catch (IOException e) {
                System.out.println("Error en la conexión con el cliente: " + e.getMessage());
            } finally {
                cerrarCliente();
            }
        }

        public void manejarCliente() throws IOException {
            while (true) {
                ByteBuffer lengthBuffer = ByteBuffer.allocate(4);

                // Leer la longitud del mensaje
                int bytesRead = csc.read(lengthBuffer);
                if (bytesRead == -1) {
                    System.out.println("Cliente desconectado: " + csc.getRemoteAddress());
                    break;
                }

                lengthBuffer.flip();
                int messageLength = lengthBuffer.order(ByteOrder.LITTLE_ENDIAN).getInt();
                if (messageLength == 0) {
                    System.out.println("Mensaje vacío recibido. Cerrando conexión.");
                    break;
                }

                ByteBuffer messageBuffer = ByteBuffer.allocate(messageLength);
                while (messageBuffer.hasRemaining()) {
                    int read = csc.read(messageBuffer);
                    if (read == -1) {
                        System.out.println("Cliente cerró la conexión inesperadamente.");
                        break;
                    }
                }

                messageBuffer.flip();
                byte[] messageBytes = new byte[messageBuffer.remaining()];
                messageBuffer.get(messageBytes);
                Msg msg = Msg.fromBytes(messageBytes);
                System.out.println("Mensaje recibido: " + msg.getContent());

                // Enviar la respuesta al cliente
                enviarRespuesta(msg);
            }
        }

        public void enviarRespuesta(Msg msg) throws IOException {
            byte[] response = msg.toBytes();
            ByteBuffer responseBuffer = ByteBuffer.wrap(response);
            while (responseBuffer.hasRemaining()) {
                csc.write(responseBuffer);
            }
        }

        public void cerrarCliente() {
            try {
                if (csc != null && csc.isOpen()) {
                    System.out.println("Cerrando conexión con el cliente...");
                    csc.close();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }
}

