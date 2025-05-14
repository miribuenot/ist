package ejercicios_1_8.sc_nio;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SocketChannel;
import java.net.InetSocketAddress;

public class Client2 {
    private SocketChannel socketChannel;

    public Client2(String host, int puerto) throws IOException {
        socketChannel = SocketChannel.open();
        socketChannel.configureBlocking(true);
        socketChannel.connect(new InetSocketAddress(host, puerto));
        System.out.println("Conectado al servidor en " + host + ":" + puerto);
    }

    public Msg read() throws IOException {
        ByteBuffer lengthBuffer = ByteBuffer.allocate(4);

        // Asegurarse de leer los 4 bytes de longitud del mensaje
        while (lengthBuffer.hasRemaining()) {
            int bytesRead = socketChannel.read(lengthBuffer);
            if (bytesRead == -1) {
                throw new IOException("Error al leer la longitud del mensaje");
            }
        }

        lengthBuffer.flip();
        int messageLength = lengthBuffer.order(ByteOrder.LITTLE_ENDIAN).getInt();  // Leer la longitud del mensaje

        // Leer el mensaje completo
        ByteBuffer messageBuffer = ByteBuffer.allocate(messageLength);
        while (messageBuffer.hasRemaining()) {
            int bytesRead = socketChannel.read(messageBuffer);  // Leer el contenido del mensaje
            if (bytesRead == -1) {
                throw new IOException("Datos incompletos recibidos del servidor.");
            }
        }

        messageBuffer.flip();
        byte[] messageBytes = new byte[messageBuffer.remaining()];
        messageBuffer.get(messageBytes);
        return Msg.fromBytes(messageBytes);
    }

    public void write(Msg mensaje) throws IOException {
        byte[] bytes = mensaje.toBytes();
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        while (buffer.hasRemaining()) {
            socketChannel.write(buffer);  // Enviar el mensaje
        }
    }

    public void close() throws IOException {
        if (socketChannel != null && socketChannel.isOpen()) {
            socketChannel.close();
            System.out.println("Cliente desconectado.");
        }
    }

}
