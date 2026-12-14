package ar.edu.centro8.ps.tif.service;

import ar.edu.centro8.ps.tif.dto.request.CompradorRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.CompradorResponseDTO;
import ar.edu.centro8.ps.tif.exception.ResourceNotFoundException;
import ar.edu.centro8.ps.tif.model.Comprador;
import ar.edu.centro8.ps.tif.model.enums.CategoriaComprador;
import ar.edu.centro8.ps.tif.repository.ICompradorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ar.edu.centro8.ps.tif.service.intf.ICompradorService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompradorService implements ICompradorService {

    private final ICompradorRepository compradorRepository;

    @Override
    @Transactional
    public CompradorResponseDTO crear(CompradorRequestDTO dto) {
        if (compradorRepository.existsByDni(dto.getDni())) {
            throw new IllegalArgumentException("Ya existe un comprador registrado con el DNI: " + dto.getDni());
        }

        Comprador comprador = Comprador.builder()
                .nombre(dto.getNombre())
                .apellido(dto.getApellido())
                .dni(dto.getDni())
                .email(dto.getEmail())
                .telefono(dto.getTelefono())
                .direccion(dto.getDireccion())
                .categoria(dto.getCategoria() != null ? dto.getCategoria() : CategoriaComprador.MINORISTA)
                .fechaAlta(dto.getFechaAlta() != null ? dto.getFechaAlta() : LocalDate.now())
                .build();

        Comprador guardado = compradorRepository.save(comprador);
        return CompradorResponseDTO.fromEntity(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompradorResponseDTO> obtenerTodos() {
        return compradorRepository.findAll().stream()
                .map(CompradorResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CompradorResponseDTO obtenerPorId(Long id) {
        Comprador comprador = compradorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comprador no encontrado con ID: " + id));
        return CompradorResponseDTO.fromEntity(comprador);
    }

    @Override
    @Transactional(readOnly = true)
    public CompradorResponseDTO obtenerPorDni(String dni) {
        Comprador comprador = compradorRepository.findByDni(dni)
                .orElseThrow(() -> new ResourceNotFoundException("Comprador no encontrado con DNI: " + dni));
        return CompradorResponseDTO.fromEntity(comprador);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompradorResponseDTO> obtenerPorCategoria(CategoriaComprador categoria) {
        return compradorRepository.findByCategoria(categoria).stream()
                .map(CompradorResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CompradorResponseDTO actualizar(Long id, CompradorRequestDTO dto) {
        Comprador comprador = compradorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comprador no encontrado con ID: " + id));

        if (compradorRepository.existsByDniAndIdNot(dto.getDni(), id)) {
            throw new IllegalArgumentException("Ya existe otro comprador registrado con el DNI: " + dto.getDni());
        }

        comprador.setNombre(dto.getNombre());
        comprador.setApellido(dto.getApellido());
        comprador.setDni(dto.getDni());
        comprador.setEmail(dto.getEmail());
        comprador.setTelefono(dto.getTelefono());
        comprador.setDireccion(dto.getDireccion());
        if (dto.getCategoria() != null) {
            comprador.setCategoria(dto.getCategoria());
        }
        if (dto.getFechaAlta() != null) {
            comprador.setFechaAlta(dto.getFechaAlta());
        }

        Comprador actualizado = compradorRepository.save(comprador);
        return CompradorResponseDTO.fromEntity(actualizado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Comprador comprador = compradorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comprador no encontrado con ID: " + id));
        compradorRepository.delete(comprador);
    }
}
