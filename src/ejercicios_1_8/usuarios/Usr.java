package ejercicios_1_8.usuarios;

import java.util.Objects;

public class Usr {
    private String nombre;

    public Usr(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Usr && Objects.equals(((Usr) o).nombre, this.nombre);
    }
}
