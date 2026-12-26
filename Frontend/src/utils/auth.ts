import type { Rol } from "../types";
import { getUserData } from "./localStorage";
import { navigate } from "./navigate";

export const checkAuthUser = (roleRequerido: Rol): void => {
    const userData = getUserData();
    if (!userData) {
        navigate("/src/pages/auth/login/login.html");
        return;
    }
    if (userData.rol !== roleRequerido) {
        const destino =
            userData.rol === "ADMIN"
                ? "/src/pages/admin/adminHome/adminHome.html"
                : "/src/pages/store/home/home.html";
        navigate(destino);
    }
};