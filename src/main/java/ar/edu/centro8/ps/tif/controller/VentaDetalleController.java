package ar.edu.centro8.ps.tif.controller;

import ar.edu.centro8.ps.tif.dto.request.CancelarVentaRequestDTO;
import ar.edu.centro8.ps.tif.dto.request.VentaDetalleRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.VentaDetalleResponseDTO;
import ar.edu.centro8.ps.tif.model.enums.EstadoVenta;
import ar.edu.centro8.ps.tif.service.intf.IVentaDetalleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@CrossOrigin(origins = "*")
public class VentaDetalleController {

    @Autowired
    private IVentaDetalleService ventaDetalleService;

    // Administradores y vendedores pueden registrar ventas
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<VentaDetalleResponseDTO> crear(@Valid @RequestBody VentaDetalleRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaDetalleService.crear(dto));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR', 'COMPRADOR')")
    public ResponseEntity<List<VentaDetalleResponseDTO>> obtenerTodas() {
        return ResponseEntity.ok(ventaDetalleService.obtenerTodas());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR', 'COMPRADOR')")
    public ResponseEntity<VentaDetalleResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ventaDetalleService.obtenerPorId(id));
    }

    @GetMapping("/comprador/{compradorId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR', 'COMPRADOR')")
    public ResponseEntity<List<VentaDetalleResponseDTO>> obtenerPorComprador(@PathVariable Long compradorId) {
        return ResponseEntity.ok(ventaDetalleService.obtenerPorComprador(compradorId));
    }

    @GetMapping("/vendedor/{vendedorId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<List<VentaDetalleResponseDTO>> obtenerPorVendedor(@PathVariable Long vendedorId) {
        return ResponseEntity.ok(ventaDetalleService.obtenerPorVendedor(vendedorId));
    }

    @GetMapping("/producto/{productoId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR', 'COMPRADOR')")
    public ResponseEntity<List<VentaDetalleResponseDTO>> obtenerPorProducto(@PathVariable Long productoId) {
        return ResponseEntity.ok(ventaDetalleService.obtenerPorProducto(productoId));
    }

    @GetMapping("/estado/{estado}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR', 'COMPRADOR')")
    public ResponseEntity<List<VentaDetalleResponseDTO>> obtenerPorEstado(@PathVariable EstadoVenta estado) {
        return ResponseEntity.ok(ventaDetalleService.obtenerPorEstado(estado));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<VentaDetalleResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody VentaDetalleRequestDTO dto) {
        return ResponseEntity.ok(ventaDetalleService.actualizar(id, dto));
    }

    @PutMapping("/{id}/pagar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<VentaDetalleResponseDTO> pagar(@PathVariable Long id) {
        return ResponseEntity.ok(ventaDetalleService.pagar(id));
    }

    @PutMapping("/{id}/entregar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<VentaDetalleResponseDTO> entregar(@PathVariable Long id) {
        return ResponseEntity.ok(ventaDetalleService.entregar(id));
    }

    @PutMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<VentaDetalleResponseDTO> cancelar(
            @PathVariable Long id,
            @Valid @RequestBody CancelarVentaRequestDTO dto) {
        return ResponseEntity.ok(ventaDetalleService.cancelar(id, dto));
    }

    // Solo administradores pueden eliminar ventas
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ventaDetalleService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
