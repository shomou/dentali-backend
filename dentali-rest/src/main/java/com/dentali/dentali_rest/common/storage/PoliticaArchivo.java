package com.dentali.dentali_rest.common.storage;

import java.util.Set;

public record PoliticaArchivo(String nombre, Set<String> tiposPermitidos, long tamanoMaximo) {

    private static final long MB = 1024L * 1024;

    public static final PoliticaArchivo FOTO = new PoliticaArchivo("fotos",
            Set.of("image/jpeg", "image/png", "image/webp"), 5 * MB);

    public static final PoliticaArchivo ESTUDIO = new PoliticaArchivo("estudios de imagen",
            Set.of("image/jpeg", "image/png", "image/webp", "image/bmp", "application/pdf"), 20 * MB);

    public boolean permite(String tipoContenido) {
        return tipoContenido != null && tiposPermitidos.contains(tipoContenido);
    }

    public long tamanoMaximoMb() {
        return tamanoMaximo / MB;
    }

}
