package ar.edu.centro8.ps.tif.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VendedorRequestDTO {

    @NotBlank(message = "El nombre del vendedor es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido del vendedor es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    private String apellido;

    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(regexp = "^[0-9]{7,9}$", message = "El DNI debe contener entre 7 y 9 dígitos numéricos")
    private String dni;

    @NotBlank(message = "El legajo del vendedor es obligatorio")
    @Size(min = 3, max = 20, message = "El legajo debe tener entre 3 y 20 caracteres")
    private String legajo;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "Debe proporcionar una dirección de correo electrónico válida")
    private String email;

    @Size(max = 30, message = "El teléfono no puede exceder los 30 caracteres")
    private String telefono;

    @NotNull(message = "La comisión porcentual es obligatoria")
    @DecimalMin(value = "0.0", message = "La comisión no puede ser negativa")
    @DecimalMax(value = "30.0", message = "La comisión no puede superar el 30%")
    private Double comisionPorcentaje;

    @Builder.Default
    private Boolean activo = true;
}
