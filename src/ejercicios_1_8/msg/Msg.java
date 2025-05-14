package ejercicios_1_8.msg;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SocketChannel;
import java.util.concurrent.atomic.AtomicInteger;

public class Msg {
    public static final byte LOGIN = 1;
    public static final byte CREATE_DRAW = 2;
    public static final byte DELETE_DRAW = 3;
    public static final byte CREATE_SHAPE = 4;
    public static final byte DELETE_SHAPE = 5;
    public static final byte MOVE_SHAPE = 6;
    public static final byte GET_SHAPES = 7;
    public static final byte ERROR = 99;
    public static final byte EMPTY = 0;
    public static final byte LOGIN_R = 8;
    public static final byte CREATE_DRAW_R = 9;
    public static final byte DELETE_DRAWING_R = 10;
    public static final byte CREATE_SHAPE_R = 11;
    public static final byte DELETE_SHAPE_R = 12;
    public static final byte MOVE_SHAPE_R = 13;
    public static final byte GET_SHAPES_R = 14;
    public static final byte GET_SHAPE_POS = 15;
    public static final byte GET_SHAPE_POS_R = 16;
    public static final byte OPEN = 17;
    public static final byte OPEN_R = 18;
    public static final byte CLOSE = 19;
    public static final byte CLOSE_R = 20;
    public static final byte MK = 21;
    public static final byte MK_R = 22;
    public static final byte RM = 23;
    public static final byte RM_R = 24;
    public static final byte WRITE = 25;
    public static final byte WRITE_R = 26;
    public static final byte READ = 27;
    public static final byte READ_R = 28;

    public ByteBuffer buf;
    public int dsz;
    public byte kind;
    public int tag;

    public static final int DSZOFF = 0;
    public static final int KINDOFF = DSZOFF + 4;
    public static final int TAGOFF = KINDOFF + 1;
    public static final int HDROFF = TAGOFF + 4;
    public static final int HDRSZ = HDROFF;

    private static ByteBuffer mkbuf() {
        var buf = ByteBuffer.allocate(4096);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        return buf;
    }


    protected void setDsz(int dsz) {
        this.dsz = dsz;
        buf.putInt(DSZOFF, dsz);
    }

    protected void setKind(byte kind) {
        this.kind = kind;
        buf.put(KINDOFF, kind);
    }

    protected void setTag(int tag) {
        this.tag = tag;
        buf.putInt(TAGOFF, tag);
    }

    protected void setStdLimits() {
        buf.position(0);
        buf.limit(HDRSZ + dsz);
    }

    protected void setAddLimits() {
        buf.position(HDRSZ + dsz);
        buf.limit(buf.capacity());
    }

    private Msg(byte kind, int tag) {
        buf = mkbuf();
        setDsz(0);
        setKind(kind);
        setTag(tag);
        setStdLimits();
    }

    private Msg(ByteBuffer buf) {
        this.buf = buf;
        kind = buf.get(KINDOFF);
        tag = buf.getInt(TAGOFF);
        dsz = buf.getInt(DSZOFF);
        setStdLimits();
    }

    static void putStr(ByteBuffer buf, String v) {
        var bytes = v.getBytes();
        var n = bytes.length;
        buf.putInt(DSZOFF, n + 4 + buf.getInt(DSZOFF));
        buf.putInt(n);
        buf.put(bytes);
    }

    public static String getStr(ByteBuffer buf) {
        var n = buf.getInt();
        if (n == 0) {
            return "";
        }
        var b = new byte[n];
        buf.get(b);
        return new String(b);
    }

    static void putBytes(ByteBuffer buf, byte[] bytes) {
        var n = bytes.length;
        buf.putInt(DSZOFF, n + 4 + buf.getInt(DSZOFF));
        buf.putInt(n);
        buf.put(bytes);
    }

    static byte[] getBytes(ByteBuffer buf) {
        var n = buf.getInt();
        if (n == 0) {
            return new byte[0];
        }
        var b = new byte[n];
        buf.get(b);
        return b;
    }

    static void putInt(ByteBuffer buf, int n){
        buf.putInt(DSZOFF,4 + buf.getInt(DSZOFF));
        buf.putInt(n);
    }




    static int readn(SocketChannel sk, ByteBuffer buf, int sz) {
        int tot = 0;
        buf.limit(buf.position() + sz);

        while (tot < sz) {
            try {
                int nr = sk.read(buf);
                if (nr < 0) return nr; // Conexión cerrada
                if (nr == 0) continue; // Esperar más datos en modo no bloqueante
                tot += nr;
            } catch (IOException ex) {
                throw new RuntimeException("Error de lectura en readn()", ex);
            }
        }
        return tot;
    }

    public static class ReadResult {
        public ByteBuffer buf;
        public byte kind;
        public int tag;

        public ReadResult(ByteBuffer buf, byte kind, int tag) {
            this.buf = buf;
            this.kind = kind;
            this.tag = tag;
        }
    }

    public static ReadResult readFrom(SocketChannel sk) {
        var buf = mkbuf();
        if (readn(sk, buf, HDRSZ) < 0) return null;
        buf.flip();
        int dsz = buf.getInt(DSZOFF);
        byte kind = buf.get(KINDOFF);
        int tag = buf.getInt(TAGOFF);
        buf.position(HDRSZ);
        buf.limit(HDRSZ + dsz);
        if (readn(sk, buf, dsz) < 0) throw new RuntimeException("short msg");
        buf.position(HDRSZ);
        buf.limit(HDRSZ + dsz);

        return new ReadResult(buf, kind, tag);
    }

    public static Msg unpack(ReadResult rr) {
        var buf = rr.buf;
        var kind = rr.kind;
        var tag = rr.tag;

        return switch (kind) {
            case LOGIN -> new LoginMsg(getStr(buf), tag, getBytes(buf));
            case LOGIN_R -> new LoginMsg_R(tag, getBytes(buf));
            case CREATE_DRAW -> new CreateDrawMsg(tag, getStr(buf));
            case CREATE_DRAW_R -> new CreateDrawMsg_R(tag, buf.getInt());
            case DELETE_DRAW -> new DeleteDrawMsg(tag, buf.getInt());
            case DELETE_DRAWING_R -> new DeleteDrawMsg_R(tag);
            case CREATE_SHAPE -> new CreateShapeMsg(tag, buf.getInt(), getStr(buf));
            case CREATE_SHAPE_R -> new CreateShapeMsg_R(tag, buf.getInt());
            case DELETE_SHAPE -> new DeleteShapeMsg(tag, buf.getInt(), buf.getInt());
            case DELETE_SHAPE_R -> new DeleteShapeMsg_R(tag);
            case MOVE_SHAPE -> new MoveShapeMsg(tag, buf.getInt(), buf.getInt(), buf.getInt(), buf.getInt());
            case MOVE_SHAPE_R -> new MoveShapeMsg_R(tag);
            case GET_SHAPES -> new GetShapesMsg(tag, buf.getInt());
            case GET_SHAPES_R -> new GetShapesMsg_R(tag, getStr(buf));
            case GET_SHAPE_POS -> new GetShapePosMsg(tag, buf.getInt(), buf.getInt(), buf.getInt());
            case GET_SHAPE_POS_R -> new GetShapePosMsg_R(tag, getStr(buf));
            case ERROR -> new ErrorMsg(tag, getStr(buf));
            case EMPTY -> new EmptyMsg(tag);
            case OPEN -> new OpenMsg(tag, getStr(buf));
            case OPEN_R -> new OpenMsg_R(tag);
            case CLOSE -> new CloseMsg(tag);
            case CLOSE_R -> new CloseMsg_R(tag);
            case MK -> new MkMsg(tag, getStr(buf));
            case MK_R -> new MkMsg_R(tag);
            case RM -> new RmMsg(tag, getStr(buf));
            case RM_R -> new RmMsg_R(tag);
            case WRITE -> new WriteMsg(tag, getStr(buf), getStr(buf));
            case WRITE_R -> new WriteMsg_R(tag);
            case READ -> new ReadMsg(tag, getStr(buf), buf.getInt() == 1);
            case READ_R -> new ReadMsg_R(tag, getStr(buf));
            default -> throw new RuntimeException("Unknown message type: " + kind);
        };
    }

    public void writeTo(SocketChannel sk) {
        synchronized (this) { // Protección contra concurrencia
            try {
                sk.write(buf);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    private static AtomicInteger taggen = new AtomicInteger(1);
    private static int tag() { return taggen.incrementAndGet(); }

    public static class StrMsg extends Msg {
        public String str;

        public StrMsg(byte kind, String v) {
            super(kind, tag());
            str = v;
            setAddLimits();
            putStr(buf, v);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }

        StrMsg(ByteBuffer buf) {
            super(buf);
            buf.position(HDRSZ);
            str = getStr(buf);
            setStdLimits();
        }
        public StrMsg(byte kind, int tag, String v) {
            super(kind, tag);
            str= v;
            setAddLimits();
            putStr(buf, v);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
    }

    public static class EmptyMsg extends Msg {
        public EmptyMsg() {
            super(EMPTY, tag());
            setDsz(0);
            setStdLimits();
        }
        public EmptyMsg(int tag) {
            super(EMPTY, tag);
            setDsz(0);
            setStdLimits();
        }

        public EmptyMsg(byte kind, int tag) {
            super(kind, tag);
            setDsz(0);
            setStdLimits();
        }
    }


    public static class IntMsg extends Msg {
        public int n;
        public IntMsg(byte kind, int n) {
            super(kind, tag());
            this.n = n;
            setAddLimits();
            putInt(buf, n);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
        public IntMsg(byte kind, int tag, int n) {
            super(kind, tag);
            this.n = n;
            setAddLimits();
            putInt(buf, n);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
    }

    public static class LoginMsg extends StrMsg {
        public byte[] bytes;
        public LoginMsg(String s, byte[] bytes) {
            super(LOGIN, s);
            this.bytes = bytes;
            setAddLimits();
            putBytes(buf, bytes);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
        public LoginMsg(String s, int tag, byte[] bytes) {
            super(LOGIN, tag, s);
            this.bytes = bytes;
            setAddLimits();
            putBytes(buf, bytes);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
    }

    public static class LoginMsg_R extends Msg {
        byte[] bytes;
        public LoginMsg_R(int tag, byte[] bytes) {
            super(LOGIN_R, tag);
            this.bytes = bytes;
            setAddLimits();
            putBytes(buf, bytes);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
    }

    public static class CreateDrawMsg extends StrMsg {
        public CreateDrawMsg(String drawName) {
            super(CREATE_DRAW, drawName);
        }
        public CreateDrawMsg(int tag, String drawName) {
            super(CREATE_DRAW, tag, drawName);
        }
    }

    public static class CreateDrawMsg_R extends IntMsg {
        public CreateDrawMsg_R(int tag, int n) {
            super(CREATE_DRAW_R, tag, n);
        }
    }


    public static class DeleteDrawMsg extends IntMsg {
        public DeleteDrawMsg(int n) {
            super(DELETE_DRAW, n);
        }
        public DeleteDrawMsg(int tag, int n) {
            super(DELETE_DRAW, tag, n);
        }
    }

    public static class DeleteDrawMsg_R extends EmptyMsg {
        public DeleteDrawMsg_R(int tag) {
            super(DELETE_DRAWING_R, tag);
        }
    }

    public static class CreateShapeMsg extends IntMsg {
        public String data;
        public CreateShapeMsg(int did, String shapeData) {
            super(CREATE_SHAPE, did);
            data = shapeData;
            setAddLimits();
            putStr(buf, shapeData);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
        public CreateShapeMsg(int tag, int did, String shapeData) {
            super(CREATE_SHAPE, tag, did);
            data = shapeData;
            setAddLimits();
            putStr(buf, shapeData);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
    }

    public static class CreateShapeMsg_R extends IntMsg {
        public CreateShapeMsg_R(int tag, int id){
            super(CREATE_SHAPE_R, tag, id);
        }
    }

    public static class DeleteShapeMsg extends IntMsg {
        public int id;
        public DeleteShapeMsg(int did, int id) {
            super(DELETE_SHAPE, did);
            this.id = id;
            setAddLimits();
            putInt(buf, id);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
        public DeleteShapeMsg(int tag, int did, int id) {
            super(DELETE_SHAPE, tag, did);
            this.id = id;
            setAddLimits();
            putInt(buf, id);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
    }

    public static class DeleteShapeMsg_R extends EmptyMsg {
        public DeleteShapeMsg_R(int tag){
            super(DELETE_SHAPE_R, tag);
        }
    }

    public static class MoveShapeMsg extends IntMsg {
        public int id;
        public int x;
        public int y;
        public MoveShapeMsg(int did, int id,int x, int y) {
            super(MOVE_SHAPE, did);
            this.id = id;
            setAddLimits();
            putInt(buf, id);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
            this.x = x;
            setAddLimits();
            putInt(buf, x);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
            this.y = y;
            setAddLimits();
            putInt(buf, y);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
        public MoveShapeMsg(int tag, int did, int id, int x, int y) {
            super(MOVE_SHAPE, tag, did);
            this.id = id;
            setAddLimits();
            putInt(buf, id);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
            this.x = x;
            setAddLimits();
            putInt(buf, x);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
            this.y = y;
            setAddLimits();
            putInt(buf, y);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
    }

    public static class MoveShapeMsg_R extends EmptyMsg {
        public MoveShapeMsg_R(int tag){
            super(MOVE_SHAPE_R, tag);
        }
    }

    public static class GetShapesMsg extends IntMsg {
        public GetShapesMsg(int id) {
            super(GET_SHAPES, id);
        }
        public GetShapesMsg(int tag, int id) {
            super(GET_SHAPES, tag, id);
        }
    }

    public static class GetShapesMsg_R extends StrMsg {
        public GetShapesMsg_R(int tag, String shapesData) {
            super(GET_SHAPES_R, tag, shapesData);
        }
    }

    public static class GetShapePosMsg extends IntMsg {
        public int x;
        public int y;
        public GetShapePosMsg(int id, int x, int y) {
            super(GET_SHAPE_POS, id);
            this.x = x;
            setAddLimits();
            putInt(buf, x);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
            this.y = y;
            setAddLimits();
            putInt(buf, y);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
        public GetShapePosMsg(int tag, int id, int x, int y) {
            super(GET_SHAPE_POS, tag, id);
            this.x = x;
            setAddLimits();
            putInt(buf, x);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
            this.y = y;
            setAddLimits();
            putInt(buf, y);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
    }

    public static class GetShapePosMsg_R extends StrMsg {
        public GetShapePosMsg_R(int tag, String figureData) {
            super(GET_SHAPE_POS_R, tag, figureData);
        }
    }

    public static class ErrorMsg extends StrMsg {
        public ErrorMsg(String errorMessage) {
            super(ERROR, errorMessage);
        }
        public ErrorMsg(int tag, String errorMessage) {
            super(ERROR, tag, errorMessage);
        }
    }

    public static class OpenMsg extends StrMsg {
        public OpenMsg(String name) {
            super(OPEN, name);
        }
        public OpenMsg(int tag, String name) {
            super(OPEN, tag, name);
        }
    }

    public static class OpenMsg_R extends EmptyMsg {
        public OpenMsg_R(int tag){
            super(OPEN_R, tag);
        }
    }

    public static class CloseMsg extends EmptyMsg {
        public CloseMsg(int tag){
            super(CLOSE, tag);
        }

        public CloseMsg(){
            super(CLOSE);
        }
    }

    public static class CloseMsg_R extends EmptyMsg {
        public CloseMsg_R(int tag){
            super(CLOSE_R, tag);
        }
    }


    public static class MkMsg extends StrMsg {
        public MkMsg(String name) {
            super(MK, name);
        }
        public MkMsg(int tag, String name) {
            super(MK, tag, name);
        }
    }

    public static class MkMsg_R extends EmptyMsg {
        public MkMsg_R(int tag){
            super(MK_R, tag);
        }
    }

    public static class RmMsg extends StrMsg {
        public RmMsg(String name) {
            super(RM, name);
        }
        public RmMsg(int tag, String name) {
            super(RM, tag, name);
        }
    }

    public static class RmMsg_R extends EmptyMsg {
        public RmMsg_R(int tag){
            super(RM_R, tag);
        }
    }

    public static class WriteMsg extends StrMsg {
        public String message;
        public WriteMsg(String name, String message) {
            super(WRITE, name);
            this.message = message;
            setAddLimits();
            putStr(buf, message);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
        public WriteMsg(int tag, String name, String message) {
            super(WRITE, tag, name);
            this.message = message;
            setAddLimits();
            putStr(buf, message);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
    }

    public static class WriteMsg_R extends EmptyMsg {
        public WriteMsg_R(int tag){
            super(WRITE_R, tag);
        }
    }

    public static class ReadMsg extends StrMsg {
        public int dontwait;
        public ReadMsg(String name, boolean dontwait) {
            super(READ, name);
            this.dontwait= dontwait ? 1 : 0;
            setAddLimits();
            putInt(buf, dontwait ? 1 : 0);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();

        }
        public ReadMsg(int tag, String name, boolean dontwait) {
            super(READ, tag, name);
            this.dontwait= dontwait ? 1 : 0;
            setAddLimits();
            putInt(buf, dontwait ? 1 : 0);
            setDsz(buf.position() - HDRSZ);
            setStdLimits();
        }
    }

    public static class ReadMsg_R extends StrMsg {
        public ReadMsg_R(int tag, String message) {
            super(READ_R, tag, message);
        }
    }
}