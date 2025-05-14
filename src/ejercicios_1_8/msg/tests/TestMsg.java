//package Ejercicios_1_8.Msg.Tests;
//
//import Ejercicios_1_8.Msg.Msg;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//
//import static Ejercicios_1_8.Msg.Msg.*;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//class TestMsg {
//
//    @Test
//    void testEmptyMsg() {
//        EmptyMsg msg = new EmptyMsg();
//        Assertions.assertEquals(Msg.EMPTY, msg.kind);
//        assertEquals(0, msg.dsz);
//    }
//
//
//    @Test
//    void testLoginMsg() {
//        String username = "testUser";
//        LoginMsg msg = new LoginMsg(username, new byte[1]);
//
//        assertEquals(Msg.LOGIN, msg.kind);
//        // Ajustar la posición del ByteBuffer al contenido de la cadena
//        msg.buf.position(HDRSZ); // Mueve la posición después del encabezado
//        assertEquals(username, getStr(msg.buf));  // Verifica si el nombre de usuario es correcto
//        assertEquals(1, getBytes(msg.buf).length);
//    }
//
//    @Test
//    void testCreateDrawingMsg() {
//        String drawingName = "MyDrawing";
//        CreateDrawMsg msg = new CreateDrawMsg(drawingName);
//
//        assertEquals(Msg.CREATE_DRAW, msg.kind);
//        msg.buf.position(HDRSZ);
//        assertEquals(drawingName, getStr(msg.buf));
//    }
//
//    @Test
//    void testDeleteDrawingMsg() {
//        DeleteDrawMsg msg = new DeleteDrawMsg(2);
//
//        assertEquals(Msg.DELETE_DRAW, msg.kind);
//        msg.buf.position(HDRSZ);
//        assertEquals(2, msg.buf.getInt(HDRSZ));
//        assertEquals(2, msg.n);
//    }
//
//    @Test
//    void testCreateShapeMsg() {
//        CreateShapeMsg msg = new CreateShapeMsg(1, "Circulo 1 1 3");
//
//        assertEquals(Msg.CREATE_SHAPE, msg.kind);
//        msg.buf.position(HDRSZ);
//        assertEquals("Circulo 1 1 3", msg.data);
//    }
//
//    @Test
//    void testDeleteShapeMsg() {
//        int id = 1;
//        DeleteShapeMsg msg = new DeleteShapeMsg(id, id);
//
//        assertEquals(Msg.DELETE_SHAPE, msg.kind);
//        msg.buf.position(HDRSZ);
//        assertEquals(id, msg.n);
//    }
//
//    @Test
//    void testMoveShapeMsg() {
//        String moveData = "shape123,200,200";
//        int id = 1;
//        MoveShapeMsg msg = new MoveShapeMsg(id, id, id, id);
//
//        assertEquals(Msg.MOVE_SHAPE, msg.kind);
//        msg.buf.position(HDRSZ);
//        assertEquals(id, msg.x);
//    }
//
//    @Test
//    void testGetShapesMsg() {
//        int id = 1;
//        GetShapesMsg msg = new GetShapesMsg(id);
//
//        assertEquals(Msg.GET_SHAPES, msg.kind);
//        msg.buf.position(HDRSZ);
//        assertEquals(id, msg.n);
//    }
//
//    @Test
//    void testErrorMsg() {
//        String errorMessage = "Something went wrong!";
//        ErrorMsg msg = new ErrorMsg(errorMessage);
//
//        assertEquals(Msg.ERROR, msg.kind);
//        msg.buf.position(HDRSZ);
//        assertEquals(errorMessage, getStr(msg.buf));
//    }
//
//}
