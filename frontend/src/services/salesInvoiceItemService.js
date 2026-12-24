import api from "./apiService";

export const getSalesInvoiceItems = async (invoiceId) => {
    const response = await api.get(
        `/sales-invoice-items/invoice/${invoiceId}`
    );

    return response.data;
};

export const getSalesInvoiceItemById = async (invoiceId, itemId) => {
    const response = await api.get(
        `/sales-invoice-items/invoice/${invoiceId}/item/${itemId}`
    );

    return response.data;
};