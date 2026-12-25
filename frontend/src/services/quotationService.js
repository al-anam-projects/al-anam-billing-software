
import api from "./apiService";

// CREATE QUOTATION
export const createQuotation = async (quotationData) => {
    const response = await api.post("/quotations", quotationData);
    return response.data;
};

// GET ALL QUOTATIONS
export const getAllQuotations = async () => {
    const response = await api.get("/quotations");
    return response.data;
};

// GET QUOTATION BY ID
export const getQuotationById = async (quotationId) => {
    const response = await api.get(`/quotations/${quotationId}`);
    return response.data;
};

// UPDATE QUOTATION
export const updateQuotation = async (quotationId, quotationData) => {
    const response = await api.put(
        `/quotations/${quotationId}`,
        quotationData
    );
    return response.data;
};

// DELETE QUOTATION
export const deleteQuotation = async (quotationId) => {
    const response = await api.delete(`/quotations/${quotationId}`);
    return response.data;
};

// CONVERT QUOTATION TO SALES INVOICE
export const convertQuotation = async (quotationId) => {
    const response = await api.post(
        `/quotations/${quotationId}/convert`
    );
    return response.data;
};
