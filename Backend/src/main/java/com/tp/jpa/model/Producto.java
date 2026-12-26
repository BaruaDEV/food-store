package com.tp.jpa.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "PRODUCTO")
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(callSuper = false, exclude = {"stock","disponible"})

public class Producto extends Base{

    @Column(name = "NOMBRE")
    private String nombre;

    @Column(name = "PRECIO", nullable = false)
    private Double precio;

    @Column(name = "DESCRIPCION")
    private String descripcion;

    @Column(name = "STOCK", nullable = false)
    private int stock;

    @Column(name = "IMAGEN")
    private String imagen;

    @Column(name = "DISPONIBLE")
    @Builder.Default
    private boolean disponible = true;

}
