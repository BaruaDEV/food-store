import { fetchCategorias, fetchProductos } from "../../../utils/api";
import { getUserData } from "../../../utils/localStorage";
import { navigate } from "../../../utils/navigate";
import { agregarAlCarrito} from "../../../utils/cart.ts";

if (!getUserData()) {
    navigate("/src/pages/auth/login/login.html");
}

const contenedor = document.getElementById("detalle") as HTMLElement;

async function iniciar(): Promise<void> {
    const id = Number(new URLSearchParams(window.location.search).get("id"));

    try {
        const [productos, categorias] = await Promise.all([fetchProductos(), fetchCategorias()]);
        const producto = productos.find((p) => p.id === id);

        if (!producto) {
            contenedor.innerHTML = "<p>Producto no encontrado.</p>";
            return;
        }

        const categoria = categorias.find((c) => c.id === producto.categoriaId);

        contenedor.innerHTML = `
            <img src="${producto.imagen}" alt="${producto.nombre}" width="300" />
            <h2>${producto.nombre}</h2>
            <p>Categoría: ${categoria ? categoria.nombre : "-"}</p>
            <p>${producto.descripcion}</p>
            <p>Precio: $${producto.precio}</p>
            <p>Stock: ${producto.stock}</p>
            <label for="cantidad">Cantidad</label>
            <input type="number" id="cantidad" min="1" max="${producto.stock}" value="1" />
            <button id="btn-agregar" ${producto.disponible && producto.stock > 0 ? "" : "disabled"}>
                Agregar al carrito
            </button>
            <p id="mensaje"></p>
        `;
        const btnAgregar = document.getElementById("btn-agregar") as HTMLButtonElement;
        const inputCantidad = document.getElementById("cantidad") as HTMLInputElement;
        const mensaje = document.getElementById("mensaje") as HTMLParagraphElement;

        btnAgregar.addEventListener("click", () => {
            const cantidad = Number(inputCantidad.value);
            if (!Number.isInteger(cantidad) || cantidad <= 0) {
                mensaje.textContent = "Cantidad inválida.";
                return;
            }
            const ok = agregarAlCarrito(
                { productoId: producto.id, nombre: producto.nombre, precio: producto.precio, cantidad },
                producto.stock
            );
            mensaje.textContent = ok
                ? "Producto agregado al carrito."
                : "No hay stock suficiente para esa cantidad.";
        });
    } catch {
        contenedor.innerHTML = "<p>No se pudo cargar el producto.</p>";
    }


}

iniciar();