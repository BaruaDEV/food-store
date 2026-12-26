import { fetchPedidos } from "../../../utils/api";
import { getUserData } from "../../../utils/localStorage";
import { navigate } from "../../../utils/navigate";

const usuario = getUserData();
if (!usuario) {
    navigate("/src/pages/auth/login/login.html");
}

const lista = document.getElementById("lista-pedidos") as HTMLElement;

async function iniciar(): Promise<void> {
    if (!usuario) return;

    try {
        const pedidos = (await fetchPedidos())
            .filter((p) => p.usuarioId === usuario.id)
            .sort((a, b) => b.id - a.id);

        if (pedidos.length === 0) {
            lista.innerHTML = "<p>Todavía no hiciste ningún pedido.</p>";
            return;
        }

        lista.innerHTML = pedidos
            .map(
                (p) => `
            <article>
                <h3>Pedido #${p.id} - ${p.fecha}</h3>
                <p>Estado: ${p.estado}</p>
                <p>Forma de pago: ${p.formaPago}</p>
                <p>Teléfono: ${p.telefono}</p>
                <ul>
                    ${p.detalles
                    .map((d) => `<li>${d.nombre} x${d.cantidad} = $${d.subtotal}</li>`)
                    .join("")}
                </ul>
                <p>Envío: $${p.envio}</p>
                <p><strong>Total: $${p.total}</strong></p>
            </article>`
            )
            .join("");
    } catch {
        lista.innerHTML = "<p>No se pudieron cargar los pedidos.</p>";
    }
}

iniciar();