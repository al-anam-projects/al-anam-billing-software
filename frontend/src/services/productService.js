
import api from "./apiService";

const BASE_URL = "/products";
// ==========================================
// CONVERT PRODUCT DATA TO FORMDATA
// ==========================================

const buildProductFormData = (productData) => {

    if (productData instanceof FormData) {
        return productData;
    }

    const formData = new FormData();

    Object.entries(productData).forEach(([key, value]) => {

        if (key === "specifications") return;

        if (value === null || value === undefined) return;

        if (value instanceof File && value.size === 0) return;

        formData.append(key, value);
    });

    if (Array.isArray(productData.specifications)) {

        productData.specifications.forEach((specification, index) => {

            if (!specification) return;

            formData.append(
                `specifications[${index}].specKey`,
                specification.specKey || ""
            );

            formData.append(
                `specifications[${index}].specValue`,
                specification.specValue || ""
            );
        });
    }

    return formData;
};


// ==========================================
// ADMIN - GET ALL PRODUCTS
// STATUS: ALL / ACTIVE / DISABLED
// ==========================================

const getAllProducts = (
    page = 0,
    size = 10,
    status = "ALL"
) => {

    return api.get(BASE_URL, {
        params: { page, size, status }
    });
};


// ==========================================
// GET PRODUCT BY ID
// ==========================================

const getProductById = (id) => {

    return api.get(`${BASE_URL}/${id}`);
};


// ==========================================
// ADMIN - GET PRODUCTS BY CATEGORY
// ==========================================

const getProductsByCategory = (
    categoryId,
    page = 0,
    size = 10,
    status = "ALL"
) => {

    return api.get(`${BASE_URL}/category/${categoryId}`, {
        params: { page, size, status }
    });
};


// ==========================================
// ADMIN - SEARCH PRODUCTS
// ==========================================

const searchProducts = (
    keyword,
    page = 0,
    size = 10,
    status = "ALL"
) => {

    return api.get(`${BASE_URL}/search`, {
        params: { keyword, page, size, status }
    });
};


// ==========================================
// CREATE PRODUCT
// ==========================================

const createProduct = (productData) => {

    const formData = buildProductFormData(productData);

    return api.post(BASE_URL, formData);
};


// ==========================================
// UPDATE PRODUCT
// ==========================================

const updateProduct = (id, productData) => {

    const formData = buildProductFormData(productData);

    return api.put(`${BASE_URL}/${id}`, formData);
};


// ==========================================
// TOGGLE PRODUCT STATUS
// ==========================================

const toggleProductStatus = (id) => {

    return api.patch(`${BASE_URL}/${id}/toggle-status`);
};


// ==========================================
// DELETE PRODUCT IMAGE
// ==========================================

const deleteProductImage = (id, imageType) => {

    return api.delete(`${BASE_URL}/${id}/images/${imageType}`);
};


// ==========================================
// EXPORT
// ==========================================

const productService = {
    getAllProducts,
    getProductById,
    getProductsByCategory,
    searchProducts,
    createProduct,
    updateProduct,
    toggleProductStatus,
    deleteProductImage
};

export default productService;
