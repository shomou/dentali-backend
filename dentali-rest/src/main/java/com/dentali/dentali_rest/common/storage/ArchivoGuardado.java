package com.dentali.dentali_rest.common.storage;

public record ArchivoGuardado(
        String ruta,             // relativa: "pacientes/2/estudios/7c1e…a9.png"
        String nombreOriginal,   // como lo subió el usuario: "rx_pablo.bmp"
        String tipoContenido,    // "image/jpeg", "image/png", "image/webp" o "application/pdf"
        long tamanoBytes         // del archivo en disco
) {

}
