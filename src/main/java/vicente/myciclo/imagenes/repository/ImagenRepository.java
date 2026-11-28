package vicente.myciclo.imagenes.repository;

import vicente.myciclo.imagenes.model.Imagen;
import org.springframework.data.jpa.repository.JpaRepository;

/** @author Vicente Sandoval */
public interface ImagenRepository extends JpaRepository<Imagen, Long> {
}