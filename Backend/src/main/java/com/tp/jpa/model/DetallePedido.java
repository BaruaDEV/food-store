package com.tp.jpa.model;

import jakarta.persistence.*;
import lombok.experimental.SuperBuilder;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Entity
@Table(name = "DETALLE_PEDIDO")
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(callSuper = false, exclude = {"cantidad", "subtotal"})

public class DetallePedido extends Base {

    @Column(name = "CANTIDAD", nullable = false)
    private int cantidad;

    @Column(name = "SUBTOTAL")
    private Double subtotal;

    @ManyToOne
    @JoinColumn(name = "producto_id")
    private Producto producto;


    public Double getSubtotal(){
        return producto.getPrecio()*cantidad;
    }
}
