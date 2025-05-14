package ejercicios_1_8.sc;

import ejercicios_1_8.Draw;
import ejercicios_1_8.figuras.Cord;
import ejercicios_1_8.figuras.Figura;
import ejercicios_1_8.msg.Msg;
import ejercicios_1_8.usuarios.Usr;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static ejercicios_1_8.msg.Msg.*;
import static ejercicios_1_8.msg.Msg.EMPTY;

public class ServicioDibujo extends Servicio{
    private static Map<Integer, Draw> dibujos; // Mapa para almacenar dibujos
    private static final Object lock = new Object(); // Objeto de bloqueo estático
    private static String filePath = "dibujos.txt"; // Ruta del archivo
    private static final AtomicInteger nextId = new AtomicInteger(0); // Para asignar IDs a nuevos dibujos

    public ServicioDibujo(String path) {
        dibujos = new HashMap<>();
        filePath = path;
    }

    public void init() {
        cargarDibujos();
    }



    private static void cargarDibujos() {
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


    public static void guardarDibujosEnArchivo() {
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

    public void cerrar() {
        guardarDibujosEnArchivo();
    }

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

                    if (shapeData == null || shapeData.isEmpty()) {
                        return new ErrorMsg(msg.tag, "Datos de figura vacíos o inválidos.");
                    }

                    Figura figura = Draw.parse(reader, shapeData);
                    draw.addFig(figura);
                    return new CreateShapeMsg_R(msg.tag, figura.id);
                } catch (RuntimeException e) {
                    return new ErrorMsg(msg.tag, "Tipo de figura no soportado: " + e.getMessage());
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
        synchronized (lock){
            Draw draw = dibujos.get(msg.n);
            if (draw != null) {
                if (!checkViewer(draw, user)) {
                    return new ErrorMsg(msg.tag, "No tienes permiso para ver las figuras");
                }
                return new GetShapesMsg_R(msg.tag, draw.mostrarInfo());
            }
            return new ErrorMsg(msg.tag, "Dibujo no encontrado");
        }

    }

    public static Msg getShapePos(GetShapePosMsg msg, Usr user) {
        synchronized (lock) {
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

    }

    public static Msg error(ErrorMsg msg, Usr user) {
        return new EmptyMsg(msg.tag);
    }

    public static Msg empty(EmptyMsg msg, Usr user) {
        return new EmptyMsg(msg.tag);
    }




        public void manejarPeticion(Msg msg, Server_S.ClienteHandler clienteHandler){
            Manejador manejador = manejadores.get(msg.kind);
            if (manejador == null) {
                throw new RuntimeException("No se encuentra el manejador para el mensaje");
            } else if (msg.kind == LOGIN) {
                LoginMsg msglogin = (LoginMsg) msg;
                clienteHandler.user = new Usr(msglogin.str);
            }
            Msg msg_r = manejador.manejar(msg, clienteHandler.user);
            msg_r.writeTo(clienteHandler.csc);
        }

}
