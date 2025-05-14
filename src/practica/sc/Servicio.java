package practica.sc;


import practica.msg.Msg;

public abstract class Servicio {
    public abstract void init();
    public abstract void cerrar();
    public abstract void manejarPeticion(Msg msg, Server.ClienteHandler clienteHandler);
}
