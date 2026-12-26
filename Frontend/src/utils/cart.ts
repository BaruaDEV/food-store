import type { IItemCarrito } from "../types";

const CLAVE_CARRITO = "carrito";

export const getCarrito = (): IItemCarrito[] => {
    try {
        const guardado = localStorage.getItem(CLAVE_CARRITO);
        return guardado ? JSON.parse(guardado) : [];
    } catch {
        return [];
    }
};

const guardar = (items: IItemCarrito[]): void => {
    localStorage.setItem(CLAVE_CARRITO, JSON.stringify(items));
};

export const agregarAlCarrito = (item: IItemCarrito, stockMaximo: number): boolean => {
    const items = getCarrito();
    const existente = items.find((i) => i.productoId === item.productoId);
    const nuevaCantidad = (existente ? existente.cantidad : 0) + item.cantidad;

    if (nuevaCantidad > stockMaximo) return false;

    if (existente) {
        existente.cantidad = nuevaCantidad;
    } else {
        items.push(item);
    }
    guardar(items);
    return true;
};

export const cambiarCantidad = (productoId: number, cantidad: number): void => {
    const items = getCarrito()
        .map((i) => (i.productoId === productoId ? { ...i, cantidad } : i))
        .filter((i) => i.cantidad > 0);
    guardar(items);
};

export const quitarDelCarrito = (productoId: number): void => {
    guardar(getCarrito().filter((i) => i.productoId !== productoId));
};

export const vaciarCarrito = (): void => {
    localStorage.removeItem(CLAVE_CARRITO);
};

export const totalCarrito = (): number =>
    getCarrito().reduce((suma, i) => suma + i.precio * i.cantidad, 0);

/**
 * Costo de envío fijo, en pesos. Se suma al total de todo pedido.
 * Si cambia, se modifica solo acá.
 */
export const COSTO_ENVIO = 500;