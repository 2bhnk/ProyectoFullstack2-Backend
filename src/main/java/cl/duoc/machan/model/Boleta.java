package cl.duoc.machan.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Boleta: registro de una compra realizada por un usuario.
 * Relación: USUARIO (1) ---> (N) BOLETA (1) ---> (N) DETALLE_BOLETA
 */
@Entity
@Table(name = "boletas")
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime fecha;

    /** Subtotal antes de descuentos (CLP). */
    @Min(0)
    @Column(nullable = false)
    private Long subtotal = 0L;

    /** Monto descontado por cupón (CLP). */
    @Min(0)
    @Column(nullable = false)
    private Long descuento = 0L;

    /** Total final pagado (CLP). */
    @Min(0)
    @Column(nullable = false)
    private Long total = 0L;

    /** Código de cupón aplicado (puede ser nulo). */
    private String cupon;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoBoleta estado = EstadoBoleta.PAGADA;

    // ---------- Despacho ----------
    @Column(length = 250)
    private String direccionDespacho;

    @Column(length = 120)
    private String comunaDespacho;

    /** Costo de despacho en CLP (0 si el envío es gratis). */
    @Min(0)
    @Column(nullable = false)
    private Long costoDespacho = 0L;

    // ---------- Pago simulado ----------
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private MetodoPago metodoPago;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPago estadoPago = EstadoPago.PENDIENTE;

    /** Solo se guardan los últimos 4 dígitos; nunca el número completo de la tarjeta. */
    @Column(length = 4)
    private String tarjetaUltimos4;

    /**
     * Indica si esta boleta descontó stock. Una boleta con pago rechazado no descuenta
     * inventario y, por lo tanto, al cancelarla no debe reponerlo.
     */
    @Column(nullable = false)
    private boolean stockDescontado = false;

    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleBoleta> detalles = new ArrayList<>();

    public Boleta() {
    }

    public void agregarDetalle(DetalleBoleta detalle) {
        detalle.setBoleta(this);
        detalles.add(detalle);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Long getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Long subtotal) {
        this.subtotal = subtotal;
    }

    public Long getDescuento() {
        return descuento;
    }

    public void setDescuento(Long descuento) {
        this.descuento = descuento;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public String getCupon() {
        return cupon;
    }

    public void setCupon(String cupon) {
        this.cupon = cupon;
    }

    public EstadoBoleta getEstado() {
        return estado;
    }

    public void setEstado(EstadoBoleta estado) {
        this.estado = estado;
    }

    public String getDireccionDespacho() {
        return direccionDespacho;
    }

    public void setDireccionDespacho(String direccionDespacho) {
        this.direccionDespacho = direccionDespacho;
    }

    public String getComunaDespacho() {
        return comunaDespacho;
    }

    public void setComunaDespacho(String comunaDespacho) {
        this.comunaDespacho = comunaDespacho;
    }

    public Long getCostoDespacho() {
        return costoDespacho;
    }

    public void setCostoDespacho(Long costoDespacho) {
        this.costoDespacho = costoDespacho;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public EstadoPago getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(EstadoPago estadoPago) {
        this.estadoPago = estadoPago;
    }

    public String getTarjetaUltimos4() {
        return tarjetaUltimos4;
    }

    public void setTarjetaUltimos4(String tarjetaUltimos4) {
        this.tarjetaUltimos4 = tarjetaUltimos4;
    }

    public boolean isStockDescontado() {
        return stockDescontado;
    }

    public void setStockDescontado(boolean stockDescontado) {
        this.stockDescontado = stockDescontado;
    }

    public List<DetalleBoleta> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleBoleta> detalles) {
        this.detalles = detalles;
    }
}
