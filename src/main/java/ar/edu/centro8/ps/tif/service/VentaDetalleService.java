package ar.edu.centro8.ps.tif.service;

import ar.edu.centro8.ps.tif.dto.request.CancelarVentaRequestDTO;
import ar.edu.centro8.ps.tif.dto.request.VentaDetalleRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.VentaDetalleResponseDTO;
import ar.edu.centro8.ps.tif.exception.BusinessException;
import ar.edu.centro8.ps.tif.exception.ResourceNotFoundException;
import ar.edu.centro8.ps.tif.model.Comprador;
import ar.edu.centro8.ps.tif.model.Producto;
import ar.edu.centro8.ps.tif.model.Vendedor;
import ar.edu.centro8.ps.tif.model.VentaDetalles;
import ar.edu.centro8.ps.tif.model.enums.EstadoVenta;
import ar.edu.centro8.ps.tif.repository.ICompradorRepository;
import ar.edu.centro8.ps.tif.repository.IProductoRepository;
import ar.edu.centro8.ps.tif.repository.IVendedorRepository;
import ar.edu.centro8.ps.tif.repository.IVentaDetalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ar.edu.centro8.ps.tif.service.intf.IVentaDetalleService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VentaDetalleService implements IVentaDetalleService {

    private final IVentaDetalleRepository ventaDetalleRepository;
    private final ICompradorRepository compradorRepository;
    private final IVendedorRepository vendedorRepository;
    private final IProductoRepository productoRepository;

    // =========================================================================
    // ÚNICA REGLA DE NEGOCIO EN LA CAPA SERVICE
    // =========================================================================
    /**
     * REGLA DE NEGOCIO EN SERVICE:
     * Control de stock disponible al registrar o modificar una venta.
     * El stock disponible se calcula como:
     *      stock total del producto − unidades comprometidas en ventas NO canceladas.
     * Si la cantidad solicitada supera ese disponible, la operación se rechaza con
     * BusinessException (HTTP 409). En las actualizaciones se excluye la propia venta
     * del cálculo para no penalizarla dos veces.
     */
    private void validarStockDisponible(Producto producto, Integer cantidadSolicitada, Long ventaIdExcluir) {
        Long comprometido;
        if (ventaIdExcluir == null) {
            comprometido = ventaDetalleRepository.sumarCantidadComprometida(producto.getId(), EstadoVenta.CANCELADA);
        } else {
            comprometido = ventaDetalleRepository.sumarCantidadComprometidaExcluyendo(
                    producto.getId(), EstadoVenta.CANCELADA, ventaIdExcluir);
        }

        int unidadesComprometidas = comprometido != null ? comprometido.intValue() : 0;
        int stockTotal = producto.getStock() != null ? producto.getStock() : 0;
        int stockDisponible = stockTotal - unidadesComprometidas;

        if (cantidadSolicitada > stockDisponible) {
            throw new BusinessException(
                    "Regla de Negocio (Service): stock insuficiente para el producto " + producto.getCodigo() +
                    ". Solicitado: " + cantidadSolicitada + " unidad(es), disponible: " + stockDisponible +
                    " unidad(es) (stock total: " + stockTotal + ", comprometido en ventas activas: " +
                    unidadesComprometidas + ").");
        }
    }

    @Override
    @Transactional
    public VentaDetalleResponseDTO crear(VentaDetalleRequestDTO dto) {
        Comprador comprador = compradorRepository.findById(dto.getCompradorId())
                .orElseThrow(() -> new ResourceNotFoundException("Comprador no encontrado con ID: " + dto.getCompradorId()));

        Vendedor vendedor = vendedorRepository.findById(dto.getVendedorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado con ID: " + dto.getVendedorId()));

        Producto producto = productoRepository.findById(dto.getProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + dto.getProductoId()));

        // Ejecución de la ÚNICA regla de negocio en Service
        validarStockDisponible(producto, dto.getCantidad(), null);

        VentaDetalles venta = VentaDetalles.builder()
                .comprador(comprador)
                .vendedor(vendedor)
                .producto(producto)
                .cantidad(dto.getCantidad())
                .precioUnitario(producto.getPrecioUnitario())
                .descuentoPorcentaje(dto.getDescuentoPorcentaje())
                .medioPago(dto.getMedioPago())
                .cuotas(dto.getCuotas())
                .estado(EstadoVenta.PENDIENTE)
                .fechaVenta(LocalDateTime.now())
                .observaciones(dto.getObservaciones())
                .build();

        VentaDetalles guardada = ventaDetalleRepository.save(venta);
        return VentaDetalleResponseDTO.fromEntity(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaDetalleResponseDTO> obtenerTodas() {
        return ventaDetalleRepository.findAll().stream()
                .map(VentaDetalleResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public VentaDetalleResponseDTO obtenerPorId(Long id) {
        VentaDetalles venta = ventaDetalleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con ID: " + id));
        return VentaDetalleResponseDTO.fromEntity(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaDetalleResponseDTO> obtenerPorComprador(Long compradorId) {
        if (!compradorRepository.existsById(compradorId)) {
            throw new ResourceNotFoundException("Comprador no encontrado con ID: " + compradorId);
        }
        return ventaDetalleRepository.findByCompradorId(compradorId).stream()
                .map(VentaDetalleResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaDetalleResponseDTO> obtenerPorVendedor(Long vendedorId) {
        if (!vendedorRepository.existsById(vendedorId)) {
            throw new ResourceNotFoundException("Vendedor no encontrado con ID: " + vendedorId);
        }
        return ventaDetalleRepository.findByVendedorId(vendedorId).stream()
                .map(VentaDetalleResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaDetalleResponseDTO> obtenerPorProducto(Long productoId) {
        if (!productoRepository.existsById(productoId)) {
            throw new ResourceNotFoundException("Producto no encontrado con ID: " + productoId);
        }
        return ventaDetalleRepository.findByProductoId(productoId).stream()
                .map(VentaDetalleResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaDetalleResponseDTO> obtenerPorEstado(EstadoVenta estado) {
        return ventaDetalleRepository.findByEstado(estado).stream()
                .map(VentaDetalleResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public VentaDetalleResponseDTO actualizar(Long id, VentaDetalleRequestDTO dto) {
        VentaDetalles venta = ventaDetalleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con ID: " + id));

        Comprador comprador = compradorRepository.findById(dto.getCompradorId())
                .orElseThrow(() -> new ResourceNotFoundException("Comprador no encontrado con ID: " + dto.getCompradorId()));

        Vendedor vendedor = vendedorRepository.findById(dto.getVendedorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado con ID: " + dto.getVendedorId()));

        Producto producto = productoRepository.findById(dto.getProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + dto.getProductoId()));

        // Ejecución de la regla de negocio de Service, excluyendo la venta actual
        validarStockDisponible(producto, dto.getCantidad(), id);

        venta.setComprador(comprador);
        venta.setVendedor(vendedor);
        venta.setProducto(producto);
        venta.setCantidad(dto.getCantidad());
        venta.setPrecioUnitario(producto.getPrecioUnitario());
        venta.setDescuentoPorcentaje(dto.getDescuentoPorcentaje());
        venta.setMedioPago(dto.getMedioPago());
        venta.setCuotas(dto.getCuotas());
        venta.setObservaciones(dto.getObservaciones());

        VentaDetalles actualizada = ventaDetalleRepository.save(venta);
        return VentaDetalleResponseDTO.fromEntity(actualizada);
    }

    @Override
    @Transactional
    public VentaDetalleResponseDTO cancelar(Long id, CancelarVentaRequestDTO dto) {
        VentaDetalles venta = ventaDetalleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con ID: " + id));

        // Dispara la regla de dominio encapsulada en la entidad VentaDetalles
        venta.cancelar(dto.getMotivo());

        VentaDetalles actualizada = ventaDetalleRepository.save(venta);
        return VentaDetalleResponseDTO.fromEntity(actualizada);
    }

    @Override
    @Transactional
    public VentaDetalleResponseDTO pagar(Long id) {
        VentaDetalles venta = ventaDetalleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con ID: " + id));

        // Dispara la regla de dominio de transición de estado
        venta.marcarPagada();

        VentaDetalles actualizada = ventaDetalleRepository.save(venta);
        return VentaDetalleResponseDTO.fromEntity(actualizada);
    }

    @Override
    @Transactional
    public VentaDetalleResponseDTO entregar(Long id) {
        VentaDetalles venta = ventaDetalleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con ID: " + id));

        // Dispara la regla de dominio de transición de estado
        venta.marcarEntregada();

        VentaDetalles actualizada = ventaDetalleRepository.save(venta);
        return VentaDetalleResponseDTO.fromEntity(actualizada);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        VentaDetalles venta = ventaDetalleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con ID: " + id));
        ventaDetalleRepository.delete(venta);
    }
}
