import api from "./apiService";

// PURCHASE SUMMARY
export const getPurchaseSummary = async (startDate, endDate) => {
    const response = await api.get("/reports/purchases/summary", {
        params: { startDate, endDate }
    });

    return response.data;
};

// PRODUCT-WISE PURCHASE REPORT
export const getProductWisePurchases = async (startDate, endDate) => {
    const response = await api.get("/reports/purchases/product-wise", {
        params: { startDate, endDate }
    });

    return response.data;
};

// SUPPLIER-WISE PURCHASE REPORT
export const getSupplierWisePurchases = async (startDate, endDate) => {
    const response = await api.get("/reports/purchases/supplier-wise", {
        params: { startDate, endDate }
    });

    return response.data;
};

// BILL-WISE PURCHASE REPORT
export const getBillWisePurchases = async (startDate, endDate) => {
    const response = await api.get("/reports/purchases/bill-wise", {
        params: { startDate, endDate }
    });

    return response.data;
};