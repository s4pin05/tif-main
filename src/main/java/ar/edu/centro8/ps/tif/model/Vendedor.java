package ar.edu.centro8.ps.tif.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vendedores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vendedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(nullable = false, unique = true, length = 20)
    private String dni;

    @Column(nullable = false, unique = true, length = 20)
    private String legajo;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(length = 30)
    private String telefono;

    /**
     * Porcentaje de comisión que percibe el vendedor sobre el neto de la venta.
     * Es utilizado por la regla de negocio del ResponseDTO para liquidar comisiones.
     */
    @Column(name = "comision_porcentaje", nullable = false)
    @Builder.Default
    private Double comisionPorcentaje = 5.0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;
}
