package ejercicios_1_8.sc;

import ejercicios_1_8.msg.Msg;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;

import static ejercicios_1_8.msg.Msg.*;

public class Client_S {
    private final SocketChannel clientSocket;

    public Client_S(int puerto) throws IOException {
        clientSocket = SocketChannel.open();
        clientSocket.connect(new InetSocketAddress("localhost", puerto));
    }

    private Msg send_recv(Msg msg) throws IOException {
        msg.writeTo(clientSocket);
        ReadResult rr = Msg.readFrom(clientSocket);
        if (rr == null) {
            throw new IOException("Error en la recepción.");
        }
        Msg msg_r = Msg.unpack(rr);
        if (msg_r.kind == Msg.ERROR && msg_r.tag == msg.tag) {
            throw new IOException(((ErrorMsg) msg_r).str);
        } else if (msg.tag != msg_r.tag) {
            throw new IOException("Error en la recepción.");
        }
        return msg_r;
    }


    public void login(String username) {
        LoginMsg loginMsg = new LoginMsg(username, new byte[0]);
        try {
            Msg response = send_recv(loginMsg);
            if (response.kind != LOGIN_R) {
                throw new IOException("Error al iniciar sesión.");
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public int crearDibujo(String name) {
        CreateDrawMsg createDrawMsg = new CreateDrawMsg(name);
        try {
            Msg response = send_recv(createDrawMsg);
            if (response.kind != CREATE_DRAW_R) {
                throw new IOException("Error al crear el dibujo.");
            }
            return ((CreateDrawMsg_R) response).n;
        } catch (IOException e) {
            System.err.println(e.getMessage());
            return -1;
        }
    }

    public void borrarDibujo(int id) {
        DeleteDrawMsg deleteDrawMsg = new DeleteDrawMsg(id);
        try{
            Msg response = send_recv(deleteDrawMsg);
            if (response.kind != DELETE_DRAWING_R) {
                throw new IOException("Error al borrar el dibujo.");
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public int crearFigura(int id, String datos)  {
        CreateShapeMsg createShapeMsg = new CreateShapeMsg(id, datos);
        try {
            Msg response = send_recv(createShapeMsg);
            if (response.kind != CREATE_SHAPE_R) {
                throw new IOException("Error al crear la figura.");
            }
            return ((CreateShapeMsg_R) response).n;
        } catch (IOException e) {
            System.err.println(e.getMessage());
            return -1;
        }
    }

    public void borrarFigura(int id_d, int id) {
        DeleteShapeMsg deleteShapeMsg = new DeleteShapeMsg(id_d, id);
        try {
            send_recv(deleteShapeMsg);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public void moverFigura(int id_d, int id, int x, int y) throws IOException {
        MoveShapeMsg moveShapeMsg = new MoveShapeMsg(id_d, id, x, y);
        try {
            send_recv(moveShapeMsg);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public String obtenerFiguras(int id) {
        GetShapesMsg getShapesMsg = new GetShapesMsg(id);
        try {
            Msg response = send_recv(getShapesMsg);
            if (response.kind != GET_SHAPES_R) {
                throw new IOException("Error al obtener las figuras.");
            }
            return ((GetShapesMsg_R) response).str;
        } catch (IOException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    public String buscarFigura(int id, int x, int y) {
        GetShapePosMsg getShapePosMsg = new GetShapePosMsg(id, x, y);
        try {
            Msg response = send_recv(getShapePosMsg);
            if (response.kind != GET_SHAPE_POS_R) {
                throw new IOException("Error al obtener la figura.");
            }
            return ((GetShapePosMsg_R) response).str;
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

}
