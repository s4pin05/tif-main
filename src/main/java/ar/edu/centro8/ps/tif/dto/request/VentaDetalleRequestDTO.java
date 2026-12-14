package ar.edu.centro8.ps.tif.dto.request;

import ar.edu.centro8.ps.tif.model.enums.MedioPago;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VentaDetalleRequestDTO {

    @NotNull(message = "El ID del comprador es obligatorio")
    private Long compradorId;

    @NotNull(message = "El ID del vendedor es obligatorio")
    private Long vendedorId;

    @NotNull(message = "El ID del producto es obligatorio")
    private Long productoId;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad mínima por venta es 1 unidad")
    @Max(value = 100, message = "La cantidad máxima por venta es 100 unidades")
    private Integer cantidad;

    @NotNull(message = "El descuento porcentual es obligatorio")
    @DecimalMin(value = "0.0", message = "El descuento no puede ser negativo")
    @DecimalMax(value = "30.0", message = "El descuento no puede superar el 30%")
    private Double descuentoPorcentaje;

    @NotNull(message = "El medio de pago es obligatorio")
    private MedioPago medioPago;

    @NotNull(message = "La cantidad de cuotas es obligatoria")
    @Min(value = 1, message = "La cantidad mínima de cuotas es 1")
    @Max(value = 24, message = "La cantidad máxima de cuotas es 24")
    private Integer cuotas;

    @Size(max = 500, message = "Las observaciones no pueden exceder los 500 caracteres")
    private String observaciones;

    // =========================================================================
    // REGLA DE NEGOCIO EN EL REQUEST DTO
    // =========================================================================
    /**
     * REGLA DE NEGOCIO EN REQUESTDTO:
     * Coherencia entre el medio de pago y el plan de cuotas.
     * - TARJETA_CREDITO admite financiación de 1 a 12 cuotas.
     * - EFECTIVO, TRANSFERENCIA y TARJETA_DEBITO deben registrarse en 1 única cuota.
     * Se ejecuta en la capa de entrada (Bean Validation) antes de llegar al Service.
     */
    @AssertTrue(message = "Regla de Negocio en RequestDTO: la tarjeta de crédito admite entre 1 y 12 cuotas; el efectivo, la transferencia y la tarjeta de débito solo admiten 1 cuota.")
    public boolean isCondicionPagoValida() {
        if (medioPago == null || cuotas == null) {
            return true; // La obligatoriedad la controlan @NotNull
        }
        if (medioPago == MedioPago.TARJETA_CREDITO) {
            return cuotas >= 1 && cuotas <= 12;
        }
        return cuotas == 1;
    }
}
