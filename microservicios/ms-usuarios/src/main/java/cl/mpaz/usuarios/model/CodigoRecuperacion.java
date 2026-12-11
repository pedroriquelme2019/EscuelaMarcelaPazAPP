package cl.mpaz.usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Código de 6 dígitos para recuperar la contraseña. Vence a los 10 minutos y se usa una sola vez. */
@Entity
@Table(name = "codigos_recuperacion")
public class CodigoRecuperacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(nullable = false, length = 6)
    private String codigo;

    @Column(nullable = false)
    private long expiraEn;

    private boolean usado = false;

    public CodigoRecuperacion() {
    }

    public CodigoRecuperacion(String email, String codigo, long expiraEn) {
        this.email = email;
        this.codigo = codigo;
        this.expiraEn = expiraEn;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getCodigo() { return codigo; }
    public long getExpiraEn() { return expiraEn; }
    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
}
