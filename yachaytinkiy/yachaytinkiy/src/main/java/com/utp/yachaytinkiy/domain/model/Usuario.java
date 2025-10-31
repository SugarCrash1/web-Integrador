package com.utp.yachaytinkiy.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import com.utp.yachaytinkiy.domain.validator.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "usuarios")
public abstract class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Email(message = "Email debe ser válido")
    @NotBlank(message = "Email es obligatorio")
    @Column(unique = true, nullable = false)
    private String email;
    
    @NotBlank(message = "Password es obligatorio")
    @Column(nullable = false)
    private String password;
    
    @NotBlank(message = "Nombre completo es obligatorio")
    @Size(min = 3, max = 100)
    private String nombreCompleto;
    
    @Enumerated(EnumType.STRING)
    private RolUsuario rol;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;
    
    // Constructor protegido para JPA
    protected Usuario() {
        this.fechaRegistro = LocalDateTime.now();
    }
    
    // Constructor con validaciones
    public Usuario(String email, String password, String nombreCompleto) {
        this();
        this.setEmail(email);
        this.setPassword(password);
        this.nombreCompleto = nombreCompleto;
    }
    
    // Validación de email
    public final void setEmail(String email) {
        if (!EmailValidator.isValid(email)) {
            throw new IllegalArgumentException("Email inválido: " + email);
        }
        this.email = email;
    }
    
    // Validación de password
    public final void setPassword(String password) {
        if (!PasswordValidator.isStrong(password)) {
            throw new IllegalArgumentException(
                "Password debe tener mínimo 8 caracteres, incluir mayúsculas, minúsculas y números"
            );
        }
        this.password = encriptarPassword(password);
    }
    protected void setRol(RolUsuario rol) {
        this.rol = rol;
    }
    
    // Simulación de encriptación (luego usaremos BCrypt)
    private String encriptarPassword(String password) {
        // Por ahora, simulación simple
        return "ENCRYPTED_" + password + "_HASH";
    }
    
    // Getters
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getNombreCompleto() { return nombreCompleto; }
    public RolUsuario getRol() { return rol; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
