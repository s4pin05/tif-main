package ar.edu.centro8.ps.tif.controller;

import ar.edu.centro8.ps.tif.dto.request.CompradorRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.CompradorResponseDTO;
import ar.edu.centro8.ps.tif.model.enums.CategoriaComprador;
import ar.edu.centro8.ps.tif.service.intf.ICompradorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compradores")
@CrossOrigin(origins = "*")
public class CompradorController {

    @Autowired
    private ICompradorService compradorService;

    // Solo administradores pueden crear, modificar y eliminar compradores
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<CompradorResponseDTO> crear(@Valid @RequestBody CompradorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(compradorService.crear(dto));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<List<CompradorResponseDTO>> obtenerTodos() {
        return ResponseEntity.ok(compradorService.obtenerTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<CompradorResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(compradorService.obtenerPorId(id));
    }

    @GetMapping("/dni/{dni}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<CompradorResponseDTO> obtenerPorDni(@PathVariable String dni) {
        return ResponseEntity.ok(compradorService.obtenerPorDni(dni));
    }

    @GetMapping("/categoria/{categoria}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<List<CompradorResponseDTO>> obtenerPorCategoria(@PathVariable CategoriaComprador categoria) {
        return ResponseEntity.ok(compradorService.obtenerPorCategoria(categoria));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<CompradorResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CompradorRequestDTO dto) {
        return ResponseEntity.ok(compradorService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        compradorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
