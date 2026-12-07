package com.dentali.dentali_rest.citas;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dentali.dentali_rest.citas.dto.HorarioRequestDTO;
import com.dentali.dentali_rest.citas.dto.HorarioResponseDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping ("/api/doctores/{doctorId}/horario")
@RequiredArgsConstructor 
public class HorarioController {
    
    private final HorarioDoctorService horarioDoctorService;

    @GetMapping
    public HorarioResponseDTO obtener(@PathVariable Long doctorId){
        return horarioDoctorService.obtener(doctorId);
    }


    @PutMapping 
    public HorarioResponseDTO reemplazar(@PathVariable Long doctorId,
                                            @Valid @RequestBody HorarioRequestDTO dto){
        return  horarioDoctorService.reemplazar(doctorId, dto);     
    }

}
