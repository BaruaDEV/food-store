import { fetchUsuarios} from "../../../utils/api.ts";
import { setUserData} from "../../../utils/localStorage.ts";
import { navigate} from "../../../utils/navigate.ts";

const form = document.getElementById("form-login") as HTMLFormElement;
const inputMail = document.getElementById("mail") as HTMLInputElement;
const inputContrasena = document.getElementById("contrasena") as HTMLInputElement;
const mensajeError = document.getElementById("mensaje-error") as HTMLParagraphElement;

form.addEventListener("submit", async (e) => {
    e.preventDefault();
    mensajeError.textContent = "";

    try {
        const usuarios = await fetchUsuarios();
        const usuario = usuarios.find(
            (u) =>
                u.mail.toLowerCase() === inputMail.value.trim().toLowerCase() &&
                u.contrasena === inputContrasena.value
        );

        if (!usuario){
            mensajeError.textContent = "Mail o contraseña incorrectos.";
            return;
        }

        // se guarda sesión sin contraseña
        const { contrasena, ...sesion } = usuario;
        setUserData(sesion);

        navigate(
            usuario.rol === "ADMIN"
            ? "/src/pages/admin/adminHome/adminHome.html"
                : "/src/pages/store/home/home.html"
        );
    }catch {
        mensajeError.textContent = "No se pudo conectar con los datos. Intentá de nuevo.";
    }
});