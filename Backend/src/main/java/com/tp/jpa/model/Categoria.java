package com.tp.jpa.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.experimental.SuperBuilder;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.AllArgsConstructor;
import lombok.Setter;
import lombok.Getter;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "CATEGORIA")
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = false, exclude = "productos")

public class Categoria extends Base{

    @Column(name = "NOMBRE")
    private String nombre;

    @Column(name = "DESCRIPCION")
    private String descripcion;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    @ToString.Exclude
    @lombok.Builder.Default
    private Set<Producto> productos = new HashSet<>();

    public void addProducto(Producto producto){
        this.productos.add(producto);
    }

    @ToString.Include(name = "cantidadProductos")
    public int getCantidadProductos() {
        return productos !=null ? this.productos.size() : 0;
    }
}
