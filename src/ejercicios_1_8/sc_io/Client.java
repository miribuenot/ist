package ejercicios_1_8.sc_io;

import java.io.*;
import java.net.*;

public class Client {
        public static void main(String[] args) throws IOException {
            Socket cliente = new Socket("localhost", 8000);
            BufferedReader lector = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            PrintWriter escritor = new PrintWriter(cliente.getOutputStream(), true);

            escritor.println("Hola servidor!");
            escritor.println("Hola servidor2!");
            System.err.println("Respuesta del servidor: " + lector.readLine());
            System.err.println("Respuesta del servidor2: " + lector.readLine());

            cliente.close();
        }
}
