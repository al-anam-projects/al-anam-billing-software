
import { useCallback, useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";

import { getAllSalesReturns } from "../../services/salesReturnService";

import styles from "./salesReturn.module.css";

const money = (value) =>
    Number(value || 0).toLocaleString("en-IN", {
        style: "currency",
        currency: "INR",
        minimumFractionDigits: 2,
    });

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

const SalesReturns = () => {
    const navigate = useNavigate();

    const [returns, setReturns] = useState([]);

    const [search, setSearch] = useState("");
    const [startDate, setStartDate] = useState("");
    const [endDate, setEndDate] = useState("");

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // LOAD ALL SALES RETURNS
    const loadReturns = useCallback(async () => {
        try {
            setLoading(true);
            setError("");

            const response = await getAllSalesReturns();

            if (!Array.isArray(response)) {
                throw new Error("Invalid sales return response.");
            }

            setReturns(response);

        } catch (err) {
            console.error("Failed to load sales returns:", err);

            setError(
                err.response?.data?.message ||
                err.message ||
                "Unable to load sales returns."
            );

        } finally {
            setLoading(false);
        }
    }, []);

    // INITIAL LOAD
    useEffect(() => {
        loadReturns();
    }, [loadReturns]);

    // FILTER SALES RETURNS
    const filteredReturns = useMemo(() => {
        const searchText = search.trim().toLowerCase();

        return returns.filter((item) => {

            const returnNumber = String(
                item.returnNumber || ""
            ).toLowerCase();

            const invoiceNumber = String(
                item.invoiceNumber || ""
            ).toLowerCase();

            const customerName = String(
                item.customerName || ""
            ).toLowerCase();

            const reason = String(
                item.returnReason || ""
            ).toLowerCase();

            const matchesSearch =
                !searchText ||
                returnNumber.includes(searchText) ||
                invoiceNumber.includes(searchText) ||
                customerName.includes(searchText) ||
                reason.includes(searchText);

            const returnDate = String(item.returnDate || "");

            const matchesStartDate =
                !startDate || returnDate >= startDate;

            const matchesEndDate =
                !endDate || returnDate <= endDate;

            return (
                matchesSearch &&
                matchesStartDate &&
                matchesEndDate
            );
        });
    }, [returns, search, startDate, endDate]);

    // SUMMARY
    const totalReturnAmount = useMemo(() => {
        return filteredReturns.reduce(
            (total, item) =>
                total + Number(item.totalReturnAmount || 0),
            0
        );
    }, [filteredReturns]);

    // NAVIGATION
    const handleView = (returnId) => {
        if (!returnId) {
            setError("Sales return ID is missing.");
            return;
        }

        navigate(`/sales-returns/${returnId}`);
    };

    const handleCreate = () => {
        navigate("/sales-returns/add");
    };

    // RESET FILTERS
    const handleReset = () => {
        setSearch("");
        setStartDate("");
        setEndDate("");
    };

    return (
        <div className={styles.page}>

            {/* HEADER */}
            <div className={styles.header}>
                <div>
                    <h1>Sales Returns</h1>
                    <p>
                        Manage returned products and sales return records.
                    </p>
                </div>

                <button
                    type="button"
                    className={styles.createButton}
                    onClick={handleCreate}
                >
                    + Create Sales Return
                </button>
            </div>

            {/* SUMMARY */}
            <div className={styles.summaryGrid}>

                <div className={styles.summaryCard}>
                    <span>Total Returns</span>
                    <strong>{filteredReturns.length}</strong>
                </div>

                <div className={styles.summaryCard}>
                    <span>Total Return Amount</span>
                    <strong>{money(totalReturnAmount)}</strong>
                </div>

            </div>

            {/* FILTERS */}
            <div className={styles.filterSection}>

                <input
                    type="text"
                    placeholder="Search return, invoice, customer or reason..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                />

                <div className={styles.dateFilters}>

                    <input
                        type="date"
                        value={startDate}
                        max={endDate || undefined}
                        onChange={(e) => setStartDate(e.target.value)}
                    />

                    <input
                        type="date"
                        value={endDate}
                        min={startDate || undefined}
                        onChange={(e) => setEndDate(e.target.value)}
                    />

                </div>

                <button
                    type="button"
                    className={styles.resetButton}
                    onClick={handleReset}
                >
                    Reset
                </button>

                <button
                    type="button"
                    className={styles.resetButton}
                    onClick={loadReturns}
                    disabled={loading}
                >
                    {loading ? "Refreshing..." : "Refresh"}
                </button>

            </div>

            {/* TABLE */}
            <div className={styles.tableContainer}>

                {loading ? (

                    <div className={styles.message}>
                        Loading sales returns...
                    </div>

                ) : error ? (

                    <div className={styles.error}>
                        <p>{error}</p>

                        <button
                            type="button"
                            onClick={loadReturns}
                        >
                            Retry
                        </button>
                    </div>

                ) : filteredReturns.length === 0 ? (

                    <div className={styles.message}>
                        No sales returns found.
                    </div>

                ) : (

                    <table className={styles.table}>

                        <thead>
                            <tr>
                                <th>Return No.</th>
                                <th>Return Date</th>
                                <th>Invoice No.</th>
                                <th>Customer</th>
                                <th>Reason</th>
                                <th>Return Amount</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>

                        <tbody>
                            {filteredReturns.map((item) => (

                                <tr key={item.id}>

                                    <td className={styles.returnNumber}>
                                        {item.returnNumber || "-"}
                                    </td>

                                    <td>
                                        {formatDate(item.returnDate)}
                                    </td>

                                    <td>
                                        {item.invoiceNumber || "-"}
                                    </td>

                                    <td>
                                        {item.customerName || "-"}
                                    </td>

                                    <td>
                                        {item.returnReason || "-"}
                                    </td>

                                    <td className={styles.amount}>
                                        {money(item.totalReturnAmount)}
                                    </td>

                                    <td>
                                        <span className={styles.status}>
                                            {item.returnStatus || "RETURNED"}
                                        </span>
                                    </td>

                                    <td>
                                        <button
                                            type="button"
                                            className={styles.viewButton}
                                            onClick={() => handleView(item.id)}
                                        >
                                            View
                                        </button>
                                    </td>

                                </tr>

                            ))}
                        </tbody>

                    </table>

                )}

            </div>

        </div>
    );
};

export default SalesReturns;
