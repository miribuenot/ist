package ejercicios_1_8.sc_nio;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.*;

public class Server2 {
    private ServerSocketChannel ssc;

    public Server2(int puerto) throws IOException {
        ssc = ServerSocketChannel.open();
        ssc.bind(new InetSocketAddress(puerto));
        ssc.configureBlocking(false);
    }

    public void aceptarCliente(Selector sel) throws IOException {
        SocketChannel clientChannel = ssc.accept();
        if (clientChannel != null) {
            clientChannel.configureBlocking(false);
            clientChannel.register(sel, SelectionKey.OP_READ);
            System.out.println("Cliente conectado: " + clientChannel.getRemoteAddress());
        }
    }

    public void manejarCliente(ByteBuffer buffer, SelectionKey key) throws IOException {
        SocketChannel csc = (SocketChannel) key.channel();
        ByteBuffer lengthBuffer = ByteBuffer.allocate(4);

        // Leer los 4 primeros bytes para obtener la longitud del mensaje
        while (lengthBuffer.hasRemaining()) {
            int bytesRead = csc.read(lengthBuffer);  // Lee los bytes de longitud
            if (bytesRead == -1) {
                // Cliente desconectado
                System.out.println("Cliente desconectado (canal cerrado).");
                cerrarCliente(csc);  // Llamar al método de cierre
                return;
            }
        }

        lengthBuffer.flip();
        int messageLength = lengthBuffer.order(ByteOrder.LITTLE_ENDIAN).getInt();  // Convertir los 4 bytes en un entero que es la longitud del mensaje

        if (messageLength == 0) {
            // Si el mensaje tiene longitud 0, probablemente el cliente se desconectó
            System.out.println("Longitud de mensaje 0 recibida. El cliente podría haberse desconectado.");
            cerrarCliente(csc);  // Llamar al método de cierre
            return;
        }

        // Leer el contenido del mensaje
        ByteBuffer messageBuffer = ByteBuffer.allocate(messageLength);

        while (messageBuffer.hasRemaining()) {
            int bytesRead = csc.read(messageBuffer);  // Leer el contenido del mensaje
            if (bytesRead == -1) {
                System.out.println("Error: el canal del cliente se cerró inesperadamente.");
                cerrarCliente(csc);  // Llamar al método de cierre
                return;
            }
        }

        messageBuffer.flip();  // Preparar el buffer para leer los datos
        byte[] messageBytes = new byte[messageBuffer.remaining()];
        messageBuffer.get(messageBytes);  // Obtener los datos del buffer en un arreglo de bytes

        // Convertir los bytes en un objeto Msg
        Msg msg = Msg.fromBytes(messageBytes);
        System.out.println("Mensaje recibido del cliente: " + msg.getContent());

        // Convertir el mensaje de vuelta a bytes para enviarlo
        byte[] response = msg.toBytes();
        ByteBuffer responseBuffer = ByteBuffer.wrap(response);

        // Enviar el mensaje de vuelta al cliente
        while (responseBuffer.hasRemaining()) {
            csc.write(responseBuffer);  // Escribir en el canal del cliente
        }
    }

    // Método para cerrar el canal del cliente y liberar recursos
    private void cerrarCliente(SocketChannel csc) throws IOException {
        if (csc != null && csc.isOpen()) {
            System.out.println("Cerrando el canal del cliente...");
            csc.close();
        }
    }

    // Método para cerrar el servidor
    public void cerrarServidor() throws IOException {
        if (ssc != null && ssc.isOpen()) {
            System.out.println("Cerrando el servidor...");
            ssc.close();
        }
    }

    public void start() throws IOException {
        Selector sel = Selector.open();
        ssc.register(sel, SelectionKey.OP_ACCEPT);

        System.out.println("Servidor en espera de conexiones en puerto " + ssc.getLocalAddress());

        while (true) {
            sel.select();
            var selKeys = sel.selectedKeys();
            var iterator = selKeys.iterator();

            ByteBuffer buffer = ByteBuffer.allocate(1024);  // Buffer para recibir datos
            while (iterator.hasNext()) {
                SelectionKey key = iterator.next();
                iterator.remove();

                if (key.isAcceptable()) {
                    aceptarCliente(sel);
                } else if (key.isReadable()) {
                    manejarCliente(buffer, key);
                }
            }
        }
    }
}
