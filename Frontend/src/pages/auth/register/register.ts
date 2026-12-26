import type { IUser } from "../../../types";
import { fetchUsuarios } from "../../../utils/api";
import { getUsuariosRegistrados, saveUsuariosRegistrados } from "../../../utils/localStorage";
import { navigate } from "../../../utils/navigate";

const form = document.getElementById("form-register") as HTMLFormElement;
const inputNombre = document.getElementById("nombre") as HTMLInputElement;
const inputApellido = document.getElementById("apellido") as HTMLInputElement;
const inputMail = document.getElementById("mail") as HTMLInputElement;
const inputCelular = document.getElementById("celular") as HTMLInputElement;
const inputContrasena = document.getElementById("contrasena") as HTMLInputElement;
const inputConfirmar = document.getElementById("confirmar") as HTMLInputElement;
const mensajeError = document.getElementById("mensaje-error") as HTMLParagraphElement;

form.addEventListener("submit", async (e) => {
    e.preventDefault();
    mensajeError.textContent = "";

    if (inputContrasena.value !== inputConfirmar.value) {
        mensajeError.textContent = "Las contraseñas no coinciden.";
        return;
    }

    try {
        const existentes = await fetchUsuarios();
        const mail = inputMail.value.trim().toLowerCase();

        if (existentes.some((u) => u.mail.toLowerCase() === mail)) {
            mensajeError.textContent = "Ya existe un usuario con ese mail.";
            return;
        }

        const nuevoId = existentes.reduce((max, u) => Math.max(max, u.id), 0) + 1;

        const nuevo: IUser = {
            id: nuevoId,
            nombre: inputNombre.value.trim(),
            apellido: inputApellido.value.trim(),
            mail,
            celular: inputCelular.value.trim(),
            contrasena: inputContrasena.value,
            rol: "USUARIO",
        };

        saveUsuariosRegistrados([...getUsuariosRegistrados(), nuevo]);
        navigate("/src/pages/auth/login/login.html");
    } catch {
        mensajeError.textContent = "No se pudo registrar. Intentá de nuevo.";
    }
});