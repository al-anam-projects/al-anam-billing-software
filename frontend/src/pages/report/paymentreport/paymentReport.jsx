
import React, { useEffect, useMemo, useState } from "react";
import * as XLSX from "xlsx";

import paymentReportService from "../../../services/paymentReportService";
import styles from "./paymentReport.module.css";

// =====================================================
// TABS
// =====================================================

const TABS = [
    { id: "summary", label: "Summary" },
    { id: "bill-wise", label: "Bill-wise Payments" },
    { id: "history", label: "Payment History" },
    { id: "method-wise", label: "Payment Method-wise" },
    { id: "customer-wise", label: "Customer-wise" },
];

// =====================================================
// HELPERS
// =====================================================

const formatCurrency = (value) =>
    new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2,
    }).format(Number(value || 0));

const formatDate = (value) => {
    if (!value) return "-";

    const date = new Date(
        value.includes?.("T") ? value : `${value}T00:00:00`
    );

    if (Number.isNaN(date.getTime())) return value;

    return date.toLocaleDateString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
    });
};

const formatDateTime = (value) => {
    if (!value) return "-";

    const date = new Date(value);

    if (Number.isNaN(date.getTime())) return value;

    return date.toLocaleString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
    });
};

const formatLabel = (value) =>
    value
        ? String(value).replaceAll("_", " ")
        : "-";

const getStatusClass = (status) => {
    switch ((status || "").toUpperCase()) {
        case "PAID":
            return styles.paid;
        case "PARTIALLY_PAID":
            return styles.partial;
        case "UNPAID":
            return styles.unpaid;
        case "COMPLETED":
            return styles.completed;
        default:
            return styles.defaultStatus;
    }
};

const PaymentStatus = ({ status }) => (
    <span className={`${styles.status} ${getStatusClass(status)}`}>
        {formatLabel(status)}
    </span>
);

// =====================================================
// MAIN COMPONENT
// =====================================================

const PaymentReports = () => {

    const [activeTab, setActiveTab] = useState("summary");

    const [summary, setSummary] = useState(null);
    const [billWise, setBillWise] = useState([]);
    const [history, setHistory] = useState([]);
    const [methodWise, setMethodWise] = useState([]);
    const [customerWise, setCustomerWise] = useState([]);

    const [loading, setLoading] = useState(true);
    const [exporting, setExporting] = useState(false);
    const [error, setError] = useState("");
    const [search, setSearch] = useState("");

    // =====================================================
    // LOAD REPORTS
    // =====================================================

    const loadReports = async () => {
        try {
            setLoading(true);
            setError("");

            const [
                summaryData,
                billWiseData,
                historyData,
                methodWiseData,
                customerWiseData,
            ] = await Promise.all([
                paymentReportService.getSummary(),
                paymentReportService.getBillWise(),
                paymentReportService.getHistory(),
                paymentReportService.getMethodWise(),
                paymentReportService.getCustomerWise(),
            ]);

            setSummary(summaryData || {});

            setBillWise(
                Array.isArray(billWiseData) ? billWiseData : []
            );

            setHistory(
                Array.isArray(historyData) ? historyData : []
            );

            setMethodWise(
                Array.isArray(methodWiseData) ? methodWiseData : []
            );

            setCustomerWise(
                Array.isArray(customerWiseData) ? customerWiseData : []
            );

        } catch (err) {
            console.error("Payment reports error:", err);

            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                "Unable to load payment reports. Please try again."
            );

        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadReports();
    }, []);

    // =====================================================
    // SEARCH FILTERS
    // =====================================================

    const filteredBillWise = useMemo(() => {
        const keyword = search.trim().toLowerCase();

        if (!keyword) return billWise;

        return billWise.filter((item) =>
            [
                item.invoiceNumber,
                item.customerName,
                item.paymentStatus,
            ].some((value) =>
                String(value || "").toLowerCase().includes(keyword)
            )
        );
    }, [billWise, search]);

    const filteredHistory = useMemo(() => {
        const keyword = search.trim().toLowerCase();

        if (!keyword) return history;

        return history.filter((item) =>
            [
                item.invoiceNumber,
                item.customerName,
                item.paymentMethod,
                item.transactionReference,
                item.notes,
                item.paymentType,
                item.paymentStatus,
            ].some((value) =>
                String(value || "").toLowerCase().includes(keyword)
            )
        );
    }, [history, search]);

    const filteredCustomerWise = useMemo(() => {
        const keyword = search.trim().toLowerCase();

        if (!keyword) return customerWise;

        return customerWise.filter((item) =>
            String(item.customerName || "")
                .toLowerCase()
                .includes(keyword)
        );
    }, [customerWise, search]);

    // =====================================================
    // EXCEL EXPORT
    // =====================================================

    const exportExcel = () => {
        try {
            setExporting(true);

            const workbook = XLSX.utils.book_new();

            // -------------------------------------------------
            // SHEET 1: SUMMARY
            // -------------------------------------------------

            const summaryRows = [
                ["VLX BILLING - PAYMENT SUMMARY"],
                ["Generated On", new Date().toLocaleString("en-IN")],
                [],
                ["Report", "Amount / Count"],

                ["Original Invoice Amount", Number(summary?.totalInvoice || 0)],
                ["Total Returns", Number(summary?.totalReturnAmount || 0)],
                ["Net Invoice Amount", Number(summary?.netInvoiceAmount || 0)],

                ["Initial Payments", Number(summary?.totalInitialPayment || 0)],
                ["Additional Payments", Number(summary?.totalAdditionalPayment || 0)],

                ["Total Received", Number(summary?.totalReceived || 0)],
                ["Total Outstanding", Number(summary?.totalOutstanding || 0)],

                [],
                ["Invoice Status", "Count"],

                ["Total Invoices", Number(summary?.totalInvoices || 0)],
                ["Paid Invoices", Number(summary?.paidInvoices || 0)],
                ["Partially Paid Invoices", Number(summary?.partiallyPaidInvoices || 0)],
                ["Unpaid Invoices", Number(summary?.unpaidInvoices || 0)],

                ["Total Payment Transactions", Number(summary?.totalPayments || 0)],
            ];

            const summarySheet = XLSX.utils.aoa_to_sheet(summaryRows);

            summarySheet["!cols"] = [
                { wch: 32 },
                { wch: 25 },
            ];

            XLSX.utils.book_append_sheet(
                workbook,
                summarySheet,
                "Payment Summary"
            );

            // -------------------------------------------------
            // SHEET 2: BILL-WISE
            // -------------------------------------------------

            const billRows = billWise.map((item) => ({
                "Invoice Number": item.invoiceNumber,
                "Invoice Date": item.invoiceDate,
                "Customer": item.customerName,

                "Original Invoice Amount": Number(item.invoiceAmount || 0),
                "Return Amount": Number(item.returnAmount || 0),
                "Net Invoice Amount": Number(item.netAmount || 0),

                "Initial Payment": Number(item.initialPayment || 0),
                "Additional Payments": Number(item.additionalPayments || 0),

                "Total Received": Number(item.paidAmount || 0),
                "Outstanding": Number(item.balanceAmount || 0),

                "Payment Status": item.paymentStatus,
            }));

            const billSheet = XLSX.utils.json_to_sheet(billRows);

            billSheet["!cols"] = [
                { wch: 22 },
                { wch: 16 },
                { wch: 25 },
                { wch: 22 },
                { wch: 18 },
                { wch: 22 },
                { wch: 18 },
                { wch: 20 },
                { wch: 18 },
                { wch: 18 },
                { wch: 20 },
            ];

            XLSX.utils.book_append_sheet(
                workbook,
                billSheet,
                "Bill-wise Payments"
            );

            // -------------------------------------------------
            // SHEET 3: PAYMENT HISTORY
            // -------------------------------------------------

            const historyRows = history.map((item) => ({
                "Payment ID": item.id,
                "Payment Date": item.paymentDate,
                "Invoice Date": item.invoiceDate,
                "Invoice Number": item.invoiceNumber,
                "Customer": item.customerName,
                "Payment Type": item.paymentType,

                "Amount": Number(item.amount || 0),

                "Payment Method": item.paymentMethod,
                "Transaction Reference": item.transactionReference,
                "Notes": item.notes,
                "Status": item.paymentStatus,
                "Created At": item.createdAt,
            }));

            const historySheet = XLSX.utils.json_to_sheet(historyRows);

            historySheet["!cols"] = [
                { wch: 12 },
                { wch: 16 },
                { wch: 16 },
                { wch: 22 },
                { wch: 25 },
                { wch: 18 },
                { wch: 16 },
                { wch: 18 },
                { wch: 25 },
                { wch: 30 },
                { wch: 15 },
                { wch: 22 },
            ];

            XLSX.utils.book_append_sheet(
                workbook,
                historySheet,
                "Payment History"
            );

            // -------------------------------------------------
            // SHEET 4: PAYMENT METHOD-WISE
            // -------------------------------------------------

            const methodRows = methodWise.map((item) => ({
                "Payment Method": item.paymentMethod,
                "Total Amount": Number(item.totalAmount || 0),
                "Total Payments": Number(item.totalPayments || 0),
            }));

            const methodSheet = XLSX.utils.json_to_sheet(methodRows);

            methodSheet["!cols"] = [
                { wch: 22 },
                { wch: 20 },
                { wch: 18 },
            ];

            XLSX.utils.book_append_sheet(
                workbook,
                methodSheet,
                "Payment Method-wise"
            );

            // -------------------------------------------------
            // SHEET 5: CUSTOMER-WISE
            // -------------------------------------------------

            const customerRows = customerWise.map((item) => ({
                "Customer": item.customerName,

                "Original Invoice Amount": Number(item.totalInvoice || 0),
                "Total Returns": Number(item.totalReturnAmount || 0),
                "Net Invoice Amount": Number(item.netInvoiceAmount || 0),

                "Initial Payments": Number(item.totalInitialPayment || 0),
                "Additional Payments": Number(item.totalAdditionalPayment || 0),

                "Total Received": Number(item.totalReceived || 0),
                "Outstanding": Number(item.outstanding || 0),

                "Total Invoices": Number(item.totalInvoices || 0),
                "Total Payments": Number(item.totalPayments || 0),

                "Paid Invoices": Number(item.paidInvoices || 0),
                "Partially Paid Invoices": Number(item.partiallyPaidInvoices || 0),
                "Unpaid Invoices": Number(item.unpaidInvoices || 0),
            }));

            const customerSheet = XLSX.utils.json_to_sheet(customerRows);

            customerSheet["!cols"] = [
                { wch: 28 },
                { wch: 22 },
                { wch: 18 },
                { wch: 22 },
                { wch: 18 },
                { wch: 20 },
                { wch: 18 },
                { wch: 18 },
                { wch: 16 },
                { wch: 16 },
                { wch: 16 },
                { wch: 24 },
                { wch: 16 },
            ];

            XLSX.utils.book_append_sheet(
                workbook,
                customerSheet,
                "Customer-wise"
            );

            // -------------------------------------------------
            // DOWNLOAD
            // -------------------------------------------------

            const fileName = `VLX_Payment_Report_${
                new Date().toISOString().split("T")[0]
            }.xlsx`;

            XLSX.writeFile(workbook, fileName);

        } catch (err) {
            console.error("Excel export error:", err);
            alert("Unable to export Excel report.");

        } finally {
            setExporting(false);
        }
    };

    // =====================================================
    // SUMMARY CARD
    // =====================================================

    const SummaryCard = ({ title, value, description, type }) => (
        <div className={`${styles.summaryCard} ${styles[type]}`}>
            <div className={styles.summaryCardTop}>
                <span>{title}</span>

                <span className={styles.summaryIcon}>
                    {type === "invoiced" && "▤"}
                    {type === "received" && "₹"}
                    {type === "outstanding" && "◷"}
                    {type === "count" && "#"}
                </span>
            </div>

            <h2>{value}</h2>
            <p>{description}</p>
        </div>
    );

    // =====================================================
    // SUMMARY TAB
    // =====================================================

    const renderSummary = () => (
        <>
            <div className={styles.summaryGrid}>

                <SummaryCard
                    title="Original Invoice Amount"
                    value={formatCurrency(summary?.totalInvoice)}
                    description="Total confirmed invoice value"
                    type="invoiced"
                />

                <SummaryCard
                    title="Total Returns"
                    value={formatCurrency(summary?.totalReturnAmount)}
                    description="Value returned by customers"
                    type="outstanding"
                />

                <SummaryCard
                    title="Net Invoice Amount"
                    value={formatCurrency(summary?.netInvoiceAmount)}
                    description="Invoice value after returns"
                    type="invoiced"
                />

                <SummaryCard
                    title="Total Received"
                    value={formatCurrency(summary?.totalReceived)}
                    description="Completed customer payments"
                    type="received"
                />

                <SummaryCard
                    title="Outstanding"
                    value={formatCurrency(summary?.totalOutstanding)}
                    description="Remaining customer balance"
                    type="outstanding"
                />

                <SummaryCard
                    title="Total Payments"
                    value={Number(summary?.totalPayments || 0)}
                    description={`${Number(summary?.totalInvoices || 0)} confirmed invoices`}
                    type="count"
                />

            </div>

            {/* INITIAL AND ADDITIONAL PAYMENTS */}

            <div className={styles.panel}>
                <div className={styles.panelHeading}>
                    <div>
                        <h3>Payment Collection Breakdown</h3>
                        <p>Initial and subsequent customer collections</p>
                    </div>
                </div>

                <div className={styles.methodGrid}>
                    <div className={styles.methodCard}>
                        <span>Initial Payments</span>
                        <h3>{formatCurrency(summary?.totalInitialPayment)}</h3>
                        <p>First recorded payment per invoice</p>
                    </div>

                    <div className={styles.methodCard}>
                        <span>Additional Payments</span>
                        <h3>{formatCurrency(summary?.totalAdditionalPayment)}</h3>
                        <p>Subsequent recorded payments</p>
                    </div>
                </div>
            </div>

            {/* INVOICE STATUS */}

            <div className={styles.panel}>
                <div className={styles.panelHeading}>
                    <div>
                        <h3>Invoice Payment Status</h3>
                        <p>Breakdown of confirmed invoice payment statuses</p>
                    </div>
                </div>

                <div className={styles.methodGrid}>
                    <div className={styles.methodCard}>
                        <span>Paid Invoices</span>
                        <h3>{summary?.paidInvoices || 0}</h3>
                        <p>Fully settled invoices</p>
                    </div>

                    <div className={styles.methodCard}>
                        <span>Partially Paid</span>
                        <h3>{summary?.partiallyPaidInvoices || 0}</h3>
                        <p>Invoices with remaining balances</p>
                    </div>

                    <div className={styles.methodCard}>
                        <span>Unpaid Invoices</span>
                        <h3>{summary?.unpaidInvoices || 0}</h3>
                        <p>Invoices with no recorded payments</p>
                    </div>
                </div>
            </div>

            {/* PAYMENT METHOD OVERVIEW */}

            <div className={styles.panel}>
                <div className={styles.panelHeading}>
                    <div>
                        <h3>Payment Method Overview</h3>
                        <p>Customer collections by payment method</p>
                    </div>
                </div>

                <div className={styles.methodGrid}>
                    {methodWise.map((item) => (
                        <div
                            className={styles.methodCard}
                            key={item.paymentMethod}
                        >
                            <span>{formatLabel(item.paymentMethod)}</span>

                            <h3>{formatCurrency(item.totalAmount)}</h3>

                            <p>{item.totalPayments || 0} transactions</p>
                        </div>
                    ))}

                    {methodWise.length === 0 && (
                        <p className={styles.emptyMessage}>
                            No payment method data found.
                        </p>
                    )}
                </div>
            </div>

            {/* RECENT PAYMENTS */}

            <div className={styles.panel}>
                <div className={styles.panelHeading}>
                    <div>
                        <h3>Recent Customer Payments</h3>
                        <p>Latest completed payment transactions</p>
                    </div>

                    <button
                        className={styles.secondaryButton}
                        onClick={() => setActiveTab("history")}
                    >
                        View All
                    </button>
                </div>

                <div className={styles.tableWrapper}>
                    <table className={styles.table}>
                        <thead>
                            <tr>
                                <th>Date</th>
                                <th>Invoice</th>
                                <th>Customer</th>
                                <th>Payment Type</th>
                                <th>Method</th>
                                <th>Amount</th>
                            </tr>
                        </thead>

                        <tbody>
                            {history.slice(0, 5).map((item) => (
                                <tr key={item.id}>
                                    <td>{formatDate(item.paymentDate)}</td>
                                    <td>{item.invoiceNumber || "-"}</td>
                                    <td>{item.customerName || "-"}</td>
                                    <td>{formatLabel(item.paymentType)}</td>
                                    <td>{formatLabel(item.paymentMethod)}</td>
                                    <td className={styles.amountCell}>
                                        {formatCurrency(item.amount)}
                                    </td>
                                </tr>
                            ))}

                            {history.length === 0 && (
                                <tr>
                                    <td colSpan="6" className={styles.emptyCell}>
                                        No customer payments found.
                                    </td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            </div>
        </>
    );

    // =====================================================
    // BILL-WISE TAB
    // =====================================================

    const renderBillWise = () => (
        <div className={styles.panel}>
            <div className={styles.panelHeading}>
                <div>
                    <h3>Bill-wise Payments</h3>
                    <p>
                        Original amount, returns, net amount and payment details
                    </p>
                </div>

                <span className={styles.recordCount}>
                    {filteredBillWise.length} invoices
                </span>
            </div>

            <div className={styles.tableWrapper}>
                <table className={styles.table}>
                    <thead>
                        <tr>
                            <th>Invoice Number</th>
                            <th>Date</th>
                            <th>Customer</th>
                            <th>Original Amount</th>
                            <th>Returns</th>
                            <th>Net Amount</th>
                            <th>Initial Payment</th>
                            <th>Additional Payments</th>
                            <th>Total Received</th>
                            <th>Outstanding</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>
                        {filteredBillWise.map((item) => (
                            <tr key={item.invoiceId}>
                                <td className={styles.invoiceNumber}>
                                    {item.invoiceNumber || "-"}
                                </td>

                                <td>{formatDate(item.invoiceDate)}</td>

                                <td>{item.customerName || "-"}</td>

                                <td>{formatCurrency(item.invoiceAmount)}</td>

                                <td>{formatCurrency(item.returnAmount)}</td>

                                <td>{formatCurrency(item.netAmount)}</td>

                                <td>{formatCurrency(item.initialPayment)}</td>

                                <td>{formatCurrency(item.additionalPayments)}</td>

                                <td className={styles.amountCell}>
                                    {formatCurrency(item.paidAmount)}
                                </td>

                                <td className={styles.balanceCell}>
                                    {formatCurrency(item.balanceAmount)}
                                </td>

                                <td>
                                    <PaymentStatus status={item.paymentStatus} />
                                </td>
                            </tr>
                        ))}

                        {filteredBillWise.length === 0 && (
                            <tr>
                                <td colSpan="11" className={styles.emptyCell}>
                                    No invoices found.
                                </td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );

    // =====================================================
    // PAYMENT HISTORY TAB
    // =====================================================

    const renderHistory = () => (
        <div className={styles.panel}>
            <div className={styles.panelHeading}>
                <div>
                    <h3>Individual Payment History</h3>
                    <p>Every completed customer payment transaction</p>
                </div>

                <span className={styles.recordCount}>
                    {filteredHistory.length} payments
                </span>
            </div>

            <div className={styles.tableWrapper}>
                <table className={styles.table}>
                    <thead>
                        <tr>
                            <th>Payment Date</th>
                            <th>Invoice Date</th>
                            <th>Invoice</th>
                            <th>Customer</th>
                            <th>Payment Type</th>
                            <th>Amount</th>
                            <th>Method</th>
                            <th>Transaction Reference</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>
                        {filteredHistory.map((item) => (
                            <tr key={item.id}>
                                <td>{formatDate(item.paymentDate)}</td>

                                <td>{formatDate(item.invoiceDate)}</td>

                                <td className={styles.invoiceNumber}>
                                    {item.invoiceNumber || "-"}
                                </td>

                                <td>{item.customerName || "-"}</td>

                                <td>{formatLabel(item.paymentType)}</td>

                                <td className={styles.amountCell}>
                                    {formatCurrency(item.amount)}
                                </td>

                                <td>{formatLabel(item.paymentMethod)}</td>

                                <td>{item.transactionReference || "-"}</td>

                                <td>
                                    <PaymentStatus status={item.paymentStatus} />
                                </td>
                            </tr>
                        ))}

                        {filteredHistory.length === 0 && (
                            <tr>
                                <td colSpan="9" className={styles.emptyCell}>
                                    No payment history found.
                                </td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );

    // =====================================================
    // METHOD-WISE TAB
    // =====================================================

    const renderMethodWise = () => (
        <div className={styles.panel}>
            <div className={styles.panelHeading}>
                <div>
                    <h3>Payment Method-wise Report</h3>
                    <p>Customer collections grouped by payment method</p>
                </div>
            </div>

            <div className={styles.methodGrid}>
                {methodWise.map((item) => (
                    <div
                        className={styles.methodCard}
                        key={item.paymentMethod}
                    >
                        <span>{formatLabel(item.paymentMethod)}</span>

                        <h3>{formatCurrency(item.totalAmount)}</h3>

                        <p>{item.totalPayments || 0} transactions</p>
                    </div>
                ))}

                {methodWise.length === 0 && (
                    <p className={styles.emptyMessage}>
                        No payment method data found.
                    </p>
                )}
            </div>

            <div className={styles.tableWrapper}>
                <table className={styles.table}>
                    <thead>
                        <tr>
                            <th>Payment Method</th>
                            <th>Total Transactions</th>
                            <th>Total Amount</th>
                        </tr>
                    </thead>

                    <tbody>
                        {methodWise.map((item) => (
                            <tr key={item.paymentMethod}>
                                <td>{formatLabel(item.paymentMethod)}</td>

                                <td>{item.totalPayments || 0}</td>

                                <td className={styles.amountCell}>
                                    {formatCurrency(item.totalAmount)}
                                </td>
                            </tr>
                        ))}

                        {methodWise.length === 0 && (
                            <tr>
                                <td colSpan="3" className={styles.emptyCell}>
                                    No payment method data found.
                                </td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );

    // =====================================================
    // CUSTOMER-WISE TAB
    // =====================================================

    const renderCustomerWise = () => (
        <div className={styles.panel}>
            <div className={styles.panelHeading}>
                <div>
                    <h3>Customer-wise Payment Report</h3>
                    <p>
                        Customer billing, returns, collections and outstanding
                    </p>
                </div>

                <span className={styles.recordCount}>
                    {filteredCustomerWise.length} customers
                </span>
            </div>

            <div className={styles.tableWrapper}>
                <table className={styles.table}>
                    <thead>
                        <tr>
                            <th>Customer</th>
                            <th>Invoices</th>
                            <th>Original Invoice</th>
                            <th>Returns</th>
                            <th>Net Invoice</th>
                            <th>Initial Payments</th>
                            <th>Additional Payments</th>
                            <th>Total Received</th>
                            <th>Outstanding</th>
                            <th>Total Payments</th>
                            <th>Paid</th>
                            <th>Partial</th>
                            <th>Unpaid</th>
                        </tr>
                    </thead>

                    <tbody>
                        {filteredCustomerWise.map((item) => (
                            <tr key={item.customerId}>
                                <td className={styles.customerName}>
                                    {item.customerName || "-"}
                                </td>

                                <td>{item.totalInvoices || 0}</td>

                                <td>{formatCurrency(item.totalInvoice)}</td>

                                <td>{formatCurrency(item.totalReturnAmount)}</td>

                                <td>{formatCurrency(item.netInvoiceAmount)}</td>

                                <td>
                                    {formatCurrency(item.totalInitialPayment)}
                                </td>

                                <td>
                                    {formatCurrency(item.totalAdditionalPayment)}
                                </td>

                                <td className={styles.amountCell}>
                                    {formatCurrency(item.totalReceived)}
                                </td>

                                <td className={styles.balanceCell}>
                                    {formatCurrency(item.outstanding)}
                                </td>

                                <td>{item.totalPayments || 0}</td>

                                <td>{item.paidInvoices || 0}</td>

                                <td>{item.partiallyPaidInvoices || 0}</td>

                                <td>{item.unpaidInvoices || 0}</td>
                            </tr>
                        ))}

                        {filteredCustomerWise.length === 0 && (
                            <tr>
                                <td colSpan="13" className={styles.emptyCell}>
                                    No customer records found.
                                </td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );

    // =====================================================
    // ACTIVE TAB
    // =====================================================

    const renderActiveTab = () => {
        switch (activeTab) {
            case "summary":
                return renderSummary();

            case "bill-wise":
                return renderBillWise();

            case "history":
                return renderHistory();

            case "method-wise":
                return renderMethodWise();

            case "customer-wise":
                return renderCustomerWise();

            default:
                return renderSummary();
        }
    };

    const showSearch = [
        "bill-wise",
        "history",
        "customer-wise",
    ].includes(activeTab);

    // =====================================================
    // MAIN UI
    // =====================================================

    return (
        <div className={styles.page}>

            {/* HEADER */}

            <div className={styles.header}>
                <div>
                    <h1>Payment Reports</h1>
                    <p>
                        Track invoice amounts, returns, customer payments
                        and outstanding balances.
                    </p>
                </div>

                <div className={styles.headerActions}>
                    <button
                        className={styles.refreshButton}
                        onClick={loadReports}
                        disabled={loading}
                    >
                        ↻ Refresh
                    </button>

                    <button
                        className={styles.exportButton}
                        onClick={exportExcel}
                        disabled={loading || exporting}
                    >
                        {exporting ? "Exporting..." : "↓ Export Excel"}
                    </button>
                </div>
            </div>

            {/* ERROR */}

            {error && (
                <div className={styles.error}>
                    <span>{error}</span>

                    <button onClick={loadReports}>
                        Retry
                    </button>
                </div>
            )}

            {/* TABS */}

            <div className={styles.tabsContainer}>
                <div className={styles.tabs}>
                    {TABS.map((tab) => (
                        <button
                            key={tab.id}
                            className={
                                activeTab === tab.id
                                    ? `${styles.tab} ${styles.activeTab}`
                                    : styles.tab
                            }
                            onClick={() => {
                                setActiveTab(tab.id);
                                setSearch("");
                            }}
                        >
                            {tab.label}
                        </button>
                    ))}
                </div>
            </div>

            {/* TOOLBAR */}

            <div className={styles.toolbar}>
                <div>
                    <h2>
                        {TABS.find((tab) => tab.id === activeTab)?.label}
                    </h2>

                    <p>
                        Customer payment records and collection details
                    </p>
                </div>

                {showSearch && (
                    <div className={styles.searchBox}>
                        <span>⌕</span>

                        <input
                            type="text"
                            placeholder={
                                activeTab === "customer-wise"
                                    ? "Search customer..."
                                    : "Search invoice, customer or method..."
                            }
                            value={search}
                            onChange={(event) =>
                                setSearch(event.target.value)
                            }
                        />

                        {search && (
                            <button
                                onClick={() => setSearch("")}
                                aria-label="Clear search"
                            >
                                ×
                            </button>
                        )}
                    </div>
                )}
            </div>

            {/* CONTENT */}

            {loading ? (
                <div className={styles.loading}>
                    <div className={styles.spinner}></div>
                    <p>Loading payment reports...</p>
                </div>
            ) : (
                <div className={styles.content}>
                    {renderActiveTab()}
                </div>
            )}

            {/* FOOTER */}

            <div className={styles.footer}>
                <span>VLX Billing</span>
                <span>Customer Payment Reports</span>
            </div>
        </div>
    );
};

export default PaymentReports;
