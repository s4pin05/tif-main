package ar.edu.centro8.ps.tif.service;

import ar.edu.centro8.ps.tif.dto.request.VendedorRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.VendedorResponseDTO;
import ar.edu.centro8.ps.tif.exception.ResourceNotFoundException;
import ar.edu.centro8.ps.tif.model.Vendedor;
import ar.edu.centro8.ps.tif.repository.IVendedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ar.edu.centro8.ps.tif.service.intf.IVendedorService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VendedorService implements IVendedorService {

    private final IVendedorRepository vendedorRepository;

    @Override
    @Transactional
    public VendedorResponseDTO crear(VendedorRequestDTO dto) {
        if (vendedorRepository.existsByDni(dto.getDni())) {
            throw new IllegalArgumentException("Ya existe un vendedor registrado con el DNI: " + dto.getDni());
        }
        if (vendedorRepository.existsByLegajo(dto.getLegajo())) {
            throw new IllegalArgumentException("Ya existe un vendedor registrado con el legajo: " + dto.getLegajo());
        }

        Vendedor vendedor = Vendedor.builder()
                .nombre(dto.getNombre())
                .apellido(dto.getApellido())
                .dni(dto.getDni())
                .legajo(dto.getLegajo())
                .email(dto.getEmail())
                .telefono(dto.getTelefono())
                .comisionPorcentaje(dto.getComisionPorcentaje() != null ? dto.getComisionPorcentaje() : 5.0)
                .activo(dto.getActivo() != null ? dto.getActivo() : true)
                .build();

        Vendedor guardado = vendedorRepository.save(vendedor);
        return VendedorResponseDTO.fromEntity(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VendedorResponseDTO> obtenerTodos() {
        return vendedorRepository.findAll().stream()
                .map(VendedorResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public VendedorResponseDTO obtenerPorId(Long id) {
        Vendedor vendedor = vendedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado con ID: " + id));
        return VendedorResponseDTO.fromEntity(vendedor);
    }

    @Override
    @Transactional(readOnly = true)
    public VendedorResponseDTO obtenerPorLegajo(String legajo) {
        Vendedor vendedor = vendedorRepository.findByLegajo(legajo)
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado con legajo: " + legajo));
        return VendedorResponseDTO.fromEntity(vendedor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VendedorResponseDTO> obtenerActivos() {
        return vendedorRepository.findByActivoTrue().stream()
                .map(VendedorResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public VendedorResponseDTO actualizar(Long id, VendedorRequestDTO dto) {
        Vendedor vendedor = vendedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado con ID: " + id));

        if (vendedorRepository.existsByDniAndIdNot(dto.getDni(), id)) {
            throw new IllegalArgumentException("Ya existe otro vendedor registrado con el DNI: " + dto.getDni());
        }
        if (vendedorRepository.existsByLegajoAndIdNot(dto.getLegajo(), id)) {
            throw new IllegalArgumentException("Ya existe otro vendedor registrado con el legajo: " + dto.getLegajo());
        }

        vendedor.setNombre(dto.getNombre());
        vendedor.setApellido(dto.getApellido());
        vendedor.setDni(dto.getDni());
        vendedor.setLegajo(dto.getLegajo());
        vendedor.setEmail(dto.getEmail());
        vendedor.setTelefono(dto.getTelefono());
        if (dto.getComisionPorcentaje() != null) {
            vendedor.setComisionPorcentaje(dto.getComisionPorcentaje());
        }
        if (dto.getActivo() != null) {
            vendedor.setActivo(dto.getActivo());
        }

        Vendedor actualizado = vendedorRepository.save(vendedor);
        return VendedorResponseDTO.fromEntity(actualizado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Vendedor vendedor = vendedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado con ID: " + id));
        vendedorRepository.delete(vendedor);
    }
}
