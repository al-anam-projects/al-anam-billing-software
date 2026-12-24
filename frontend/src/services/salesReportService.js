import api from "./apiService";

const BASE_URL = "/reports/sales";

export const getSalesSummary = async (startDate, endDate) => {
    const response = await api.get(`${BASE_URL}/summary`, {
        params: { startDate, endDate }
    });
    return response.data;
};

export const getProductWiseSales = async (startDate, endDate) => {
    const response = await api.get(`${BASE_URL}/product-wise`, {
        params: { startDate, endDate }
    });
    return response.data;
};

export const getCategoryWiseSales = async (startDate, endDate) => {
    const response = await api.get(`${BASE_URL}/category-wise`, {
        params: { startDate, endDate }
    });
    return response.data;
};

export const getInvoiceWiseSales = async (startDate, endDate) => {
    const response = await api.get(`${BASE_URL}/invoice-wise`, {
        params: { startDate, endDate }
    });
    return response.data;
};

export const getCustomerWiseSales = async (startDate, endDate) => {
    const response = await api.get(`${BASE_URL}/customer-wise`, {
        params: { startDate, endDate }
    });
    return response.data;
};

export const getSalesReturns = async (startDate, endDate) => {
    const response = await api.get(`${BASE_URL}/returns`, {
        params: { startDate, endDate }
    });
    return response.data;
};