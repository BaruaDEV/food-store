import type { ICategoria, IProducto, IUser, IPedido} from "../types";
import  { getUsuariosRegistrados, getPedidosCreados, getCategoriasGuardadas, getProductosGuardados, getEstadosPedidos} from "./localStorage.ts";

async function getJSON<T>(archivo:string):Promise<T> {
    const respuesta = await fetch(`/data/${archivo}.json`);
    if (!respuesta.ok) {
        throw new Error(`No se pudo cargar ${archivo}.json (${respuesta.status})`);
    }
    return respuesta.json() as Promise<T>;
}

export const fetchCategorias = async (): Promise<ICategoria[]> =>
    getCategoriasGuardadas() ?? getJSON<ICategoria[]>("categorias");

export const fetchProductos = async (): Promise<IProducto[]> =>
    getProductosGuardados() ?? getJSON<IProducto[]>("productos");

export const fetchPedidos = async (): Promise<IPedido[]> => {
    const delJson = await getJSON<IPedido[]>("pedidos");
    const estados = getEstadosPedidos();
    return [...delJson, ...getPedidosCreados()].map((p) => ({
        ...p,
        estado: estados[String(p.id)] ?? p.estado,
    }));
};

export const fetchUsuarios = async (): Promise<IUser[]> => {
    const delJson = await getJSON<IUser[]>("usuarios");
    return [...delJson, ...getUsuariosRegistrados()]
};
