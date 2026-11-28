package vicente.myciclo.imagenes.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** @author Vicente Sandoval */
@Entity
@Table(name = "imagenes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Imagen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String clave;

    @Column(nullable = false)
    private String nombreOriginal;

    @Column(nullable = false, length = 500)
    private String url;

    private String tipoContenido;

    private Long tamano;

    private LocalDateTime fechaSubida;
}