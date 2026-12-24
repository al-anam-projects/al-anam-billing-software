
import axios from "axios";

const API = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL,
    headers: {
        "Content-Type": "application/json",
    },
});

// Attach JWT token
API.interceptors.request.use((config) => {
    const token = localStorage.getItem("token");

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

const paymentReportService = {

    // 1. Payment summary
    getSummary: async () => {
        const response = await API.get("/reports/payments/summary");
        return response.data;
    },

    // 2. Bill-wise payments
    getBillWise: async () => {
        const response = await API.get("/reports/payments/bill-wise");
        return response.data;
    },

    // 3. Payment history
    getHistory: async () => {
        const response = await API.get("/reports/payments/history");
        return response.data;
    },

    // 4. Payment method-wise
    getMethodWise: async () => {
        const response = await API.get("/reports/payments/method-wise");
        return response.data;
    },

    // 5. Customer-wise payments
    getCustomerWise: async () => {
        const response = await API.get("/reports/payments/customer-wise");
        return response.data;
    },
};

export default paymentReportService;
