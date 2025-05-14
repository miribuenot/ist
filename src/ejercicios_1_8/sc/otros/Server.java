package ejercicios_1_8.sc.otros;

import ejercicios_1_8.figuras.Cord;
import ejercicios_1_8.figuras.Figura;
import ejercicios_1_8.msg.*;
import ejercicios_1_8.usuarios.Usr;
import ejercicios_1_8.Draw;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.channels.AsynchronousCloseException;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

import static ejercicios_1_8.msg.Msg.*;

public class Server {
    private final ServerSocketChannel serverSocket;
    private static Map<Integer, Draw> dibujos; // Mapa para almacenar dibujos
    private static AtomicInteger nextId = new AtomicInteger(0); // Para asignar IDs a nuevos dibujos
    private final String filePath = "dibujos.txt"; // Ruta del archivo
    private static volatile boolean running = true; // Bandera para controlar el estado del servidor
    private static final Object lock = new Object(); // Objeto de bloqueo estático

    public Server(int puerto) throws IOException {
        serverSocket = ServerSocketChannel.open();
        serverSocket.bind(new InetSocketAddress(puerto));
        System.out.println("Servidor iniciado en el puerto " + puerto);
        dibujos = new HashMap<>();
        cargarDibujos();
    }

    // Manejadores de mensajes
    @FunctionalInterface
    public interface Manejador {
        Msg manejar(Msg msg, Usr user);
    }

    private static final Map<Byte, Manejador> manejadores;

    static {
        manejadores = new HashMap<>();
        manejadores.put(LOGIN, (msg, user) -> login((LoginMsg) msg, user));
        manejadores.put(CREATE_DRAW, (msg, user) -> createDraw((CreateDrawMsg) msg, user));
        manejadores.put(DELETE_DRAW, (msg, user) -> deleteDraw((DeleteDrawMsg) msg, user));
        manejadores.put(CREATE_SHAPE, (msg, user) -> createShape((CreateShapeMsg) msg, user));
        manejadores.put(DELETE_SHAPE, (msg, user) -> deleteShape((DeleteShapeMsg) msg, user));
        manejadores.put(MOVE_SHAPE, (msg, user) -> moveShape((MoveShapeMsg) msg, user));
        manejadores.put(GET_SHAPES, (msg, user) -> getShapes((GetShapesMsg) msg, user));
        manejadores.put(GET_SHAPE_POS, (msg, user) -> getShapePos((GetShapePosMsg) msg, user));
        manejadores.put(ERROR, (msg, user) -> error((ErrorMsg) msg, user));
        manejadores.put(EMPTY, (msg, user) -> empty((EmptyMsg) msg, user));
    }


    private void cargarDibujos() {
        File file = new File(filePath);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                String linea = reader.readLine();
                int n;
                if (linea != null) {
                    n = Integer.parseInt(linea);
                } else {
                    throw new RuntimeException("El archivo de dibujos esta vacio");
                }
                if ((linea = reader.readLine()) != null) {
                    nextId.set(Integer.parseInt(linea));
                } else {
                    throw new RuntimeException("Error al leer los dibujos.");
                }
                for (int i = 0; i < n; i++) {
                    Draw draw = Draw.readFrom(reader);
                    dibujos.put(draw.id, draw);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            try {
                if(file.createNewFile()){
                    System.out.println("Archivo de dibujos creado exitosamente.");
                }
            } catch (IOException e) {
                System.err.println("Error al crear el archivo de dibujos: " + e.getMessage());
            }
        }
    }

    private void guardarDibujosEnArchivo() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(dibujos.size() + "\n");
            writer.write(nextId.get() + "\n");
            for (Draw draw : dibujos.values()) {
                draw.writeTo(writer);
                writer.write("\n");
            }
        } catch (IOException e) {
            System.err.println("Error al guardar los dibujos en el archivo: " + e.getMessage());
        }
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


    public void cerrarServidor() {
        running = false;
        try {
            if (serverSocket != null && serverSocket.isOpen()) {
                System.out.println("Cerrando el servidor...");
                guardarDibujosEnArchivo();
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error al cerrar el servidor: " + e.getMessage());
            e.printStackTrace();
        }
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
                    manejarPeticion(msg);
                } catch (Exception ex) {
                    ErrorMsg error = new ErrorMsg(ex.toString());
                    error.writeTo(csc);
                }
            }
        }

        public void manejarPeticion(Msg msg) {
            Manejador manejador = manejadores.get(msg.kind);
            if (manejador == null) {
                throw new RuntimeException("No se encuentra el manejador para el mensaje");
            } else if (msg.kind == LOGIN) {
                LoginMsg msglogin = (LoginMsg) msg;
                user = new Usr(msglogin.str);
            }
            Msg msg_r = manejador.manejar(msg, user);
            msg_r.writeTo(csc);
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

    private static boolean checkEditor(Draw draw, Usr user) {
        return draw.editors.contains(user);
    }

    private static boolean checkViewer(Draw draw, Usr user) {
        return draw.viewers.contains(user);
    }

    public static Msg login(LoginMsg msg, Usr user) {
        return new LoginMsg_R(msg.tag, msg.bytes);
    }

    public static Msg createDraw(CreateDrawMsg msg, Usr user) {

        synchronized (lock) {
            int id = nextId.incrementAndGet();
            Draw newDraw = new Draw(id, msg.str, user);
            dibujos.put(newDraw.id, newDraw);
            return new CreateDrawMsg_R(msg.tag, newDraw.id);

        }

    }

    public static Msg deleteDraw(DeleteDrawMsg msg, Usr user) {
        synchronized (lock) {
            if (!dibujos.containsKey(msg.n)) {
                return new ErrorMsg(msg.tag, "Dibujo no encontrado");
            }
            if (!checkEditor(dibujos.get(msg.n), user)) {
                return new ErrorMsg(msg.tag, "No tienes permiso para eliminar el dibujo");
            }
            dibujos.remove(msg.n);
            return new DeleteDrawMsg_R(msg.tag);
        }
    }

    public static Msg createShape(CreateShapeMsg msg, Usr user) {
        synchronized (lock) {
            Draw draw = dibujos.get(msg.n);
            if (draw != null) {
                if (!checkEditor(draw, user)) {
                    return new ErrorMsg(msg.tag, "No tienes permiso para crear figuras");
                }
                try {
                    BufferedReader reader = new BufferedReader(new StringReader(msg.data));
                    String shapeData = reader.readLine();
                    Figura figura = Draw.parse(reader, shapeData);
                    draw.addFig(figura);
                    return new CreateShapeMsg_R(msg.tag, figura.id);
                } catch (Exception e) {
                    return new ErrorMsg(msg.tag, "Error al crear la figura: " + e.getMessage());
                }
            }
            return new ErrorMsg(msg.tag, "Dibujo no encontrado");
        }
    }


    public static Msg deleteShape(DeleteShapeMsg msg, Usr user) {
        synchronized (lock) {
            Draw draw = dibujos.get(msg.n); // Obtener el dibujo
            if (draw != null) {
                if (!checkEditor(draw, user)) {
                    return new ErrorMsg(msg.tag, "No tienes permiso para eliminar figuras");
                }
                draw.delFig(msg.id);
                return new DeleteShapeMsg_R(msg.tag); // Devolver respuesta
            }
            return new ErrorMsg(msg.tag, "Dibujo no encontrado");
        }
    }

    public static Msg moveShape(MoveShapeMsg msg, Usr user) {
        synchronized (lock) {
            Draw draw = dibujos.get(msg.n);
            if (draw != null) {
                if (!checkEditor(draw, user)) {
                    return new ErrorMsg(msg.tag, "No tienes permiso para mover figuras");
                }
                draw.moveFig(msg.id, msg.x, msg.y);
                return new MoveShapeMsg_R(msg.tag); // Devolver respuesta
            }
            return new ErrorMsg(msg.tag, "Dibujo no encontrado");
        }
    }

    public static Msg getShapes(GetShapesMsg msg, Usr user) {
        Draw draw = dibujos.get(msg.n);
        if (draw != null) {
            if (!checkViewer(draw, user)) {
                return new ErrorMsg(msg.tag, "No tienes permiso para ver las figuras");
            }
            return new GetShapesMsg_R(msg.tag, draw.toString());
        }
        return new ErrorMsg(msg.tag, "Dibujo no encontrado");
    }

    public static Msg getShapePos(GetShapePosMsg msg, Usr user) {
        Draw draw = dibujos.get(msg.n);
        if (draw != null) {
            if (!checkViewer(draw, user)) {
                return new ErrorMsg(msg.tag, "No tienes permiso para ver las figuras");
            }
            Cord cord = new Cord(msg.x, msg.y);
            Figura fig = draw.cont(cord);
            if (fig == null) {
                return new ErrorMsg(msg.tag, "Figura no encontrada");
            }
            return new GetShapePosMsg_R(msg.tag, fig.toString());
        }
        return new ErrorMsg(msg.tag, "Dibujo no encontrado");
    }

    public static Msg error(ErrorMsg msg, Usr user) {
        return new EmptyMsg(msg.tag);
    }

    public static Msg empty(EmptyMsg msg, Usr user) {
        return new EmptyMsg(msg.tag);
    }
}
