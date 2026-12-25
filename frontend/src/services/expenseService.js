
import api from "./apiService";

// CREATE EXPENSE
export const createExpense = async (expenseData) => {
    const response = await api.post("/expenses", expenseData);
    return response.data;
};

// GET ALL EXPENSES
export const getAllExpenses = async (params = {}) => {
    const response = await api.get("/expenses", { params });
    return response.data;
};

// GET EXPENSE BY ID
export const getExpenseById = async (id) => {
    const response = await api.get(`/expenses/${id}`);
    return response.data;
};

// UPDATE EXPENSE
export const updateExpense = async (id, expenseData) => {
    const response = await api.put(`/expenses/${id}`, expenseData);
    return response.data;
};

// DELETE EXPENSE
export const deleteExpense = async (id) => {
    const response = await api.delete(`/expenses/${id}`);
    return response.data;
};

// GET EXPENSE SUMMARY
export const getExpenseSummary = async (params = {}) => {
    const response = await api.get("/expenses/summary", { params });
    return response.data;
};
