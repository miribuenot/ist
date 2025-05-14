package ejercicios_1_8.sc.otros;

import ejercicios_1_8.msg.Msg;
import ejercicios_1_8.msg.Msg.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.util.Scanner;

public class Client {
    private final SocketChannel clientSocket;

    public Client(int puerto) throws IOException {
        clientSocket = SocketChannel.open();
        clientSocket.connect(new InetSocketAddress("localhost", puerto));
    }

    public void start() throws IOException {
        System.out.println("Conectado al servidor.");
        Scanner scanner = new Scanner(System.in);

        login();

        String option;


        while (true) {

            System.out.println("Seleccione una operación:");
            System.out.println("1. Crear dibujo");
            System.out.println("2. Borrar Dibujo");
            System.out.println("3. Crear Figura");
            System.out.println("4. Borrar Figura");
            System.out.println("5. Mover Figura");
            System.out.println("6. Obtener figuras de un dibujo");
            System.out.println("7. Buscar figura en una coordenada");
            System.out.println("8. Salir");
            System.out.print("Opción: ");
            option = scanner.nextLine();
            switch (option) {
                case "1":
                    crearDibujo(scanner);
                    break;
                case "2":
                    borrarDibujo(scanner);
                    break;

                case "3":
                    crearFigura(scanner);
                    break;

                case "4":
                    borrarFigura(scanner);
                    break;

                case "5":
                    moverFigura(scanner);
                    break;
                case "6":
                    obtenerFiguras(scanner);
                    break;
                case "7":
                    buscarFigura(scanner);
                    break;
                case "8":
                    cerrarCliente(scanner);
                    System.exit(0);
                default:
                    System.out.println("Opción no válida. Intente de nuevo.");

            }

        }
    }


    public void login() throws IOException {
        System.out.print("Ingrese el nombre de usuario: ");
        String username = new Scanner(System.in).nextLine();
        LoginMsg loginMsg = new LoginMsg(username, new byte[0]);
        loginMsg.writeTo(clientSocket);
        ReadResult rr = Msg.readFrom(clientSocket);
        if (rr == null) {
            throw new IOException("Error al iniciar sesión.");
        }
        Msg msg_r = Msg.unpack(rr);
        if (msg_r.kind != Msg.LOGIN_R && msg_r.tag == loginMsg.tag) {
            throw new IOException("Error al iniciar sesión.");
        }
    }

    public void crearDibujo(Scanner scanner) throws IOException {
        System.out.print("Ingrese el nombre del dibujo: ");
        String name = scanner.nextLine();
        CreateDrawMsg createDrawMsg = new CreateDrawMsg(name);
        createDrawMsg.writeTo(clientSocket);
        ReadResult rr = Msg.readFrom(clientSocket);
        if (rr == null) {
            throw new IOException("Error al crear el dibujo.");
        }
        Msg msg_r = Msg.unpack(rr);
        if (msg_r.kind == Msg.CREATE_DRAW_R && msg_r.tag == createDrawMsg.tag) {
            System.out.println("Dibujo creado exitosamente con id: " + ((CreateDrawMsg_R) msg_r).n);
        } else if (msg_r.kind == Msg.ERROR && msg_r.tag == createDrawMsg.tag) {
            System.out.println(((ErrorMsg) msg_r).str);
        }else{
            System.out.println("Error al crear el dibujo.");
        }
    }

    public void borrarDibujo(Scanner scanner) throws IOException {
        System.out.print("Ingrese el id del dibujo que quiere borrar: ");
        String id_str = scanner.nextLine();
        int id;
        try {
            id = Integer.parseInt(id_str);
        } catch (NumberFormatException e) {
            System.out.println("El id debe ser un número entero.");
            return;
        }
        DeleteDrawMsg deleteDrawMsg = new DeleteDrawMsg(id);
        deleteDrawMsg.writeTo(clientSocket);
        ReadResult rr = Msg.readFrom(clientSocket);
        if (rr == null) {
            throw new IOException("Error al borrar el dibujo.");
        }
        Msg msg_r = Msg.unpack(rr);
        if (msg_r.kind == Msg.DELETE_DRAWING_R && msg_r.tag == deleteDrawMsg.tag) {
            System.out.println("Dibujo borrado exitosamente.");
        } else if (msg_r.kind == Msg.ERROR && msg_r.tag == deleteDrawMsg.tag) {
            System.out.println(((ErrorMsg) msg_r).str);
        } else {
            System.out.println("Error al borrar el dibujo.");
        }
    }

    public void crearFigura(Scanner scanner) throws IOException {
        System.out.println("Ingrese el id del dibujo en el que quiere crear la figura: ");
        String id_str = scanner.nextLine();
        int id;
        try {
            id = Integer.parseInt(id_str);
        } catch (NumberFormatException e) {
            System.out.println("El id debe ser un número entero.");
            return;
        }
        System.out.print("Ingrese datos de la figura: ");
        String datos = scanner.nextLine();
        CreateShapeMsg createShapeMsg = new CreateShapeMsg(id, datos);
        createShapeMsg.writeTo(clientSocket);
        ReadResult rr = Msg.readFrom(clientSocket);
        if (rr == null) {
            throw new IOException("Error al crear la figura.");
        }
        Msg msg_r = Msg.unpack(rr);
        if (msg_r.kind == Msg.CREATE_SHAPE_R && msg_r.tag == createShapeMsg.tag) {
            System.out.println("Figura creada exitosamente con id: " + ((CreateShapeMsg_R) msg_r).n);
        } else if (msg_r.kind == Msg.ERROR && msg_r.tag == createShapeMsg.tag) {
            System.out.println(((ErrorMsg) msg_r).str);
        } else {
            System.out.println("Error al crear la figura.");
        }

    }

    public void borrarFigura(Scanner scanner) throws IOException {
        System.out.println("Ingrese el id del dibujo en el que quiere borrar la figura: ");
        String id_d_str = scanner.nextLine();
        int id_d;
        try {
            id_d = Integer.parseInt(id_d_str);
        } catch (NumberFormatException e) {
            System.out.println("El id debe ser un número entero.");
            return;
        }
        System.out.println("Ingrese el id de la figura que quiere borrar: ");
        String id_str = scanner.nextLine();
        int id;
        try {
            id = Integer.parseInt(id_str);
        } catch (NumberFormatException e) {
            System.out.println("El id debe ser un número entero.");
            return;
        }
        DeleteShapeMsg deleteShapeMsg = new DeleteShapeMsg(id_d, id);
        deleteShapeMsg.writeTo(clientSocket);
        ReadResult rr = Msg.readFrom(clientSocket);
        if (rr == null) {
            throw new IOException("Error al borrar la figura.");
        }
        Msg msg_r = Msg.unpack(rr);
        if (msg_r.kind == Msg.DELETE_SHAPE_R && msg_r.tag == deleteShapeMsg.tag) {
            System.out.println("Figura borrada exitosamente.");
        } else if (msg_r.kind == Msg.ERROR && msg_r.tag == deleteShapeMsg.tag) {
            System.out.println(((ErrorMsg) msg_r).str);
        } else {
            System.out.println("Error al borrar la figura.");
        }
    }

    public void moverFigura(Scanner scanner) throws IOException {
        System.out.println("Ingrese el id del dibujo en el que quiere mover la figura: ");
        String id_d_str = scanner.nextLine();
        int id_d;
        try {
            id_d = Integer.parseInt(id_d_str);
        } catch (NumberFormatException e) {
            System.out.println("El id debe ser un número entero.");
            return;
        }
        System.out.println("Ingrese el id de la figura que quiere mover: ");
        String id_str = scanner.nextLine();
        int id;
        try {
            id = Integer.parseInt(id_str);
        } catch (NumberFormatException e) {
            System.out.println("El id debe ser un número entero.");
            return;
        }
        System.out.println("Ingrese la distancia en x que quiere mover la figura: ");
        String x_str = scanner.nextLine();
        int x;
        try {
            x = Integer.parseInt(x_str);
        } catch (NumberFormatException e) {
            System.out.println("La distancia debe ser un número entero.");
            return;
        }
        System.out.println("Ingrese la distancia en y que quiere mover la figura: ");
        String y_str = scanner.nextLine();
        int y;
        try {
            y = Integer.parseInt(y_str);
        } catch (NumberFormatException e) {
            System.out.println("La distancia debe ser un número entero.");
            return;
        }
        MoveShapeMsg moveShapeMsg = new MoveShapeMsg(id_d, id, x, y);
        moveShapeMsg.writeTo(clientSocket);
        ReadResult rr = Msg.readFrom(clientSocket);
        if (rr == null) {
            throw new IOException("Error al mover la figura.");
        }
        Msg msg_r = Msg.unpack(rr);
        if (msg_r.kind == Msg.MOVE_SHAPE_R && msg_r.tag == moveShapeMsg.tag) {
            System.out.println("Figura movida exitosamente.");
        } else if (msg_r.kind == Msg.ERROR && msg_r.tag == moveShapeMsg.tag) {
            System.out.println(((ErrorMsg) msg_r).str);
        } else {
            System.out.println("Error al mover la figura.");
        }
    }

    public void obtenerFiguras(Scanner scanner) throws IOException {
        System.out.println("Ingrese el id del dibujo: ");
        String id_str = scanner.nextLine();
        int id;
        try {
            id = Integer.parseInt(id_str);
        } catch (NumberFormatException e) {
            System.out.println("El id debe ser un número entero.");
            return;
        }
        GetShapesMsg getShapesMsg = new GetShapesMsg(id);
        getShapesMsg.writeTo(clientSocket);
        ReadResult rr = Msg.readFrom(clientSocket);
        if (rr == null) {
            throw new IOException("Error al obtener las figuras.");
        }
        Msg msg_r = Msg.unpack(rr);
        if (msg_r.kind == Msg.GET_SHAPES_R && msg_r.tag == getShapesMsg.tag) {
            System.out.println("Figuras obtenidas exitosamente: \n " + ((GetShapesMsg_R) msg_r).str);
        } else if (msg_r.kind == Msg.ERROR && msg_r.tag == getShapesMsg.tag) {
            System.out.println(((ErrorMsg) msg_r).str);
        } else {
            System.out.println("Error al obtener las figuras.");
        }
    }

    public void buscarFigura(Scanner scanner) throws IOException {
        System.out.println("Ingrese el id del dibujo: ");
        String id_str = scanner.nextLine();
        int id;
        try {
            id = Integer.parseInt(id_str);
        } catch (NumberFormatException e) {
            System.out.println("El id debe ser un número entero.");
            return;
        }
        System.out.println("Ingrese la coordenada x: ");
        String x_str = scanner.nextLine();
        int x;
        try {
            x = Integer.parseInt(x_str);
        } catch (NumberFormatException e) {
            System.out.println("La coordenada debe ser un número entero.");
            return;
        }
        System.out.println("Ingrese la coordenada y: ");
        String y_str = scanner.nextLine();
        int y;
        try {
            y = Integer.parseInt(y_str);
        } catch (NumberFormatException e) {
            System.out.println("La coordenada debe ser un número entero.");
            return;
        }
        GetShapePosMsg getShapePosMsg = new GetShapePosMsg(id, x, y);
        getShapePosMsg.writeTo(clientSocket);
        ReadResult rr = Msg.readFrom(clientSocket);
        if (rr == null) {
            throw new IOException("Error al obtener la posición.");
        }
        Msg msg_r = Msg.unpack(rr);
        if (msg_r.kind == Msg.GET_SHAPE_POS_R && msg_r.tag == getShapePosMsg.tag) {
            System.out.println("Posición obtenida exitosamente: " + ((GetShapePosMsg_R) msg_r).str);
        } else if (msg_r.kind == Msg.ERROR && msg_r.tag == getShapePosMsg.tag) {
            System.out.println(((ErrorMsg) msg_r).str);
        } else {
            System.out.println("Error al obtener la posición.");
        }
    }

    public void cerrarCliente(Scanner scanner) throws IOException {
        if (clientSocket != null && clientSocket.isOpen()) {
            EmptyMsg msg = new EmptyMsg();
            msg.writeTo(clientSocket);
            ReadResult rr = Msg.readFrom(clientSocket);
            if (rr == null) {
                throw new IOException("Error al cerrar el cliente.");
            }
            Msg msg_r = Msg.unpack(rr);
            if (msg_r.kind == Msg.EMPTY && msg_r.tag == msg.tag) {
                clientSocket.close();
                scanner.close();
                System.out.println("Cliente desconectado.");
            } else if (msg_r.kind == Msg.ERROR && msg_r.tag == msg.tag) {
                System.out.println(((ErrorMsg) msg_r).str);
            } else {
                throw new IOException("Error al cerrar el cliente.");
            }
        }
    }

}
