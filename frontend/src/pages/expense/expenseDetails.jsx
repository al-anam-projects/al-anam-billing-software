
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import {
    getExpenseById,
    deleteExpense,
} from "../../services/expenseService";

import styles from "./expenseDetails.module.css";

const formatCurrency = (value) =>
    new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2,
    }).format(Number(value || 0));

const formatDate = (value) => {
    if (!value) return "-";

    return new Date(`${value}T00:00:00`).toLocaleDateString("en-IN", {
        day: "2-digit",
        month: "long",
        year: "numeric",
    });
};

const formatTime = (value) => {
    if (!value) return "-";

    const [hours, minutes] = value.split(":");
    const date = new Date();
    date.setHours(Number(hours), Number(minutes), 0, 0);

    return date.toLocaleTimeString("en-IN", {
        hour: "2-digit",
        minute: "2-digit",
        hour12: true,
    });
};

function ExpenseDetails() {
    const { id } = useParams();
    const navigate = useNavigate();

    const [expense, setExpense] = useState(null);
    const [loading, setLoading] = useState(true);
    const [deleting, setDeleting] = useState(false);
    const [error, setError] = useState("");

    useEffect(() => {
        const loadExpense = async () => {
            try {
                setLoading(true);
                setError("");

                const response = await getExpenseById(id);
                setExpense(response);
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
    }, [id]);

    const handleDelete = async () => {
        const confirmed = window.confirm(
            "Are you sure you want to delete this expense? This action cannot be undone."
        );

        if (!confirmed) return;

        try {
            setDeleting(true);
            setError("");

            await deleteExpense(id);

            navigate("/expenses", {
                state: {
                    message: "Expense deleted successfully.",
                },
            });
        } catch (err) {
            console.error("Failed to delete expense:", err);

            setError(
                err.response?.data?.message ||
                "Unable to delete expense. Please try again."
            );
        } finally {
            setDeleting(false);
        }
    };

    if (loading) {
        return (
            <div className={styles.loadingPage}>
                <div className={styles.loader}></div>
                <p>Loading expense details...</p>
            </div>
        );
    }

    if (!expense) {
        return (
            <div className={styles.notFound}>
                <div className={styles.notFoundIcon}>₹</div>
                <h2>Expense Not Found</h2>
                <p>
                    {error || "The requested expense could not be found."}
                </p>

                <button onClick={() => navigate("/expenses")}>
                    Back to Expenses
                </button>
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
                        Expense Details
                    </div>

                    <h1>Expense Details</h1>
                    <p>View the complete expense information.</p>
                </div>

                <button
                    className={styles.backButton}
                    onClick={() => navigate("/expenses")}
                >
                    ← Back to Expenses
                </button>
            </div>

            {error && (
                <div className={styles.errorBanner}>
                    {error}
                    <button onClick={() => setError("")}>×</button>
                </div>
            )}

            {/* MAIN CARD */}
            <div className={styles.mainCard}>
                <div className={styles.mainCardHeader}>
                    <div className={styles.expenseIdentity}>
                        <div className={styles.expenseIcon}>₹</div>

                        <div>
                            <h2>{expense.expenseName}</h2>
                            <p>{expense.category || "Uncategorized"}</p>
                        </div>
                    </div>

                    <div className={styles.amountBlock}>
                        <span>Expense Amount</span>
                        <strong>{formatCurrency(expense.amount)}</strong>
                    </div>
                </div>

                <div className={styles.cardDivider}></div>

                {/* INFORMATION GRID */}
                <div className={styles.detailsGrid}>
                    <div className={styles.detailItem}>
                        <span>Expense ID</span>
                        <strong>#{expense.id}</strong>
                    </div>

                    <div className={styles.detailItem}>
                        <span>Category</span>
                        <strong>{expense.category || "-"}</strong>
                    </div>

                    <div className={styles.detailItem}>
                        <span>Expense Date</span>
                        <strong>{formatDate(expense.expenseDate)}</strong>
                    </div>

                    <div className={styles.detailItem}>
                        <span>Expense Time</span>
                        <strong>{formatTime(expense.expenseTime)}</strong>
                    </div>

                    <div className={styles.detailItem}>
                        <span>Payment Method</span>
                        <strong>
                            {expense.paymentMethod || "-"}
                        </strong>
                    </div>

                    <div className={styles.detailItem}>
                        <span>Reference Number</span>
                        <strong className={styles.reference}>
                            {expense.referenceNumber || "-"}
                        </strong>
                    </div>

                    <div className={styles.detailItem}>
                        <span>Created At</span>
                        <strong>
                            {expense.createdAt
                                ? new Date(expense.createdAt).toLocaleString("en-IN")
                                : "-"}
                        </strong>
                    </div>

                    <div className={styles.detailItem}>
                        <span>Last Updated</span>
                        <strong>
                            {expense.updatedAt
                                ? new Date(expense.updatedAt).toLocaleString("en-IN")
                                : "-"}
                        </strong>
                    </div>
                </div>
            </div>

            {/* DESCRIPTION */}
            <div className={styles.infoCard}>
                <div className={styles.sectionHeading}>
                    <div className={styles.headingIcon}>☰</div>
                    <div>
                        <h3>Description</h3>
                        <p>Expense description and additional information.</p>
                    </div>
                </div>

                <div className={styles.descriptionContent}>
                    {expense.description || "No description provided."}
                </div>
            </div>

            {/* NOTES */}
            <div className={styles.infoCard}>
                <div className={styles.sectionHeading}>
                    <div className={`${styles.headingIcon} ${styles.noteIcon}`}>
                        ✎
                    </div>
                    <div>
                        <h3>Additional Notes</h3>
                        <p>Extra information recorded for this expense.</p>
                    </div>
                </div>

                <div className={styles.descriptionContent}>
                    {expense.notes || "No additional notes."}
                </div>
            </div>

            {/* RECEIPT */}
            {expense.receiptUrl && (
                <div className={styles.infoCard}>
                    <div className={styles.sectionHeading}>
                        <div className={`${styles.headingIcon} ${styles.receiptIcon}`}>
                            ▤
                        </div>
                        <div>
                            <h3>Expense Receipt</h3>
                            <p>Uploaded receipt or supporting document.</p>
                        </div>
                    </div>

                    <a
                        href={expense.receiptUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className={styles.receiptLink}
                    >
                        View Receipt ↗
                    </a>
                </div>
            )}

            {/* ACTIONS */}
            <div className={styles.actionBar}>
                <button
                    className={styles.editButton}
                    onClick={() => navigate(`/expenses/edit/${expense.id}`)}
                >
                    ✎ Edit Expense
                </button>

                <button
                    className={styles.deleteButton}
                    onClick={handleDelete}
                    disabled={deleting}
                >
                    {deleting ? "Deleting..." : "Delete Expense"}
                </button>
            </div>
        </div>
    );
}

export default ExpenseDetails;
