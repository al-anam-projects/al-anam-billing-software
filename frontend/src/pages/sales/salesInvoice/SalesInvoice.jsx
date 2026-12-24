
import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";

import styles from "./SalesInvoice.module.css";
import { getAllSalesInvoices } from "../../../services/salesInvoiceService";

const formatCurrency = (value) =>
    new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2,
    }).format(Number(value || 0));

const formatDate = (value) => {
    if (!value) return "-";

    const date = new Date(value);

    if (Number.isNaN(date.getTime())) return "-";

    return date.toLocaleDateString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
    });
};

const getPaymentStatusClass = (status) => {
    switch (status) {
        case "PAID":
            return styles.paid;
        case "PARTIALLY_PAID":
            return styles.partial;
        case "UNPAID":
            return styles.unpaid;
        default:
            return styles.neutral;
    }
};

const getInvoiceStatusClass = (status) => {
    switch (status) {
        case "CONFIRMED":
            return styles.confirmed;
        case "DRAFT":
            return styles.draft;
        case "CANCELLED":
            return styles.cancelled;
        default:
            return styles.neutral;
    }
};

function SalesInvoice() {
    const navigate = useNavigate();

    const [invoices, setInvoices] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [search, setSearch] = useState("");
    const [paymentFilter, setPaymentFilter] = useState("ALL");
    const [invoiceFilter, setInvoiceFilter] = useState("ALL");
    const [fromDate, setFromDate] = useState("");
    const [toDate, setToDate] = useState("");

    const loadInvoices = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await getAllSalesInvoices();

            // Supports either a normal List response or Spring Page response.
            const invoiceList = Array.isArray(data)
                ? data
                : Array.isArray(data?.content)
                    ? data.content
                    : [];

            setInvoices(invoiceList);
        } catch (err) {
            console.error("Failed to load sales invoices:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load sales invoices. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadInvoices();
    }, []);

    const filteredInvoices = useMemo(() => {
        return invoices.filter((invoice) => {
            const searchValue = search.toLowerCase().trim();

            const matchesSearch =
                !searchValue ||
                String(invoice.invoiceNumber || "")
                    .toLowerCase()
                    .includes(searchValue) ||
                String(invoice.customerName || "")
                    .toLowerCase()
                    .includes(searchValue) ||
                String(invoice.customerPhone || "")
                    .toLowerCase()
                    .includes(searchValue);

            const matchesPayment =
                paymentFilter === "ALL" ||
                invoice.paymentStatus === paymentFilter;

            const matchesInvoice =
                invoiceFilter === "ALL" ||
                invoice.invoiceStatus === invoiceFilter;

            const invoiceDate = invoice.invoiceDate
                ? String(invoice.invoiceDate).slice(0, 10)
                : "";

            const matchesFromDate =
                !fromDate || (invoiceDate && invoiceDate >= fromDate);

            const matchesToDate =
                !toDate || (invoiceDate && invoiceDate <= toDate);

            return (
                matchesSearch &&
                matchesPayment &&
                matchesInvoice &&
                matchesFromDate &&
                matchesToDate
            );
        });
    }, [
        invoices,
        search,
        paymentFilter,
        invoiceFilter,
        fromDate,
        toDate,
    ]);

    const summary = useMemo(() => {
        return invoices.reduce(
            (total, invoice) => {
                total.count += 1;
                total.sales += Number(invoice.grandTotal || 0);
                total.paid += Number(invoice.totalPaid || 0);
                total.outstanding += Number(invoice.balanceDue || 0);

                return total;
            },
            {
                count: 0,
                sales: 0,
                paid: 0,
                outstanding: 0,
            }
        );
    }, [invoices]);

    const clearFilters = () => {
        setSearch("");
        setPaymentFilter("ALL");
        setInvoiceFilter("ALL");
        setFromDate("");
        setToDate("");
    };

    const openInvoice = (invoice) => {
        navigate(`/sales-invoices/${invoice.id}`);
    };

    const handleCreateInvoice = () => {
        navigate("/sales-invoices/create");
    };

    return (
        <div className={styles.page}>

            {/* PAGE HEADER */}

            <div className={styles.pageHeader}>
                <div>
                    <div className={styles.breadcrumb}>
                        Dashboard <span>/</span> Sales Invoices
                    </div>

                    <h1>Sales Invoices</h1>

                    <p>
                        Manage invoices, payments and customer balances.
                    </p>
                </div>

                <div className={styles.headerActions}>
                    <button
                        type="button"
                        className={styles.refreshButton}
                        onClick={loadInvoices}
                        disabled={loading}
                    >
                        <span>↻</span>
                        Refresh
                    </button>

                    <button
                        type="button"
                        className={styles.createButton}
                        onClick={handleCreateInvoice}
                    >
                        <span>＋</span>
                        Create Invoice
                    </button>
                </div>
            </div>


            {/* SUMMARY CARDS */}

            <div className={styles.summaryGrid}>

                <div className={styles.summaryCard}>
                    <div className={styles.summaryTop}>
                        <span>Total Invoices</span>
                        <div className={`${styles.summaryIcon} ${styles.blueIcon}`}>
                            ▤
                        </div>
                    </div>

                    <h2>{summary.count}</h2>
                    <small>All recorded invoices</small>
                </div>

                <div className={styles.summaryCard}>
                    <div className={styles.summaryTop}>
                        <span>Total Sales</span>
                        <div className={`${styles.summaryIcon} ${styles.purpleIcon}`}>
                            ₹
                        </div>
                    </div>

                    <h2>{formatCurrency(summary.sales)}</h2>
                    <small>Total invoice value</small>
                </div>

                <div className={styles.summaryCard}>
                    <div className={styles.summaryTop}>
                        <span>Total Received</span>
                        <div className={`${styles.summaryIcon} ${styles.greenIcon}`}>
                            ✓
                        </div>
                    </div>

                    <h2>{formatCurrency(summary.paid)}</h2>
                    <small>Payments received</small>
                </div>

                <div className={styles.summaryCard}>
                    <div className={styles.summaryTop}>
                        <span>Outstanding</span>
                        <div className={`${styles.summaryIcon} ${styles.orangeIcon}`}>
                            ◷
                        </div>
                    </div>

                    <h2>{formatCurrency(summary.outstanding)}</h2>
                    <small>Pending customer balances</small>
                </div>

            </div>


            {/* INVOICE TABLE CARD */}

            <div className={styles.tableCard}>

                <div className={styles.tableHeader}>
                    <div>
                        <h2>All Invoices</h2>
                        <p>
                            {filteredInvoices.length} invoice(s) found
                        </p>
                    </div>
                </div>


                {/* FILTERS */}

                <div className={styles.filterSection}>

                    <div className={styles.searchBox}>
                        <span>⌕</span>

                        <input
                            type="text"
                            placeholder="Search invoice, customer or phone..."
                            value={search}
                            onChange={(e) => setSearch(e.target.value)}
                        />
                    </div>

                    <select
                        value={paymentFilter}
                        onChange={(e) => setPaymentFilter(e.target.value)}
                    >
                        <option value="ALL">All Payment Status</option>
                        <option value="PAID">Paid</option>
                        <option value="PARTIALLY_PAID">Partially Paid</option>
                        <option value="UNPAID">Unpaid</option>
                    </select>

                    <select
                        value={invoiceFilter}
                        onChange={(e) => setInvoiceFilter(e.target.value)}
                    >
                        <option value="ALL">All Invoice Status</option>
                        <option value="CONFIRMED">Confirmed</option>
                        <option value="DRAFT">Draft</option>
                        <option value="CANCELLED">Cancelled</option>
                    </select>

                    <input
                        type="date"
                        value={fromDate}
                        onChange={(e) => setFromDate(e.target.value)}
                        aria-label="From date"
                    />

                    <input
                        type="date"
                        value={toDate}
                        onChange={(e) => setToDate(e.target.value)}
                        aria-label="To date"
                    />

                    <button
                        type="button"
                        className={styles.clearButton}
                        onClick={clearFilters}
                    >
                        Clear
                    </button>

                </div>


                {/* TABLE */}

                <div className={styles.tableWrapper}>
                    <table className={styles.invoiceTable}>

                        <thead>
                            <tr>
                                <th>Invoice Details</th>
                                <th>Customer</th>
                                <th>Date</th>
                                <th>Total Amount</th>
                                <th>Received</th>
                                <th>Balance</th>
                                <th>Payment</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>

                        <tbody>

                            {loading ? (
                                <tr>
                                    <td colSpan="9" className={styles.messageCell}>
                                        <div className={styles.loader}></div>
                                        Loading invoices...
                                    </td>
                                </tr>
                            ) : error ? (
                                <tr>
                                    <td colSpan="9" className={styles.messageCell}>
                                        <div className={styles.errorMessage}>
                                            {error}
                                        </div>

                                        <button
                                            type="button"
                                            className={styles.retryButton}
                                            onClick={loadInvoices}
                                        >
                                            Try Again
                                        </button>
                                    </td>
                                </tr>
                            ) : filteredInvoices.length === 0 ? (
                                <tr>
                                    <td colSpan="9" className={styles.messageCell}>
                                        <div className={styles.emptyIcon}>▤</div>
                                        <strong>No invoices found</strong>
                                        <span>
                                            Create a new invoice or change your filters.
                                        </span>
                                    </td>
                                </tr>
                            ) : (
                                filteredInvoices.map((invoice) => (
                                    <tr key={invoice.id}>

                                        <td>
                                            <div className={styles.invoiceNumber}>
                                                {invoice.invoiceNumber || "-"}
                                            </div>

                                            <small className={styles.mutedText}>
                                                {invoice.priceType || "-"}
                                            </small>
                                        </td>

                                        <td>
                                            <div className={styles.customerName}>
                                                {invoice.customerName || "-"}
                                            </div>

                                            <small className={styles.mutedText}>
                                                {invoice.customerPhone || "-"}
                                            </small>
                                        </td>

                                        <td>
                                            {formatDate(invoice.invoiceDate)}
                                        </td>

                                        <td className={styles.amountCell}>
                                            {formatCurrency(invoice.grandTotal)}
                                        </td>

                                        <td className={styles.receivedCell}>
                                            {formatCurrency(invoice.totalPaid)}
                                        </td>

                                        <td className={styles.balanceCell}>
                                            {formatCurrency(invoice.balanceDue)}
                                        </td>

                                        <td>
                                            <span
                                                className={`${styles.statusBadge} ${getPaymentStatusClass(invoice.paymentStatus)}`}
                                            >
                                                {(invoice.paymentStatus || "UNKNOWN")
                                                    .replaceAll("_", " ")}
                                            </span>
                                        </td>

                                        <td>
                                            <span
                                                className={`${styles.statusBadge} ${getInvoiceStatusClass(invoice.invoiceStatus)}`}
                                            >
                                                {invoice.invoiceStatus || "UNKNOWN"}
                                            </span>
                                        </td>

                                        <td>
                                            <button
                                                type="button"
                                                className={styles.viewButton}
                                                onClick={() => openInvoice(invoice)}
                                                title="View invoice"
                                            >
                                                View →
                                            </button>
                                        </td>

                                    </tr>
                                ))
                            )}

                        </tbody>

                    </table>
                </div>


                {/* TABLE FOOTER */}

                {!loading && !error && filteredInvoices.length > 0 && (
                    <div className={styles.tableFooter}>
                        <span>
                            Showing {filteredInvoices.length} of {invoices.length} invoices
                        </span>

                        <button
                            type="button"
                            onClick={loadInvoices}
                            disabled={loading}
                        >
                            ↻ Refresh List
                        </button>
                    </div>
                )}

            </div>

        </div>
    );
}

export default SalesInvoice;
