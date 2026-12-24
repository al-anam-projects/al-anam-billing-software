
import api from "./apiService";

// CREATE SALES INVOICE
export const createSalesInvoice = async (invoiceData) => {
    const response = await api.post(
        "/sales-invoices",
        invoiceData
    );

    return response.data;
};

// GET ALL SALES INVOICES
export const getAllSalesInvoices = async () => {
    const response = await api.get(
        "/sales-invoices"
    );

    return response.data;
};

// GET SALES INVOICE BY ID
export const getSalesInvoiceById = async (invoiceId) => {
    const response = await api.get(
        `/sales-invoices/${invoiceId}`
    );

    return response.data;
};

// GET SALES INVOICE ITEMS
export const getSalesInvoiceItems = async (invoiceId) => {
    const response = await api.get(
        `/sales-invoice-items/invoice/${invoiceId}`
    );

    return response.data;
};
