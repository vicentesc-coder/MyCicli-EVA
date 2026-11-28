package vicente.myciclo.imagenes.dto;

import vicente.myciclo.imagenes.model.Imagen;

import java.time.LocalDateTime;

/** @author Vicente Sandoval */
public record ImagenResponse(Long id, String nombre, String url, LocalDateTime fechaSubida) {

    public static ImagenResponse desde(Imagen imagen) {
        return new ImagenResponse(imagen.getId(), imagen.getClave(), imagen.getUrl(), imagen.getFechaSubida());
    }
}