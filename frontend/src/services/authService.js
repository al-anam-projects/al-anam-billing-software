import api from "./apiService";

const login = async (username, password) => {
    const response = await api.post("/auth/login", {
        username,
        password,
    });

    const data = response.data;

    const token =
        data.token ||
        data.jwtToken ||
        data.accessToken;

    if (!token) {
        throw new Error("JWT token not found.");
    }

    localStorage.setItem("token", token);

    return data;
};

const register = async (registerData) => {
    const response = await api.post("/register", registerData);
    return response.data;
};

const logout = () => {
    localStorage.removeItem("token");
};

const isLoggedIn = () => {
    return !!localStorage.getItem("token");
};

const pinLogin = async (phoneNumber, pinNumber) => {
    const response = await api.post("/auth/pin-auth", {
        phone: phoneNumber,
        pin: pinNumber
    });

    const data = response.data;
    const token = data.token || data.jwtToken || data.accessToken;

    if (!token) {
        throw new Error("JWT token not found.");
    }

    localStorage.setItem("token", token);

    return data;
};

export default {
    login,
    pinLogin,
    register,
    logout,
    isLoggedIn
};