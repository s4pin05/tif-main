package ar.edu.centro8.ps.tif;

import ar.edu.centro8.ps.tif.model.Comprador;
import ar.edu.centro8.ps.tif.model.Permission;
import ar.edu.centro8.ps.tif.model.Producto;
import ar.edu.centro8.ps.tif.model.Role;
import ar.edu.centro8.ps.tif.model.UserSec;
import ar.edu.centro8.ps.tif.model.Vendedor;
import ar.edu.centro8.ps.tif.model.VentaDetalles;
import ar.edu.centro8.ps.tif.model.enums.CategoriaComprador;
import ar.edu.centro8.ps.tif.model.enums.EstadoVenta;
import ar.edu.centro8.ps.tif.model.enums.MedioPago;
import ar.edu.centro8.ps.tif.repository.ICompradorRepository;
import ar.edu.centro8.ps.tif.repository.IPermissionRepository;
import ar.edu.centro8.ps.tif.repository.IProductoRepository;
import ar.edu.centro8.ps.tif.repository.IRoleRepository;
import ar.edu.centro8.ps.tif.repository.IUserRepository;
import ar.edu.centro8.ps.tif.repository.IVendedorRepository;
import ar.edu.centro8.ps.tif.repository.IVentaDetalleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@SpringBootApplication
public class TifApplication {

    private static final Logger log = LoggerFactory.getLogger(TifApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(TifApplication.class, args);
    }

    /**
     * Precarga idempotente del esquema de seguridad (usuarios, roles y permisos)
     * y de los datos de demostración del dominio comercial.
     */
    @Bean
    public CommandLineRunner initData(
            IUserRepository userRepository,
            IRoleRepository roleRepository,
            IPermissionRepository permissionRepository,
            IVendedorRepository vendedorRepository,
            ICompradorRepository compradorRepository,
            IProductoRepository productoRepository,
            IVentaDetalleRepository ventaDetalleRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            // -----------------------------------------------------------------
            // 1. Permisos
            // -----------------------------------------------------------------
            Permission pRead = permissionRepository.findByPermissionName("READ")
                    .orElseGet(() -> permissionRepository.save(
                            Permission.builder().permissionName("READ").build()));
            Permission pCreate = permissionRepository.findByPermissionName("CREATE")
                    .orElseGet(() -> permissionRepository.save(
                            Permission.builder().permissionName("CREATE").build()));
            Permission pUpdate = permissionRepository.findByPermissionName("UPDATE")
                    .orElseGet(() -> permissionRepository.save(
                            Permission.builder().permissionName("UPDATE").build()));
            Permission pDelete = permissionRepository.findByPermissionName("DELETE")
                    .orElseGet(() -> permissionRepository.save(
                            Permission.builder().permissionName("DELETE").build()));

            // -----------------------------------------------------------------
            // 2. Roles
            // -----------------------------------------------------------------
            Role roleAdmin = roleRepository.findByRole("ADMINISTRADOR")
                    .orElseGet(() -> roleRepository.save(Role.builder()
                            .role("ADMINISTRADOR")
                            .permissionsList(new HashSet<>(Set.of(pRead, pCreate, pUpdate, pDelete)))
                            .build()));

            Role roleVendedor = roleRepository.findByRole("VENDEDOR")
                    .orElseGet(() -> roleRepository.save(Role.builder()
                            .role("VENDEDOR")
                            .permissionsList(new HashSet<>(Set.of(pRead, pCreate, pUpdate)))
                            .build()));

            Role roleComprador = roleRepository.findByRole("COMPRADOR")
                    .orElseGet(() -> roleRepository.save(Role.builder()
                            .role("COMPRADOR")
                            .permissionsList(new HashSet<>(Set.of(pRead)))
                            .build()));

            // -----------------------------------------------------------------
            // 3. Usuarios
            // -----------------------------------------------------------------
            if (userRepository.findUserEntityByUsername("admin").isEmpty()) {
                userRepository.save(UserSec.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("1234"))
                        .enabled(true).accountNotExpired(true).accountNotLocked(true).credentialNotExpired(true)
                        .rolesList(Set.of(roleAdmin))
                        .build());
            }
            if (userRepository.findUserEntityByUsername("vendedor.lucia").isEmpty()) {
                userRepository.save(UserSec.builder()
                        .username("vendedor.lucia")
                        .password(passwordEncoder.encode("1234"))
                        .enabled(true).accountNotExpired(true).accountNotLocked(true).credentialNotExpired(true)
                        .rolesList(Set.of(roleVendedor))
                        .build());
            }
            if (userRepository.findUserEntityByUsername("comprador.sofia").isEmpty()) {
                userRepository.save(UserSec.builder()
                        .username("comprador.sofia")
                        .password(passwordEncoder.encode("1234"))
                        .enabled(true).accountNotExpired(true).accountNotLocked(true).credentialNotExpired(true)
                        .rolesList(Set.of(roleComprador))
                        .build());
            }

            // -----------------------------------------------------------------
            // 4. Datos de demostración del dominio (sólo si la base está vacía)
            // -----------------------------------------------------------------
            if (vendedorRepository.count() > 0) {
                log.info("initData: la base de datos ya contiene registros. Se omite la precarga del dominio.");
                return;
            }

            log.info("initData: base de datos vacía detectada. Iniciando precarga de datos de demostración...");

            // Vendedores
            Vendedor v1 = vendedorRepository.save(Vendedor.builder()
                    .nombre("Lucía").apellido("Fernández").dni("30111222").legajo("VEN-001")
                    .email("lucia.fernandez@ventas.com").telefono("1144556677")
                    .comisionPorcentaje(5.0).activo(true).build());

            Vendedor v2 = vendedorRepository.save(Vendedor.builder()
                    .nombre("Marcos").apellido("Ríos").dni("28999888").legajo("VEN-002")
                    .email("marcos.rios@ventas.com").telefono("1155667788")
                    .comisionPorcentaje(7.5).activo(true).build());

            Vendedor v3 = vendedorRepository.save(Vendedor.builder()
                    .nombre("Carla").apellido("Domínguez").dni("33444555").legajo("VEN-003")
                    .email("carla.dominguez@ventas.com").telefono("1166778899")
                    .comisionPorcentaje(4.0).activo(false).build());

            // Vendedor sin ventas asociadas: permite probar el DELETE sin conflicto de FK.
            vendedorRepository.save(Vendedor.builder()
                    .nombre("Javier").apellido("Sosa").dni("25555666").legajo("VEN-004")
                    .email("javier.sosa@ventas.com").telefono("1133221100")
                    .comisionPorcentaje(3.5).activo(true).build());

            // Compradores
            Comprador c1 = compradorRepository.save(Comprador.builder()
                    .nombre("Sofía").apellido("Pérez").dni("35111222")
                    .email("sofia.perez@gmail.com").telefono("1144332211")
                    .direccion("Av. Rivadavia 1234, CABA").categoria(CategoriaComprador.MINORISTA)
                    .fechaAlta(LocalDate.now().minusMonths(8)).build());

            Comprador c2 = compradorRepository.save(Comprador.builder()
                    .nombre("Diego").apellido("Álvarez").dni("27888999")
                    .email("diego.alvarez@empresa.com").telefono("1155443322")
                    .direccion("San Martín 456, Rosario").categoria(CategoriaComprador.MAYORISTA)
                    .fechaAlta(LocalDate.now().minusMonths(20)).build());

            Comprador c3 = compradorRepository.save(Comprador.builder()
                    .nombre("Valentina").apellido("Gómez").dni("41000111")
                    .email("valentina.gomez@gmail.com").telefono("1177889900")
                    .direccion("Belgrano 789, Córdoba").categoria(CategoriaComprador.MINORISTA)
                    .fechaAlta(LocalDate.now().minusDays(15)).build());

            // Comprador sin ventas asociadas: permite probar el DELETE sin conflicto de FK.
            compradorRepository.save(Comprador.builder()
                    .nombre("Nicolás").apellido("Herrera").dni("44555666")
                    .email("nicolas.herrera@gmail.com").telefono("1122334455")
                    .direccion("Alsina 987, Mendoza").categoria(CategoriaComprador.MINORISTA)
                    .fechaAlta(LocalDate.now().minusDays(2)).build());

            // Productos
            Producto p1 = productoRepository.save(Producto.builder()
                    .codigo("PROD-001").nombre("Notebook Lenovo ThinkPad E14")
                    .descripcion("Intel Core i5, 16 GB RAM, SSD 512 GB")
                    .categoria("Informática").precioUnitario(1250000.0).stock(15).activo(true).build());

            Producto p2 = productoRepository.save(Producto.builder()
                    .codigo("PROD-002").nombre("Monitor Samsung 24\"")
                    .descripcion("Full HD, 75 Hz, panel IPS")
                    .categoria("Informática").precioUnitario(280000.0).stock(30).activo(true).build());

            Producto p3 = productoRepository.save(Producto.builder()
                    .codigo("PROD-003").nombre("Teclado Mecánico Redragon Kumara")
                    .descripcion("Switch red, retroiluminado, layout español")
                    .categoria("Periféricos").precioUnitario(85000.0).stock(50).activo(true).build());

            Producto p4 = productoRepository.save(Producto.builder()
                    .codigo("PROD-004").nombre("Mouse Logitech MX Master 3")
                    .descripcion("Inalámbrico, sensor 4000 DPI, USB-C")
                    .categoria("Periféricos").precioUnitario(120000.0).stock(25).activo(true).build());

            Producto p5 = productoRepository.save(Producto.builder()
                    .codigo("PROD-005").nombre("Auriculares Sony WH-1000XM5")
                    .descripcion("Cancelación de ruido, Bluetooth 5.2")
                    .categoria("Audio").precioUnitario(450000.0).stock(10).activo(true).build());

            // Producto sin ventas asociadas: permite probar el DELETE sin conflicto de FK.
            productoRepository.save(Producto.builder()
                    .codigo("PROD-006").nombre("Webcam Logitech C920")
                    .descripcion("Full HD 1080p con micrófono estéreo")
                    .categoria("Periféricos").precioUnitario(95000.0).stock(20).activo(true).build());

            // Ventas (en distintos estados para probar todas las transiciones)
            ventaDetalleRepository.save(VentaDetalles.builder()
                    .comprador(c1).vendedor(v1).producto(p2)
                    .cantidad(2).precioUnitario(p2.getPrecioUnitario()).descuentoPorcentaje(5.0)
                    .medioPago(MedioPago.TARJETA_CREDITO).cuotas(6)
                    .estado(EstadoVenta.PAGADA).fechaVenta(LocalDateTime.now().minusDays(3))
                    .observaciones("Venta financiada en 6 cuotas sin interés.").build());

            ventaDetalleRepository.save(VentaDetalles.builder()
                    .comprador(c2).vendedor(v2).producto(p1)
                    .cantidad(3).precioUnitario(p1.getPrecioUnitario()).descuentoPorcentaje(10.0)
                    .medioPago(MedioPago.TRANSFERENCIA).cuotas(1)
                    .estado(EstadoVenta.ENTREGADA).fechaVenta(LocalDateTime.now().minusDays(5))
                    .observaciones("Compra mayorista con entrega en depósito.").build());

            ventaDetalleRepository.save(VentaDetalles.builder()
                    .comprador(c3).vendedor(v3).producto(p3)
                    .cantidad(4).precioUnitario(p3.getPrecioUnitario()).descuentoPorcentaje(0.0)
                    .medioPago(MedioPago.EFECTIVO).cuotas(1)
                    .estado(EstadoVenta.PENDIENTE).fechaVenta(LocalDateTime.now().minusDays(1))
                    .observaciones("Pago en efectivo al retirar.").build());

            ventaDetalleRepository.save(VentaDetalles.builder()
                    .comprador(c1).vendedor(v2).producto(p5)
                    .cantidad(1).precioUnitario(p5.getPrecioUnitario()).descuentoPorcentaje(25.0)
                    .medioPago(MedioPago.TARJETA_CREDITO).cuotas(3)
                    .estado(EstadoVenta.PENDIENTE).fechaVenta(LocalDateTime.now())
                    .observaciones("Descuento especial autorizado por gerencia.").build());

            ventaDetalleRepository.save(VentaDetalles.builder()
                    .comprador(c2).vendedor(v1).producto(p4)
                    .cantidad(5).precioUnitario(p4.getPrecioUnitario()).descuentoPorcentaje(0.0)
                    .medioPago(MedioPago.TARJETA_DEBITO).cuotas(1)
                    .estado(EstadoVenta.CANCELADA).fechaVenta(LocalDateTime.now().minusDays(7))
                    .motivoCancelacion("El comprador desistió de la compra por cambio de proveedor.")
                    .observaciones("Venta cancelada antes de la entrega.").build());

            log.info("initData: precarga completada (4 vendedores, 4 compradores, 6 productos, 5 ventas).");
        };
    }
}
