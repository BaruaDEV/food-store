package com.tp.jpa.model;

import com.tp.jpa.model.enums.Rol;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.experimental.SuperBuilder;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "USUARIOS")
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(exclude = {"pedidos", "contrasena"})
@EqualsAndHashCode(callSuper = false, exclude = "pedidos")

public class Usuario extends Base {

    @Column(name = "NOMBRE")
    private String nombre;

    @Column(name = "APELLIDO")
    private String apellido;

    @Column(name = "MAIL", unique = true,  nullable = false)
    private String mail;

    @Column(name = "CELULAR")
    private String celular;

    @Enumerated(EnumType.STRING)
    @Column(name = "ROL")
    private Rol rol;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "usuario_id")
    @lombok.Builder.Default
    private Set<Pedido> pedidos = new HashSet<>();

    @Column(name = "CONTRASENA")
    private String contrasena;

    // Método
    public void addPedido(Pedido pedido) {
        this.pedidos.add(pedido);
    }

}
