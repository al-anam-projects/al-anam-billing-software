
import api from "../apiService";

const BASE_URL = "/suppliers";

// CREATE SUPPLIER
const createSupplier = (supplierData) => {
    return api.post(BASE_URL, supplierData);
};

// GET ALL SUPPLIERS WITH PAGINATION
const getAllSuppliers = (page = 0, size = 10) =>
    api.get(BASE_URL, {
        params: {
            page,
            size,
            sort: "createdAt,desc"
        }
    });
    
// GET SUPPLIER BY ID
const getSupplierById = (id) => {
    return api.get(`${BASE_URL}/${id}`);
};

// SEARCH SUPPLIERS WITH PAGINATION
const searchSuppliers = (keyword, page = 0, size = 10) => {
    return api.get(`${BASE_URL}/search`, {
        params: {
            keyword,
            page,
            size
        }
    });
};

// UPDATE SUPPLIER
const updateSupplier = (id, supplierData) => {
    return api.put(`${BASE_URL}/${id}`, supplierData);
};

// TOGGLE SUPPLIER STATUS
const toggleSupplierStatus = (id) => {
    return api.patch(`${BASE_URL}/${id}/toggle-status`);
};

const supplierService = {
    createSupplier,
    getAllSuppliers,
    getSupplierById,
    searchSuppliers,
    updateSupplier,
    toggleSupplierStatus
};

export default supplierService;
