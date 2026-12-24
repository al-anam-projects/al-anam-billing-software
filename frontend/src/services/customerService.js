
import api from "./apiService";

const BASE_URL = "/customers";

const customerService = {

    // Create customer
    createCustomer: async (data) => {
        const response = await api.post(BASE_URL, data);
        return response.data;
    },

    // Get all active customers
    getAllCustomers: async () => {
        const response = await api.get(BASE_URL);
        return response.data;
    },

    // Get customer by ID
    getCustomerById: async (id) => {
        const response = await api.get(`${BASE_URL}/${id}`);
        return response.data;
    },

    // Search customer by shop name or phone number
    searchCustomers: async (keyword) => {
        const response = await api.get(`${BASE_URL}/search`, {
            params: { keyword }
        });
        return response.data;
    },

    // Update customer
    updateCustomer: async (id, data) => {
        const response = await api.put(`${BASE_URL}/${id}`, data);
        return response.data;
    },

    // Activate / Deactivate customer
    toggleCustomerStatus: async (id) => {
        const response = await api.patch(
            `${BASE_URL}/${id}/toggle-status`
        );
        return response.data;
    }
};

export default customerService;
