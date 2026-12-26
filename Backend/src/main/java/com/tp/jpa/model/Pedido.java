package com.tp.jpa.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import com.tp.jpa.model.enums.Estado;
import com.tp.jpa.model.enums.FormaPago;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "PEDIDO")
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(callSuper = false, exclude = {"detalles","estado","total"})

public class Pedido extends Base implements Calculable {

    @Column(name = "FECHA")
    private LocalDate fecha;

    @Column(name = "ESTADO")
    @Enumerated(EnumType.STRING)
    @lombok.Builder.Default
    private Estado estado = Estado.PENDIENTE;

    @Column(name = "FORMA_PAGO")
    @Enumerated(EnumType.STRING)
    private FormaPago formaPago;

    @Column(name = "TOTAL")
    @Builder.Default
    private Double total = 0.0;


    @ToString.Exclude
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn( name = "pedido_id")
    @lombok.Builder.Default
    private Set<DetallePedido> detalles = new HashSet<>();

    // METODOS

    public void addDetallePedido(int cantidad, Producto producto) {
        DetallePedido detalle = DetallePedido.builder()
                .cantidad(cantidad)
                .producto(producto)
                .subtotal(producto.getPrecio() * cantidad)
                .build();
        this.detalles.add(detalle);
        calcularTotal();
    }

    public DetallePedido findDetallePedidoByProducto(Producto producto) {
        for (DetallePedido detalle : detalles) {
            if (detalle.getProducto().equals(producto)) {
                return detalle;
            }
        }
        return null;
    }

    public void deleteDetallePedidoByProducto(Producto producto) {
        DetallePedido detalle = findDetallePedidoByProducto(producto);
        if (detalle != null) {
            detalles.remove(detalle);
            calcularTotal();
        }
    }

    @Override
    public void calcularTotal() {
        this.total = detalles.stream()
                .mapToDouble(DetallePedido::getSubtotal)
                .sum();
    }
}
