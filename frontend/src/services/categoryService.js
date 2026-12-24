
import api from "./apiService";

const BASE_URL = "/categories";

const categoryService = {

    // GET ACTIVE CATEGORIES
    getAllCategories: (page = 0, size = 10) =>
        api.get(BASE_URL, {
            params: {
                page,
                size,
                sort: "createdAt,desc"
            }
        }),

    // GET ALL CATEGORIES FOR ADMIN
    getAllCategoriesForAdmin: (page = 0, size = 10) =>
        api.get(`${BASE_URL}/all`, {
            params: {
                page,
                size,
                sort: "createdAt,desc"
            }
        }),

    // GET CATEGORY BY ID
    getCategoryById: (id) =>
        api.get(`${BASE_URL}/${id}`),

    // SEARCH CATEGORIES
    searchCategories: (keyword, page = 0, size = 10) =>
        api.get(`${BASE_URL}/search`, {
            params: {
                keyword,
                page,
                size,
                sort: "createdAt,desc"
            }
        }),

    // CREATE CATEGORY
    createCategory: (data) =>
        api.post(BASE_URL, data, {
            headers: {
                "Content-Type": "multipart/form-data"
            }
        }),

    // UPDATE CATEGORY
    updateCategory: (id, data) =>
        api.put(`${BASE_URL}/${id}`, data, {
            headers: {
                "Content-Type": "multipart/form-data"
            }
        }),

    // ACTIVATE / DEACTIVATE
    toggleCategoryStatus: (id) =>
        api.patch(`${BASE_URL}/${id}/toggle-status`),

    // REMOVE CATEGORY IMAGE
    deleteCategoryImage: (id) =>
        api.delete(`${BASE_URL}/${id}/image`)
};

export default categoryService;
