package com.dentali.dentali_rest.common.storage;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.dentali.dentali_rest.common.exception.ArchivoInvalidoException;
import com.dentali.dentali_rest.common.exception.ReglaNegocioException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class FileStorageService {

    /** Extensión con que se guarda cada tipo (el BMP nunca se guarda: se convierte a PNG). */
    private static final Map<String, String> EXTENSIONES = Map.of(
        "image/jpeg", "jpg",
        "image/png", "png",
        "image/webp", "webp",
        "application/pdf", "pdf"
    );

    private final Path rutaBase;

    public FileStorageService(StorageProperties propiedades){
        this.rutaBase = Paths.get(propiedades.rutaBase()).toAbsolutePath().normalize();
        try{
            Files.createDirectories(rutaBase);
        }catch(IOException e){
            throw new IllegalStateException("No se pudo crear el directorio de almacenamiento: " + rutaBase, e);
        }
        log.info("Almacenamiento de archivos en: {}", rutaBase);
    }

    /**
     * Guarda una foto (paciente o doctor) y devuelve su ruta RELATIVA.
     * Misma firma de siempre: PacienteService y DoctorService no cambian.
     */
    public String guardarImagen(MultipartFile archivo, String carpeta){
        return guardar(archivo, carpeta, PoliticaArchivo.FOTO).ruta();
    }

    /**
     * Guarda un archivo según su política y describe lo que quedó en disco.
     * Si es BMP, lo convierte a PNG sin pérdida.
     */
    public ArchivoGuardado guardar(MultipartFile archivo, String carpeta, PoliticaArchivo politica){
        validar(archivo, politica);

        String tipo = archivo.getContentType();
        boolean esBmp = "image/bmp".equals(tipo);
        String tipoFinal = esBmp ? "image/png" : tipo;

        String rutaRelativa = carpeta + "/" + UUID.randomUUID() + "." + EXTENSIONES.get(tipoFinal);
        Path destino = resolverSeguro(rutaRelativa);

        try{
            Files.createDirectories(destino.getParent());
            long tamano;
            if(esBmp){
                byte[] png = convertirBmpAPng(archivo.getBytes());
                Files.write(destino, png);                     // falla si ya existe (por defecto CREATE_NEW no; ver nota)
                tamano = png.length;
            }else{
                try(InputStream entrada = archivo.getInputStream()){
                    Files.copy(entrada, destino);               // sin REPLACE_EXISTING: nunca sobrescribe
                }
                tamano = archivo.getSize();
            }
            return new ArchivoGuardado(rutaRelativa, nombreSeguro(archivo.getOriginalFilename()), tipoFinal, tamano);
        }catch(IOException e){
            throw new UncheckedIOException("No se pudo guardar el archivo.", e);
        }
    }

    public Optional<Resource> cargar(String rutaRelativa){
        Path archivo = resolverSeguro(rutaRelativa);
        return Files.exists(archivo) ? Optional.of(new FileSystemResource(archivo)) : Optional.empty();
    }

    public void eliminar(String rutaRelativa){
        if(rutaRelativa == null){
            return;
        }
        try{
            Files.deleteIfExists(resolverSeguro(rutaRelativa));
        }catch(IOException e){
            log.warn("No se pudo eliminar el archivo {}", rutaRelativa, e);
        }
    }

    /**
     * Programa la limpieza de archivos para cuando termine la transacción actual:
     * si se confirma, borra el archivo anterior; si falla, borra el nuevo.
     * Debe llamarse DENTRO de un método @Transactional.
     */
    public void limpiarAlTerminarTransaccion(String rutaAnterior, String rutaNueva) {
        FileStorageService almacenamiento = this;

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) {
                    almacenamiento.eliminar(rutaAnterior);
                } else {
                    almacenamiento.eliminar(rutaNueva);
                }
            }
        });
    }

    // ---------------- Ayudantes privados -------------------

    private void validar(MultipartFile archivo, PoliticaArchivo politica){
        if(archivo == null || archivo.isEmpty()){
            throw new ArchivoInvalidoException("El archivo está vacío.", HttpStatus.BAD_REQUEST);
        }
        if(archivo.getSize() > politica.tamanoMaximo()){
            throw new ArchivoInvalidoException("El archivo excede el máximo de "
                    + politica.tamanoMaximoMb() + " MB para " + politica.nombre() + ".",
                    HttpStatus.PAYLOAD_TOO_LARGE);
        }
        if(!politica.permite(archivo.getContentType())){
            throw new ArchivoInvalidoException("Formato no permitido para " + politica.nombre()
                    + ": " + archivo.getContentType(), HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        }
    }

    private byte[] convertirBmpAPng(byte[] bmp) throws IOException{
        BufferedImage imagen = ImageIO.read(new ByteArrayInputStream(bmp));
        if(imagen == null){                                    // ImageIO no lo reconoce como imagen
            throw new ArchivoInvalidoException("El archivo BMP está dañado o no es una imagen.",
                    HttpStatus.BAD_REQUEST);
        }
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(imagen, "png", png);
        return png.toByteArray();
    }

    /** "C:\\fotos\\rx pablo.bmp" → "rx pablo.bmp"; máximo 255 caracteres (columna de la V10). */
    private String nombreSeguro(String original){
        if(original == null || original.isBlank()){
            return "archivo";
        }
        String soloNombre = original.replaceAll(".*[/\\\\]", "");
        return soloNombre.length() > 255 ? soloNombre.substring(0, 255) : soloNombre;
    }

    private Path resolverSeguro(String rutaRelativa){
        Path destino = rutaBase.resolve(rutaRelativa).normalize();
        if(!destino.startsWith(rutaBase)){
            throw new ReglaNegocioException("Ruta de archivo inválida");
        }
        return destino;
    }
}