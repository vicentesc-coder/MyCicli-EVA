package vicente.myciclo.imagenes.service;

import vicente.myciclo.imagenes.dto.ImagenResponse;
import vicente.myciclo.imagenes.exception.ImagenNoEncontradaException;
import vicente.myciclo.imagenes.model.Imagen;
import vicente.myciclo.imagenes.repository.ImagenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** @author Vicente Sandoval */
@Service
@RequiredArgsConstructor
public class ImagenService {

    private static final List<String> TIPOS_PERMITIDOS = List.of("image/jpeg", "image/png", "image/webp");

    private final S3Client s3Client;
    private final ImagenRepository imagenRepository;

    @Value("${aws.s3.bucket}")
    private String bucket;

    @Value("${aws.s3.region}")
    private String region;

    @Transactional
    public ImagenResponse subir(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debes enviar una imagen");
        }
        if (!TIPOS_PERMITIDOS.contains(archivo.getContentType())) {
            throw new IllegalArgumentException("Solo se aceptan imágenes JPG, PNG o WEBP");
        }

        String clave = "eva-" + UUID.randomUUID() + extension(archivo.getContentType());

        try {
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(clave)
                            .contentType(archivo.getContentType())
                            .build(),
                    RequestBody.fromInputStream(archivo.getInputStream(), archivo.getSize())
            );
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer la imagen", e);
        }

        try {
            Imagen imagen = imagenRepository.save(Imagen.builder()
                    .clave(clave)
                    .nombreOriginal(archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : clave)
                    .url("https://" + bucket + ".s3." + region + ".amazonaws.com/" + clave)
                    .tipoContenido(archivo.getContentType())
                    .tamano(archivo.getSize())
                    .fechaSubida(LocalDateTime.now())
                    .build());
            return ImagenResponse.desde(imagen);
        } catch (RuntimeException e) {
            borrarDeS3(clave);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<ImagenResponse> listar() {
        return imagenRepository.findAll().stream()
                .map(ImagenResponse::desde)
                .toList();
    }

    @Transactional
    public void eliminar(Long id) {
        Imagen imagen = imagenRepository.findById(id)
                .orElseThrow(() -> new ImagenNoEncontradaException(id));
        borrarDeS3(imagen.getClave());
        imagenRepository.delete(imagen);
    }

    private void borrarDeS3(String clave) {
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucket)
                .key(clave)
                .build());
    }

    private String extension(String tipoContenido) {
        return switch (tipoContenido) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
    }
}