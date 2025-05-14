package practica.sc;

import practica.msg.Msg;
import practica.usuarios.Usr;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import static practica.msg.Msg.*;

public class ServicioMom extends Servicio {
    private static ArrayList<Channel> channels;
    private static final Object lock = new Object();

    public ServicioMom() {
        channels = new ArrayList<>();
    }

    private static class Channel {
        String name;
        ArrayList<String> messages;
        HashMap<Usr, Integer> users;
        Lock lock;
        Condition newMessage;

        public Channel(String name) {
            this.name = name;
            this.messages = new ArrayList<>();
            this.users = new HashMap<>();
            this.lock = new ReentrantLock();
            this.newMessage = lock.newCondition();
        }
    }

    private static void close(Usr user) {
        synchronized (lock) {
            for (Channel c : channels) {
                c.users.remove(user);
            }
        }
    }

    private static boolean mkChannel(String name) {
        boolean exists = false;
        Channel channel = new Channel(name);
        synchronized (lock) {
            for (Channel c : channels) {
                if (Objects.equals(c.name, name)) {
                    return true;
                }
            }
            if (!exists) {
                channels.add(channel);
            }
            return false;
        }
    }

    private static boolean rmChannel(String name) {
        synchronized (lock){
            for (Channel c : channels) {
                if (Objects.equals(c.name, name)) {
                    channels.remove(c);
                    return true;
                }
            }
            return false;
        }
    }

    private static String read(String name, Usr user, int dontWait) {
        synchronized (lock) {
            for (Channel c : channels) {
                if (name.equals(c.name)) {
                    Integer index = c.users.getOrDefault(user, 0);
                    // Esperar hasta que haya mensajes en el canal
                    if (dontWait == 0) {
                        while (index >= c.messages.size()) {
                            try {
                                // Esperar hasta que otro cliente escriba un mensaje
                                lock.wait();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }
                    }

                    try {
                        String message = c.messages.get(index);
                        c.users.put(user, index + 1);
                        return message;
                    } catch (IndexOutOfBoundsException e) {
                        return null;
                    }
                }
            }
            throw new RuntimeException("El canal no existe");
        }
    }

    private static boolean write(String name, String message) {
        synchronized (lock) {
            for (Channel c : channels) {
                if (Objects.equals(c.name, name)) {
                    c.messages.add(message);
                    // Notificar a los hilos bloqueados que hay nuevos mensajes
                    lock.notifyAll();
                    return true;
                }
            }
            return false;
        }
    }


    public static Msg empty(EmptyMsg msg, Usr user) {
        return new EmptyMsg(msg.tag);
    }

    @Override
    public void init() {
    }

    @Override
    public void cerrar() {
    }

    @FunctionalInterface
    public interface Manejador {
        Msg manejar(Msg msg, Usr user);
    }

    private static final Map<Byte, ServicioMom.Manejador> manejadores;

    static {
        manejadores = new HashMap<>();
        manejadores.put(OPEN, (msg, user) -> open((Msg.OpenMsg) msg, user));
        manejadores.put(CLOSE, (msg, user) -> close((Msg.CloseMsg) msg, user));
        manejadores.put(MK, (msg, user) -> mk((Msg.MkMsg) msg, user));
        manejadores.put(RM, (msg, user) -> rm((Msg.RmMsg) msg, user));
        manejadores.put(WRITE, (msg, user) -> write((Msg.WriteMsg) msg, user));
        manejadores.put(READ, (msg, user) -> read((Msg.ReadMsg) msg, user));
        manejadores.put(EMPTY, (msg, user) -> empty((Msg.EmptyMsg) msg, user));
    }

    private static Msg open(Msg.OpenMsg msg, Usr user) {
        return new Msg.OpenMsg_R(msg.tag);
    }

    private static Msg close(Msg.CloseMsg msg, Usr user) {
        close(user);
        return new Msg.CloseMsg_R(msg.tag);
    }

    private static Msg mk(Msg.MkMsg msg, Usr user) {
        String name = msg.str;
        if (!mkChannel(name)) {
            return new Msg.MkMsg_R(msg.tag);
        } else {
            return new Msg.ErrorMsg(msg.tag, "El canal ya existe");
        }
    }

    private static Msg rm(Msg.RmMsg msg, Usr user) {
        String name = msg.str;
        if(!rmChannel(name)) {
            return new Msg.ErrorMsg(msg.tag, "El canal no existe");
        } else {
            return new Msg.RmMsg_R(msg.tag);
        }
    }

    private static Msg write(Msg.WriteMsg msg, Usr user) {
        String name = msg.str;
        String message = msg.message;
        if (!write(name, message)) {
            return new Msg.ErrorMsg(msg.tag, "El canal no existe");
        } else {
            return new Msg.WriteMsg_R(msg.tag);
        }
    }

    private static Msg read(Msg.ReadMsg msg, Usr user) {
        String name = msg.str;
        int dontwait = msg.dontwait;
        String message;
        try {
            message = read(name, user, dontwait);
        } catch (Exception e) {
            return new Msg.ErrorMsg(msg.tag, e.getMessage());
        }
        if (message == null) {
            return new Msg.ErrorMsg(msg.tag, "No hay mensajes en el canal");
        } else {
            return new Msg.ReadMsg_R(msg.tag, message);
        }
    }

    @Override
    public void manejarPeticion(Msg msg, Server.ClienteHandler clienteHandler) {
        ServicioMom.Manejador manejador = (Manejador) manejadores.get(msg.kind);
        if (manejador == null) {
            throw new RuntimeException("No se encuentra el manejador para el mensaje");
        } else if (msg.kind == OPEN) {
            Msg.OpenMsg msgopen = (Msg.OpenMsg) msg;
            clienteHandler.user = new Usr(msgopen.str);
        }
        if (clienteHandler.user == null) {
            Msg msg_r = new Msg.ErrorMsg(msg.tag, "No se ha iniciado sesión");
            msg_r.writeTo(clienteHandler.csc);
        } else {
            Msg msg_r = manejador.manejar(msg, clienteHandler.user);
            if (msg.kind == CLOSE) {
                clienteHandler.user = null;
            }
            msg_r.writeTo(clienteHandler.csc);
        }
    }
}

