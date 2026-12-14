package ar.edu.centro8.ps.tif.dto.request;

import ar.edu.centro8.ps.tif.model.enums.CategoriaComprador;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompradorRequestDTO {

    @NotBlank(message = "El nombre del comprador es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido del comprador es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    private String apellido;

    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(regexp = "^[0-9]{7,9}$", message = "El DNI debe contener entre 7 y 9 dígitos numéricos")
    private String dni;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "Debe proporcionar una dirección de correo electrónico válida")
    private String email;

    @Size(max = 30, message = "El teléfono no puede exceder los 30 caracteres")
    private String telefono;

    @Size(max = 200, message = "La dirección no puede exceder los 200 caracteres")
    private String direccion;

    @NotNull(message = "La categoría del comprador es obligatoria")
    private CategoriaComprador categoria;

    @PastOrPresent(message = "La fecha de alta no puede ser futura")
    private LocalDate fechaAlta;
}
