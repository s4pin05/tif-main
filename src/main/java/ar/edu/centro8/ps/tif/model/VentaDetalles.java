package ar.edu.centro8.ps.tif.model;

import ar.edu.centro8.ps.tif.exception.DomainException;
import ar.edu.centro8.ps.tif.model.enums.EstadoVenta;
import ar.edu.centro8.ps.tif.model.enums.MedioPago;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad que representa la registración de una venta y su detalle comercial.
 * Cada registro vincula un comprador, un vendedor y un producto, guardando una
 * "foto" del precio unitario al momento de la operación.
 */
@Entity
@Table(name = "ventas_detalles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VentaDetalles {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comprador_id", nullable = false)
    private Comprador comprador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendedor_id", nullable = false)
    private Vendedor vendedor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    /**
     * Precio unitario del producto al momento de la venta (precio histórico).
     */
    @Column(name = "precio_unitario", nullable = false)
    private Double precioUnitario;

    @Column(name = "descuento_porcentaje", nullable = false)
    @Builder.Default
    private Double descuentoPorcentaje = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(name = "medio_pago", nullable = false, length = 20)
    private MedioPago medioPago;

    @Column(nullable = false)
    @Builder.Default
    private Integer cuotas = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoVenta estado = EstadoVenta.PENDIENTE;

    @Column(name = "fecha_venta", nullable = false)
    private LocalDateTime fechaVenta;

    @Column(name = "motivo_cancelacion", length = 255)
    private String motivoCancelacion;

    @Column(length = 500)
    private String observaciones;

    @PrePersist
    protected void onCreate() {
        if (this.fechaVenta == null) {
            this.fechaVenta = LocalDateTime.now();
        }
        if (this.estado == null) {
            this.estado = EstadoVenta.PENDIENTE;
        }
        if (this.cuotas == null || this.cuotas < 1) {
            this.cuotas = 1;
        }
        if (this.descuentoPorcentaje == null) {
            this.descuentoPorcentaje = 0.0;
        }
    }

    // =========================================================================
    // REGLA DE DOMINIO EN EL MODELO (ENTIDAD)
    // =========================================================================
    /**
     * REGLA DE DOMINIO:
     * Protege los invariantes del ciclo de vida de la venta.
     * Una venta únicamente puede cancelarse cuando se encuentra PENDIENTE o PAGADA.
     * No puede cancelarse si ya fue ENTREGADA (la mercadería salió del depósito) ni
     * si ya estaba CANCELADA. Además, la cancelación exige un motivo justificado.
     */
    public void cancelar(String motivo) {
        if (this.estado == EstadoVenta.CANCELADA) {
            throw new DomainException("Regla de Dominio: La venta ya se encuentra en estado CANCELADA.");
        }
        if (this.estado == EstadoVenta.ENTREGADA) {
            throw new DomainException("Regla de Dominio: No es posible cancelar una venta que ya fue ENTREGADA.");
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new DomainException("Regla de Dominio: Debe proporcionarse obligatoriamente un motivo para cancelar la venta.");
        }
        this.estado = EstadoVenta.CANCELADA;
        this.motivoCancelacion = motivo.trim();
    }

    /**
     * Registra el pago de la venta. No se puede pagar una venta cancelada
     * ni una venta que ya fue pagada o entregada.
     */
    public void marcarPagada() {
        if (this.estado == EstadoVenta.CANCELADA) {
            throw new DomainException("Regla de Dominio: No se puede registrar el pago de una venta CANCELADA.");
        }
        if (this.estado == EstadoVenta.PAGADA) {
            throw new DomainException("Regla de Dominio: La venta ya se encuentra en estado PAGADA.");
        }
        if (this.estado == EstadoVenta.ENTREGADA) {
            throw new DomainException("Regla de Dominio: La venta ya fue ENTREGADA, no puede volver a estado PAGADA.");
        }
        this.estado = EstadoVenta.PAGADA;
    }

    /**
     * Registra la entrega de la mercadería. Solo puede entregarse una venta
     * previamente PAGADA.
     */
    public void marcarEntregada() {
        if (this.estado == EstadoVenta.CANCELADA) {
            throw new DomainException("Regla de Dominio: No se puede entregar una venta CANCELADA.");
        }
        if (this.estado == EstadoVenta.ENTREGADA) {
            throw new DomainException("Regla de Dominio: La venta ya fue marcada como ENTREGADA.");
        }
        if (this.estado != EstadoVenta.PAGADA) {
            throw new DomainException("Regla de Dominio: La venta debe estar PAGADA antes de registrar su entrega.");
        }
        this.estado = EstadoVenta.ENTREGADA;
    }
}
