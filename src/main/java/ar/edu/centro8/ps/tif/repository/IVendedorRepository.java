package ar.edu.centro8.ps.tif.repository;

import ar.edu.centro8.ps.tif.model.Vendedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IVendedorRepository extends JpaRepository<Vendedor, Long> {

    boolean existsByDni(String dni);

    boolean existsByLegajo(String legajo);

    boolean existsByDniAndIdNot(String dni, Long id);

    boolean existsByLegajoAndIdNot(String legajo, Long id);

    Optional<Vendedor> findByDni(String dni);

    Optional<Vendedor> findByLegajo(String legajo);

    List<Vendedor> findByActivoTrue();

    List<Vendedor> findByApellidoContainingIgnoreCase(String apellido);
}
