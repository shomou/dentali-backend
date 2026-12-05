package com.dentali.dentali_rest.citas;

import java.net.URI;
import java.time.OffsetDateTime;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dentali.dentali_rest.citas.dto.CitaRequestDTO;
import com.dentali.dentali_rest.citas.dto.CitaResponseDTO;
import com.dentali.dentali_rest.citas.dto.ReagendarCitaDTO;
import com.dentali.dentali_rest.common.dto.PaginaResponseDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
public class CitaController {
	
	private final CitaService citaService;
	
	@GetMapping 
	public PaginaResponseDTO<CitaResponseDTO> buscar(
		@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta,
        @RequestParam(required = false) Long doctorId,
        @RequestParam(required = false) EstadoCita estado,
        @PageableDefault(size = 50) Pageable pageable){
		
		return PaginaResponseDTO.de(citaService.buscar(desde, hasta, doctorId, estado, pageable));
	}
	
	@GetMapping("/{id}")
	public CitaResponseDTO obtener(@PathVariable Long id) {
		return citaService.obtener(id);
	}
	
	@PostMapping
	public ResponseEntity<CitaResponseDTO> crear(@Valid @RequestBody CitaRequestDTO dto){
		CitaResponseDTO creada = citaService.crear(dto);
		
		return ResponseEntity.created(URI.create("/api/citas/" + creada.id())).body(creada);
	}
	
	@PutMapping("/{id}/horario")
	public CitaResponseDTO reagendar(@PathVariable Long id, @Valid @RequestBody ReagendarCitaDTO dto) {
		return citaService.reagendar(id, dto);
	}
	
	@PatchMapping("/{id}/confirmar")
    public CitaResponseDTO confirmar(@PathVariable Long id) {
        return citaService.confirmar(id);
    }

    @PatchMapping("/{id}/cancelar")
    public CitaResponseDTO cancelar(@PathVariable Long id) {
        return citaService.cancelar(id);
    }

    @PatchMapping("/{id}/no-asistio")
    public CitaResponseDTO marcarNoAsistio(@PathVariable Long id) {
        return citaService.marcarNoAsistio(id);
    }
}
