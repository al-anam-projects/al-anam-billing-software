
import api from "./apiService";

const BASE_URL = "/customer-payments";

// ADD PAYMENT
export const addCustomerPayment = async (invoiceId, paymentData) => {
    const response = await api.post(
        `${BASE_URL}/invoice/${invoiceId}`,
        paymentData
    );

    return response.data;
};

// GET ALL CUSTOMER PAYMENTS
export const getAllCustomerPayments = async () => {
    const response = await api.get(BASE_URL);

    return response.data;
};

// GET PAYMENT BY ID
export const getCustomerPaymentById = async (paymentId) => {
    const response = await api.get(`${BASE_URL}/${paymentId}`);

    return response.data;
};
