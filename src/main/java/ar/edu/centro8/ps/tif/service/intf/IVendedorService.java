package ar.edu.centro8.ps.tif.service.intf;

import ar.edu.centro8.ps.tif.dto.request.VendedorRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.VendedorResponseDTO;

import java.util.List;

public interface IVendedorService {

    VendedorResponseDTO crear(VendedorRequestDTO dto);

    List<VendedorResponseDTO> obtenerTodos();

    VendedorResponseDTO obtenerPorId(Long id);

    VendedorResponseDTO obtenerPorLegajo(String legajo);

    List<VendedorResponseDTO> obtenerActivos();

    VendedorResponseDTO actualizar(Long id, VendedorRequestDTO dto);

    void eliminar(Long id);
}
