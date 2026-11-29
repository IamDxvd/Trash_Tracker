package com.upc.trashtracker.servicios;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

@Service
public class FileStorageService {

    private static final Logger LOGGER = Logger.getLogger(FileStorageService.class.getName());
    private static final long MAX_IMAGE_PIXELS = 20_000_000L;
    private static final Pattern STORED_IMAGE_NAME = Pattern.compile(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\.(?:jpg|jpeg|png|webp)");

    @Value("${app.upload.dir:uploads/reportes}")
    private String uploadDir;

    public String guardarFoto(MultipartFile foto) {
        if (foto == null || foto.isEmpty()) {
            throw new IllegalArgumentException("Debe adjuntar una foto como evidencia del reporte.");
        }

        try {
            byte[] contenido = foto.getBytes();
            String nombreOriginal = foto.getOriginalFilename();
            String extension = nombreOriginal != null && nombreOriginal.contains(".")
                    ? nombreOriginal.substring(nombreOriginal.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
            String formato = detectarFormatoReal(contenido);
            boolean extensionValida = ("jpg".equals(extension) || "jpeg".equals(extension))
                    ? "jpeg".equals(formato) : "png".equals(extension) && "png".equals(formato);
            if (!extensionValida) {
                throw new IllegalArgumentException("El contenido de la foto debe corresponder a su extensión JPG o PNG.");
            }

            String tipoDeclarado = foto.getContentType();
            if (tipoDeclarado != null && tipoDeclarado.toLowerCase(Locale.ROOT).startsWith("image/")) {
                String tipoEsperado = "jpeg".equals(formato) ? "image/jpeg" : "image/png";
                if (!tipoEsperado.equals(tipoDeclarado.toLowerCase(Locale.ROOT))) {
                    throw new IllegalArgumentException("El tipo de la foto no coincide con su contenido.");
                }
            }

            Path directorio = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(directorio);
            String extensionGuardada = "jpeg".equals(formato) ? "jpg" : "png";
            String nombreArchivo = UUID.randomUUID() + "." + extensionGuardada;
            Path destino = directorio.resolve(nombreArchivo).normalize();
            if (!destino.getParent().equals(directorio)) {
                throw new IllegalArgumentException("Nombre de archivo de imagen no válido.");
            }
            Files.write(destino, contenido, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            return "/files/" + nombreArchivo;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la foto del reporte: " + e.getMessage(), e);
        }
    }

    private String detectarFormatoReal(byte[] contenido) throws IOException {
        try (ImageInputStream entrada = ImageIO.createImageInputStream(new ByteArrayInputStream(contenido))) {
            if (entrada == null) {
                throw new IllegalArgumentException("El archivo adjunto no contiene una imagen JPG o PNG válida.");
            }
            Iterator<ImageReader> lectores = ImageIO.getImageReaders(entrada);
            if (!lectores.hasNext()) {
                throw new IllegalArgumentException("El archivo adjunto no contiene una imagen JPG o PNG válida.");
            }

            ImageReader lector = lectores.next();
            try {
                lector.setInput(entrada, true, true);
                String formato = lector.getFormatName().toLowerCase(Locale.ROOT);
                if ("jpg".equals(formato)) formato = "jpeg";
                if (!Set.of("jpeg", "png").contains(formato)) {
                    throw new IllegalArgumentException("La foto debe ser una imagen JPG o PNG.");
                }
                int ancho = lector.getWidth(0);
                int alto = lector.getHeight(0);
                if (ancho <= 0 || alto <= 0 || (long) ancho * alto > MAX_IMAGE_PIXELS) {
                    throw new IllegalArgumentException("La resolución de la foto supera el límite permitido.");
                }
                if (lector.read(0) == null) {
                    throw new IllegalArgumentException("El archivo adjunto no contiene una imagen válida.");
                }
                return formato;
            } finally {
                lector.dispose();
            }
        }
    }

    /** El archivo solo se elimina si la transacción que borra el reporte confirma. */
    public void eliminarFotoTrasConfirmar(String fotoUrl) {
        if (fotoUrl == null || !TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        String nombreArchivo = fotoUrl.startsWith("/files/") ? fotoUrl.substring("/files/".length()) : "";
        if (!STORED_IMAGE_NAME.matcher(nombreArchivo).matches()) {
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    Path directorio = Paths.get(uploadDir).toAbsolutePath().normalize();
                    Path archivo = directorio.resolve(nombreArchivo).normalize();
                    if (archivo.getParent().equals(directorio)) {
                        Files.deleteIfExists(archivo);
                    }
                } catch (IOException e) {
                    LOGGER.log(Level.WARNING, "No se pudo eliminar la foto asociada al reporte: " + nombreArchivo, e);
                }
            }
        });
    }
}
