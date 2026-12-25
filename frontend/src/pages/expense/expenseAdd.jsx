
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import {
    createExpense,
    getExpenseById,
    updateExpense,
} from "../../services/expenseService";

import styles from "./expenseAdd.module.css";

const categories = [
    "Rent",
    "Electricity",
    "Water",
    "Internet",
    "Salary",
    "Transport",
    "Fuel",
    "Food",
    "Maintenance",
    "Office Supplies",
    "Packaging",
    "Marketing",
    "Telephone",
    "Bank Charges",
    "Other",
];

const paymentMethods = [
    "Cash",
    "UPI",
    "Bank Transfer",
    "Credit Card",
    "Debit Card",
    "Cheque",
    "Other",
];

const today = () => {
    const date = new Date();
    const offset = date.getTimezoneOffset();

    return new Date(date.getTime() - offset * 60000)
        .toISOString()
        .slice(0, 10);
};

const currentTime = () => {
    const date = new Date();

    return `${String(date.getHours()).padStart(2, "0")}:${String(
        date.getMinutes()
    ).padStart(2, "0")}:00`;
};

const initialForm = {
    expenseName: "",
    category: "",
    description: "",
    amount: "",
    expenseDate: today(),
    expenseTime: currentTime(),
    paymentMethod: "",
    referenceNumber: "",
    notes: "",
};

function AddExpense() {
    const navigate = useNavigate();
    const { id } = useParams();

    const isEdit = Boolean(id);

    const [form, setForm] = useState(initialForm);
    const [loading, setLoading] = useState(false);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");
    const [fieldErrors, setFieldErrors] = useState({});

    useEffect(() => {
        if (!isEdit) return;

        const loadExpense = async () => {
            try {
                setLoading(true);
                setError("");

                const response = await getExpenseById(id);

                setForm({
                    expenseName: response.expenseName || "",
                    category: response.category || "",
                    description: response.description || "",
                    amount: response.amount ?? "",
                    expenseDate: response.expenseDate || today(),
                    expenseTime: response.expenseTime || "",
                    paymentMethod: response.paymentMethod || "",
                    referenceNumber: response.referenceNumber || "",
                    notes: response.notes || "",
                });
            } catch (err) {
                console.error("Failed to load expense:", err);

                setError(
                    err.response?.data?.message ||
                    "Unable to load expense details."
                );
            } finally {
                setLoading(false);
            }
        };

        loadExpense();
    }, [id, isEdit]);

    const handleChange = (e) => {
        const { name, value } = e.target;

        setForm((previous) => ({
            ...previous,
            [name]: value,
        }));

        setFieldErrors((previous) => ({
            ...previous,
            [name]: "",
        }));
    };

    const validateForm = () => {
        const errors = {};

        if (!form.expenseName.trim()) {
            errors.expenseName = "Expense name is required.";
        }

        if (!form.category) {
            errors.category = "Please select a category.";
        }

        if (
            form.amount === "" ||
            !Number.isFinite(Number(form.amount)) ||
            Number(form.amount) <= 0
        ) {
            errors.amount = "Enter a valid amount greater than zero.";
        }

        if (!form.expenseDate) {
            errors.expenseDate = "Expense date is required.";
        }

        if (!form.paymentMethod) {
            errors.paymentMethod = "Please select a payment method.";
        }

        setFieldErrors(errors);

        return Object.keys(errors).length === 0;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        setError("");

        if (!validateForm()) return;

        const payload = {
            expenseName: form.expenseName.trim(),
            category: form.category,
            description: form.description.trim(),
            amount: Number(form.amount),
            expenseDate: form.expenseDate,
            expenseTime: form.expenseTime || null,
            paymentMethod: form.paymentMethod,
            referenceNumber: form.referenceNumber.trim(),
            notes: form.notes.trim(),
        };

        try {
            setSaving(true);

            if (isEdit) {
                await updateExpense(id, payload);
            } else {
                await createExpense(payload);
            }

            navigate("/expenses");
        } catch (err) {
            console.error("Failed to save expense:", err);

            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                "Unable to save expense. Please try again."
            );
        } finally {
            setSaving(false);
        }
    };

    const handleReset = () => {
        if (isEdit) return;

        setForm(initialForm);
        setFieldErrors({});
        setError("");
    };

    if (loading) {
        return (
            <div className={styles.loadingPage}>
                <div className={styles.loader}></div>
                <p>Loading expense details...</p>
            </div>
        );
    }

    return (
        <div className={styles.page}>
            {/* HEADER */}
            <div className={styles.header}>
                <div>
                    <div className={styles.breadcrumb}>
                        Dashboard <span>/</span>
                        <button onClick={() => navigate("/expenses")}>
                            Expenses
                        </button>
                        <span>/</span>
                        {isEdit ? "Edit Expense" : "Add Expense"}
                    </div>

                    <h1>{isEdit ? "Edit Expense" : "Add Expense"}</h1>

                    <p>
                        {isEdit
                            ? "Update the expense information."
                            : "Record a new business expense."}
                    </p>
                </div>

                <button
                    type="button"
                    className={styles.backButton}
                    onClick={() => navigate("/expenses")}
                >
                    ← Back to Expenses
                </button>
            </div>

            {/* ERROR */}
            {error && (
                <div className={styles.errorBanner}>
                    <span>{error}</span>
                    <button
                        type="button"
                        onClick={() => setError("")}
                    >
                        ×
                    </button>
                </div>
            )}

            <form
                className={styles.form}
                onSubmit={handleSubmit}
                noValidate
            >
                {/* EXPENSE INFORMATION */}
                <section className={styles.formSection}>
                    <div className={styles.sectionHeader}>
                        <div className={styles.sectionIcon}>₹</div>

                        <div>
                            <h2>Expense Information</h2>
                            <p>Enter the basic expense details.</p>
                        </div>
                    </div>

                    <div className={styles.formGrid}>
                        <div className={styles.field}>
                            <label>
                                Expense Name <span>*</span>
                            </label>

                            <input
                                type="text"
                                name="expenseName"
                                value={form.expenseName}
                                onChange={handleChange}
                                placeholder="e.g. Shop Electricity Bill"
                                maxLength={150}
                                className={
                                    fieldErrors.expenseName
                                        ? styles.invalid
                                        : ""
                                }
                            />

                            {fieldErrors.expenseName && (
                                <small className={styles.fieldError}>
                                    {fieldErrors.expenseName}
                                </small>
                            )}
                        </div>

                        <div className={styles.field}>
                            <label>
                                Category <span>*</span>
                            </label>

                            <select
                                name="category"
                                value={form.category}
                                onChange={handleChange}
                                className={
                                    fieldErrors.category
                                        ? styles.invalid
                                        : ""
                                }
                            >
                                <option value="">Select Category</option>

                                {categories.map((item) => (
                                    <option key={item} value={item}>
                                        {item}
                                    </option>
                                ))}
                            </select>

                            {fieldErrors.category && (
                                <small className={styles.fieldError}>
                                    {fieldErrors.category}
                                </small>
                            )}
                        </div>

                        <div className={styles.field}>
                            <label>
                                Amount (₹) <span>*</span>
                            </label>

                            <input
                                type="number"
                                name="amount"
                                value={form.amount}
                                onChange={handleChange}
                                placeholder="Enter amount"
                                min="0.01"
                                step="0.01"
                                className={
                                    fieldErrors.amount
                                        ? styles.invalid
                                        : ""
                                }
                            />

                            {fieldErrors.amount && (
                                <small className={styles.fieldError}>
                                    {fieldErrors.amount}
                                </small>
                            )}
                        </div>

                        <div className={styles.field}>
                            <label>
                                Description
                            </label>

                            <input
                                type="text"
                                name="description"
                                value={form.description}
                                onChange={handleChange}
                                placeholder="Short description"
                                maxLength={500}
                            />
                        </div>
                    </div>
                </section>

                {/* DATE AND PAYMENT */}
                <section className={styles.formSection}>
                    <div className={styles.sectionHeader}>
                        <div className={`${styles.sectionIcon} ${styles.blueIcon}`}>
                            ◷
                        </div>

                        <div>
                            <h2>Date & Payment Details</h2>
                            <p>Record when and how the expense was paid.</p>
                        </div>
                    </div>

                    <div className={styles.formGrid}>
                        <div className={styles.field}>
                            <label>
                                Expense Date <span>*</span>
                            </label>

                            <input
                                type="date"
                                name="expenseDate"
                                value={form.expenseDate}
                                onChange={handleChange}
                                className={
                                    fieldErrors.expenseDate
                                        ? styles.invalid
                                        : ""
                                }
                            />

                            {fieldErrors.expenseDate && (
                                <small className={styles.fieldError}>
                                    {fieldErrors.expenseDate}
                                </small>
                            )}
                        </div>

                        <div className={styles.field}>
                            <label>Expense Time</label>

                            <input
                                type="time"
                                name="expenseTime"
                                value={form.expenseTime?.slice(0, 5) || ""}
                                onChange={(e) =>
                                    setForm((previous) => ({
                                        ...previous,
                                        expenseTime: e.target.value
                                            ? `${e.target.value}:00`
                                            : "",
                                    }))
                                }
                            />
                        </div>

                        <div className={styles.field}>
                            <label>
                                Payment Method <span>*</span>
                            </label>

                            <select
                                name="paymentMethod"
                                value={form.paymentMethod}
                                onChange={handleChange}
                                className={
                                    fieldErrors.paymentMethod
                                        ? styles.invalid
                                        : ""
                                }
                            >
                                <option value="">Select Payment Method</option>

                                {paymentMethods.map((item) => (
                                    <option key={item} value={item}>
                                        {item}
                                    </option>
                                ))}
                            </select>

                            {fieldErrors.paymentMethod && (
                                <small className={styles.fieldError}>
                                    {fieldErrors.paymentMethod}
                                </small>
                            )}
                        </div>

                        <div className={styles.field}>
                            <label>Reference Number</label>

                            <input
                                type="text"
                                name="referenceNumber"
                                value={form.referenceNumber}
                                onChange={handleChange}
                                placeholder="UPI ID / Transaction ID"
                                maxLength={100}
                            />
                        </div>
                    </div>
                </section>

                {/* NOTES */}
                <section className={styles.formSection}>
                    <div className={styles.sectionHeader}>
                        <div className={`${styles.sectionIcon} ${styles.greenIcon}`}>
                            ☰
                        </div>

                        <div>
                            <h2>Additional Notes</h2>
                            <p>Add any additional information.</p>
                        </div>
                    </div>

                    <div className={styles.field}>
                        <label>Notes</label>

                        <textarea
                            name="notes"
                            value={form.notes}
                            onChange={handleChange}
                            placeholder="Enter additional notes..."
                            rows={4}
                            maxLength={1000}
                        />
                    </div>
                </section>

                {/* FORM ACTIONS */}
                <div className={styles.formActions}>
                    <button
                        type="button"
                        className={styles.cancelButton}
                        onClick={() => navigate("/expenses")}
                        disabled={saving}
                    >
                        Cancel
                    </button>

                    {!isEdit && (
                        <button
                            type="button"
                            className={styles.resetButton}
                            onClick={handleReset}
                            disabled={saving}
                        >
                            Reset
                        </button>
                    )}

                    <button
                        type="submit"
                        className={styles.submitButton}
                        disabled={saving}
                    >
                        {saving
                            ? "Saving..."
                            : isEdit
                                ? "Update Expense"
                                : "Save Expense"}
                    </button>
                </div>
            </form>
        </div>
    );
}

export default AddExpense;
