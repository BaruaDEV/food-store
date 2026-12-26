import type { ICategoria } from "../../../types";
import { fetchCategorias, fetchProductos } from "../../../utils/api";
import { checkAuthUser } from "../../../utils/auth";
import { saveCategorias } from "../../../utils/localStorage";

checkAuthUser("ADMIN");

const form = document.getElementById("form-categoria") as HTMLFormElement;
const inputId = document.getElementById("categoria-id") as HTMLInputElement;
const inputNombre = document.getElementById("nombre") as HTMLInputElement;
const inputDescripcion = document.getElementById("descripcion") as HTMLInputElement;
const mensaje = document.getElementById("mensaje") as HTMLParagraphElement;
const btnGuardar = document.getElementById("btn-guardar") as HTMLButtonElement;
const btnCancelar = document.getElementById("btn-cancelar") as HTMLButtonElement;
const lista = document.getElementById("lista") as HTMLElement;

let categorias: ICategoria[] = [];

function limpiarFormulario(): void {
    form.reset();
    inputId.value = "";
    btnGuardar.textContent = "Crear";
    btnCancelar.hidden = true;
}

function renderizar(): void {
    if (categorias.length === 0) {
        lista.innerHTML = "<p>No hay categorías.</p>";
        return;
    }
    lista.innerHTML = categorias
        .map(
            (c) => `
        <article>
            <strong>${c.nombre}</strong> - ${c.descripcion}
            <button class="editar" data-id="${c.id}">Editar</button>
            <button class="eliminar" data-id="${c.id}">Eliminar</button>
        </article>`
        )
        .join("");

    document.querySelectorAll<HTMLButtonElement>(".editar").forEach((btn) => {
        btn.addEventListener("click", () => {
            const c = categorias.find((x) => x.id === Number(btn.dataset.id));
            if (!c) return;
            inputId.value = String(c.id);
            inputNombre.value = c.nombre;
            inputDescripcion.value = c.descripcion;
            btnGuardar.textContent = "Guardar cambios";
            btnCancelar.hidden = false;
        });
    });

    document.querySelectorAll<HTMLButtonElement>(".eliminar").forEach((btn) => {
        btn.addEventListener("click", async () => {
            const id = Number(btn.dataset.id);
            mensaje.textContent = "";
            const productos = await fetchProductos();
            if (productos.some((p) => p.categoriaId === id)) {
                mensaje.textContent = "No se puede eliminar: la categoría tiene productos.";
                return;
            }
            categorias = categorias.filter((c) => c.id !== id);
            saveCategorias(categorias);
            renderizar();
        });
    });
}

form.addEventListener("submit", (e) => {
    e.preventDefault();
    mensaje.textContent = "";

    const nombre = inputNombre.value.trim();
    if (!nombre) {
        mensaje.textContent = "El nombre es obligatorio.";
        return;
    }
    const duplicada = categorias.some(
        (c) => c.nombre.toLowerCase() === nombre.toLowerCase() && String(c.id) !== inputId.value
    );
    if (duplicada) {
        mensaje.textContent = "Ya existe una categoría con ese nombre.";
        return;
    }

    if (inputId.value) {
        categorias = categorias.map((c) =>
            String(c.id) === inputId.value
                ? { ...c, nombre, descripcion: inputDescripcion.value.trim() }
                : c
        );
    } else {
        const nuevoId = categorias.reduce((max, c) => Math.max(max, c.id), 0) + 1;
        categorias.push({ id: nuevoId, nombre, descripcion: inputDescripcion.value.trim() });
    }

    saveCategorias(categorias);
    limpiarFormulario();
    renderizar();
});

btnCancelar.addEventListener("click", limpiarFormulario);

async function iniciar(): Promise<void> {
    try {
        categorias = await fetchCategorias();
    } catch {
        lista.innerHTML = "<p>No se pudieron cargar las categorías.</p>";
        return;
    }
    renderizar();
}

iniciar();