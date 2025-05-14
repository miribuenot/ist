package ejercicios_1_8.sc;

import ejercicios_1_8.msg.Msg;
import ejercicios_1_8.usuarios.Usr;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.channels.AsynchronousCloseException;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Scanner;


public class Server_S {
    private final ServerSocketChannel serverSocket;
    private static volatile boolean running = true;
    private static Servicio servicio;

    public Server_S(int puerto, Servicio servicio) throws IOException {
        serverSocket = ServerSocketChannel.open();
        serverSocket.bind(new InetSocketAddress(puerto));
        Server_S.servicio = servicio;
        System.out.println("Servidor iniciado en el puerto " + puerto);
        servicio.init();

    }


    public void aceptarCliente() throws IOException {
        if (!running) {
            return;
        }
        SocketChannel clientChannel = serverSocket.accept();
        if (clientChannel != null) {
            System.out.println("Nuevo cliente conectado: " + clientChannel.getRemoteAddress());
            new ClienteHandler(clientChannel).start();
        }
    }


    public void start() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::cerrarServidor));

        new Thread(this::leerEntradaUsuario).start();
        System.out.println("Servidor en espera de conexiones...");
        try {
            while (running) {
                aceptarCliente();
            }
        } catch (IOException e) {
            if (!(e instanceof AsynchronousCloseException)) {
                System.err.println("Error en el servidor: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }


    private void leerEntradaUsuario() {
        Scanner scanner = new Scanner(System.in);
        while (running) {
            String input = scanner.nextLine();
            if ("salir".equalsIgnoreCase(input)) {
                cerrarServidor();
            }
        }
        scanner.close();
    }

    public static class ClienteHandler extends Thread {
        public final SocketChannel csc;
        public Usr user;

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
                Msg.ReadResult rr = Msg.readFrom(csc);
                if (rr == null) {
                    System.out.println("Cliente desconectado: " + csc.getRemoteAddress());
                    cerrarCliente();
                    break;
                }
                Msg msg = Msg.unpack(rr);
                try {
                    servicio.manejarPeticion(msg, this);
                } catch (Exception ex) {
                    Msg.ErrorMsg error = new Msg.ErrorMsg(ex.toString());
                    error.writeTo(csc);
                }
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

    public void cerrarServidor() {
        running = false;
        try {
            if (serverSocket != null && serverSocket.isOpen()) {
                System.out.println("Cerrando el servidor...");
                servicio.cerrar();
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error al cerrar el servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        try {
            Server_S server = new Server_S(12345, new ServicioDibujo("dibujos.txt"));  // Puerto 12345
            server.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
