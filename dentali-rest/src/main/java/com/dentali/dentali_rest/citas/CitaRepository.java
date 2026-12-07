package com.dentali.dentali_rest.citas;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CitaRepository extends JpaRepository<Cita, Long>{

    /** Citas no canceladas del doctor que se traslapan con [inicio, fin). excluirId: la propia cita al reagendar */
    @Query ("""
            select c from Cita c 
            where c.doctor.id = :doctorId
              and c.estado <> :cancelada
              and c.inicio < :fin
              and c.fin > :inicio
              and (:excluirId is null or c.id <> :excluirId)
            order by c.inicio
            """)
    List<Cita> empalmesDelDoctor(Long doctorId, OffsetDateTime inicio, OffsetDateTime fin,
                                Long excluirId, EstadoCita cancelada);

    /** Igual pero para el paciente (no puede tener dos citas a la vez, ni con doctores distintos) */
    @Query(
        """
        select c from Cita c
            where c.paciente.id = :pacienteId
              and c.estado <> :cancelada
              and c.inicio < :fin
              and c.fin > :inicio
              and (:excluirId is null or c.id <> :excluirId)
            order by c.inicio
        """
    )
    List<Cita> empalmesDelPaciente(Long pacienteId, OffsetDateTime inicio, OffsetDateTime fin,
                                Long excluirId, EstadoCita cancelada);
    
    @EntityGraph(attributePaths = {"paciente", "doctor","creadaPor"})
    @Query("""
    		select c from Cita c
    		where  c.inicio < :hasta
    		  and  c.fin > :desde
    		  and (:doctorId is null or c.doctor.id = :doctorId)
    		  and (:estado is null or c.estado = :estado)
    		order by c.inicio, c.id 
    		
    		"""
    		)
    Page<Cita> buscar(OffsetDateTime desde, OffsetDateTime hasta, Long doctorId, EstadoCita estado, Pageable pageable);


    /** Agenda de UJn doctor en [desde, hasta), solo con los estados indicados. */
    @EntityGraph (attributePaths ={"paciente", "doctor","creadaPor"})
    @Query ("""
            select c from Cita c
            where c.doctor.id = :doctorId
              and c.estado in :estados
              and c.inicio < :hasta
              and c.fin > :desde
            order by c.inicio, c.id
      """)
    List<Cita> agendaDelDoctor(Long doctorId, OffsetDateTime desde, OffsetDateTime hasta,
                            Collection<EstadoCita> estados);

    /** Consultas derivadas */
    long countByDoctorIdAndEstadoInAndFinAfter(Long doctorId, Collection<EstadoCita> estadoIn, OffsetDateTime ahora);

    long countByPacienteIdAndEstadoInAndFinAfter(Long pacienteId, Collection<EstadoCita> estadoIn, OffsetDateTime ahora);
}




