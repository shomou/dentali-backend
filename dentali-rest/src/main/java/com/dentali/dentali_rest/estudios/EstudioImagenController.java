package com.dentali.dentali_rest.estudios;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.dentali.dentali_rest.estudios.dto.EstudioImagenRequestDTO;
import com.dentali.dentali_rest.estudios.dto.EstudioImagenResponseDTO;
import com.dentali.dentali_rest.estudios.dto.EstudioImagenTextosDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping ("/api")
@RequiredArgsConstructor 
public class EstudioImagenController {

    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", "jpg", "image/png", "png", "image/webp", "webp", "application/pdf", "pdf");
    
    private final EstudioImagenService estudioImagenService;

    // ----------- Dentro del expediente del paciente ----------
    @GetMapping ("/pacientes/{pacienteId}/estudios")
    public List<EstudioImagenResponseDTO> listar(@PathVariable  Long pacienteId){
        return estudioImagenService.listar(pacienteId);
    }

    @PostMapping(value = "/pacientes/{pacienteId}/estudios", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EstudioImagenResponseDTO> crear(@PathVariable Long pacienteId,
                                                          @Valid @RequestPart("datos") EstudioImagenRequestDTO datos,
                                                          @RequestPart("archivo") MultipartFile archivo){
        EstudioImagenResponseDTO creado = estudioImagenService.crear(pacienteId, datos, archivo);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/estudios/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    // ---------- Un estudio por su id ----------
    @GetMapping("/estudios/{id}")
    public EstudioImagenResponseDTO obtener(@PathVariable Long id) {
        return estudioImagenService.obtener(id);
    }

    @GetMapping("/estudios/{id}/archivo")
    public ResponseEntity<Resource> descargar(@PathVariable Long id) {
        EstudioImagenService.ArchivoEstudio archivo = estudioImagenService.descargar(id);

        ContentDisposition disposicion = ContentDisposition.inline()
                .filename(nombreDescarga(archivo.nombreOriginal(), archivo.tipoContenido()), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(archivo.tipoContenido()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicion.toString())
                .body(archivo.recurso());
    }

    @PutMapping("/estudios/{id}/textos")
    public EstudioImagenResponseDTO actualizarTextos(@PathVariable Long id,
                                                     @RequestBody EstudioImagenTextosDTO dto) {
        return estudioImagenService.actualizarTextos(id, dto);
    }

    // Fíjate: NO hay @DeleteMapping. Un estudio nunca se borra (NOM-004).

    /** "rx_pablo.bmp" guardado como PNG → "rx_pablo.png". */
    private String nombreDescarga(String original, String tipoContenido) {
        int punto = original.lastIndexOf('.');
        String base = punto > 0 ? original.substring(0, punto) : original;
        return base + "." + EXTENSIONES.getOrDefault(tipoContenido, "bin");
    }

}
