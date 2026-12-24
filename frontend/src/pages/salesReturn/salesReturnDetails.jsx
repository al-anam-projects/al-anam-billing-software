
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import { getSalesReturnById } from "../../services/salesReturnService";

import styles from "./salesReturnDetails.module.css";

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

const SalesReturnDetails = () => {
    const { returnId } = useParams();
    const navigate = useNavigate();

    const [salesReturn, setSalesReturn] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // LOAD SALES RETURN DETAILS
    const loadDetails = async () => {
        try {
            setLoading(true);
            setError("");

            if (!returnId || !/^\d+$/.test(returnId)) {
                throw new Error("Invalid sales return ID.");
            }

            const response = await getSalesReturnById(returnId);

            if (!response || !response.id) {
                throw new Error("Sales return details not found.");
            }

            setSalesReturn(response);

        } catch (err) {
            console.error("Failed to load sales return:", err);

            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                err.message ||
                "Unable to load sales return details."
            );

        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadDetails();
    }, [returnId]);

    // BACK TO LIST
    const handleBack = () => {
        navigate("/sales-returns");
    };

    // LOADING
    if (loading) {
        return (
            <div className={styles.page}>
                <div className={styles.message}>
                    Loading sales return details...
                </div>
            </div>
        );
    }

    // ERROR
    if (error) {
        return (
            <div className={styles.page}>
                <div className={styles.errorBox}>
                    <h2>Unable to Load Sales Return</h2>
                    <p>{error}</p>

                    <div className={styles.errorActions}>
                        <button
                            type="button"
                            className={styles.backButton}
                            onClick={handleBack}
                        >
                            Back to Sales Returns
                        </button>

                        <button
                            type="button"
                            className={styles.retryButton}
                            onClick={loadDetails}
                        >
                            Retry
                        </button>
                    </div>
                </div>
            </div>
        );
    }

    const items = Array.isArray(salesReturn?.items)
        ? salesReturn.items
        : [];

    const totalQuantity = items.reduce(
        (total, item) =>
            total + Number(item.returnQuantity || 0),
        0
    );

    return (
        <div className={styles.page}>

            {/* HEADER */}

            <div className={styles.header}>
                <div>
                    <h1>Sales Return Details</h1>
                    <p>
                        View complete returned product information.
                    </p>
                </div>

                <button
                    type="button"
                    className={styles.backButton}
                    onClick={handleBack}
                >
                    ← Back to Sales Returns
                </button>
            </div>

            {/* RETURN INFORMATION */}

            <div className={styles.section}>

                <div className={styles.sectionHeader}>
                    <h2>Return Information</h2>

                    <span className={styles.status}>
                        {salesReturn.returnStatus || "RETURNED"}
                    </span>
                </div>

                <div className={styles.infoGrid}>

                    <div className={styles.infoItem}>
                        <span>Return Number</span>
                        <strong>
                            {salesReturn.returnNumber || "-"}
                        </strong>
                    </div>

                    <div className={styles.infoItem}>
                        <span>Return Date</span>
                        <strong>
                            {formatDate(salesReturn.returnDate)}
                        </strong>
                    </div>

                    <div className={styles.infoItem}>
                        <span>Return Reason</span>
                        <strong>
                            {salesReturn.returnReason || "-"}
                        </strong>
                    </div>

                    <div className={styles.infoItem}>
                        <span>Return ID</span>
                        <strong>{salesReturn.id}</strong>
                    </div>

                </div>
            </div>

            {/* ORIGINAL INVOICE INFORMATION */}

            <div className={styles.section}>

                <h2>Original Invoice Information</h2>

                <div className={styles.infoGrid}>

                    <div className={styles.infoItem}>
                        <span>Invoice Number</span>
                        <strong>
                            {salesReturn.invoiceNumber || "-"}
                        </strong>
                    </div>

                    <div className={styles.infoItem}>
                        <span>Invoice Date</span>
                        <strong>
                            {formatDate(salesReturn.invoiceDate)}
                        </strong>
                    </div>

                    <div className={styles.infoItem}>
                        <span>Customer Name</span>
                        <strong>
                            {salesReturn.customerName || "-"}
                        </strong>
                    </div>

                </div>
            </div>

            {/* RETURNED PRODUCTS */}

            <div className={styles.section}>

                <div className={styles.sectionHeader}>
                    <h2>Returned Products</h2>

                    <span className={styles.itemCount}>
                        {items.length} Items
                    </span>
                </div>

                {items.length === 0 ? (

                    <div className={styles.message}>
                        No returned products found.
                    </div>

                ) : (

                    <div className={styles.tableContainer}>

                        <table className={styles.table}>

                            <thead>
                                <tr>
                                    <th>SN</th>
                                    <th>Product</th>
                                    <th>Variant</th>
                                    <th>SKU</th>
                                    <th>Return Qty</th>
                                    <th>Original Price</th>
                                    <th>Return Price</th>
                                    <th>Return Amount</th>
                                    <th>Condition</th>
                                </tr>
                            </thead>

                            <tbody>
                                {items.map((item, index) => {

                                    const quantity = Number(
                                        item.returnQuantity || 0
                                    );

                                    const originalPrice = Number(
                                        item.unitPrice || 0
                                    );

                                    const returnPrice = Number(
                                        item.returnUnitPrice ??
                                        item.unitPrice ??
                                        0
                                    );

                                    const amount = Number(
                                        item.returnTotal ??
                                        item.taxableAmount ??
                                        quantity * returnPrice
                                    );

                                    return (
                                        <tr key={item.id || index}>

                                            <td>{index + 1}</td>

                                            <td className={styles.productName}>
                                                {item.productName || "-"}
                                            </td>

                                            <td>
                                                {item.variantName || "-"}
                                            </td>

                                            <td>
                                                {item.sku || "-"}
                                            </td>

                                            <td>
                                                {quantity}
                                            </td>

                                            <td>
                                                {money(originalPrice)}
                                            </td>

                                            <td>
                                                {money(returnPrice)}
                                            </td>

                                            <td className={styles.amount}>
                                                {money(amount)}
                                            </td>

                                            <td>
                                                {item.itemCondition || "-"}
                                            </td>

                                        </tr>
                                    );
                                })}
                            </tbody>

                        </table>

                    </div>
                )}
            </div>

            {/* RETURN SUMMARY */}

            <div className={styles.summarySection}>

                <div className={styles.summaryCard}>
                    <span>Total Returned Quantity</span>
                    <strong>{totalQuantity}</strong>
                </div>

                <div className={styles.summaryCard}>
                    <span>Total Taxable Amount</span>
                    <strong>
                        {money(salesReturn.totalTaxableAmount)}
                    </strong>
                </div>

                <div className={styles.summaryCard}>
                    <span>Total GST</span>
                    <strong>
                        {money(salesReturn.totalTaxAmount)}
                    </strong>
                </div>

                <div className={styles.totalCard}>
                    <span>Total Return Amount</span>
                    <strong>
                        {money(salesReturn.totalReturnAmount)}
                    </strong>
                </div>

            </div>

            {/* DESCRIPTION AND NOTES */}

            <div className={styles.section}>

                <h2>Additional Information</h2>

                <div className={styles.descriptionGrid}>

                    <div className={styles.descriptionItem}>
                        <span>Return Description</span>
                        <p>
                            {salesReturn.returnDescription || "-"}
                        </p>
                    </div>

                    <div className={styles.descriptionItem}>
                        <span>Notes</span>
                        <p>
                            {salesReturn.notes || "-"}
                        </p>
                    </div>

                </div>
            </div>

            {/* FOOTER */}

            <div className={styles.footer}>
                <button
                    type="button"
                    className={styles.backButton}
                    onClick={handleBack}
                >
                    ← Back to Sales Returns
                </button>
            </div>

        </div>
    );
};

export default SalesReturnDetails;
