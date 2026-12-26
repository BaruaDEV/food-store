import type { ICategoria, IProducto } from "../../../types";
import { fetchCategorias, fetchProductos } from "../../../utils/api";
import { checkAuthUser } from "../../../utils/auth";
import { saveProductos } from "../../../utils/localStorage";

checkAuthUser("ADMIN");

const form = document.getElementById("form-producto") as HTMLFormElement;
const inputId = document.getElementById("producto-id") as HTMLInputElement;
const inputNombre = document.getElementById("nombre") as HTMLInputElement;
const inputDescripcion = document.getElementById("descripcion") as HTMLInputElement;
const inputPrecio = document.getElementById("precio") as HTMLInputElement;
const inputStock = document.getElementById("stock") as HTMLInputElement;
const inputImagen = document.getElementById("imagen") as HTMLInputElement;
const selectCategoria = document.getElementById("categoria") as HTMLSelectElement;
const checkDisponible = document.getElementById("disponible") as HTMLInputElement;
const mensaje = document.getElementById("mensaje") as HTMLParagraphElement;
const btnGuardar = document.getElementById("btn-guardar") as HTMLButtonElement;
const btnCancelar = document.getElementById("btn-cancelar") as HTMLButtonElement;
const lista = document.getElementById("lista") as HTMLElement;

let productos: IProducto[] = [];
let categorias: ICategoria[] = [];

function limpiarFormulario(): void {
    form.reset();
    inputId.value = "";
    checkDisponible.checked = true;
    btnGuardar.textContent = "Crear";
    btnCancelar.hidden = true;
}

function renderizar(): void {
    if (productos.length === 0) {
        lista.innerHTML = "<p>No hay productos.</p>";
        return;
    }
    lista.innerHTML = productos
        .map((p) => {
            const cat = categorias.find((c) => c.id === p.categoriaId);
            return `
        <article>
            <strong>${p.nombre}</strong> | $${p.precio} | Stock: ${p.stock}
            | ${cat ? cat.nombre : "-"} | ${p.disponible ? "Disponible" : "No disponible"}
            <button class="editar" data-id="${p.id}">Editar</button>
            <button class="eliminar" data-id="${p.id}">Eliminar</button>
        </article>`;
        })
        .join("");

    document.querySelectorAll<HTMLButtonElement>(".editar").forEach((btn) => {
        btn.addEventListener("click", () => {
            const p = productos.find((x) => x.id === Number(btn.dataset.id));
            if (!p) return;
            inputId.value = String(p.id);
            inputNombre.value = p.nombre;
            inputDescripcion.value = p.descripcion;
            inputPrecio.value = String(p.precio);
            inputStock.value = String(p.stock);
            inputImagen.value = p.imagen;
            selectCategoria.value = String(p.categoriaId);
            checkDisponible.checked = p.disponible;
            btnGuardar.textContent = "Guardar cambios";
            btnCancelar.hidden = false;
        });
    });

    document.querySelectorAll<HTMLButtonElement>(".eliminar").forEach((btn) => {
        btn.addEventListener("click", () => {
            const id = Number(btn.dataset.id);
            productos = productos.filter((p) => p.id !== id);
            saveProductos(productos);
            renderizar();
        });
    });
}

form.addEventListener("submit", (e) => {
    e.preventDefault();
    mensaje.textContent = "";

    const nombre = inputNombre.value.trim();
    const precio = Number(inputPrecio.value);
    const stock = Number(inputStock.value);

    if (!nombre) {
        mensaje.textContent = "El nombre es obligatorio.";
        return;
    }
    if (!Number.isFinite(precio) || precio <= 0) {
        mensaje.textContent = "El precio debe ser mayor a 0.";
        return;
    }
    if (!Number.isInteger(stock) || stock < 0) {
        mensaje.textContent = "El stock debe ser un entero de 0 o más.";
        return;
    }
    if (!selectCategoria.value) {
        mensaje.textContent = "Elegí una categoría.";
        return;
    }

    const datos = {
        nombre,
        descripcion: inputDescripcion.value.trim(),
        precio,
        stock,
        imagen: inputImagen.value.trim() || `https://placehold.co/300x200?text=${encodeURIComponent(nombre)}`,
        disponible: checkDisponible.checked,
        categoriaId: Number(selectCategoria.value),
    };

    if (inputId.value) {
        productos = productos.map((p) => (String(p.id) === inputId.value ? { ...p, ...datos } : p));
    } else {
        const nuevoId = productos.reduce((max, p) => Math.max(max, p.id), 0) + 1;
        productos.push({ id: nuevoId, ...datos });
    }

    saveProductos(productos);
    limpiarFormulario();
    renderizar();
});

btnCancelar.addEventListener("click", limpiarFormulario);

async function iniciar(): Promise<void> {
    try {
        [productos, categorias] = await Promise.all([fetchProductos(), fetchCategorias()]);
    } catch {
        lista.innerHTML = "<p>No se pudieron cargar los productos.</p>";
        return;
    }
    selectCategoria.innerHTML =
        `<option value="">Elegí una categoría</option>` +
        categorias.map((c) => `<option value="${c.id}">${c.nombre}</option>`).join("");
    renderizar();
}

iniciar();