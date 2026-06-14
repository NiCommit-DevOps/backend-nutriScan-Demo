package com.example.nutriScan.common.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.nutriScan.common.exception.SolicitudInvalidaException;

/** Guarda imágenes en disco y devuelve su URL pública (/uploads/...). */
@Service
public class FileStorageService {

    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_BYTES = 2L * 1024 * 1024; // 2 MB

    private final Path root;
    private final String baseUrl;

    public FileStorageService(
            @Value("${app.upload.dir:uploads}") String uploadDir,
            @Value("${app.base-url:http://localhost:8080}") String baseUrl) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo crear la carpeta de subidas: " + root, e);
        }
    }

    /** Valida y guarda una imagen. Devuelve la URL pública. */
    public String guardarImagen(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new SolicitudInvalidaException("Debes seleccionar una imagen");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new SolicitudInvalidaException("La imagen no puede superar los 2 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !TIPOS_PERMITIDOS.contains(contentType)) {
            throw new SolicitudInvalidaException("Formato no permitido. Usa JPG, PNG o WEBP.");
        }

        String extension = switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String nombreArchivo = UUID.randomUUID().toString().replace("-", "") + extension;

        try {
            Path destino = root.resolve(nombreArchivo);
            Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new SolicitudInvalidaException("No se pudo guardar la imagen: " + e.getMessage());
        }

        return baseUrl + "/uploads/" + nombreArchivo;
    }

    public Path getRoot() {
        return root;
    }
}
