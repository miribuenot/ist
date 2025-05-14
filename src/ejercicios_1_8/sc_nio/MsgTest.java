package ejercicios_1_8.sc_nio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MsgTest {
    @Test
    public void testToBytes() {
        Msg msg = new Msg("Hola, mundo!");
        byte[] bytes = msg.toBytes();
        assertNotNull(bytes);
        assertEquals(16, bytes.length);
    }

    @Test
    public void testFromBytes() {
        byte[] bytes = {0x0C, 0x00, 0x00, 0x00, 'H', 'o', 'l', 'a', ',', ' ', 'm', 'u', 'n', 'd', 'o', '!'};
        Msg msg = Msg.fromBytes(bytes);
        assertNotNull(msg);
        assertEquals("Hola, mundo!", msg.getContent());
    }

    @Test
    public void testRoundTrip() {
        Msg originalMsg = new Msg("Hola, mundo!");
        byte[] bytes = originalMsg.toBytes();
        Msg msg = Msg.fromBytes(bytes);
        assertEquals(originalMsg.getContent(), msg.getContent());
    }

    @Test
    public void testInvalidBytes() {
        byte[] bytes = {0x00, 0x00, 0x00, 0x00};
        Msg msg = Msg.fromBytes(bytes);
        assertEquals(msg.getContent(), "");
    }
}