package cl.mpaz.usuarios.model;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

/** Los mismos 5 roles de la app. El rol tiene que calzar con el dominio del correo. */
public enum Rol {
    ESTUDIANTE("Estudiante", "@emp.cl", true),
    APODERADO("Apoderado", "@apoderado.cl", true),
    DOCENTE("Docente", "@docente.cl", false),
    UTP("UTP", "@utp.cl", false),
    ADMINISTRADOR("Administrador", "@admin.cl", false);

    private final String nombre;
    private final String dominio;
    private final boolean autoRegistro;

    Rol(String nombre, String dominio, boolean autoRegistro) {
        this.nombre = nombre;
        this.dominio = dominio;
        this.autoRegistro = autoRegistro;
    }

    public String getNombre() { return nombre; }
    public String getDominio() { return dominio; }
    public boolean isAutoRegistro() { return autoRegistro; }

    public static Optional<Rol> desdeNombre(String nombre) {
        if (nombre == null) return Optional.empty();
        return Arrays.stream(values()).filter(r -> r.nombre.equalsIgnoreCase(nombre.trim())).findFirst();
    }

    public static Optional<Rol> desdeCorreo(String email) {
        if (email == null) return Optional.empty();
        String correo = email.trim().toLowerCase();
        return Arrays.stream(values()).filter(r -> correo.endsWith(r.dominio)).findFirst();
    }

    /** "@emp.cl, @apoderado.cl, ..." para los mensajes de error. */
    public static String dominiosValidos() {
        return Arrays.stream(values()).map(Rol::getDominio).collect(Collectors.joining(", "));
    }
}
