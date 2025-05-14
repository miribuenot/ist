package ejercicios_1_8.sc_io;
import java.io.*;
import java.net.*;

public class Server {
    private ServerSocket servidor;

    public Server(int puerto) throws IOException {
        servidor = new ServerSocket(puerto);
    }

    private void xstart() {
        System.out.println("Servidor iniciado. Esperando clientes...");

        while (true) {
            try {
                Socket clientSock = servidor.accept();
                System.out.println("Cliente conectado: " + clientSock.getInetAddress());

                // Crear un hilo para manejar la comunicación con el cliente
                ClientThread manejador = new ClientThread(clientSock);
                new Thread(manejador).start();
            } catch (IOException e) {
                System.err.println("Error al aceptar cliente: " + e.getMessage());
            }
        }
    }

    public void start(){
        new Thread(this::xstart).start();
    }

    private class ClientThread implements Runnable {
        private Socket clientSock;

        public ClientThread(Socket clientSock) {
            this.clientSock = clientSock;
        }

        @Override
        public void run() {
            try {
                // Leer mensajes del cliente
                BufferedReader reader = new BufferedReader(new InputStreamReader(clientSock.getInputStream()));
                PrintWriter escritor = new PrintWriter(clientSock.getOutputStream(), true);
                String mensaje;
                while ((mensaje = reader.readLine()) != null) {
                    System.err.println("Mensaje recibido de cliente: " + mensaje);

                    // Enviar respuesta al cliente
                    escritor.println(mensaje);
                }
                reader.close();
                escritor.close();
            } catch (IOException e) {
                System.err.println("Error al leer o escribir en el cliente: " + e.getMessage());
            } finally {
                try {
                    clientSock.close();
                } catch (IOException e) {
                    System.err.println("Error al cerrar el cliente: " + e.getMessage());
                }
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Server server = new Server(8000);
        server.start();
    }
}
