
import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";

import styles from "./Quotation.module.css";
import { getAllQuotations } from "../../../services/quotationService";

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

const getStatusClass = (status) => {
    switch (status) {
        case "ACCEPTED":
            return styles.accepted;
        case "SENT":
            return styles.sent;
        case "REJECTED":
            return styles.rejected;
        case "EXPIRED":
            return styles.expired;
        case "CONVERTED":
            return styles.converted;
        case "DRAFT":
            return styles.draft;
        default:
            return styles.neutral;
    }
};

function Quotation() {
    const navigate = useNavigate();

    const [quotations, setQuotations] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [search, setSearch] = useState("");
    const [statusFilter, setStatusFilter] = useState("ALL");
    const [fromDate, setFromDate] = useState("");
    const [toDate, setToDate] = useState("");

    const loadQuotations = async () => {
        try {
            setLoading(true);
            setError("");

            const data = await getAllQuotations();

            const quotationList = Array.isArray(data)
                ? data
                : Array.isArray(data?.content)
                    ? data.content
                    : [];

            setQuotations(quotationList);
        } catch (err) {
            console.error("Failed to load quotations:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load quotations. Please try again."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadQuotations();
    }, []);

    const filteredQuotations = useMemo(() => {
        return quotations.filter((quotation) => {
            const searchValue = search.toLowerCase().trim();

            const matchesSearch =
                !searchValue ||
                String(quotation.quotationNumber || "")
                    .toLowerCase()
                    .includes(searchValue) ||
                String(quotation.customerName || "")
                    .toLowerCase()
                    .includes(searchValue) ||
                String(quotation.customerPhone || "")
                    .toLowerCase()
                    .includes(searchValue);

            const matchesStatus =
                statusFilter === "ALL" ||
                quotation.quotationStatus === statusFilter;

            const quotationDate = quotation.quotationDate
                ? String(quotation.quotationDate).slice(0, 10)
                : "";

            const matchesFromDate =
                !fromDate || (quotationDate && quotationDate >= fromDate);

            const matchesToDate =
                !toDate || (quotationDate && quotationDate <= toDate);

            return (
                matchesSearch &&
                matchesStatus &&
                matchesFromDate &&
                matchesToDate
            );
        });
    }, [quotations, search, statusFilter, fromDate, toDate]);

    const summary = useMemo(() => {
        return quotations.reduce(
            (total, quotation) => {
                total.count += 1;
                total.value += Number(quotation.grandTotal || 0);

                if (quotation.quotationStatus === "ACCEPTED") {
                    total.accepted += 1;
                }

                if (
                    quotation.quotationStatus === "DRAFT" ||
                    quotation.quotationStatus === "SENT"
                ) {
                    total.pending += 1;
                }

                return total;
            },
            {
                count: 0,
                value: 0,
                accepted: 0,
                pending: 0,
            }
        );
    }, [quotations]);

    const clearFilters = () => {
        setSearch("");
        setStatusFilter("ALL");
        setFromDate("");
        setToDate("");
    };

    const openQuotation = (quotation) => {
        navigate(`/quotations/${quotation.id}`);
    };

    const handleCreateQuotation = () => {
        navigate("/quotations/create");
    };

    return (
        <div className={styles.page}>

            {/* PAGE HEADER */}

            <div className={styles.pageHeader}>
                <div>
                    <div className={styles.breadcrumb}>
                        Dashboard <span>/</span> Quotations
                    </div>

                    <h1>Quotations</h1>

                    <p>
                        Create, manage and track customer quotations.
                    </p>
                </div>

                <div className={styles.headerActions}>
                    <button
                        type="button"
                        className={styles.refreshButton}
                        onClick={loadQuotations}
                        disabled={loading}
                    >
                        <span>↻</span>
                        Refresh
                    </button>

                    <button
                        type="button"
                        className={styles.createButton}
                        onClick={handleCreateQuotation}
                    >
                        <span>＋</span>
                        Create Quotation
                    </button>
                </div>
            </div>

            {/* SUMMARY CARDS */}

            <div className={styles.summaryGrid}>

                <div className={styles.summaryCard}>
                    <div className={styles.summaryTop}>
                        <span>Total Quotations</span>
                        <div className={`${styles.summaryIcon} ${styles.blueIcon}`}>
                            ▤
                        </div>
                    </div>

                    <h2>{summary.count}</h2>
                    <small>All recorded quotations</small>
                </div>

                <div className={styles.summaryCard}>
                    <div className={styles.summaryTop}>
                        <span>Total Quotation Value</span>
                        <div className={`${styles.summaryIcon} ${styles.purpleIcon}`}>
                            ₹
                        </div>
                    </div>

                    <h2>{formatCurrency(summary.value)}</h2>
                    <small>Total estimated value</small>
                </div>

                <div className={styles.summaryCard}>
                    <div className={styles.summaryTop}>
                        <span>Accepted</span>
                        <div className={`${styles.summaryIcon} ${styles.greenIcon}`}>
                            ✓
                        </div>
                    </div>

                    <h2>{summary.accepted}</h2>
                    <small>Accepted quotations</small>
                </div>

                <div className={styles.summaryCard}>
                    <div className={styles.summaryTop}>
                        <span>Pending</span>
                        <div className={`${styles.summaryIcon} ${styles.orangeIcon}`}>
                            ◷
                        </div>
                    </div>

                    <h2>{summary.pending}</h2>
                    <small>Draft and sent quotations</small>
                </div>

            </div>

            {/* QUOTATION TABLE */}

            <div className={styles.tableCard}>

                <div className={styles.tableHeader}>
                    <div>
                        <h2>All Quotations</h2>
                        <p>
                            {filteredQuotations.length} quotation(s) found
                        </p>
                    </div>
                </div>

                {/* FILTERS */}

                <div className={styles.filterSection}>

                    <div className={styles.searchBox}>
                        <span>⌕</span>

                        <input
                            type="text"
                            placeholder="Search quotation, customer or phone..."
                            value={search}
                            onChange={(e) => setSearch(e.target.value)}
                        />
                    </div>

                    <select
                        value={statusFilter}
                        onChange={(e) => setStatusFilter(e.target.value)}
                    >
                        <option value="ALL">All Status</option>
                        <option value="DRAFT">Draft</option>
                        <option value="SENT">Sent</option>
                        <option value="ACCEPTED">Accepted</option>
                        <option value="REJECTED">Rejected</option>
                        <option value="EXPIRED">Expired</option>
                        <option value="CONVERTED">Converted</option>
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
                    <table className={styles.quotationTable}>

                        <thead>
                            <tr>
                                <th>Quotation Details</th>
                                <th>Customer</th>
                                <th>Quotation Date</th>
                                <th>Valid Until</th>
                                <th>Total Amount</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>

                        <tbody>

                            {loading ? (
                                <tr>
                                    <td colSpan="7" className={styles.messageCell}>
                                        <div className={styles.loader}></div>
                                        Loading quotations...
                                    </td>
                                </tr>
                            ) : error ? (
                                <tr>
                                    <td colSpan="7" className={styles.messageCell}>
                                        <div className={styles.errorMessage}>
                                            {error}
                                        </div>

                                        <button
                                            type="button"
                                            className={styles.retryButton}
                                            onClick={loadQuotations}
                                        >
                                            Try Again
                                        </button>
                                    </td>
                                </tr>
                            ) : filteredQuotations.length === 0 ? (
                                <tr>
                                    <td colSpan="7" className={styles.messageCell}>
                                        <div className={styles.emptyIcon}>▤</div>
                                        <strong>No quotations found</strong>
                                        <span>
                                            Create a quotation or change your filters.
                                        </span>
                                    </td>
                                </tr>
                            ) : (
                                filteredQuotations.map((quotation) => (
                                    <tr key={quotation.id}>

                                        <td>
                                            <div className={styles.quotationNumber}>
                                                {quotation.quotationNumber || "-"}
                                            </div>

                                            <small className={styles.mutedText}>
                                                {quotation.priceType || "-"}
                                            </small>
                                        </td>

                                        <td>
                                            <div className={styles.customerName}>
                                                {quotation.customerName || "-"}
                                            </div>

                                            <small className={styles.mutedText}>
                                                {quotation.customerPhone || "-"}
                                            </small>
                                        </td>

                                        <td>
                                            {formatDate(quotation.quotationDate)}
                                        </td>

                                        <td>
                                            {formatDate(quotation.validUntil)}
                                        </td>

                                        <td className={styles.amountCell}>
                                            {formatCurrency(quotation.grandTotal)}
                                        </td>

                                        <td>
                                            <span
                                                className={`${styles.statusBadge} ${getStatusClass(quotation.quotationStatus)}`}
                                            >
                                                {(quotation.quotationStatus || "UNKNOWN")
                                                    .replaceAll("_", " ")}
                                            </span>
                                        </td>

                                        <td>
                                            <button
                                                type="button"
                                                className={styles.viewButton}
                                                onClick={() => openQuotation(quotation)}
                                                title="View quotation"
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

                {/* FOOTER */}

                {!loading && !error && filteredQuotations.length > 0 && (
                    <div className={styles.tableFooter}>
                        <span>
                            Showing {filteredQuotations.length} of {quotations.length} quotations
                        </span>

                        <button
                            type="button"
                            onClick={loadQuotations}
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

export default Quotation;
