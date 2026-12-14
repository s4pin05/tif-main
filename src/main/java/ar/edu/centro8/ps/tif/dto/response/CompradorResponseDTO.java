package ar.edu.centro8.ps.tif.dto.response;

import ar.edu.centro8.ps.tif.model.Comprador;
import ar.edu.centro8.ps.tif.model.enums.CategoriaComprador;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompradorResponseDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String nombreCompleto;
    private String dni;
    private String email;
    private String telefono;
    private String direccion;
    private CategoriaComprador categoria;
    private LocalDate fechaAlta;

    public static CompradorResponseDTO fromEntity(Comprador comprador) {
        if (comprador == null) return null;
        return CompradorResponseDTO.builder()
                .id(comprador.getId())
                .nombre(comprador.getNombre())
                .apellido(comprador.getApellido())
                .nombreCompleto(comprador.getApellido() + ", " + comprador.getNombre())
                .dni(comprador.getDni())
                .email(comprador.getEmail())
                .telefono(comprador.getTelefono())
                .direccion(comprador.getDireccion())
                .categoria(comprador.getCategoria())
                .fechaAlta(comprador.getFechaAlta())
                .build();
    }
}
