import type { IUserSesion, IUser, IPedido, ICategoria, IProducto, Estado } from "../types";

const CLAVE_SESION = "userData";
const CLAVE_REGISTRADOS = "usuariosRegistrados";

export const getUserData = (): IUserSesion | null => {
    try {
        const guardado = localStorage.getItem(CLAVE_SESION);
        return guardado ? JSON.parse(guardado) : null;
    }catch {
        return null;
    }
};

export const setUserData = (user: IUserSesion): void => {
    localStorage.setItem(CLAVE_SESION, JSON.stringify(user));
};

export const removeUser = (): void => {
    localStorage.removeItem(CLAVE_SESION);
};

export const getUsuariosRegistrados = (): IUser[] => {
    try {
        const guardado = localStorage.getItem(CLAVE_REGISTRADOS);
        return guardado ? JSON.parse(guardado) : [];
    }catch {
        return [];
    }
};

export const saveUsuariosRegistrados = (usuarios: IUser[]): void => {
    localStorage.setItem(CLAVE_REGISTRADOS, JSON.stringify(usuarios));
};

const CLAVE_PEDIDOS = "pedidosCreados";

export const getPedidosCreados = (): IPedido[] => {
    try {
        const guardados = localStorage.getItem(CLAVE_PEDIDOS);
        return guardados ? JSON.parse(guardados) : [];
    } catch {
        return [];
    }
};

export const savePedidosCreados = (pedidos: IPedido[]): void => {
    localStorage.setItem(CLAVE_PEDIDOS, JSON.stringify(pedidos));
};

const CLAVE_CATEGORIAS = "categoriasAdmin";

export const getCategoriasGuardadas = (): ICategoria[] | null => {
    try {
        const guardadas = localStorage.getItem(CLAVE_CATEGORIAS);
        return guardadas ? JSON.parse(guardadas) : null;
    } catch {
        return null;
    }
};

export const saveCategorias = (categorias: ICategoria[]): void => {
    localStorage.setItem(CLAVE_CATEGORIAS, JSON.stringify(categorias));
};

const CLAVE_PRODUCTOS = "productosAdmin";

export const getProductosGuardados = (): IProducto[] | null => {
    try {
        const guardados = localStorage.getItem(CLAVE_PRODUCTOS);
        return guardados ? JSON.parse(guardados) : null;
    } catch {
        return null;
    }
};

export const saveProductos = (productos: IProducto[]): void => {
    localStorage.setItem(CLAVE_PRODUCTOS, JSON.stringify(productos));
};

const CLAVE_ESTADOS = "estadosPedidos";

export const getEstadosPedidos = (): Record<string, Estado> => {
    try {
        const guardados = localStorage.getItem(CLAVE_ESTADOS);
        return guardados ? JSON.parse(guardados) : {};
    } catch {
        return {};
    }
};

export const saveEstadoPedido = (id: number, estado: Estado): void => {
    const estados = getEstadosPedidos();
    estados[String(id)] = estado;
    localStorage.setItem(CLAVE_ESTADOS, JSON.stringify(estados));
};

