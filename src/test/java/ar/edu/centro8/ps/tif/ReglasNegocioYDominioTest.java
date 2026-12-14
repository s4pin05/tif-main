package ar.edu.centro8.ps.tif;

import ar.edu.centro8.ps.tif.dto.request.VentaDetalleRequestDTO;
import ar.edu.centro8.ps.tif.dto.response.VentaDetalleResponseDTO;
import ar.edu.centro8.ps.tif.exception.BusinessException;
import ar.edu.centro8.ps.tif.exception.DomainException;
import ar.edu.centro8.ps.tif.model.Comprador;
import ar.edu.centro8.ps.tif.model.Producto;
import ar.edu.centro8.ps.tif.model.Vendedor;
import ar.edu.centro8.ps.tif.model.VentaDetalles;
import ar.edu.centro8.ps.tif.model.enums.CategoriaComprador;
import ar.edu.centro8.ps.tif.model.enums.EstadoVenta;
import ar.edu.centro8.ps.tif.model.enums.MedioPago;
import ar.edu.centro8.ps.tif.repository.ICompradorRepository;
import ar.edu.centro8.ps.tif.repository.IProductoRepository;
import ar.edu.centro8.ps.tif.repository.IVendedorRepository;
import ar.edu.centro8.ps.tif.repository.IVentaDetalleRepository;
import ar.edu.centro8.ps.tif.service.VentaDetalleService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReglasNegocioYDominioTest {

    private Validator validator;

    @Mock
    private IVentaDetalleRepository ventaDetalleRepository;

    @Mock
    private ICompradorRepository compradorRepository;

    @Mock
    private IVendedorRepository vendedorRepository;

    @Mock
    private IProductoRepository productoRepository;

    @InjectMocks
    private VentaDetalleService ventaDetalleService;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private VentaDetalleRequestDTO requestValido() {
        return VentaDetalleRequestDTO.builder()
                .compradorId(1L)
                .vendedorId(1L)
                .productoId(1L)
                .cantidad(2)
                .descuentoPorcentaje(5.0)
                .medioPago(MedioPago.TARJETA_CREDITO)
                .cuotas(6)
                .observaciones("Venta de prueba")
                .build();
    }

    // =========================================================================
    // 1. REGLA DE NEGOCIO EN EL REQUEST DTO
    // =========================================================================
    @Test
    @DisplayName("1.1 RequestDTO: acepta tarjeta de crédito con 6 cuotas")
    void testReglaNegocioRequestDTO_CreditoSeisCuotasValido() {
        Set<ConstraintViolation<VentaDetalleRequestDTO>> violations = validator.validate(requestValido());
        assertTrue(violations.isEmpty(), "La venta con tarjeta de crédito en 6 cuotas debe ser válida");
    }

    @Test
    @DisplayName("1.2 RequestDTO: rechaza efectivo en 3 cuotas")
    void testReglaNegocioRequestDTO_EfectivoConCuotasRechazado() {
        VentaDetalleRequestDTO dto = requestValido();
        dto.setMedioPago(MedioPago.EFECTIVO);
        dto.setCuotas(3);

        Set<ConstraintViolation<VentaDetalleRequestDTO>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "El efectivo solo admite 1 cuota");
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Regla de Negocio en RequestDTO")));
    }

    @Test
    @DisplayName("1.3 RequestDTO: rechaza tarjeta de crédito con 13 cuotas")
    void testReglaNegocioRequestDTO_CreditoTreceCuotasRechazado() {
        VentaDetalleRequestDTO dto = requestValido();
        dto.setCuotas(13);

        Set<ConstraintViolation<VentaDetalleRequestDTO>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "La tarjeta de crédito admite como máximo 12 cuotas");
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Regla de Negocio en RequestDTO")));
    }

    // =========================================================================
    // 2. REGLA DE NEGOCIO EN EL RESPONSE DTO
    // =========================================================================
    @Test
    @DisplayName("2.1 ResponseDTO: liquida subtotal, descuento, IVA, total y comisión")
    void testReglaNegocioResponseDTO_LiquidacionEconomica() {
        Vendedor vendedor = Vendedor.builder()
                .id(1L).nombre("Lucía").apellido("Fernández").legajo("VEN-001")
                .comisionPorcentaje(5.0).build();

        Producto producto = Producto.builder()
                .id(1L).codigo("PROD-001").nombre("Producto de prueba")
                .precioUnitario(1000.0).stock(10).build();

        Comprador comprador = Comprador.builder()
                .id(1L).nombre("Sofía").apellido("Pérez").dni("35111222")
                .categoria(CategoriaComprador.MINORISTA).build();

        VentaDetalles venta = VentaDetalles.builder()
                .id(1L).comprador(comprador).vendedor(vendedor).producto(producto)
                .cantidad(3).precioUnitario(1000.0).descuentoPorcentaje(10.0)
                .medioPago(MedioPago.TARJETA_CREDITO).cuotas(6)
                .estado(EstadoVenta.PENDIENTE).fechaVenta(LocalDateTime.now())
                .build();

        VentaDetalleResponseDTO response = VentaDetalleResponseDTO.fromEntity(venta);

        assertEquals(3000.0, response.getSubtotalBruto(), 0.001);
        assertEquals(300.0, response.getDescuentoImporte(), 0.001);
        assertEquals(2700.0, response.getSubtotalNeto(), 0.001);
        assertEquals(567.0, response.getIva(), 0.001);
        assertEquals(3267.0, response.getTotal(), 0.001);
        assertEquals(135.0, response.getComisionVendedor(), 0.001);
        assertEquals(544.5, response.getImporteCuota(), 0.001);
        assertEquals("VENTA MENOR", response.getCategoriaVenta());
        assertTrue(response.getAlertaComercial().contains("parámetros comerciales"));
    }

    @Test
    @DisplayName("2.2 ResponseDTO: clasifica venta mayor y alerta por descuento superior al 20%")
    void testReglaNegocioResponseDTO_AlertaDescuentoExcesivo() {
        Vendedor vendedor = Vendedor.builder().id(2L).comisionPorcentaje(10.0).build();
        Producto producto = Producto.builder().id(2L).codigo("PROD-002").precioUnitario(500000.0).build();
        Comprador comprador = Comprador.builder().id(2L).nombre("Diego").apellido("Álvarez").build();

        VentaDetalles venta = VentaDetalles.builder()
                .id(2L).comprador(comprador).vendedor(vendedor).producto(producto)
                .cantidad(2).precioUnitario(500000.0).descuentoPorcentaje(25.0)
                .medioPago(MedioPago.TRANSFERENCIA).cuotas(1)
                .estado(EstadoVenta.PENDIENTE).fechaVenta(LocalDateTime.now())
                .build();

        VentaDetalleResponseDTO response = VentaDetalleResponseDTO.fromEntity(venta);

        assertEquals(1000000.0, response.getSubtotalBruto(), 0.001);
        assertEquals(250000.0, response.getDescuentoImporte(), 0.001);
        assertEquals(750000.0, response.getSubtotalNeto(), 0.001);
        assertEquals(157500.0, response.getIva(), 0.001);
        assertEquals(907500.0, response.getTotal(), 0.001);
        assertEquals(75000.0, response.getComisionVendedor(), 0.001);
        assertEquals("VENTA MAYOR", response.getCategoriaVenta());
        assertTrue(response.getAlertaComercial().contains("supera el límite recomendado"));
    }

    // =========================================================================
    // 3. REGLA DE DOMINIO EN LA ENTIDAD DEL MODELO
    // =========================================================================
    @Test
    @DisplayName("3.1 Dominio: cancela correctamente una venta PENDIENTE")
    void testReglaDominioModelo_CancelarVentaPendiente() {
        VentaDetalles venta = VentaDetalles.builder().id(1L).estado(EstadoVenta.PENDIENTE).build();

        venta.cancelar("El comprador desistió de la compra");

        assertEquals(EstadoVenta.CANCELADA, venta.getEstado());
        assertEquals("El comprador desistió de la compra", venta.getMotivoCancelacion());
    }

    @Test
    @DisplayName("3.2 Dominio: rechaza cancelar una venta ya CANCELADA")
    void testReglaDominioModelo_CancelarVentaYaCancelada() {
        VentaDetalles venta = VentaDetalles.builder()
                .id(1L).estado(EstadoVenta.CANCELADA).motivoCancelacion("Cancelación previa").build();

        DomainException ex = assertThrows(DomainException.class,
                () -> venta.cancelar("Otro motivo distinto"));
        assertTrue(ex.getMessage().contains("ya se encuentra en estado CANCELADA"));
    }

    @Test
    @DisplayName("3.3 Dominio: rechaza cancelar una venta ENTREGADA")
    void testReglaDominioModelo_CancelarVentaEntregada() {
        VentaDetalles venta = VentaDetalles.builder().id(1L).estado(EstadoVenta.ENTREGADA).build();

        DomainException ex = assertThrows(DomainException.class,
                () -> venta.cancelar("Cancelación tardía"));
        assertTrue(ex.getMessage().contains("ya fue ENTREGADA"));
    }

    @Test
    @DisplayName("3.4 Dominio: exige motivo al cancelar")
    void testReglaDominioModelo_CancelarSinMotivo() {
        VentaDetalles venta = VentaDetalles.builder().id(1L).estado(EstadoVenta.PENDIENTE).build();

        DomainException ex = assertThrows(DomainException.class, () -> venta.cancelar("   "));
        assertTrue(ex.getMessage().contains("motivo"));
    }

    @Test
    @DisplayName("3.5 Dominio: solo se entrega una venta PAGADA")
    void testReglaDominioModelo_EntregarRequierePago() {
        VentaDetalles venta = VentaDetalles.builder().id(1L).estado(EstadoVenta.PENDIENTE).build();

        DomainException ex = assertThrows(DomainException.class, venta::marcarEntregada);
        assertTrue(ex.getMessage().contains("debe estar PAGADA"));

        venta.marcarPagada();
        venta.marcarEntregada();
        assertEquals(EstadoVenta.ENTREGADA, venta.getEstado());
    }

    // =========================================================================
    // 4. ÚNICA REGLA DE NEGOCIO EN LA CAPA SERVICE
    // =========================================================================
    @Test
    @DisplayName("4.1 Service: rechaza la venta si la cantidad supera el stock disponible")
    void testReglaNegocioService_StockInsuficiente() {
        Comprador comprador = Comprador.builder().id(1L).nombre("Sofía").apellido("Pérez").build();
        Vendedor vendedor = Vendedor.builder().id(1L).nombre("Lucía").apellido("Fernández")
                .comisionPorcentaje(5.0).build();
        // Stock total 5, comprometido en ventas activas 2 => disponible 3
        Producto producto = Producto.builder().id(1L).codigo("PROD-001")
                .precioUnitario(1000.0).stock(5).build();

        when(compradorRepository.findById(1L)).thenReturn(Optional.of(comprador));
        when(vendedorRepository.findById(1L)).thenReturn(Optional.of(vendedor));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(ventaDetalleRepository.sumarCantidadComprometida(eq(1L), eq(EstadoVenta.CANCELADA)))
                .thenReturn(2L);

        VentaDetalleRequestDTO dto = requestValido();
        dto.setCantidad(4); // 4 > 3 disponibles

        BusinessException ex = assertThrows(BusinessException.class, () -> ventaDetalleService.crear(dto));
        assertTrue(ex.getMessage().contains("Regla de Negocio (Service): stock insuficiente"));
        assertTrue(ex.getMessage().contains("disponible: 3"));
    }

    @Test
    @DisplayName("4.2 Service: registra la venta cuando hay stock suficiente")
    void testReglaNegocioService_StockSuficienteRegistraVenta() {
        Comprador comprador = Comprador.builder().id(1L).nombre("Sofía").apellido("Pérez").build();
        Vendedor vendedor = Vendedor.builder().id(1L).nombre("Lucía").apellido("Fernández")
                .comisionPorcentaje(5.0).build();
        Producto producto = Producto.builder().id(1L).codigo("PROD-001")
                .precioUnitario(1000.0).stock(10).build();

        when(compradorRepository.findById(1L)).thenReturn(Optional.of(comprador));
        when(vendedorRepository.findById(1L)).thenReturn(Optional.of(vendedor));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(ventaDetalleRepository.sumarCantidadComprometida(eq(1L), eq(EstadoVenta.CANCELADA)))
                .thenReturn(0L);
        when(ventaDetalleRepository.save(any(VentaDetalles.class))).thenAnswer(invocation -> {
            VentaDetalles venta = invocation.getArgument(0);
            venta.setId(99L);
            return venta;
        });

        VentaDetalleResponseDTO response = ventaDetalleService.crear(requestValido());

        assertNotNull(response);
        assertEquals(99L, response.getId());
        assertEquals(EstadoVenta.PENDIENTE, response.getEstado());
        assertEquals(2, response.getCantidad());
        assertEquals(1000.0, response.getPrecioUnitario(), 0.001);
    }
}
