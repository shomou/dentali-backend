package com.dentali.dentali_rest.citas;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dentali.dentali_rest.citas.dto.HorarioRequestDTO;
import com.dentali.dentali_rest.citas.dto.HorarioResponseDTO;
import com.dentali.dentali_rest.citas.dto.TurnoDTO;
import com.dentali.dentali_rest.common.exception.RecursoNoEncontradoException;
import com.dentali.dentali_rest.common.exception.ReglaNegocioException;
import com.dentali.dentali_rest.doctores.Doctor;
import com.dentali.dentali_rest.doctores.DoctorRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
@Transactional (readOnly = true)
public class HorarioDoctorService {

    private static final Comparator<TurnoDTO> POR_DIA_Y_HORA = 
                        Comparator.comparing(TurnoDTO::dia).thenComparing(TurnoDTO::apertura);
    private final  HorarioDoctorRepository horarioDoctorRepository;
    private final DoctorRepository doctorRepository;

    public HorarioResponseDTO obtener(Long doctorId){
        if(!doctorRepository.existsById(doctorId)){
            throw new RecursoNoEncontradoException("Doctor", doctorId);

        }
        return aRespuesta(doctorId, horarioDoctorRepository.findByDoctorIdOrderByDiaSemanaAscAperturaAsc(doctorId));
    }

    @Transactional
    public HorarioResponseDTO reemplazar (Long doctorId, HorarioRequestDTO dto){
        Doctor doctor = doctorRepository.findById(doctorId)
                        .orElseThrow(() -> new RecursoNoEncontradoException("Doctor", doctorId));

        
        List<TurnoDTO> turnos = dto.turnos().stream().sorted(POR_DIA_Y_HORA).toList();
        validarSinEmpalmes(turnos);

        horarioDoctorRepository.borrarDelDoctor(doctorId);
        List<HorarioDoctor> nuevos = turnos.stream()
                                    .map(t -> new HorarioDoctor(doctor, t.dia(), t.apertura(), t.cierre()))
                                    .toList();
        horarioDoctorRepository.saveAll(nuevos);

        return aRespuesta(doctorId, nuevos);
    }


    /** Con la lista ordenada, basta comparar cada turno con el anterior. */
    private void validarSinEmpalmes(List<TurnoDTO> ordenados) {
        for (int i = 1; i < ordenados.size(); i++) {
            TurnoDTO anterior = ordenados.get(i - 1);
            TurnoDTO actual = ordenados.get(i);
            if (anterior.dia() == actual.dia() && anterior.cierre().isAfter(actual.apertura())) {
                throw new ReglaNegocioException("Los turnos del " + anterior.dia() + " se empalman: "
                        + anterior.apertura() + "–" + anterior.cierre() + " y "
                        + actual.apertura() + "–" + actual.cierre());
            }
        }
    }

    private HorarioResponseDTO aRespuesta(Long doctorId, List<HorarioDoctor> horarios) {
        return new HorarioResponseDTO(doctorId, horarios.stream()
                .map(h -> new TurnoDTO(h.getDiaSemana(), h.getApertura(), h.getCierre()))
                .toList());
    }

}
