package ar.edu.centro8.ps.tif.repository;

import ar.edu.centro8.ps.tif.model.VentaDetalles;
import ar.edu.centro8.ps.tif.model.enums.EstadoVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IVentaDetalleRepository extends JpaRepository<VentaDetalles, Long> {

    List<VentaDetalles> findByCompradorId(Long compradorId);

    List<VentaDetalles> findByVendedorId(Long vendedorId);

    List<VentaDetalles> findByProductoId(Long productoId);

    List<VentaDetalles> findByEstado(EstadoVenta estado);

    boolean existsByCompradorId(Long compradorId);

    boolean existsByVendedorId(Long vendedorId);

    boolean existsByProductoId(Long productoId);

    // =========================================================================
    // QUERY METHODS UTILIZADOS POR LA REGLA DE NEGOCIO EN SERVICE
    // =========================================================================

    /**
     * Suma las unidades comprometidas en ventas no canceladas para un producto.
     * Se utiliza para calcular el stock realmente disponible.
     */
    @Query("SELECT COALESCE(SUM(v.cantidad), 0) FROM VentaDetalles v " +
           "WHERE v.producto.id = :productoId AND v.estado <> :estadoCancelada")
    Long sumarCantidadComprometida(
            @Param("productoId") Long productoId,
            @Param("estadoCancelada") EstadoVenta estadoCancelada);

    /**
     * Igual que la consulta anterior, pero excluyendo una venta (para actualizaciones).
     */
    @Query("SELECT COALESCE(SUM(v.cantidad), 0) FROM VentaDetalles v " +
           "WHERE v.producto.id = :productoId AND v.estado <> :estadoCancelada AND v.id <> :ventaId")
    Long sumarCantidadComprometidaExcluyendo(
            @Param("productoId") Long productoId,
            @Param("estadoCancelada") EstadoVenta estadoCancelada,
            @Param("ventaId") Long ventaId);
}
