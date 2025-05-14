package ejercicios_1_8.sc_nio;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public class Msg2 {
    // Tipo de mensaje
    public static final int MSG_LOGIN = 1;
    public static final int MSG_CREAR_DIBUJO = 2;
    public static final int MSG_BORRAR_DIBUJO = 3;
    public static final int MSG_CREAR_FIGURA = 4;
    public static final int MSG_BORRAR_FIGURA = 5;
    public static final int MSG_MOVER_FIGURA = 6;
    public static final int MSG_OBTENER_FIGURAS = 7;
    public static final int MSG_ERROR = 8;

    // Atributos
    private int tipo;    // Tipo de mensaje (ej: Login, Crear Dibujo, etc.)
    private int tag;     // Identificador único de la petición
    private byte[] datos; // Datos de la carga útil del mensaje

    public Msg2(int tipo, int tag, byte[] datos) {
        this.tipo = tipo;
        this.tag = tag;
        this.datos = datos;
    }

    public int getTipo() {
        return tipo;
    }

    public int getTag() {
        return tag;
    }

    public byte[] getDatos() {
        return datos;
    }

    // Método para convertir el mensaje a bytes para enviarlo
    public byte[] toBytes() {
        // Primero calculamos la longitud de los datos (tamaño de la carga útil)
        int length = 4 + 4 + 4 + datos.length; // 4 bytes para tipo, 4 para tag, 4 para longitud, más los datos
        ByteBuffer buffer = ByteBuffer.allocate(length);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        buffer.putInt(tipo); // Tipo de mensaje
        buffer.putInt(tag);  // Tag único
        buffer.putInt(datos.length);  // Longitud de los datos
        buffer.put(datos);  // Los datos

        return buffer.array();
    }

    // Método para convertir bytes en un objeto Msg
    public static Msg2 fromBytes(byte[] byteArray) {
        ByteBuffer buffer = ByteBuffer.wrap(byteArray);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        int tipo = buffer.getInt();  // Leer el tipo de mensaje
        int tag = buffer.getInt();   // Leer el tag
        int dataLength = buffer.getInt(); // Leer la longitud de los datos
        byte[] datos = new byte[dataLength];
        buffer.get(datos);  // Leer los datos

        return new Msg2(tipo, tag, datos);
    }

    // Métodos específicos para crear peticiones de cada tipo
    public static Msg2 crearLogin(String usuario) {
        byte[] datos = usuario.getBytes(StandardCharsets.UTF_8);
        return new Msg2(MSG_LOGIN, generateTag(), datos);
    }

    public static Msg2 crearDibujo(String nombreDibujo) {
        byte[] datos = nombreDibujo.getBytes(StandardCharsets.UTF_8);
        return new Msg2(MSG_CREAR_DIBUJO, generateTag(), datos);
    }

    public static Msg2 borrarDibujo(String nombreDibujo) {
        byte[] datos = nombreDibujo.getBytes(StandardCharsets.UTF_8);
        return new Msg2(MSG_BORRAR_DIBUJO, generateTag(), datos);
    }

    public static Msg2 crearFigura(String figuraData) {
        byte[] datos = figuraData.getBytes(StandardCharsets.UTF_8);
        return new Msg2(MSG_CREAR_FIGURA, generateTag(), datos);
    }

    public static Msg2 borrarFigura(String figuraId) {
        byte[] datos = figuraId.getBytes(StandardCharsets.UTF_8);
        return new Msg2(MSG_BORRAR_FIGURA, generateTag(), datos);
    }

    public static Msg2 moverFigura(String figuraId, String nuevaPosicion) {
        byte[] datos = (figuraId + ":" + nuevaPosicion).getBytes(StandardCharsets.UTF_8);
        return new Msg2(MSG_MOVER_FIGURA, generateTag(), datos);
    }

    public static Msg2 obtenerFiguras(String dibujoId) {
        byte[] datos = dibujoId.getBytes(StandardCharsets.UTF_8);
        return new Msg2(MSG_OBTENER_FIGURAS, generateTag(), datos);
    }

    public static Msg2 error(String errorMessage) {
        byte[] datos = errorMessage.getBytes(StandardCharsets.UTF_8);
        return new Msg2(MSG_ERROR, generateTag(), datos);
    }

    // Generación de un tag único para la petición
    private static int generateTag() {
        return (int) (Math.random() * Integer.MAX_VALUE);
    }
}

