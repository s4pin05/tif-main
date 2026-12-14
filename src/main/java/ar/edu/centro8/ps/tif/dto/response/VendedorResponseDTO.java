package ar.edu.centro8.ps.tif.dto.response;

import ar.edu.centro8.ps.tif.model.Vendedor;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VendedorResponseDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String nombreCompleto;
    private String dni;
    private String legajo;
    private String email;
    private String telefono;
    private Double comisionPorcentaje;
    private Boolean activo;

    public static VendedorResponseDTO fromEntity(Vendedor vendedor) {
        if (vendedor == null) return null;
        return VendedorResponseDTO.builder()
                .id(vendedor.getId())
                .nombre(vendedor.getNombre())
                .apellido(vendedor.getApellido())
                .nombreCompleto(vendedor.getApellido() + ", " + vendedor.getNombre())
                .dni(vendedor.getDni())
                .legajo(vendedor.getLegajo())
                .email(vendedor.getEmail())
                .telefono(vendedor.getTelefono())
                .comisionPorcentaje(vendedor.getComisionPorcentaje())
                .activo(vendedor.getActivo())
                .build();
    }
}
