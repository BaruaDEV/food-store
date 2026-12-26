import type { ICategoria, IProducto } from "../../../types";
import { fetchCategorias, fetchProductos } from "../../../utils/api";
import { getUserData, removeUser } from "../../../utils/localStorage";
import { navigate } from "../../../utils/navigate";

const usuario = getUserData();
if (!usuario) {
    navigate("/src/pages/auth/login/login.html");
}

const saludo = document.getElementById("saludo") as HTMLSpanElement;
const btnLogout = document.getElementById("btn-logout") as HTMLButtonElement;
const buscador = document.getElementById("buscador") as HTMLInputElement;
const filtro = document.getElementById("filtro-categoria") as HTMLSelectElement;
const lista = document.getElementById("lista-productos") as HTMLElement;

let productos: IProducto[] = [];
let categorias: ICategoria[] = [];

saludo.textContent = usuario ? `Hola, ${usuario.nombre}` : "";

btnLogout.addEventListener("click", () => {
    removeUser();
    navigate("/src/pages/auth/login/login.html");
});

function renderizar(): void {
    const texto = buscador.value.trim().toLowerCase();
    const categoriaId = filtro.value;

    const visibles = productos.filter(
        (p) =>
            p.disponible &&
            p.nombre.toLowerCase().includes(texto) &&
            (categoriaId === "" || p.categoriaId === Number(categoriaId))
    );

    if (visibles.length === 0) {
        lista.innerHTML = "<p>No se encontraron productos.</p>";
        return;
    }

    lista.innerHTML = visibles
        .map((p) => {
            const cat = categorias.find((c) => c.id === p.categoriaId);
            return `
            <article>
                <img src="${p.imagen}" alt="${p.nombre}" width="150" />
                <h3>${p.nombre}</h3>
                <p>${cat ? cat.nombre : ""}</p>
                <p>$${p.precio}</p>
                <a href="/src/pages/store/productDetail/productDetail.html?id=${p.id}">Ver detalle</a>
            </article>`;
        })
        .join("");
}

async function iniciar(): Promise<void> {
    try {
        [categorias, productos] = await Promise.all([fetchCategorias(), fetchProductos()]);
        filtro.innerHTML =
            `<option value="">Todas las categorías</option>` +
            categorias.map((c) => `<option value="${c.id}">${c.nombre}</option>`).join("");
        renderizar();
    } catch {
        lista.innerHTML = "<p>No se pudieron cargar los productos.</p>";
    }
}

buscador.addEventListener("input", renderizar);
filtro.addEventListener("change", renderizar);
iniciar();