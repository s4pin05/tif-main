package ar.edu.centro8.ps.tif.dto.response;

import ar.edu.centro8.ps.tif.model.Producto;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoResponseDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String categoria;
    private Double precioUnitario;
    private Integer stock;
    private Boolean activo;
    private String estadoStock;

    public static ProductoResponseDTO fromEntity(Producto producto) {
        if (producto == null) return null;

        String estado = "SIN STOCK";
        if (producto.getStock() != null) {
            if (producto.getStock() > 20) {
                estado = "STOCK ALTO";
            } else if (producto.getStock() > 5) {
                estado = "STOCK MEDIO";
            } else if (producto.getStock() > 0) {
                estado = "STOCK BAJO";
            }
        }

        return ProductoResponseDTO.builder()
                .id(producto.getId())
                .codigo(producto.getCodigo())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .categoria(producto.getCategoria())
                .precioUnitario(producto.getPrecioUnitario())
                .stock(producto.getStock())
                .activo(producto.getActivo())
                .estadoStock(estado)
                .build();
    }
}
