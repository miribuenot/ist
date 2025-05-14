package ejercicios_1_8.otros;

import ejercicios_1_8.sc.otros.Client;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Client client = new Client(8080);
        client.start();
    }
}