package ar.edu.centro8.ps.tif.repository;

import ar.edu.centro8.ps.tif.model.Comprador;
import ar.edu.centro8.ps.tif.model.enums.CategoriaComprador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ICompradorRepository extends JpaRepository<Comprador, Long> {

    boolean existsByDni(String dni);

    boolean existsByDniAndIdNot(String dni, Long id);

    Optional<Comprador> findByDni(String dni);

    List<Comprador> findByCategoria(CategoriaComprador categoria);

    List<Comprador> findByApellidoContainingIgnoreCase(String apellido);
}
