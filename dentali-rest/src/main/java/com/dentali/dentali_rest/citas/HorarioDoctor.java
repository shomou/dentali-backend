package com.dentali.dentali_rest.citas;

import java.time.DayOfWeek;
import java.time.LocalTime;

import com.dentali.dentali_rest.common.exception.ReglaNegocioException;
import com.dentali.dentali_rest.doctores.Doctor;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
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

@Entity 
@Table (name = "horarios_doctor")
@Getter 
@NoArgsConstructor (access = AccessLevel.PROTECTED)
public class HorarioDoctor {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "doctor_id", nullable = false, updatable = false)
    private Doctor doctor;

    @Convert(converter = DiaSemanaConverter.class)
    @Column(name = "dia_semana", nullable = false, updatable = false)
    private DayOfWeek diaSemana;

    @Column(nullable = false, updatable = false)
    private LocalTime apertura;

    @Column(nullable = false, updatable = false)
    private LocalTime cierre;

    public HorarioDoctor(Doctor doctor, DayOfWeek diaSemana, LocalTime apertura, LocalTime cierre){
        if (!cierre.isAfter(apertura)) {
            throw new ReglaNegocioException(
                    "El cierre (" + cierre + ") debe ser posterior a la apertura (" + apertura + ")");
        }
        this.doctor = doctor;
        this.diaSemana = diaSemana;
        this.apertura = apertura;
        this.cierre = cierre;
    }

    public boolean cubre (LocalTime inicio, LocalTime fin){
        return !inicio.isBefore(apertura) && !fin.isAfter(cierre);
    }



}
