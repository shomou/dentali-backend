package com.dentali.dentali_rest.bitacora;

import java.time.OffsetDateTime;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity 
@Table (name = "bitacora_accesos")
@Immutable 
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // lo exige JPA; nadie más lo usa
public class RegistroAcceso {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;


@Column(nullable = false, insertable = false, updatable = false)
    private OffsetDateTime fecha;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 50)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccionBitacora accion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RecursoBitacora recurso;

    @Column(name = "recurso_id")
    private Long recursoId;

    @Column(name = "paciente_id", nullable = false)
    private Long pacienteId;

    @Column(length = 45)
    private String ip;

    public RegistroAcceso(Long usuarioId, String username,
                          AccionBitacora accion, RecursoBitacora recurso,
                          Long recursoId, Long pacienteId, String ip) {
        this.usuarioId = usuarioId;
        this.username = username;
        this.accion = accion;
        this.recurso = recurso;
        this.recursoId = recursoId;
        this.pacienteId = pacienteId;
        this.ip = ip;
    }

}
