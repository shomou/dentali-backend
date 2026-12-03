package com.dentali.dentali_rest.common.storage;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/** Formatos que Dentali reconoce POR SU CONTENIDO (magic bytes), no por nombre ni Content-Type. */
public enum FormatoArchivo {

    JPEG("image/jpeg", "jpg", "jpeg") { boolean coincide(byte[] c) { return empieza(c, 0xFF, 0xD8, 0xFF); } },
    PNG ("image/png",  "png")         { boolean coincide(byte[] c) { return empieza(c, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A); } },
    WEBP("image/webp", "webp")        { boolean coincide(byte[] c) { return empieza(c, 'R', 'I', 'F', 'F')
                                                                         && c.length >= 12
                                                                         && Arrays.equals(Arrays.copyOfRange(c, 8, 12), new byte[]{'W', 'E', 'B', 'P'}); } },
    BMP ("image/bmp",  "bmp")         { boolean coincide(byte[] c) { return empieza(c, 'B', 'M'); } },
    PDF ("application/pdf", "pdf")    { boolean coincide(byte[] c) { return empieza(c, '%', 'P', 'D', 'F', '-'); } };

    /** Bytes que hay que leer para reconocer cualquier formato (WEBP necesita 12). */
    public static final int BYTES_CABECERA = 12;

    private final String tipo;
    private final String extension;                 // con la que se GUARDA
    private final Set<String> extensionesAceptadas; // con las que se puede RECIBIR

    FormatoArchivo(String tipo, String extension, String... alias) {
        this.tipo = tipo;
        this.extension = extension;
        Set<String> aceptadas = new HashSet<>(Set.of(alias));
        aceptadas.add(extension);
        this.extensionesAceptadas = Set.copyOf(aceptadas);
    }

    public String tipo()      { return tipo; }
    public String extension() { return extension; }

    /** ¿El nombre del archivo puede terminar así? Sin distinguir mayúsculas: "IMG_001.JPG" pasa. */
    public boolean aceptaExtension(String ext) {
        return ext != null && extensionesAceptadas.contains(ext.toLowerCase(Locale.ROOT));
    }

    abstract boolean coincide(byte[] cabecera);

    public static Optional<FormatoArchivo> detectar(byte[] cabecera) {
        return Arrays.stream(values()).filter(f -> f.coincide(cabecera)).findFirst();
    }

    /** ¿Los primeros bytes son exactamente estos? (los int evitan escribir (byte) 0xFF) */
    private static boolean empieza(byte[] c, int... firma) {
        if (c.length < firma.length) return false;
        for (int i = 0; i < firma.length; i++) {
            if ((c[i] & 0xFF) != firma[i]) return false;
        }
        return true;
    }

}
