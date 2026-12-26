import type { Estado, IPedido, IUser } from "../../../types";
import { fetchPedidos, fetchUsuarios } from "../../../utils/api";
import { checkAuthUser } from "../../../utils/auth";
import { saveEstadoPedido } from "../../../utils/localStorage";

checkAuthUser("ADMIN");

const ESTADOS: Estado[] = ["PENDIENTE", "CONFIRMADO", "TERMINADO", "CANCELADO"];

const filtro = document.getElementById("filtro-estado") as HTMLSelectElement;
const lista = document.getElementById("lista") as HTMLElement;

let pedidos: IPedido[] = [];
let usuarios: IUser[] = [];

function renderizar(): void {
    const visibles = pedidos
        .filter((p) => filtro.value === "" || p.estado === filtro.value)
        .sort((a, b) => b.id - a.id);

    if (visibles.length === 0) {
        lista.innerHTML = "<p>No hay pedidos.</p>";
        return;
    }

    lista.innerHTML = visibles
        .map((p) => {
            const u = usuarios.find((x) => x.id === p.usuarioId);
            return `
        <article>
            <h3>Pedido #${p.id} - ${p.fecha}</h3>
            <p>Cliente: ${u ? `${u.nombre} ${u.apellido} (${u.mail})` : "Desconocido"}</p>
            <p>Teléfono: ${p.telefono} | Pago: ${p.formaPago}</p>
            <ul>
                ${p.detalles.map((d) => `<li>${d.nombre} x${d.cantidad} = $${d.subtotal}</li>`).join("")}
            </ul>
            <p>Envío: $${p.envio} | <strong>Total: $${p.total}</strong></p>
            <label>Estado:
                <select class="estado" data-id="${p.id}">
                    ${ESTADOS.map(
                (e) => `<option value="${e}" ${e === p.estado ? "selected" : ""}>${e}</option>`
            ).join("")}
                </select>
            </label>
        </article>`;
        })
        .join("");

    document.querySelectorAll<HTMLSelectElement>(".estado").forEach((sel) => {
        sel.addEventListener("change", () => {
            const id = Number(sel.dataset.id);
            const nuevo = sel.value as Estado;
            saveEstadoPedido(id, nuevo);
            pedidos = pedidos.map((p) => (p.id === id ? { ...p, estado: nuevo } : p));
            renderizar();
        });
    });
}

filtro.addEventListener("change", renderizar);

async function iniciar(): Promise<void> {
    try {
        [pedidos, usuarios] = await Promise.all([fetchPedidos(), fetchUsuarios()]);
    } catch {
        lista.innerHTML = "<p>No se pudieron cargar los pedidos.</p>";
        return;
    }
    renderizar();
}

iniciar();