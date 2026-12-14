package ar.edu.centro8.ps.tif.service.intf;

import ar.edu.centro8.ps.tif.dto.request.CancelarVentaRequestDTO;
import ar.edu.centro8.ps.tif.dto.request.VentaDetalleRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.VentaDetalleResponseDTO;
import ar.edu.centro8.ps.tif.model.enums.EstadoVenta;

import java.util.List;

public interface IVentaDetalleService {

    VentaDetalleResponseDTO crear(VentaDetalleRequestDTO dto);

    List<VentaDetalleResponseDTO> obtenerTodas();

    VentaDetalleResponseDTO obtenerPorId(Long id);

    List<VentaDetalleResponseDTO> obtenerPorComprador(Long compradorId);

    List<VentaDetalleResponseDTO> obtenerPorVendedor(Long vendedorId);

    List<VentaDetalleResponseDTO> obtenerPorProducto(Long productoId);

    List<VentaDetalleResponseDTO> obtenerPorEstado(EstadoVenta estado);

    VentaDetalleResponseDTO actualizar(Long id, VentaDetalleRequestDTO dto);

    VentaDetalleResponseDTO cancelar(Long id, CancelarVentaRequestDTO dto);

    VentaDetalleResponseDTO pagar(Long id);

    VentaDetalleResponseDTO entregar(Long id);

    void eliminar(Long id);
}
