package ar.edu.centro8.ps.tif.repository;

import ar.edu.centro8.ps.tif.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IProductoRepository extends JpaRepository<Producto, Long> {

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    Optional<Producto> findByCodigo(String codigo);

    List<Producto> findByCategoriaIgnoreCase(String categoria);

    List<Producto> findByActivoTrue();

    List<Producto> findByStockLessThanEqual(Integer stock);
}
