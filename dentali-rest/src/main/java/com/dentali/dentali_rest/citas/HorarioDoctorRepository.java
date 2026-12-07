package com.dentali.dentali_rest.citas;

import java.time.DayOfWeek;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface HorarioDoctorRepository extends JpaRepository<HorarioDoctor, Long>{

    /** La semana completa del doctor de lunes a domingo por ahora */
    List<HorarioDoctor> findByDoctorIdOrderByDiaSemanaAscAperturaAsc(Long doctorId);

    /** Los turnos de un día (para validar citas en la A6-2c). */
    List<HorarioDoctor> findByDoctorIdAndDiaSemanaOrderByAperturaAsc(Long doctorId, DayOfWeek diaSemana);

    @Modifying
    @Query("delete from HorarioDoctor h where h.doctor.id = :doctorId")
    int borrarDelDoctor(Long doctorId);

    boolean existsByDoctorId(Long doctorId);

}
