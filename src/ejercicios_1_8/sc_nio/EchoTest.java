package ejercicios_1_8.sc_nio;

import org.junit.jupiter.api.Test;

import java.io.IOException;

public class EchoTest {

    @Test
    public void test1() throws IOException, InterruptedException {
        // Iniciar el servidor en un hilo separado
        Thread serverThread = new Thread(() -> {
            try {
                var srv = new Server3(9999);
                srv.start();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        serverThread.start();

        // Esperar a que el servidor esté completamente listo antes de intentar conectarse
        Thread.sleep(1000);

        // Iniciar el cliente
        var cli = new Client2("localhost", 9999);
        var cli2 = new Client2("localhost", 9999);
        var msg = new Msg("hi there");
        cli.write(msg);
        cli.write(msg);
        cli2.write(msg);
        // Leer la respuesta del servidor
        var s = cli.read();
        System.err.println("Cliente recibió: " + s.getContent());
        var s3 = cli2.read();
        System.err.println("Cliente 2 recibió 2: " + s3.getContent());
        cli2.close();
        var s2 = cli.read();
        System.err.println("Cliente recibió 2: " + s2.getContent());
        cli.close();
    }
}

