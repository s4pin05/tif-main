package ar.edu.centro8.ps.tif.dto.response;

import ar.edu.centro8.ps.tif.model.VentaDetalles;
import ar.edu.centro8.ps.tif.model.enums.EstadoVenta;
import ar.edu.centro8.ps.tif.model.enums.MedioPago;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VentaDetalleResponseDTO {

    private Long id;
    private Long compradorId;
    private String compradorNombreCompleto;
    private String compradorDni;
    private Long vendedorId;
    private String vendedorNombreCompleto;
    private String vendedorLegajo;
    private Long productoId;
    private String productoCodigo;
    private String productoNombre;
    private Integer cantidad;
    private Double precioUnitario;
    private Double descuentoPorcentaje;
    private MedioPago medioPago;
    private Integer cuotas;
    private EstadoVenta estado;
    private LocalDateTime fechaVenta;
    private String motivoCancelacion;
    private String observaciones;

    // =========================================================================
    // REGLA DE NEGOCIO EN EL RESPONSE DTO
    // =========================================================================
    private Double subtotalBruto;
    private Double descuentoImporte;
    private Double subtotalNeto;
    private Double iva;
    private Double total;
    private Double comisionVendedor;
    private Double importeCuota;
    private String categoriaVenta;
    private String alertaComercial;

    /**
     * REGLA DE NEGOCIO EN RESPONSE DTO:
     * Liquida económicamente la venta al momento de construir la respuesta:
     *   1. Subtotal bruto = precio unitario histórico × cantidad.
     *   2. Descuento = subtotal bruto × porcentaje de descuento.
     *   3. Subtotal neto = subtotal bruto − descuento.
     *   4. IVA = 21% sobre el subtotal neto.
     *   5. Total final = subtotal neto + IVA.
     *   6. Comisión del vendedor = subtotal neto × porcentaje de comisión del vendedor.
     *   7. Importe por cuota = total final ÷ cantidad de cuotas.
     *   8. Clasificación comercial de la venta y alerta si el descuento supera el 20%.
     * Todos los importes se redondean a 2 decimales.
     */
    public static VentaDetalleResponseDTO fromEntity(VentaDetalles venta) {
        if (venta == null) return null;

        double precio = venta.getPrecioUnitario() != null ? venta.getPrecioUnitario() : 0.0;
        int cantidad = venta.getCantidad() != null ? venta.getCantidad() : 0;
        double descuentoPct = venta.getDescuentoPorcentaje() != null ? venta.getDescuentoPorcentaje() : 0.0;
        int cuotas = venta.getCuotas() != null && venta.getCuotas() > 0 ? venta.getCuotas() : 1;
        double comisionPct = (venta.getVendedor() != null && venta.getVendedor().getComisionPorcentaje() != null)
                ? venta.getVendedor().getComisionPorcentaje()
                : 0.0;

        double subtotalBruto = redondear(precio * cantidad);
        double descuentoImporte = redondear(subtotalBruto * descuentoPct / 100.0);
        double subtotalNeto = redondear(subtotalBruto - descuentoImporte);
        double iva = redondear(subtotalNeto * 0.21);
        double total = redondear(subtotalNeto + iva);
        double comision = redondear(subtotalNeto * comisionPct / 100.0);
        double importeCuota = redondear(total / cuotas);

        String categoria;
        if (total >= 500000.0) {
            categoria = "VENTA MAYOR";
        } else if (total >= 100000.0) {
            categoria = "VENTA MEDIA";
        } else {
            categoria = "VENTA MENOR";
        }

        String alerta;
        if (descuentoPct > 20.0) {
            alerta = "Alerta comercial: el descuento del " + descuentoPct + "% supera el límite recomendado del 20%. Requiere autorización gerencial.";
        } else {
            alerta = "Operación dentro de los parámetros comerciales permitidos.";
        }

        return VentaDetalleResponseDTO.builder()
                .id(venta.getId())
                .compradorId(venta.getComprador() != null ? venta.getComprador().getId() : null)
                .compradorNombreCompleto(venta.getComprador() != null
                        ? venta.getComprador().getApellido() + ", " + venta.getComprador().getNombre() : null)
                .compradorDni(venta.getComprador() != null ? venta.getComprador().getDni() : null)
                .vendedorId(venta.getVendedor() != null ? venta.getVendedor().getId() : null)
                .vendedorNombreCompleto(venta.getVendedor() != null
                        ? venta.getVendedor().getApellido() + ", " + venta.getVendedor().getNombre() : null)
                .vendedorLegajo(venta.getVendedor() != null ? venta.getVendedor().getLegajo() : null)
                .productoId(venta.getProducto() != null ? venta.getProducto().getId() : null)
                .productoCodigo(venta.getProducto() != null ? venta.getProducto().getCodigo() : null)
                .productoNombre(venta.getProducto() != null ? venta.getProducto().getNombre() : null)
                .cantidad(venta.getCantidad())
                .precioUnitario(venta.getPrecioUnitario())
                .descuentoPorcentaje(venta.getDescuentoPorcentaje())
                .medioPago(venta.getMedioPago())
                .cuotas(venta.getCuotas())
                .estado(venta.getEstado())
                .fechaVenta(venta.getFechaVenta())
                .motivoCancelacion(venta.getMotivoCancelacion())
                .observaciones(venta.getObservaciones())
                .subtotalBruto(subtotalBruto)
                .descuentoImporte(descuentoImporte)
                .subtotalNeto(subtotalNeto)
                .iva(iva)
                .total(total)
                .comisionVendedor(comision)
                .importeCuota(importeCuota)
                .categoriaVenta(categoria)
                .alertaComercial(alerta)
                .build();
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
