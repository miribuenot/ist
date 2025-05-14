package ejercicios_1_8.sc_nio;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public class Msg {
    private String content;

    public Msg(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public static Msg fromBytes(byte[] data) {
        return new Msg(new String(data, StandardCharsets.UTF_8));  // Convertir bytes a String
    }

    public byte[] toBytes() {
        byte[] messageBytes = content.getBytes(StandardCharsets.UTF_8);
        int length = messageBytes.length;
        ByteBuffer buffer = ByteBuffer.allocate(4 + length);  // 4 bytes para la longitud
        buffer.order(ByteOrder.LITTLE_ENDIAN);  // Asegúrate de usar LITTLE_ENDIAN
        buffer.putInt(length);  // Poner la longitud
        buffer.put(messageBytes);  // Poner los bytes del mensaje
        return buffer.array();  // Retornar el arreglo de bytes
    }
}
