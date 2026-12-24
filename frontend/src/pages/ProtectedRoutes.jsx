import { Navigate, Outlet } from "react-router-dom";
import authService from "../services/authService.js";

function ProtectedRoute() {

    if (!authService.isLoggedIn()) {
        return <Navigate to="/login" replace />;
    }

    const role = localStorage.getItem("role");

    if (role !== "ADMIN" && role !== "USER") {
        authService.logout();
        localStorage.removeItem("role");

        return <Navigate to="/login" replace />;
    }

    return <Outlet />;
}

export default ProtectedRoute;