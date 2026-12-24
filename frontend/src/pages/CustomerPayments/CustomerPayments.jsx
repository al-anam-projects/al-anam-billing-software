
import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";

import styles from "./CustomerPayments.module.css";
import {
    getAllCustomerPayments,
} from "../../services/customerPaymentService";

const money = (value) =>
    Number(value || 0).toLocaleString("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2,
    });

const formatDate = (value) => {
    if (!value) return "-";

    const date = new Date(
        /^\d{4}-\d{2}-\d{2}$/.test(value)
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

const CustomerPayments = () => {
    const navigate = useNavigate();

    const [payments, setPayments] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [search, setSearch] = useState("");
    const [paymentMethod, setPaymentMethod] = useState("ALL");
    const [startDate, setStartDate] = useState("");
    const [endDate, setEndDate] = useState("");

    // LOAD CUSTOMER PAYMENTS
    const loadPayments = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await getAllCustomerPayments();

            const paymentList = Array.isArray(data)
                ? data
                : Array.isArray(data?.content)
                    ? data.content
                    : [];

            setPayments(paymentList);

        } catch (err) {
            console.error(
                "Failed to load customer payments:",
                err
            );

            setError(
                err.response?.data?.message ||
                "Unable to load customer payments."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadPayments();
    }, []);

    // FILTER PAYMENTS
    const filteredPayments = useMemo(() => {
        return payments.filter((payment) => {
            const customerName =
                payment.customerName || "";

            const invoiceNumber =
                payment.invoiceNumber || "";

            const reference =
                payment.transactionReference || "";

            const searchText =
                `${customerName} ${invoiceNumber} ${reference}`
                    .toLowerCase();

            const matchesSearch = searchText.includes(
                search.trim().toLowerCase()
            );

            const matchesMethod =
                paymentMethod === "ALL" ||
                payment.paymentMethod === paymentMethod;

            const paymentDate =
                payment.paymentDate || "";

            const matchesStart =
                !startDate || paymentDate >= startDate;

            const matchesEnd =
                !endDate || paymentDate <= endDate;

            return (
                matchesSearch &&
                matchesMethod &&
                matchesStart &&
                matchesEnd
            );
        });
    }, [
        payments,
        search,
        paymentMethod,
        startDate,
        endDate,
    ]);

    // COMPLETED PAYMENTS ONLY
    const completedPayments = filteredPayments.filter(
        (payment) =>
            payment.paymentStatus === "COMPLETED"
    );

    // TOTAL RECEIVED
    const totalReceived = completedPayments.reduce(
        (total, payment) =>
            total + Number(payment.amount || 0),
        0
    );

    // CLEAR FILTERS
    const clearFilters = () => {
        setSearch("");
        setPaymentMethod("ALL");
        setStartDate("");
        setEndDate("");
    };

    // OPEN PAYMENT DETAILS
    const handleViewPayment = (paymentId) => {
        navigate(`/customer-payments/${paymentId}`);
    };

    return (
        <div className={styles.page}>

            {/* HEADER */}
            <div className={styles.header}>
                <div>
                    <div className={styles.breadcrumb}>
                        Dashboard <span>/</span> Customer Payments
                    </div>

                    <h1>Customer Payments</h1>

                    <p>
                        View and manage all payments received from customers.
                    </p>
                </div>

                <button
                    className={styles.refreshButton}
                    onClick={loadPayments}
                    disabled={loading}
                >
                    ↻ Refresh
                </button>
            </div>

            {/* SUMMARY */}
            <div className={styles.summaryGrid}>

                <div className={styles.summaryCard}>
                    <span>Total Payment Records</span>

                    <strong>
                        {filteredPayments.length}
                    </strong>
                </div>

                <div className={styles.summaryCard}>
                    <span>Completed Payments</span>

                    <strong>
                        {completedPayments.length}
                    </strong>
                </div>

                <div className={styles.summaryCard}>
                    <span>Total Amount Received</span>

                    <strong>
                        {money(totalReceived)}
                    </strong>
                </div>

            </div>

            {/* PAYMENT RECORDS */}
            <div className={styles.card}>

                <div className={styles.filterHeader}>
                    <div>
                        <h2>Payment Records</h2>

                        <p>
                            Search and filter customer payment transactions.
                        </p>
                    </div>

                    <button
                        className={styles.clearButton}
                        onClick={clearFilters}
                    >
                        Clear Filters
                    </button>
                </div>

                {/* FILTERS */}
                <div className={styles.filters}>

                    <input
                        type="text"
                        placeholder="Search customer, invoice or reference..."
                        value={search}
                        onChange={(e) =>
                            setSearch(e.target.value)
                        }
                    />

                    <select
                        value={paymentMethod}
                        onChange={(e) =>
                            setPaymentMethod(e.target.value)
                        }
                    >
                        <option value="ALL">
                            All Payment Methods
                        </option>

                        <option value="CASH">
                            Cash
                        </option>

                        <option value="UPI">
                            UPI
                        </option>

                        <option value="BANK_TRANSFER">
                            Bank Transfer
                        </option>
                    </select>

                    <input
                        type="date"
                        value={startDate}
                        onChange={(e) =>
                            setStartDate(e.target.value)
                        }
                        aria-label="Start date"
                    />

                    <input
                        type="date"
                        value={endDate}
                        onChange={(e) =>
                            setEndDate(e.target.value)
                        }
                        min={startDate || undefined}
                        aria-label="End date"
                    />

                </div>

                {/* ERROR */}
                {error && (
                    <div className={styles.error}>
                        {error}

                        <button onClick={loadPayments}>
                            Retry
                        </button>
                    </div>
                )}

                {/* TABLE */}
                {loading ? (
                    <div className={styles.loading}>
                        <div className={styles.loader}></div>

                        Loading customer payments...
                    </div>
                ) : (
                    <div className={styles.tableWrapper}>

                        <table className={styles.table}>

                            <thead>
                                <tr>
                                    <th>SN</th>
                                    <th>Date</th>
                                    <th>Customer</th>
                                    <th>Invoice Number</th>
                                    <th>Payment Method</th>
                                    <th>Reference</th>
                                    <th>Status</th>

                                    <th className={styles.right}>
                                        Amount
                                    </th>
                                </tr>
                            </thead>

                            <tbody>

                                {filteredPayments.length === 0 ? (
                                    <tr>
                                        <td
                                            colSpan="8"
                                            className={styles.empty}
                                        >
                                            No customer payments found.
                                        </td>
                                    </tr>
                                ) : (
                                    filteredPayments.map(
                                        (payment, index) => (
                                            <tr
                                                key={payment.id}
                                                onClick={() =>
                                                    handleViewPayment(
                                                        payment.id
                                                    )
                                                }
                                                className={styles.clickableRow}
                                                title="Click to view payment details"
                                            >
                                                <td>
                                                    {index + 1}
                                                </td>

                                                <td>
                                                    {formatDate(
                                                        payment.paymentDate
                                                    )}
                                                </td>

                                                <td>
                                                    <strong>
                                                        {payment.customerName || "-"}
                                                    </strong>
                                                </td>

                                                <td>
                                                    {payment.invoiceNumber || "-"}
                                                </td>

                                                <td>
                                                    <span className={styles.method}>
                                                        {(payment.paymentMethod || "-")
                                                            .replaceAll("_", " ")}
                                                    </span>
                                                </td>

                                                <td>
                                                    {payment.transactionReference || "-"}
                                                </td>

                                                <td>
                                                    {payment.paymentStatus || "-"}
                                                </td>

                                                <td className={styles.amount}>
                                                    {money(payment.amount)}
                                                </td>
                                            </tr>
                                        )
                                    )
                                )}

                            </tbody>

                        </table>

                    </div>
                )}

                {/* FOOTER */}
                {!loading && (
                    <div className={styles.tableFooter}>
                        Showing {filteredPayments.length} of{" "}
                        {payments.length} payments
                    </div>
                )}

            </div>

        </div>
    );
};

export default CustomerPayments;
