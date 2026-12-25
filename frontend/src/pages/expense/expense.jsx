
import { useCallback, useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import * as XLSX from "xlsx";

import {
    getAllExpenses,
    getExpenseSummary,
    deleteExpense,
} from "../../services/expenseService";

import styles from "./expense.module.css";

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

const formatCurrency = (value) =>
    new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2,
    }).format(Number(value || 0));

const formatDate = (value) => {
    if (!value) return "-";

    const date = new Date(
        /^\d{4}-\d{2}-\d{2}$/.test(String(value))
            ? `${value}T00:00:00`
            : value
    );

    if (Number.isNaN(date.getTime())) return "-";

    return date.toLocaleDateString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
    });
};

const getMonthRange = (monthValue) => {
    if (!monthValue) {
        return {
            fromDate: "",
            toDate: "",
        };
    }

    const [year, month] = monthValue.split("-").map(Number);

    const lastDay = new Date(year, month, 0).getDate();

    return {
        fromDate: `${year}-${String(month).padStart(2, "0")}-01`,
        toDate: `${year}-${String(month).padStart(2, "0")}-${lastDay}`,
    };
};

function Expenses() {
    const navigate = useNavigate();

    const [expenses, setExpenses] = useState([]);

    const [summary, setSummary] = useState({
        totalExpenses: 0,
        totalAmount: 0,
        categoryWiseTotal: {},
    });

    const [search, setSearch] = useState("");
    const [category, setCategory] = useState("");
    const [paymentMethod, setPaymentMethod] = useState("");

    const [month, setMonth] = useState("");
    const [fromDate, setFromDate] = useState("");
    const [toDate, setToDate] = useState("");

    const [loading, setLoading] = useState(true);
    const [refreshing, setRefreshing] = useState(false);

    const [error, setError] = useState("");

    // =========================================
    // LOAD EXPENSES
    // =========================================

    const loadExpenses = useCallback(async () => {
        try {
            setLoading(true);
            setError("");

            const params = {
                search: search.trim() || undefined,
                category: category || undefined,
                fromDate: fromDate || undefined,
                toDate: toDate || undefined,
            };

            const [expenseResponse, summaryResponse] =
                await Promise.all([
                    getAllExpenses(params),
                    getExpenseSummary({
                        category: category || undefined,
                        fromDate: fromDate || undefined,
                        toDate: toDate || undefined,
                    }),
                ]);

            const expenseData = Array.isArray(expenseResponse)
                ? expenseResponse
                : Array.isArray(expenseResponse?.content)
                    ? expenseResponse.content
                    : Array.isArray(expenseResponse?.data)
                        ? expenseResponse.data
                        : [];

            setExpenses(expenseData);

            setSummary({
                totalExpenses:
                    summaryResponse?.totalExpenses ?? 0,

                totalAmount:
                    summaryResponse?.totalAmount ?? 0,

                categoryWiseTotal:
                    summaryResponse?.categoryWiseTotal || {},
            });

        } catch (err) {
            console.error("Failed to load expenses:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load expenses. Please try again."
            );
        } finally {
            setLoading(false);
            setRefreshing(false);
        }
    }, [search, category, fromDate, toDate]);

    useEffect(() => {
        const timer = setTimeout(() => {
            loadExpenses();
        }, 300);

        return () => clearTimeout(timer);
    }, [loadExpenses]);

    // =========================================
    // MONTH FILTER
    // =========================================

    const handleMonthChange = (value) => {
        setMonth(value);

        if (!value) {
            setFromDate("");
            setToDate("");
            return;
        }

        const range = getMonthRange(value);

        setFromDate(range.fromDate);
        setToDate(range.toDate);
    };

    const handleFromDateChange = (value) => {
        setMonth("");
        setFromDate(value);
    };

    const handleToDateChange = (value) => {
        setMonth("");
        setToDate(value);
    };

    // =========================================
    // PAYMENT METHOD FILTER
    // =========================================

    const filteredExpenses = useMemo(() => {
        let result = [...expenses];

        if (paymentMethod) {
            result = result.filter(
                (expense) =>
                    String(expense.paymentMethod || "").toLowerCase() ===
                    paymentMethod.toLowerCase()
            );
        }

        return result;
    }, [expenses, paymentMethod]);

    // =========================================
    // FILTERED SUMMARY
    // =========================================

    const filteredSummary = useMemo(() => {
        const categoryTotals = {};

        let totalAmount = 0;

        filteredExpenses.forEach((expense) => {
            const amount = Number(expense.amount || 0);

            totalAmount += amount;

            const name = expense.category || "Other";

            categoryTotals[name] =
                (categoryTotals[name] || 0) + amount;
        });

        return {
            totalExpenses: filteredExpenses.length,
            totalAmount,
            categoryWiseTotal: categoryTotals,
        };
    }, [filteredExpenses]);

    const categoryEntries = Object.entries(
        filteredSummary.categoryWiseTotal || {}
    ).sort((a, b) => Number(b[1]) - Number(a[1]));

    // =========================================
    // REFRESH
    // =========================================

    const handleRefresh = () => {
        setRefreshing(true);
        loadExpenses();
    };

    // =========================================
    // DELETE EXPENSE
    // =========================================

    const handleDelete = async (expense) => {
        const confirmed = window.confirm(
            `Are you sure you want to delete "${expense.expenseName}"?`
        );

        if (!confirmed) return;

        try {
            await deleteExpense(expense.id);

            await loadExpenses();

        } catch (err) {
            console.error("Failed to delete expense:", err);

            setError(
                err.response?.data?.message ||
                "Unable to delete expense."
            );
        }
    };

    // =========================================
    // CLEAR FILTERS
    // =========================================

    const handleClearFilters = () => {
        setSearch("");
        setCategory("");
        setPaymentMethod("");
        setMonth("");
        setFromDate("");
        setToDate("");
    };

    const hasFilters =
        search ||
        category ||
        paymentMethod ||
        month ||
        fromDate ||
        toDate;

    // =========================================
    // EXPORT EXPENSES TO EXCEL
    // =========================================

    const handleExcelExport = () => {
        if (filteredExpenses.length === 0) {
            setError("No expense records available to export.");
            return;
        }

        try {
            setError("");

            const exportData = filteredExpenses.map(
                (expense, index) => ({
                    "Sl.No": index + 1,

                    "Expense Name":
                        expense.expenseName || "",

                    "Category":
                        expense.category || "",

                    "Description":
                        expense.description || "",

                    "Expense Date":
                        expense.expenseDate || "",

                    "Expense Time":
                        expense.expenseTime || "",

                    "Payment Method":
                        expense.paymentMethod || "",

                    "Reference Number":
                        expense.referenceNumber || "",

                    "Amount":
                        Number(expense.amount || 0),

                    "Notes":
                        expense.notes || "",
                })
            );

            const worksheet =
                XLSX.utils.json_to_sheet(exportData);

            worksheet["!cols"] = [
                { wch: 8 },
                { wch: 25 },
                { wch: 20 },
                { wch: 35 },
                { wch: 15 },
                { wch: 15 },
                { wch: 18 },
                { wch: 22 },
                { wch: 15 },
                { wch: 30 },
            ];

            const workbook = XLSX.utils.book_new();

            XLSX.utils.book_append_sheet(
                workbook,
                worksheet,
                "Expenses"
            );

            const fileName =
                `VYLUX_Expenses_${fromDate || "All"}_to_${toDate || "All"}.xlsx`;

            XLSX.writeFile(workbook, fileName);

        } catch (err) {
            console.error("Excel export failed:", err);

            setError("Unable to export expenses to Excel.");
        }
    };

    // =========================================
    // PRINT EXPENSES
    // =========================================

    const handlePrintExpenses = () => {
        if (!fromDate || !toDate) {
            setError(
                "Please select both From Date and To Date before printing."
            );
            return;
        }

        if (fromDate > toDate) {
            setError("From Date cannot be after To Date.");
            return;
        }

        if (filteredExpenses.length === 0) {
            setError(
                "No expenses available to print for the selected filters."
            );
            return;
        }

        setError("");
        window.print();
    };

    // =========================================
    // PRINT TOTAL
    // =========================================

    const printTotal = filteredExpenses.reduce(
        (total, expense) =>
            total + Number(expense.amount || 0),
        0
    );

    // =========================================
    // UI
    // =========================================

    return (
        <div className={styles.page}>

            {/* PRINT STYLES */}
            <style>{`
                @media print {
                    @page {
                        size: A4 portrait;
                        margin: 12mm;
                    }

                    body * {
                        visibility: hidden !important;
                    }

                    .expense-print-only,
                    .expense-print-only * {
                        visibility: visible !important;
                    }

                    .expense-print-only {
                        display: block !important;
                        position: absolute !important;
                        left: 0 !important;
                        top: 0 !important;
                        width: 100% !important;
                        color: #000 !important;
                        background: #fff !important;
                        font-family: Arial, sans-serif !important;
                    }
                }

                .expense-print-only {
                    display: none;
                }

                .expense-print-only table {
                    width: 100%;
                    border-collapse: collapse;
                    font-size: 10px;
                }

                .expense-print-only th,
                .expense-print-only td {
                    border: 1px solid #555;
                    padding: 7px;
                    text-align: left;
                }

                .expense-print-only th {
                    background: #eee;
                }

                .expense-print-only .print-number {
                    text-align: right;
                }

                .expense-print-only .print-heading {
                    text-align: center;
                    margin-bottom: 20px;
                }

                .expense-print-only .print-total {
                    text-align: right;
                    margin-top: 16px;
                    font-size: 15px;
                    font-weight: bold;
                }
            `}</style>

            {/* PAGE HEADER */}

            <div className={styles.header}>
                <div>
                    <div className={styles.breadcrumb}>
                        Dashboard <span>/</span> Expenses
                    </div>

                    <h1>Expenses</h1>

                    <p>
                        Track and manage your business expenses.
                    </p>
                </div>

                <div className={styles.headerActions}>

                    <button
                        className={styles.secondaryButton}
                        onClick={handleRefresh}
                        disabled={refreshing}
                    >
                        {refreshing ? "Refreshing..." : "↻ Refresh"}
                    </button>

                    <button
                        type="button"
                        className={styles.secondaryButton}
                        onClick={handleExcelExport}
                    >
                        ↓ Export Excel
                    </button>

                    <button
                        type="button"
                        className={styles.secondaryButton}
                        onClick={handlePrintExpenses}
                    >
                        Print Expenses
                    </button>

                    <button
                        className={styles.primaryButton}
                        onClick={() => navigate("/expenses/add")}
                    >
                        + Add Expense
                    </button>

                </div>
            </div>

            {/* ERROR */}

            {error && (
                <div className={styles.errorBanner}>
                    <span>{error}</span>

                    <button onClick={() => setError("")}>
                        ×
                    </button>
                </div>
            )}

            {/* SUMMARY CARDS */}

            <section className={styles.summaryGrid}>

                <div className={styles.summaryCard}>
                    <div className={styles.summaryIcon}>
                        <span>₹</span>
                    </div>

                    <div>
                        <p>Total Expense Amount</p>

                        <h2>
                            {formatCurrency(filteredSummary.totalAmount)}
                        </h2>

                        <small>Based on selected filters</small>
                    </div>
                </div>

                <div className={styles.summaryCard}>
                    <div className={`${styles.summaryIcon} ${styles.blueIcon}`}>
                        <span>#</span>
                    </div>

                    <div>
                        <p>Total Expense Records</p>

                        <h2>{filteredSummary.totalExpenses}</h2>

                        <small>Based on selected filters</small>
                    </div>
                </div>

                <div className={styles.summaryCard}>
                    <div className={`${styles.summaryIcon} ${styles.greenIcon}`}>
                        <span>▤</span>
                    </div>

                    <div>
                        <p>Expense Categories</p>

                        <h2>{categoryEntries.length}</h2>

                        <small>Categories with recorded expenses</small>
                    </div>
                </div>

            </section>

            {/* CATEGORY SUMMARY */}

            {categoryEntries.length > 0 && (
                <section className={styles.categorySection}>

                    <div className={styles.sectionHeading}>
                        <div>
                            <h2>Category-wise Expenses</h2>
                            <p>Expense distribution by category</p>
                        </div>
                    </div>

                    <div className={styles.categoryGrid}>
                        {categoryEntries.map(([name, amount]) => (
                            <div
                                className={styles.categoryCard}
                                key={name}
                            >
                                <span>{name}</span>

                                <strong>
                                    {formatCurrency(amount)}
                                </strong>
                            </div>
                        ))}
                    </div>

                </section>
            )}

            {/* FILTERS */}

            <section className={styles.filterSection}>

                <div className={styles.filterHeading}>
                    <div>
                        <h2>Expense Records</h2>
                        <p>
                            Filter by month, category, payment method or date.
                        </p>
                    </div>

                    {hasFilters && (
                        <button
                            className={styles.clearButton}
                            onClick={handleClearFilters}
                        >
                            Clear Filters
                        </button>
                    )}
                </div>

                <div className={styles.filters}>

                    <div className={styles.searchBox}>
                        <label>Search</label>

                        <input
                            type="text"
                            placeholder="Search expense name..."
                            value={search}
                            onChange={(e) => setSearch(e.target.value)}
                        />
                    </div>

                    <div>
                        <label>Month Wise</label>

                        <input
                            type="month"
                            value={month}
                            onChange={(e) =>
                                handleMonthChange(e.target.value)
                            }
                        />
                    </div>

                    <div>
                        <label>Category</label>

                        <select
                            value={category}
                            onChange={(e) => setCategory(e.target.value)}
                        >
                            <option value="">All Categories</option>

                            {categories.map((item) => (
                                <option key={item} value={item}>
                                    {item}
                                </option>
                            ))}
                        </select>
                    </div>

                    <div>
                        <label>Payment Method</label>

                        <select
                            value={paymentMethod}
                            onChange={(e) =>
                                setPaymentMethod(e.target.value)
                            }
                        >
                            <option value="">All Payment Methods</option>

                            {paymentMethods.map((item) => (
                                <option key={item} value={item}>
                                    {item}
                                </option>
                            ))}
                        </select>
                    </div>

                    <div>
                        <label>From Date</label>

                        <input
                            type="date"
                            value={fromDate}
                            max={toDate || undefined}
                            onChange={(e) =>
                                handleFromDateChange(e.target.value)
                            }
                        />
                    </div>

                    <div>
                        <label>To Date</label>

                        <input
                            type="date"
                            value={toDate}
                            min={fromDate || undefined}
                            onChange={(e) =>
                                handleToDateChange(e.target.value)
                            }
                        />
                    </div>

                </div>
            </section>

            {/* EXPENSE TABLE */}

            <section className={styles.tableSection}>

                <div className={styles.tableHeader}>
                    <h2>All Expenses</h2>

                    <span>
                        {filteredExpenses.length} Records
                    </span>
                </div>

                {loading ? (
                    <div className={styles.loading}>
                        <div className={styles.loader}></div>
                        <p>Loading expenses...</p>
                    </div>
                ) : filteredExpenses.length === 0 ? (
                    <div className={styles.emptyState}>
                        <div className={styles.emptyIcon}>₹</div>

                        <h3>No expenses found</h3>

                        <p>
                            Add a new expense or change your filters.
                        </p>

                        <button
                            className={styles.primaryButton}
                            onClick={() => navigate("/expenses/add")}
                        >
                            + Add First Expense
                        </button>
                    </div>
                ) : (
                    <div className={styles.tableWrapper}>

                        <table className={styles.expenseTable}>

                            <thead>
                                <tr>
                                    <th>Expense</th>
                                    <th>Category</th>
                                    <th>Date</th>
                                    <th>Payment Method</th>
                                    <th>Reference</th>
                                    <th className={styles.right}>Amount</th>
                                    <th className={styles.center}>Actions</th>
                                </tr>
                            </thead>

                            <tbody>
                                {filteredExpenses.map((expense) => (
                                    <tr key={expense.id}>

                                        <td>
                                            <div className={styles.expenseName}>
                                                <strong>
                                                    {expense.expenseName}
                                                </strong>

                                                {expense.description && (
                                                    <small>
                                                        {expense.description}
                                                    </small>
                                                )}
                                            </div>
                                        </td>

                                        <td>
                                            <span className={styles.categoryBadge}>
                                                {expense.category}
                                            </span>
                                        </td>

                                        <td>
                                            {formatDate(expense.expenseDate)}
                                        </td>

                                        <td>
                                            <span className={styles.paymentBadge}>
                                                {expense.paymentMethod}
                                            </span>
                                        </td>

                                        <td>
                                            {expense.referenceNumber || "-"}
                                        </td>

                                        <td className={styles.right}>
                                            <strong className={styles.amount}>
                                                {formatCurrency(expense.amount)}
                                            </strong>
                                        </td>

                                        <td>
                                            <div className={styles.actions}>

                                                <button
                                                    title="View"
                                                    onClick={() =>
                                                        navigate(`/expenses/${expense.id}`)
                                                    }
                                                >
                                                    View
                                                </button>

                                                <button
                                                    title="Edit"
                                                    onClick={() =>
                                                        navigate(`/expenses/edit/${expense.id}`)
                                                    }
                                                >
                                                    Edit
                                                </button>

                                                <button
                                                    className={styles.deleteAction}
                                                    title="Delete"
                                                    onClick={() =>
                                                        handleDelete(expense)
                                                    }
                                                >
                                                    Delete
                                                </button>

                                            </div>
                                        </td>

                                    </tr>
                                ))}
                            </tbody>

                        </table>

                    </div>
                )}

            </section>

            {/* PRINT REPORT */}

            <div className="expense-print-only">

                <div className="print-heading">
                    <h1>VYLUX ELECTRICALS</h1>

                    <h2>EXPENSE REPORT</h2>

                    <p>
                        Period: {formatDate(fromDate)} - {formatDate(toDate)}
                    </p>

                    {category && (
                        <p>Category: {category}</p>
                    )}

                    {paymentMethod && (
                        <p>Payment Method: {paymentMethod}</p>
                    )}
                </div>

                <table>
                    <thead>
                        <tr>
                            <th>Sl.No</th>
                            <th>Expense Name</th>
                            <th>Category</th>
                            <th>Date</th>
                            <th>Payment Method</th>
                            <th>Reference</th>
                            <th className="print-number">Amount (₹)</th>
                        </tr>
                    </thead>

                    <tbody>
                        {filteredExpenses.map((expense, index) => (
                            <tr key={expense.id}>
                                <td>{index + 1}</td>

                                <td>{expense.expenseName}</td>

                                <td>{expense.category}</td>

                                <td>
                                    {formatDate(expense.expenseDate)}
                                </td>

                                <td>{expense.paymentMethod}</td>

                                <td>{expense.referenceNumber || "-"}</td>

                                <td className="print-number">
                                    {Number(expense.amount || 0).toLocaleString(
                                        "en-IN",
                                        {
                                            maximumFractionDigits: 2,
                                        }
                                    )}
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>

                <div className="print-total">
                    Total Expenses: {formatCurrency(printTotal)}
                </div>

                <p style={{ textAlign: "center", marginTop: "30px" }}>
                    This is a computer-generated expense report.
                </p>

            </div>

        </div>
    );
}

export default Expenses;
