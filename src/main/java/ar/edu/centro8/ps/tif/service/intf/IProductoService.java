package ar.edu.centro8.ps.tif.service.intf;

import ar.edu.centro8.ps.tif.dto.request.ProductoRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.ProductoResponseDTO;

import java.util.List;

public interface IProductoService {

    ProductoResponseDTO crear(ProductoRequestDTO dto);

    List<ProductoResponseDTO> obtenerTodos();

    ProductoResponseDTO obtenerPorId(Long id);

    ProductoResponseDTO obtenerPorCodigo(String codigo);

    List<ProductoResponseDTO> obtenerPorCategoria(String categoria);

    List<ProductoResponseDTO> obtenerActivos();

    ProductoResponseDTO actualizar(Long id, ProductoRequestDTO dto);

    void eliminar(Long id);
}
