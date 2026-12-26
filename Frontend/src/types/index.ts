export type Rol = "USUARIO" | "ADMIN";

export type Estado = "PENDIENTE" | "CONFIRMADO" | "TERMINADO" | "CANCELADO";

export type FormaPago = "TARJETA" | "TRANSFERENCIA" | "EFECTIVO";

export interface ICategoria {
    id: number;
    nombre: string;
    descripcion: string;
}

export interface IProducto {
    id: number;
    nombre: string;
    descripcion: string;
    precio: number;
    stock: number;
    imagen: string;
    disponible: boolean;
    categoriaId: number;
}

export interface IUser {
    id: number;
    nombre: string;
    apellido: string;
    mail: string;
    celular: string;
    contrasena: string;
    rol: Rol;
}

export type IUserSesion = Omit<IUser, "contrasena">;

export interface IDetallePedido {
    productoId: number;
    nombre: string;
    cantidad: number;
    subtotal: number;
}

export interface IPedido {
    id: number;
    usuarioId: number;
    fecha: string;
    estado: Estado;
    formaPago: FormaPago;
    telefono: string;
    envio: number;
    total: number;
    detalles: IDetallePedido[];
}

export interface IItemCarrito {
    productoId: number;
    nombre: string;
    precio: number;
    cantidad: number;
}