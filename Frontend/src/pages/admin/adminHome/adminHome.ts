import { checkAuthUser } from "../../../utils/auth";
import { getUserData, removeUser } from "../../../utils/localStorage";
import { navigate } from "../../../utils/navigate";

checkAuthUser("ADMIN");

const usuario = getUserData();
const saludo = document.getElementById("saludo") as HTMLSpanElement;
const btnLogout = document.getElementById("btn-logout") as HTMLButtonElement;

saludo.textContent = usuario ? `Hola, ${usuario.nombre}` : "";

btnLogout.addEventListener("click", () => {
    removeUser();
    navigate("/src/pages/auth/login/login.html");
});