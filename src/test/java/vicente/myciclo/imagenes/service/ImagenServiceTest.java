package vicente.myciclo.imagenes.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import vicente.myciclo.imagenes.dto.ImagenResponse;
import vicente.myciclo.imagenes.exception.ImagenNoEncontradaException;
import vicente.myciclo.imagenes.model.Imagen;
import vicente.myciclo.imagenes.repository.ImagenRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** @author Vicente Sandoval */
@ExtendWith(MockitoExtension.class)
class ImagenServiceTest {

    @Mock
    private S3Client s3Client;

    @Mock
    private ImagenRepository imagenRepository;

    @InjectMocks
    private ImagenService imagenService;

    @BeforeEach
    void configurar() {
        ReflectionTestUtils.setField(imagenService, "bucket", "bucket-prueba");
        ReflectionTestUtils.setField(imagenService, "region", "us-east-1");
    }

    @Test
    void subirDebeGuardarLaImagenEnS3YRegistrarla() {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[]{1, 2, 3});
        when(imagenRepository.save(any(Imagen.class))).thenAnswer(invocacion -> {
            Imagen imagen = invocacion.getArgument(0);
            imagen.setId(1L);
            return imagen;
        });

        ImagenResponse respuesta = imagenService.subir(archivo);

        ArgumentCaptor<PutObjectRequest> solicitud = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(solicitud.capture(), any(RequestBody.class));
        assertThat(solicitud.getValue().bucket()).isEqualTo("bucket-prueba");
        assertThat(solicitud.getValue().key()).startsWith("eva-").endsWith(".jpg");
        assertThat(respuesta.id()).isEqualTo(1L);
        assertThat(respuesta.url()).isEqualTo("https://bucket-prueba.s3.us-east-1.amazonaws.com/" + respuesta.nombre());
    }

    @Test
    void subirDebeRechazarArchivosQueNoSonImagenes() {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "notas.txt", "text/plain", new byte[]{1});

        assertThatThrownBy(() -> imagenService.subir(archivo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Solo se aceptan imágenes JPG, PNG o WEBP");
        verifyNoInteractions(s3Client, imagenRepository);
    }

    @Test
    void subirDebeRechazarUnArchivoVacio() {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[0]);

        assertThatThrownBy(() -> imagenService.subir(archivo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Debes enviar una imagen");
    }

    @Test
    void subirDebeBorrarDeS3SiFallaLaBaseDeDatos() {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "foto.png", "image/png", new byte[]{1});
        when(imagenRepository.save(any(Imagen.class))).thenThrow(new RuntimeException("sin base de datos"));

        assertThatThrownBy(() -> imagenService.subir(archivo)).isInstanceOf(RuntimeException.class);

        verify(s3Client).deleteObject(any(DeleteObjectRequest.class));
    }

    @Test
    void listarDebeDevolverLasImagenesRegistradas() {
        Imagen imagen = Imagen.builder().id(1L).clave("eva-1.jpg").url("https://x/eva-1.jpg").build();
        when(imagenRepository.findAll()).thenReturn(List.of(imagen));

        List<ImagenResponse> imagenes = imagenService.listar();

        assertThat(imagenes).extracting(ImagenResponse::nombre).containsExactly("eva-1.jpg");
    }

    @Test
    void eliminarDebeBorrarDeS3YDeLaBaseDeDatos() {
        Imagen imagen = Imagen.builder().id(1L).clave("eva-1.jpg").build();
        when(imagenRepository.findById(1L)).thenReturn(Optional.of(imagen));

        imagenService.eliminar(1L);

        ArgumentCaptor<DeleteObjectRequest> solicitud = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(s3Client).deleteObject(solicitud.capture());
        assertThat(solicitud.getValue().key()).isEqualTo("eva-1.jpg");
        verify(imagenRepository).delete(imagen);
    }

    @Test
    void eliminarDebeFallarSiLaImagenNoExiste() {
        when(imagenRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> imagenService.eliminar(99L))
                .isInstanceOf(ImagenNoEncontradaException.class)
                .hasMessage("No existe la imagen con id 99");
        verifyNoInteractions(s3Client);
    }
}
