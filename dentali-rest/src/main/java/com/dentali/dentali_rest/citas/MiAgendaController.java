package com.dentali.dentali_rest.citas;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dentali.dentali_rest.citas.dto.CitaResponseDTO;
import com.dentali.dentali_rest.citas.dto.ConteoDiaDTO;

import lombok.RequiredArgsConstructor;

/** La agenda del doctor que inicio sesión. El doctor sale de la sesión nunca de la  URL. */
@RestController 
@RequestMapping ("/api/mi-agenda")
@RequiredArgsConstructor 
public class MiAgendaController {

    private final CitaService citaService;

    @GetMapping 
    public List<CitaResponseDTO>miAgenda(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta){
            return citaService.miAgenda(desde, hasta);
    }

    @GetMapping("/conteo")
    public List<ConteoDiaDTO>conteo(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta){
            return citaService.miConteo(desde, hasta);
    }


}
