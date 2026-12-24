
import api from "./apiService";

// GET ALL ITEMS BY RETURN ID
export const getSalesReturnItems = async (returnId) => {
    const response = await api.get(
        `/api/alanam-billing/sales-return-items/return/${returnId}`
    );

    return response.data;
};

// GET SINGLE RETURN ITEM
export const getSalesReturnItemById = async (returnId, itemId) => {
    const response = await api.get(
        `/api/alanam-billing/sales-return-items/return/${returnId}/item/${itemId}`
    );

    return response.data;
};
