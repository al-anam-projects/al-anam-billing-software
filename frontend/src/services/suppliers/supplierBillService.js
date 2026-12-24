
import api from "../apiService";

const BASE_URL = "/supplier-bills";

// CREATE SUPPLIER BILL
const createSupplierBill = (billData) => {
    return api.post(BASE_URL, billData, {
        headers: {
            "Content-Type": "multipart/form-data"
        }
    });
};

// GET ALL SUPPLIER BILLS WITH PAGINATION
const getAllSupplierBills = (page = 0, size = 10) => {
    return api.get(BASE_URL, {
        params: {
            page,
            size
        }
    });
};

// GET SUPPLIER BILL BY ID
const getSupplierBillById = (id) => {
    return api.get(`${BASE_URL}/${id}`);
};

// GET BILLS BY SUPPLIER WITH PAGINATION
const getBillsBySupplier = (supplierId, page = 0, size = 10) => {
    return api.get(`${BASE_URL}/supplier/${supplierId}`, {
        params: {
            page,
            size
        }
    });
};

// SEARCH SUPPLIER BILLS BY INVOICE NUMBER
const searchSupplierBills = (invoiceNumber, page = 0, size = 10) => {
    return api.get(`${BASE_URL}/search`, {
        params: {
            invoiceNumber,
            page,
            size
        }
    });
};

// UPDATE BILL DETAILS
const updateSupplierBill = (id, billData) => {
    return api.put(`${BASE_URL}/${id}`, billData);
};

// UPDATE BILL IMAGE
const updateSupplierBillImage = (id, billFile) => {
    const formData = new FormData();
    formData.append("billFile", billFile);

    return api.patch(`${BASE_URL}/${id}/image`, formData, {
        headers: {
            "Content-Type": "multipart/form-data"
        }
    });
};

// DELETE SUPPLIER BILL
const deleteSupplierBill = (id) => {
    return api.delete(`${BASE_URL}/${id}`);
};

const supplierBillService = {
    createSupplierBill,
    getAllSupplierBills,
    getSupplierBillById,
    getBillsBySupplier,
    searchSupplierBills,
    updateSupplierBill,
    updateSupplierBillImage,
    deleteSupplierBill
};

export default supplierBillService;
