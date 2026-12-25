
import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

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

const formatCurrency = (value) =>
    new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2,
    }).format(Number(value || 0));

const formatDate = (value) => {
    if (!value) return "-";

    return new Date(value).toLocaleDateString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
    });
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
    const [fromDate, setFromDate] = useState("");
    const [toDate, setToDate] = useState("");

    const [loading, setLoading] = useState(true);
    const [refreshing, setRefreshing] = useState(false);
    const [error, setError] = useState("");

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

            const expenseData =
                Array.isArray(expenseResponse)
                    ? expenseResponse
                    : expenseResponse?.content ||
                      expenseResponse?.data ||
                      [];

            setExpenses(
                Array.isArray(expenseData) ? expenseData : []
            );

            setSummary({
                totalExpenses:
                    summaryResponse?.totalExpenses || 0,

                totalAmount:
                    summaryResponse?.totalAmount || 0,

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

    const handleRefresh = () => {
        setRefreshing(true);
        loadExpenses();
    };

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

    const handleClearFilters = () => {
        setSearch("");
        setCategory("");
        setFromDate("");
        setToDate("");
    };

    const hasFilters =
        search || category || fromDate || toDate;

    const categoryEntries = Object.entries(
        summary.categoryWiseTotal || {}
    ).sort((a, b) => Number(b[1]) - Number(a[1]));

    return (
        <div className={styles.page}>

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
                            {formatCurrency(summary.totalAmount)}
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

                        <h2>{summary.totalExpenses}</h2>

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
                        <p>Search and filter your expenses.</p>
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
                        <label>From Date</label>

                        <input
                            type="date"
                            value={fromDate}
                            max={toDate || undefined}
                            onChange={(e) => setFromDate(e.target.value)}
                        />
                    </div>

                    <div>
                        <label>To Date</label>

                        <input
                            type="date"
                            value={toDate}
                            min={fromDate || undefined}
                            onChange={(e) => setToDate(e.target.value)}
                        />
                    </div>
                </div>
            </section>

            {/* EXPENSE TABLE */}
            <section className={styles.tableSection}>
                <div className={styles.tableHeader}>
                    <h2>All Expenses</h2>

                    <span>
                        {expenses.length} Records
                    </span>
                </div>

                {loading ? (
                    <div className={styles.loading}>
                        <div className={styles.loader}></div>
                        <p>Loading expenses...</p>
                    </div>
                ) : expenses.length === 0 ? (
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
                                {expenses.map((expense) => (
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
                                                    onClick={() => handleDelete(expense)}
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

        </div>
    );
}

export default Expenses;
