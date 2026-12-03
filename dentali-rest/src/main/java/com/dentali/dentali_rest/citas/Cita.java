package com.dentali.dentali_rest.citas;

import java.time.OffsetDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.dentali.dentali_rest.common.exception.ReglaNegocioException;
import com.dentali.dentali_rest.doctores.Doctor;
import com.dentali.dentali_rest.pacientes.Paciente;
import com.dentali.dentali_rest.seguridad.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "citas")
@Getter 
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cita {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "paciente_id", nullable = false)
    private Paciente paciente;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "doctor_id", nullable = false)
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) 
    @JoinColumn (name = "creada_por_id", nullable = false)
    private Usuario creadaPor;

    @Column(nullable = false)
    private OffsetDateTime inicio;

    @Column(nullable = false)
    private OffsetDateTime fin;

    @Enumerated (EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCita estado = EstadoCita.PROGRAMADA;

    @Setter
    @Column(nullable = false, length = 200)
    private String motivo;

    @Setter
    private String notas;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private OffsetDateTime fechaCreacion;
    
    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private OffsetDateTime fechaActualizacion;

    public Cita(Paciente paciente, Doctor doctor, OffsetDateTime inicio, OffsetDateTime fin,
                String motivo, Usuario creadaPor){
        validarRango(inicio, fin);
        this.paciente = paciente;
        this.doctor = doctor;
        this.inicio = inicio;
        this.fin = fin;
        this.motivo = motivo;
        this.creadaPor = creadaPor;

    }


    // ---------- Reglas de negocio: la única forma de cambiar estado y horario ----------

    public void confirmar()       { cambiarA(EstadoCita.CONFIRMADA); }
    public void cancelar()        { cambiarA(EstadoCita.CANCELADA); }
    public void marcarNoAsistio() { cambiarA(EstadoCita.NO_ASISTIO); }
    public void atender()         { cambiarA(EstadoCita.ATENDIDA); }

    /** Mueve la cita. Si estaba CONFIRMADA vuelve a PROGRAMADA: hay que confirmar el nuevo horario. */
    public void reagendar(OffsetDateTime nuevoInicio, OffsetDateTime nuevoFin) {
        if (estado.esFinal()) {
            throw new ReglaNegocioException(
                    "Una cita " + estado + " no se puede reagendar; agenda una nueva.");
        }
        validarRango(nuevoInicio, nuevoFin);
        this.inicio = nuevoInicio;
        this.fin = nuevoFin;
        this.estado = EstadoCita.PROGRAMADA;
    }

    private void cambiarA(EstadoCita destino) {
        if (!estado.puedePasarA(destino)) {
            throw new ReglaNegocioException(
                    "Una cita " + estado + " no puede pasar a " + destino + ".");
        }
        this.estado = destino;
    }



    private static void validarRango(OffsetDateTime inicio, OffsetDateTime fin) {
        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            throw new ReglaNegocioException("La hora de fin debe ser posterior a la de inicio.");
        }
    }

}
