
import { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import {
    getCustomerPaymentById,
    getAllCustomerPayments,
} from "../../services/customerPaymentService";

import {
    getSalesInvoiceById,
} from "../../services/salesInvoiceService";

import styles from "./CustomerPaymentDetails.module.css";

const formatCurrency = (value) =>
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

const formatDateTime = (value) => {
    if (!value) return "-";

    const date = new Date(value);

    if (Number.isNaN(date.getTime())) return "-";

    return date.toLocaleString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
    });
};

const getPaymentTime = (payment) => {
    const value = payment.createdAt || payment.paymentDate;

    if (!value) return 0;

    const date = new Date(
        /^\d{4}-\d{2}-\d{2}$/.test(value)
            ? `${value}T00:00:00`
            : value
    );

    return Number.isNaN(date.getTime())
        ? 0
        : date.getTime();
};

function CustomerPaymentDetails() {
    const { paymentId } = useParams();
    const navigate = useNavigate();

    const [payment, setPayment] = useState(null);
    const [invoice, setInvoice] = useState(null);
    const [allPayments, setAllPayments] = useState([]);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [invoiceError, setInvoiceError] = useState("");

    // FETCH PAYMENT, INVOICE AND PAYMENT HISTORY
    useEffect(() => {
        const fetchPaymentDetails = async () => {
            try {
                setLoading(true);
                setError("");
                setInvoiceError("");

                setPayment(null);
                setInvoice(null);
                setAllPayments([]);

                const paymentData =
                    await getCustomerPaymentById(paymentId);

                setPayment(paymentData);

                if (paymentData?.salesInvoiceId) {
                    try {
                        const [invoiceData, paymentList] =
                            await Promise.all([
                                getSalesInvoiceById(
                                    paymentData.salesInvoiceId
                                ),
                                getAllCustomerPayments(),
                            ]);

                        setInvoice(invoiceData);

                        const list = Array.isArray(paymentList)
                            ? paymentList
                            : Array.isArray(paymentList?.content)
                                ? paymentList.content
                                : [];

                        setAllPayments(list);

                    } catch (invoiceErr) {
                        console.error(
                            "Unable to load invoice or payment history:",
                            invoiceErr
                        );

                        setInvoiceError(
                            "Unable to load invoice summary or payment history."
                        );
                    }
                } else {
                    setInvoiceError(
                        "Related sales invoice was not found."
                    );
                }

            } catch (err) {
                console.error(
                    "Failed to load customer payment:",
                    err
                );

                setError(
                    err.response?.data?.message ||
                    "Unable to load payment details."
                );
            } finally {
                setLoading(false);
            }
        };

        fetchPaymentDetails();
    }, [paymentId]);

    // GET COMPLETED PAYMENTS FOR THIS INVOICE
    const invoicePayments = useMemo(() => {
        if (!payment?.salesInvoiceId) return [];

        return allPayments
            .filter((item) =>
                String(item.salesInvoiceId) ===
                    String(payment.salesInvoiceId) &&
                item.paymentStatus === "COMPLETED"
            )
            .sort((a, b) => {
                const difference =
                    getPaymentTime(a) - getPaymentTime(b);

                if (difference !== 0) return difference;

                return Number(a.id) - Number(b.id);
            });
    }, [allPayments, payment]);

    // PREVIOUS COMPLETED PAYMENT
    const lastPayment = useMemo(() => {
        if (!payment) return null;

        const currentIndex = invoicePayments.findIndex(
            (item) =>
                String(item.id) === String(payment.id)
        );

        if (currentIndex <= 0) return null;

        return invoicePayments[currentIndex - 1];
    }, [invoicePayments, payment]);

    // INVOICE TOTALS
    const totalPurchased = Number(
        invoice?.grandTotal ?? 0
    );

    const totalReturned = Number(
        invoice?.totalReturnedAmount ?? 0
    );

    const adjustedGrandTotal = Number(
        invoice?.adjustedGrandTotal ??
        Math.max(totalPurchased - totalReturned, 0)
    );

    const totalPaid = Number(
        invoice?.totalPaid ?? 0
    );

    const remainingAmount = Number(
        invoice?.balanceDue ?? 0
    );

    // CUSTOMER INFORMATION
    const customerName =
        payment?.customerName ||
        invoice?.customerName ||
        "-";

    const invoiceNumber =
        payment?.invoiceNumber ||
        invoice?.invoiceNumber ||
        "-";

    // PAYMENT INFORMATION
    const paymentMethod = (
        payment?.paymentMethod || "-"
    ).replaceAll("_", " ");

    const paymentDateTime =
        payment?.createdAt ||
        payment?.paymentDate;

    // PRINT RECEIPT
    const handlePrintReceipt = () => {
        window.print();
    };

    // VIEW SALES INVOICE
    const handleViewInvoice = () => {
        if (!payment?.salesInvoiceId) return;

        navigate(
            `/sales-invoices/${payment.salesInvoiceId}`
        );
    };

    if (loading) {
        return (
            <div className={styles.state}>
                Loading payment details...
            </div>
        );
    }

    if (error || !payment) {
        return (
            <div className={styles.state}>
                <p>{error || "Payment not found."}</p>

                <button
                    className={styles.backButton}
                    onClick={() =>
                        navigate("/customer-payments")
                    }
                >
                    Back to Customer Payments
                </button>
            </div>
        );
    }

    return (
        <div className={styles.page}>

            {/* PAGE HEADER */}
            <div className={styles.header}>
                <div>
                    <h2>Customer Payment Details</h2>

                    <p>
                        View complete payment information.
                    </p>
                </div>

                <button
                    className={styles.backButton}
                    onClick={() =>
                        navigate("/customer-payments")
                    }
                >
                    Back
                </button>
            </div>

            {/* PAYMENT DETAILS CARD */}
            <div className={styles.card}>

                <div className={styles.cardHeader}>
                    <div>
                        <span className={styles.label}>
                            Payment ID
                        </span>

                        <h3>#{payment.id}</h3>
                    </div>

                    <span
                        className={`${styles.status} ${
                            payment.paymentStatus === "COMPLETED"
                                ? styles.completed
                                : styles.reversed
                        }`}
                    >
                        {payment.paymentStatus || "-"}
                    </span>
                </div>

                {/* PAYMENT AMOUNT */}
                <div className={styles.amountSection}>
                    <span>Payment Amount</span>

                    <h1>
                        {formatCurrency(payment.amount)}
                    </h1>
                </div>

                {/* PAYMENT INFORMATION */}
                <div className={styles.detailsGrid}>

                    <div className={styles.detail}>
                        <span>Customer Name</span>
                        <strong>{customerName}</strong>
                    </div>

                    <div className={styles.detail}>
                        <span>Invoice Number</span>
                        <strong>{invoiceNumber}</strong>
                    </div>

                    <div className={styles.detail}>
                        <span>Payment Date</span>
                        <strong>
                            {formatDate(payment.paymentDate)}
                        </strong>
                    </div>

                    <div className={styles.detail}>
                        <span>Payment Method</span>
                        <strong>{paymentMethod}</strong>
                    </div>

                    <div className={styles.detail}>
                        <span>Transaction Reference</span>
                        <strong>
                            {payment.transactionReference || "-"}
                        </strong>
                    </div>

                    <div className={styles.detail}>
                        <span>Payment Status</span>
                        <strong>
                            {payment.paymentStatus || "-"}
                        </strong>
                    </div>

                    <div className={styles.detail}>
                        <span>Previous Payment</span>
                        <strong>
                            {lastPayment
                                ? formatCurrency(lastPayment.amount)
                                : "First payment"}
                        </strong>
                    </div>

                    <div className={styles.detail}>
                        <span>Previous Payment Date</span>
                        <strong>
                            {lastPayment
                                ? formatDate(lastPayment.paymentDate)
                                : "-"}
                        </strong>
                    </div>

                    <div className={styles.detailFull}>
                        <span>Notes</span>
                        <strong>
                            {payment.notes || "-"}
                        </strong>
                    </div>

                </div>

                {/* INVOICE PAYMENT SUMMARY */}
                <div className={styles.summarySection}>
                    <h3>Invoice Payment Summary</h3>

                    {invoiceError && (
                        <p>{invoiceError}</p>
                    )}

                    <div className={styles.summaryGrid}>

                        <div>
                            <span>Original Invoice Total</span>
                            <strong>
                                {formatCurrency(totalPurchased)}
                            </strong>
                        </div>

                        <div>
                            <span>Total Returned</span>
                            <strong>
                                {formatCurrency(totalReturned)}
                            </strong>
                        </div>

                        <div>
                            <span>Adjusted Invoice Total</span>
                            <strong>
                                {formatCurrency(adjustedGrandTotal)}
                            </strong>
                        </div>

                        <div>
                            <span>Total Paid</span>
                            <strong>
                                {formatCurrency(totalPaid)}
                            </strong>
                        </div>

                        <div>
                            <span>Remaining Amount</span>
                            <strong>
                                {formatCurrency(remainingAmount)}
                            </strong>
                        </div>

                    </div>
                </div>

                {/* TIMESTAMPS */}
                <div className={styles.timestamps}>

                    <div>
                        <span>Created At</span>
                        <strong>
                            {formatDateTime(payment.createdAt)}
                        </strong>
                    </div>

                    <div>
                        <span>Updated At</span>
                        <strong>
                            {formatDateTime(payment.updatedAt)}
                        </strong>
                    </div>

                </div>

                {/* ACTIONS */}
                <div className={styles.actions}>

                    <button
                        className={styles.invoiceButton}
                        onClick={handlePrintReceipt}
                        disabled={!invoice}
                    >
                        Print Payment Receipt
                    </button>

                    <button
                        className={styles.invoiceButton}
                        onClick={handleViewInvoice}
                        disabled={!payment.salesInvoiceId}
                    >
                        View Sales Invoice
                    </button>

                </div>

            </div>

            {/* PRINTABLE 80MM RECEIPT */}
            <div className={styles.receiptPrint}>

                <div className={styles.receiptHeader}>
                    <h2>
                        {invoice?.businessName || "VLX"}
                    </h2>

                    <h3>PAYMENT RECEIPT</h3>
                    <p>Customer Copy</p>
                </div>

                <div className={styles.receiptDivider} />

                <div className={styles.receiptRow}>
                    <span>Payment ID</span>
                    <strong>#{payment.id}</strong>
                </div>

                <div className={styles.receiptRow}>
                    <span>Customer Name</span>
                    <strong>{customerName}</strong>
                </div>

                <div className={styles.receiptRow}>
                    <span>Invoice Number</span>
                    <strong>{invoiceNumber}</strong>
                </div>

                <div className={styles.receiptRow}>
                    <span>Payment Date & Time</span>
                    <strong>
                        {formatDateTime(paymentDateTime)}
                    </strong>
                </div>

                <div className={styles.receiptRow}>
                    <span>Payment Method</span>
                    <strong>{paymentMethod}</strong>
                </div>

                <div className={styles.receiptRow}>
                    <span>Reference</span>
                    <strong>
                        {payment.transactionReference || "-"}
                    </strong>
                </div>

                <div className={styles.receiptRow}>
                    <span>Payment Status</span>
                    <strong>
                        {payment.paymentStatus || "-"}
                    </strong>
                </div>

                <div className={styles.receiptDivider} />

                <h4>Payment Summary</h4>

                <div className={styles.receiptRow}>
                    <span>This Payment</span>
                    <strong>
                        {formatCurrency(payment.amount)}
                    </strong>
                </div>

                <div className={styles.receiptDivider} />

                <div className={styles.receiptRow}>
                    <span>Original Invoice Total</span>
                    <strong>
                        {formatCurrency(totalPurchased)}
                    </strong>
                </div>

                <div className={styles.receiptRow}>
                    <span>Total Returned</span>
                    <strong>
                        {formatCurrency(totalReturned)}
                    </strong>
                </div>

                <div className={styles.receiptRow}>
                    <span>Adjusted Invoice Total</span>
                    <strong>
                        {formatCurrency(adjustedGrandTotal)}
                    </strong>
                </div>

                <div className={styles.receiptRow}>
                    <span>Total Paid</span>
                    <strong>
                        {formatCurrency(totalPaid)}
                    </strong>
                </div>

                <div className={styles.receiptDivider} />

                <div className={styles.receiptRemaining}>
                    <span>Remaining Amount</span>
                    <strong>
                        {formatCurrency(remainingAmount)}
                    </strong>
                </div>

                <div className={styles.receiptDivider} />

                <p className={styles.receiptFooter}>
                    Thank you for your payment!
                </p>

            </div>

        </div>
    );
}

export default CustomerPaymentDetails;
