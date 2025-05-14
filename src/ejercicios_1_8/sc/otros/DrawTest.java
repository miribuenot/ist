package ejercicios_1_8.sc.otros;

import ejercicios_1_8.msg.Msg.*;
import ejercicios_1_8.msg.Msg;
import ejercicios_1_8.usuarios.Usr;
import org.junit.jupiter.api.*;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class DrawTest {
    private Server server;

    @BeforeEach
    public void setUp() throws IOException {
        server = new Server(8080); // Inicia el servidor en un puerto específico
    }

    @AfterEach
    public void tearDown() throws IOException {
        if (server != null) {
            server.cerrarServidor(); // Cierra el servidor después de cada prueba
        }
    }
    @Test
    public void testLogin() {
        Usr user = new Usr("testUser ");
        Msg.LoginMsg loginMsg = new Msg.LoginMsg("testUser ", new byte[0]);
        Msg response = Server.login(loginMsg, user);

        assertNotNull(response);
        assertEquals(Msg.LOGIN_R, response.kind);
    }

    @Test
    public void testCreateDraw() {
        Usr user = new Usr("testUser ");
        Msg.CreateDrawMsg createDrawMsg = new Msg.CreateDrawMsg("Test Drawing");
        Msg response = Server.createDraw(createDrawMsg, user);

        assertNotNull(response);
        assertEquals(Msg.CREATE_DRAW_R, response.kind);
        assertTrue(response instanceof Msg.CreateDrawMsg_R);
    }

    @Test
    public void testDeleteDraw() {
        Usr user = new Usr("testUser ");
        Msg.CreateDrawMsg createDrawMsg = new Msg.CreateDrawMsg("Test Drawing");
        Msg createResponse = Server.createDraw(createDrawMsg, user);
        int drawId = ((Msg.CreateDrawMsg_R) createResponse).n;

        Msg.DeleteDrawMsg deleteDrawMsg = new Msg.DeleteDrawMsg(drawId);
        Msg deleteResponse = Server.deleteDraw(deleteDrawMsg, user);

        assertNotNull(deleteResponse);
        assertEquals(Msg.DELETE_DRAWING_R, deleteResponse.kind);
    }

    @Test
    public void testCreateShape() {
        Usr user = new Usr("testUser ");
        Msg.CreateDrawMsg createDrawMsg = new Msg.CreateDrawMsg("Test Drawing");
        Msg createResponse = Server.createDraw(createDrawMsg, user);
        int drawId = ((Msg.CreateDrawMsg_R) createResponse).n;

        Msg.CreateShapeMsg createShapeMsg = new Msg.CreateShapeMsg(drawId, "Circulo 1 1 3");
        Msg shapeResponse = Server.createShape(createShapeMsg, user);

        assertNotNull(shapeResponse);
        assertEquals(Msg.CREATE_SHAPE_R, shapeResponse.kind);
    }

    @Test
    public void testDeleteShape() {
        Usr user = new Usr("testUser ");
        Msg.CreateDrawMsg createDrawMsg = new Msg.CreateDrawMsg("Test Drawing");
        Msg createResponse = Server.createDraw(createDrawMsg, user);
        int drawId = ((Msg.CreateDrawMsg_R) createResponse).n;

        Msg.CreateShapeMsg createShapeMsg = new Msg.CreateShapeMsg(drawId, "Circulo 1 2 3");
        Msg shapeResponse = Server.createShape(createShapeMsg, user);
        int shapeId = ((Msg.CreateShapeMsg_R) shapeResponse).n;

        Msg.DeleteShapeMsg deleteShapeMsg = new Msg.DeleteShapeMsg(drawId, shapeId);
        Msg deleteResponse = Server.deleteShape(deleteShapeMsg, user);

        assertNotNull(deleteResponse);
        assertEquals(Msg.DELETE_SHAPE_R, deleteResponse.kind);
    }

    @Test
    public void testMoveShape() {
        Usr user = new Usr("testUser ");
        Msg.CreateDrawMsg createDrawMsg = new Msg.CreateDrawMsg("Test Drawing");
        Msg createResponse = Server.createDraw(createDrawMsg, user);
        int drawId = ((Msg.CreateDrawMsg_R) createResponse).n;

        CreateShapeMsg createShapeMsg = new CreateShapeMsg(drawId, "Circulo 1 2 3");
        Msg shapeResponse = Server.createShape(createShapeMsg, user);
        int shapeId = ((CreateShapeMsg_R) shapeResponse).n;

        MoveShapeMsg moveShapeMsg = new MoveShapeMsg(drawId, shapeId, 10, 20);
        Msg moveResponse = Server.moveShape(moveShapeMsg, user);

        assertNotNull(moveResponse);
        assertEquals(Msg.MOVE_SHAPE_R, moveResponse.kind);
    }

    @Test
    public void testGetShapes() {
        Usr user = new Usr("testUser ");
        CreateDrawMsg createDrawMsg = new CreateDrawMsg("Test Drawing");
        Msg createResponse = Server.createDraw(createDrawMsg, user);
        int drawId = ((CreateDrawMsg_R) createResponse).n;

        GetShapesMsg getShapesMsg = new GetShapesMsg(drawId);
        Msg getShapesResponse = Server.getShapes(getShapesMsg, user);

        assertNotNull(getShapesResponse);
        assertEquals(Msg.GET_SHAPES_R, getShapesResponse.kind);
    }

    @Test
    public void testGetShapePos() {
        Usr user = new Usr("testUser ");
        CreateDrawMsg createDrawMsg = new CreateDrawMsg("Test Drawing");
        Msg createResponse = Server.createDraw(createDrawMsg, user);
        int drawId = ((CreateDrawMsg_R) createResponse).n;

        CreateShapeMsg createShapeMsg = new CreateShapeMsg(drawId, "Circulo 5 5 3");
        Msg shapeResponse = Server.createShape(createShapeMsg, user);
        int shapeId = ((CreateShapeMsg_R) shapeResponse).n;

        GetShapePosMsg getShapePosMsg = new GetShapePosMsg(drawId, 5, 5);
        Msg getShapePosResponse = Server.getShapePos(getShapePosMsg, user);

        assertNotNull(getShapePosResponse);
        assertEquals(Msg.GET_SHAPE_POS_R, getShapePosResponse.kind);
    }
}