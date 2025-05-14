package practica.sc;

import ejercicios_1_8.msg.Msg;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;

import static ejercicios_1_8.msg.Msg.*;

public class ClienteMom {
    private final SocketChannel clientSocket;

    public ClienteMom(int puerto) throws IOException {
        clientSocket = SocketChannel.open();
        clientSocket.connect(new InetSocketAddress("localhost", puerto));
    }


    private Msg send_recv(Msg msg) throws IOException {
        msg.writeTo(clientSocket);
        Msg.ReadResult rr = Msg.readFrom(clientSocket);
        if (rr == null) {
            throw new IOException("Error en la recepción.");
        }
        Msg msg_r = Msg.unpack(rr);
        if (msg_r.kind == Msg.ERROR && msg_r.tag == msg.tag) {
            throw new IOException(((Msg.ErrorMsg) msg_r).str);
        } else if (msg.tag != msg_r.tag) {
            System.err.println(msg.tag + " != " + msg_r.tag);
            throw new IOException("Error en la recepción.");
        }
        return msg_r;
    }


    public void open(String username) {
        Msg.OpenMsg openMsg = new Msg.OpenMsg(username);
        try {
            Msg response = send_recv(openMsg);
            if (response.kind != OPEN_R) {
                throw new IOException("Error al iniciar sesión.");
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void close() {
        Msg.CloseMsg closeMsg = new Msg.CloseMsg();
        try {
            send_recv(closeMsg);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void mk(String name) {
        Msg.MkMsg mkMsg = new Msg.MkMsg(name);
        try {
            Msg response = send_recv(mkMsg);
            if (response.kind != MK_R) {
                throw new IOException("Error al crear el canal.");
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void rm(String name) {
        Msg.RmMsg rmMsg = new Msg.RmMsg(name);
        try {
            Msg response = send_recv(rmMsg);
            if (response.kind != RM_R) {
                throw new IOException("Error al borrar el canal.");
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void write(String name, String message) {
        Msg.WriteMsg writeMsg = new Msg.WriteMsg(name, message);
        try {
            Msg response = send_recv(writeMsg);
            if (response.kind != WRITE_R) {
                throw new IOException("Error al escribir en el canal.");
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public String read(String name, boolean dontwait) {
        Msg.ReadMsg readMsg = new Msg.ReadMsg(name, dontwait);
        try {
            Msg response = send_recv(readMsg);
            if (response.kind != READ_R) {
                throw new IOException("Error al leer del canal.");
            }
            return ((ReadMsg_R) response).str;
        } catch (IOException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }


    public void cerrarCliente() throws IOException {
        if (clientSocket != null && clientSocket.isOpen()) {
            EmptyMsg msg = new EmptyMsg();
            try {
                Msg msg_r = send_recv(msg);
                if (msg_r.kind == Msg.EMPTY) {
                    clientSocket.close();
                    System.out.println("Cliente desconectado.");
                }
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        try {
            ClienteMom client = new ClienteMom(12345);  // Puerto 12345
            client.open("testUser");
            client.mk("canal1");
            client.write("canal1", "hola");
            System.out.println(client.read("canal1", true));
            client.rm("canal1");
            client.close();
            client.cerrarCliente();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
