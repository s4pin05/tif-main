package ar.edu.centro8.ps.tif.controller;

import ar.edu.centro8.ps.tif.dto.request.VendedorRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.VendedorResponseDTO;
import ar.edu.centro8.ps.tif.service.intf.IVendedorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendedores")
@CrossOrigin(origins = "*")
public class VendedorController {

    @Autowired
    private IVendedorService vendedorService;

    // Solo administradores pueden crear, modificar y eliminar vendedores
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<VendedorResponseDTO> crear(@Valid @RequestBody VendedorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vendedorService.crear(dto));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<List<VendedorResponseDTO>> obtenerTodos() {
        return ResponseEntity.ok(vendedorService.obtenerTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<VendedorResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vendedorService.obtenerPorId(id));
    }

    @GetMapping("/legajo/{legajo}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<VendedorResponseDTO> obtenerPorLegajo(@PathVariable String legajo) {
        return ResponseEntity.ok(vendedorService.obtenerPorLegajo(legajo));
    }

    @GetMapping("/activos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<List<VendedorResponseDTO>> obtenerActivos() {
        return ResponseEntity.ok(vendedorService.obtenerActivos());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<VendedorResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody VendedorRequestDTO dto) {
        return ResponseEntity.ok(vendedorService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        vendedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
