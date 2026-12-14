package ar.edu.centro8.ps.tif.service.intf;

import ar.edu.centro8.ps.tif.dto.request.CompradorRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.CompradorResponseDTO;
import ar.edu.centro8.ps.tif.model.enums.CategoriaComprador;

import java.util.List;

public interface ICompradorService {

    CompradorResponseDTO crear(CompradorRequestDTO dto);

    List<CompradorResponseDTO> obtenerTodos();

    CompradorResponseDTO obtenerPorId(Long id);

    CompradorResponseDTO obtenerPorDni(String dni);

    List<CompradorResponseDTO> obtenerPorCategoria(CategoriaComprador categoria);

    CompradorResponseDTO actualizar(Long id, CompradorRequestDTO dto);

    void eliminar(Long id);
}
