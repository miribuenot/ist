package ejercicios_1_8.sc;

import ejercicios_1_8.msg.Msg;

public abstract class Servicio {
    public abstract void init();
    public abstract void cerrar();
    public abstract void manejarPeticion(Msg msg, Server_S.ClienteHandler clienteHandler);
}
