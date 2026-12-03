package com.dentali.dentali_rest.estudios;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.dentali.dentali_rest.bitacora.AccionBitacora;
import com.dentali.dentali_rest.bitacora.BitacoraService;
import com.dentali.dentali_rest.bitacora.RecursoBitacora;
import com.dentali.dentali_rest.catalogos.TipoEstudioImagen;
import com.dentali.dentali_rest.catalogos.TipoEstudioImagenRepository;
import com.dentali.dentali_rest.common.exception.RecursoNoEncontradoException;
import com.dentali.dentali_rest.common.exception.ReglaNegocioException;
import com.dentali.dentali_rest.common.storage.ArchivoGuardado;
import com.dentali.dentali_rest.common.storage.FileStorageService;
import com.dentali.dentali_rest.common.storage.PoliticaArchivo;
import com.dentali.dentali_rest.consultas.Consulta;
import com.dentali.dentali_rest.consultas.ConsultaRepository;
import com.dentali.dentali_rest.doctores.Doctor;
import com.dentali.dentali_rest.estudios.dto.EstudioImagenRequestDTO;
import com.dentali.dentali_rest.estudios.dto.EstudioImagenResponseDTO;
import com.dentali.dentali_rest.estudios.dto.EstudioImagenTextosDTO;
import com.dentali.dentali_rest.estudios.mapper.EstudioImagenMapper;
import com.dentali.dentali_rest.historiaclinica.HistoriaClinica;
import com.dentali.dentali_rest.historiaclinica.HistoriaClinicaRepository;
import com.dentali.dentali_rest.seguridad.UsuarioActual;

import lombok.RequiredArgsConstructor;


@Service 
@RequiredArgsConstructor 
@Transactional (readOnly = true)
public class EstudioImagenService {

    private final EstudioImagenRepository estudioImagenRepository;
    private final HistoriaClinicaRepository historiaClinicaRepository;
    private final UsuarioActual usuarioActual;
    private final TipoEstudioImagenRepository tipoEstudioImagenRepository;
    private final ConsultaRepository consultaRepository;
    private final FileStorageService fileStorageService;
    private final EstudioImagenMapper estudioImagenMapper;
    private final BitacoraService bitacoraService;

    /** Lo que necesita el controlador para responder con el archivo */
    public record ArchivoEstudio(Resource recurso, String tipoContenido, String nombreOriginal){};

    //------------------------ Lecturas --------------------------
    public List<EstudioImagenResponseDTO> listar(Long pacienteId){
        HistoriaClinica historia = buscarHistoria(pacienteId);

        bitacoraService.registrar(AccionBitacora.CONSULTAR, RecursoBitacora.ESTUDIO_IMAGEN, null, pacienteId);

        return estudioImagenRepository.findByHistoriaClinicaIdOrderByFechaEstudioDescIdDesc(historia.getId())
                .stream()
                .map(estudioImagenMapper::toResponse)
                .toList();
    }

    public EstudioImagenResponseDTO obtener(Long estudioId){

        EstudioImagen estudio = buscarEstudio(estudioId);

        bitacoraService.registrar(AccionBitacora.CONSULTAR, RecursoBitacora.ESTUDIO_IMAGEN, estudioId, pacienteDe(estudio));

        return estudioImagenMapper.toResponse(estudio);
    }


    public ArchivoEstudio descargar(Long estudioId){
        EstudioImagen estudio = buscarEstudio(estudioId);

        Resource recurso = fileStorageService.cargar(estudio.getArchivoRuta())
                .orElseThrow(()-> new RecursoNoEncontradoException("Archivo del estudio de imagen", estudioId));

        bitacoraService.registrar(AccionBitacora.DESCARGAR, RecursoBitacora.ESTUDIO_IMAGEN, estudioId, pacienteDe(estudio));

        return new ArchivoEstudio(recurso, estudio.getTipoContenido(), estudio.getNombreOriginal());
    }

    // ----------------------- Escrituras -----------------------
    @Transactional 
    public EstudioImagenResponseDTO crear(Long pacienteId, EstudioImagenRequestDTO dto, MultipartFile archivo){
        // 1-4. Validar todo ANTES de tocar el disco
        HistoriaClinica historia = buscarHistoria(pacienteId);
        Doctor doctor = usuarioActual.doctorActivo();
        TipoEstudioImagen tipo = tipoEstudioImagenRepository.findById(dto.tipoEstudioId())
                        .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de estudio de imagen", dto.tipoEstudioId()));
        Consulta consulta = buscarConsultaDelExpediente(dto.consultaId(), historia);
        
        // 5-6. Guardar el archivo y programar su limpieza si algo falla después
        ArchivoGuardado guardado = fileStorageService.guardar(
            archivo, "pacientes/" + pacienteId + "/estudios", PoliticaArchivo.ESTUDIO);
        
        fileStorageService.limpiarAlTerminarTransaccion(null, guardado.ruta());
        
        // 7. Registrar en la BD
        EstudioImagen estudio = new EstudioImagen(historia, consulta, doctor, tipo, dto.fechaEstudio(),
            guardado.ruta(), guardado.nombreOriginal(), guardado.tipoContenido(), guardado.tamanoBytes());
        
        estudio.setDescripcion(limpiar(dto.descripcion()));
        estudio.setInterpretacion(limpiar(dto.interpretacion()));

        EstudioImagen guardadoEnBD = estudioImagenRepository.save(estudio);

        bitacoraService.registrar(AccionBitacora.CREAR, RecursoBitacora.ESTUDIO_IMAGEN, guardadoEnBD.getId(), pacienteId);

        return estudioImagenMapper.toResponse(guardadoEnBD);
    }

    @Transactional 
    public EstudioImagenResponseDTO actualizarTextos(Long estudioId, EstudioImagenTextosDTO dto){
        usuarioActual.doctorActivo(); 
        EstudioImagen estudio = buscarEstudio(estudioId);
        estudio.setDescripcion(limpiar(dto.descripcion()));
        estudio.setInterpretacion(limpiar(dto.interpretacion()));
        estudioImagenRepository.flush();

        bitacoraService.registrar(AccionBitacora.MODIFICAR, RecursoBitacora.ESTUDIO_IMAGEN, estudioId, pacienteDe(estudio));

        return estudioImagenMapper.toResponse(estudio);
    }


    // ----------------------- Ayudantes ------------------------
    private HistoriaClinica buscarHistoria(Long pacienteId){
        return historiaClinicaRepository.findByPacienteId(pacienteId)
                .orElseThrow(()-> new RecursoNoEncontradoException("El paciente con id " + pacienteId + " no tiene historia clínica"));
    }

    private EstudioImagen buscarEstudio(Long id){
        return estudioImagenRepository.findById(id)
                .orElseThrow(()-> new RecursoNoEncontradoException("Estudio de imagen", id));
    }

    /** La regla que la FK no puede ver: La consulta debe ser del MISMO expediente. */
    private Consulta buscarConsultaDelExpediente(Long consultaId, HistoriaClinica historia){

        if(consultaId == null){
            return null;
        }

        Consulta consulta = consultaRepository.findById(consultaId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Consulta", consultaId));
        if(!consulta.getHistoriaClinica().getId().equals(historia.getId())){
            throw new ReglaNegocioException("La consulta con id " + consultaId 
            + " no pertenece al expediente de este paciente");
        }
        return consulta;
    }
    
    private String limpiar(String texto){
        return (texto == null || texto.isBlank()) ? null : texto.strip();
    }


    private Long pacienteDe(EstudioImagen estudio) {
        return estudio.getHistoriaClinica().getPaciente().getId();
    }

}
