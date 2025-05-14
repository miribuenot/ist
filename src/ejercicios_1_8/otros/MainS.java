package ejercicios_1_8.otros;

import ejercicios_1_8.sc.*;

import java.io.IOException;

public class MainS {
    public static void main(String[] args) throws IOException {
        Servicio serv = new ServicioDibujo("dibujos.txt");
        Server_S Server = new Server_S(8080, serv);
        Server.start();
    }
}