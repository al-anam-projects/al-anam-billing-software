
import api from "../api/axios";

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
