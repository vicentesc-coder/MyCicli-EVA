package vicente.myciclo.imagenes.exception;

/** @author Vicente Sandoval */
public class ImagenNoEncontradaException extends RuntimeException {

    public ImagenNoEncontradaException(Long id) {
        super("No existe la imagen con id " + id);
    }
}