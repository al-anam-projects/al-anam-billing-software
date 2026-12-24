
import api from "../apiService";

const BASE_URL = "/supplier-bills";

// ADD ITEM
const addSupplierBillItem = (billId, itemData) => {
    return api.post(`${BASE_URL}/${billId}/items`, itemData);
};

// GET ALL ITEMS OF A BILL
const getItemsByBillId = (billId) => {
    return api.get(`${BASE_URL}/${billId}/items`);
};

// GET ITEM BY ID
const getSupplierBillItemById = (itemId) => {
    return api.get(`${BASE_URL}/items/${itemId}`);
};

// UPDATE ITEM
const updateSupplierBillItem = (itemId, itemData) => {
    return api.put(`${BASE_URL}/items/${itemId}`, itemData);
};

// DELETE ITEM
const deleteSupplierBillItem = (itemId) => {
    return api.delete(`${BASE_URL}/items/${itemId}`);
};

const supplierBillItemService = {
    addSupplierBillItem,
    getItemsByBillId,
    getSupplierBillItemById,
    updateSupplierBillItem,
    deleteSupplierBillItem
};

export default supplierBillItemService;
