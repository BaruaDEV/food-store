import { fetchProductos, fetchPedidos } from "../../../utils/api";
import {
    COSTO_ENVIO,
    cambiarCantidad,
    getCarrito,
    quitarDelCarrito,
    totalCarrito,
    vaciarCarrito,
} from "../../../utils/cart";
import { getUserData, getPedidosCreados, savePedidosCreados } from "../../../utils/localStorage";
import { navigate } from "../../../utils/navigate";
import type { FormaPago, IPedido } from "../../../types";



if (!getUserData()) {
    navigate("/src/pages/auth/login/login.html");
}

const contenedorItems = document.getElementById("items") as HTMLElement;
const contenedorResumen = document.getElementById("resumen") as HTMLElement;

const stockPorProducto = new Map<number, number>();

function renderizar(): void {
    const items = getCarrito();

    if (items.length === 0) {
        contenedorItems.innerHTML = "<p>El carrito está vacío.</p>";
        contenedorResumen.innerHTML = "";
        return;
    }

    contenedorItems.innerHTML = items
        .map(
            (i) => `
        <article>
            <h3>${i.nombre}</h3>
            <p>Precio: $${i.precio}</p>
            <input type="number" min="1" value="${i.cantidad}" data-id="${i.productoId}" class="cantidad" />
            <p>Subtotal: $${i.precio * i.cantidad}</p>
            <button data-id="${i.productoId}" class="quitar">Quitar</button>
        </article>`
        )
        .join("");

    const subtotal = totalCarrito();
    contenedorResumen.innerHTML = `
        <p>Subtotal: $${subtotal}</p>
        <p>Envío: $${COSTO_ENVIO}</p>
        <p><strong>Total: $${subtotal + COSTO_ENVIO}</strong></p>
        <p id="mensaje" style="color: red"></p>
        <button id="btn-vaciar">Vaciar carrito</button>
    `;

    document.querySelectorAll<HTMLInputElement>(".cantidad").forEach((input) => {
        input.addEventListener("change", () => {
            const id = Number(input.dataset.id);
            const cantidad = Number(input.value);
            const stock = stockPorProducto.get(id) ?? Infinity;

            if (!Number.isInteger(cantidad) || cantidad <= 0) {
                quitarDelCarrito(id);
            } else if (cantidad > stock) {
                cambiarCantidad(id, stock);
                renderizar();
                (document.getElementById("mensaje") as HTMLElement).textContent =
                    `Stock máximo disponible: ${stock}.`;
                return;
            } else {
                cambiarCantidad(id, cantidad);
            }
            renderizar();
        });
    });

    document.querySelectorAll<HTMLButtonElement>(".quitar").forEach((btn) => {
        btn.addEventListener("click", () => {
            quitarDelCarrito(Number(btn.dataset.id));
            renderizar();
        });
    });

    document.getElementById("btn-vaciar")?.addEventListener("click", () => {
        vaciarCarrito();
        renderizar();
    });
}

async function iniciar(): Promise<void> {
    try {
        const productos = await fetchProductos();
        productos.forEach((p) => stockPorProducto.set(p.id, p.stock));
    } catch {
        // Sin stock cargado, no se limita la cantidad desde el carrito
    }
    renderizar();
}
const formCheckout = document.getElementById("form-checkout") as HTMLFormElement;
const inputTelefono = document.getElementById("telefono") as HTMLInputElement;
const selectPago = document.getElementById("forma-pago") as HTMLSelectElement;
const mensajeCheckout = document.getElementById("mensaje-checkout") as HTMLParagraphElement;

formCheckout.addEventListener("submit", async (e) => {
    e.preventDefault();
    mensajeCheckout.textContent = "";

    const items = getCarrito();
    const usuario = getUserData();
    if (items.length === 0 || !usuario) {
        mensajeCheckout.textContent = "El carrito está vacío.";
        return;
    }
    if (!/^\d{8,15}$/.test(inputTelefono.value.trim())) {
        mensajeCheckout.textContent = "Teléfono inválido (solo números, 8 a 15 dígitos).";
        return;
    }
    if (!selectPago.value) {
        mensajeCheckout.textContent = "Elegí una forma de pago.";
        return;
    }

    try {
        const existentes = await fetchPedidos();
        const nuevoId = existentes.reduce((max, p) => Math.max(max, p.id), 0) + 1;

        const pedido: IPedido = {
            id: nuevoId,
            usuarioId: usuario.id,
            fecha: new Date().toISOString().slice(0, 10),
            estado: "PENDIENTE",
            formaPago: selectPago.value as FormaPago,
            telefono: inputTelefono.value.trim(),
            envio: COSTO_ENVIO,
            total: totalCarrito() + COSTO_ENVIO,
            detalles: items.map((i) => ({
                productoId: i.productoId,
                nombre: i.nombre,
                cantidad: i.cantidad,
                subtotal: i.precio * i.cantidad,
            })),
        };

        savePedidosCreados([...getPedidosCreados(), pedido]);
        vaciarCarrito();
        navigate("/src/pages/client/orders/orders.html");
    } catch {
        mensajeCheckout.textContent = "No se pudo confirmar el pedido. Intentá de nuevo.";
    }
});

iniciar();