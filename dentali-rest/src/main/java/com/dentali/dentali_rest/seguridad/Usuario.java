package com.dentali.dentali_rest.seguridad;

import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.dentali.dentali_rest.doctores.Doctor;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "usuarios")
@Getter 
@Setter 
@NoArgsConstructor 
public class Usuario {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false, unique = true, length = 50)
    private String username;

    @Column (name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated (EnumType.STRING)
    @Column (nullable = false, length = 20)
    private EstadoUsuario estado = EstadoUsuario.ACTIVO;

    /** Solo si el usuario es Doctor. Una recepcionista no tiene */
    @OneToOne (fetch =  FetchType.LAZY)
    @JoinColumn (name = "doctor_id", unique = true)
    private Doctor doctor;

    /** EAGER a proposito: los roles se necesitan SIEMPRE que el usuario inicia session */
    @ElementCollection(fetch =  FetchType.EAGER)
    @CollectionTable (name = "usuario_roles", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "rol", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Setter(AccessLevel.NONE)
    private Set<Rol> roles = new LinkedHashSet<>();

    @CreationTimestamp 
    @Column (name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion", nullable = false)
    private OffsetDateTime fechaActualizacion;

    // ---------- Comportamiento ----------
    public boolean estaActivo() {
        return estado == EstadoUsuario.ACTIVO;
    }

    public boolean tieneRol(Rol rol) {
        return roles.contains(rol);
    }
}
