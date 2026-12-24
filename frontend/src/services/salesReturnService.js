
import api from "./apiService";

// CREATE SALES RETURN
export const createSalesReturn = async (data) => {
    const response = await api.post("/sales-returns", data);
    return response.data;
};

// GET ALL SALES RETURNS
export const getAllSalesReturns = async () => {
    const response = await api.get("/sales-returns");
    return response.data;
};

// GET SALES RETURN BY ID
export const getSalesReturnById = async (returnId) => {
    const response = await api.get(`/sales-returns/${returnId}`);
    return response.data;
};

// GET SALES RETURNS BY ORIGINAL INVOICE ID
export const getSalesReturnsByInvoiceId = async (invoiceId) => {
    const response = await api.get(
        `/sales-returns/invoice/${invoiceId}`
    );

    return response.data;
};
