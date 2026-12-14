package ar.edu.centro8.ps.tif.model;

import ar.edu.centro8.ps.tif.model.enums.CategoriaComprador;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "compradores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comprador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(nullable = false, unique = true, length = 20)
    private String dni;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(length = 30)
    private String telefono;

    @Column(length = 200)
    private String direccion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CategoriaComprador categoria = CategoriaComprador.MINORISTA;

    @Column(name = "fecha_alta", nullable = false)
    private LocalDate fechaAlta;

    @PrePersist
    protected void onCreate() {
        if (this.fechaAlta == null) {
            this.fechaAlta = LocalDate.now();
        }
        if (this.categoria == null) {
            this.categoria = CategoriaComprador.MINORISTA;
        }
    }
}
