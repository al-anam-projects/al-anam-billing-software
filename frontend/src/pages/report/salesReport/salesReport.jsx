
import React, { useEffect, useState, useCallback } from "react";
import * as XLSX from "xlsx";
import styles from "./salesReport.module.css";

import {
    getSalesSummary,
    getProductWiseSales,
    getCategoryWiseSales,
    getInvoiceWiseSales,
    getCustomerWiseSales,
    getSalesReturns
} from "../../../services/salesReportService";

// DATE HELPERS
const getToday = () => {
    const date = new Date();
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
};

const getFirstDayOfMonth = () => {
    const date = new Date();
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");

    return `${year}-${month}-01`;
};

// FORMAT HELPERS
const formatCurrency = (value) => {
    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2
    }).format(Number(value || 0));
};

const formatNumber = (value) => {
    return Number(value || 0).toLocaleString("en-IN", {
        maximumFractionDigits: 3
    });
};

// EXCEL HELPERS
const safeExcelRows = (rows, emptyMessage = "No records found") => {
    return Array.isArray(rows) && rows.length > 0
        ? rows
        : [{ Message: emptyMessage }];
};

const SalesReports = () => {

    // DATE FILTERS
    const [startDate, setStartDate] = useState(getFirstDayOfMonth());
    const [endDate, setEndDate] = useState(getToday());

    // ACTIVE TAB
    const [activeTab, setActiveTab] = useState("summary");

    // REPORT DATA
    const [summary, setSummary] = useState(null);
    const [products, setProducts] = useState([]);
    const [categories, setCategories] = useState([]);
    const [invoices, setInvoices] = useState([]);
    const [customers, setCustomers] = useState([]);
    const [returns, setReturns] = useState([]);

    // STATES
    const [loading, setLoading] = useState(false);
    const [exporting, setExporting] = useState(false);
    const [error, setError] = useState("");

    // LOAD REPORTS
    const loadReports = useCallback(async () => {

        if (!startDate || !endDate) {
            setError("Please select both dates.");
            return;
        }

        if (startDate > endDate) {
            setError("Start date cannot be after end date.");
            return;
        }

        setLoading(true);
        setError("");

        try {
            const [
                summaryData,
                productData,
                categoryData,
                invoiceData,
                customerData,
                returnData
            ] = await Promise.all([
                getSalesSummary(startDate, endDate),
                getProductWiseSales(startDate, endDate),
                getCategoryWiseSales(startDate, endDate),
                getInvoiceWiseSales(startDate, endDate),
                getCustomerWiseSales(startDate, endDate),
                getSalesReturns(startDate, endDate)
            ]);

            setSummary(summaryData || {});
            setProducts(Array.isArray(productData) ? productData : []);
            setCategories(Array.isArray(categoryData) ? categoryData : []);
            setInvoices(Array.isArray(invoiceData) ? invoiceData : []);
            setCustomers(Array.isArray(customerData) ? customerData : []);
            setReturns(Array.isArray(returnData) ? returnData : []);

        } catch (err) {

            console.error("Sales report error:", err);

            const message =
                err.response?.data?.message ||
                (typeof err.response?.data === "string"
                    ? err.response.data
                    : null) ||
                err.message ||
                "Unable to load sales reports.";

            setError(message);

        } finally {
            setLoading(false);
        }

    }, [startDate, endDate]);

    // INITIAL LOAD
    useEffect(() => {
        loadReports();
    }, [loadReports]);

    // EXPORT ALL REPORTS TO ONE EXCEL WORKBOOK
    const exportAllReports = () => {

        if (loading || exporting) {
            return;
        }

        setExporting(true);
        setError("");

        try {

            const workbook = XLSX.utils.book_new();

            // 1. SALES SUMMARY
            const summaryRows = [
                {
                    "Report": "Sales Summary",
                    "Start Date": startDate,
                    "End Date": endDate
                },
                {
                    "Metric": "Gross Sales",
                    "Amount": Number(summary?.grossSales || 0)
                },
                {
                    "Metric": "Total Returns",
                    "Amount": Number(summary?.totalReturns || 0)
                },
                {
                    "Metric": "Net Sales",
                    "Amount": Number(summary?.netSales || 0)
                },
                {
                    "Metric": "Total Collections",
                    "Amount": Number(summary?.totalCollections || 0)
                },
                {
                    "Metric": "Outstanding",
                    "Amount": Number(summary?.outstanding || 0)
                }
            ];

            const summarySheet = XLSX.utils.json_to_sheet(summaryRows);
            summarySheet["!cols"] = [
                { wch: 25 },
                { wch: 20 },
                { wch: 20 }
            ];

            XLSX.utils.book_append_sheet(
                workbook,
                summarySheet,
                "Sales Summary"
            );

            // 2. PRODUCT-WISE SALES
            const productRows = products.map((item, index) => ({
                "S.No": index + 1,
                "Product ID": item.productId ?? "",
                "Product Name": item.productName ?? "",
                "Category": item.categoryName ?? "",
                "Quantity Sold": Number(item.quantitySold || 0),
                "Average Unit Price": Number(item.averageUnitPrice || 0),
                "Gross Sales": Number(item.grossSales || 0),
                "Returned Quantity": Number(item.returnedQuantity || 0),
                "Return Amount": Number(item.returnAmount || 0),
                "Net Sales": Number(item.netSales || 0)
            }));

            const productSheet = XLSX.utils.json_to_sheet(
                safeExcelRows(productRows, "No product sales found")
            );

            XLSX.utils.book_append_sheet(
                workbook,
                productSheet,
                "Product Wise"
            );

            // 3. CATEGORY-WISE SALES
            const categoryRows = categories.map((item, index) => ({
                "S.No": index + 1,
                "Category ID": item.categoryId ?? "",
                "Category Name": item.categoryName ?? "",
                "Total Products": Number(item.totalProducts || 0),
                "Quantity Sold": Number(item.quantitySold || 0),
                "Gross Sales": Number(item.grossSales || 0),
                "Return Amount": Number(item.returnAmount || 0),
                "Net Sales": Number(item.netSales || 0)
            }));

            const categorySheet = XLSX.utils.json_to_sheet(
                safeExcelRows(categoryRows, "No category sales found")
            );

            XLSX.utils.book_append_sheet(
                workbook,
                categorySheet,
                "Category Wise"
            );

            // 4. INVOICE-WISE SALES
            const invoiceRows = invoices.map((item, index) => ({
                "S.No": index + 1,
                "Invoice ID": item.invoiceId ?? "",
                "Invoice Number": item.invoiceNumber ?? "",
                "Invoice Date": item.invoiceDate ?? "",
                "Customer Name": item.customerName ?? "",
                "Customer Phone": item.customerPhone ?? "",
                "Gross Total": Number(item.grossTotal || 0),
                "Return Amount": Number(item.returnAmount || 0),
                "Adjusted Total": Number(item.adjustedTotal || 0),
                "Total Paid": Number(item.totalPaid || 0),
                "Balance Due": Number(item.balanceDue || 0),
                "Payment Status": item.paymentStatus ?? ""
            }));

            const invoiceSheet = XLSX.utils.json_to_sheet(
                safeExcelRows(invoiceRows, "No invoices found")
            );

            XLSX.utils.book_append_sheet(
                workbook,
                invoiceSheet,
                "Invoice Wise"
            );

            // 5. CUSTOMER-WISE SALES
            const customerRows = customers.map((item, index) => ({
                "S.No": index + 1,
                "Customer ID": item.customerId ?? "",
                "Customer Name": item.customerName ?? "",
                "Invoice Count": Number(item.invoiceCount || 0),
                "Gross Sales": Number(item.grossSales || 0),
                "Return Amount": Number(item.returnAmount || 0),
                "Net Sales": Number(item.netSales || 0),
                "Total Paid": Number(item.totalPaid || 0),
                "Outstanding": Number(item.outstanding || 0)
            }));

            const customerSheet = XLSX.utils.json_to_sheet(
                safeExcelRows(customerRows, "No customer sales found")
            );

            XLSX.utils.book_append_sheet(
                workbook,
                customerSheet,
                "Customer Wise"
            );

            // 6. SALES RETURNS
            const returnRows = returns.map((item, index) => ({
                "S.No": index + 1,
                "Return ID": item.returnId ?? "",
                "Return Number": item.returnNumber ?? "",
                "Return Date": item.returnDate ?? "",
                "Invoice Number": item.invoiceNumber ?? "",
                "Customer Name": item.customerName ?? "",
                "Product Name": item.productName ?? "",
                "Return Quantity": Number(item.returnQuantity || 0),
                "Return Unit Price": Number(item.returnUnitPrice || 0),
                "Return Amount": Number(item.returnAmount || 0)
            }));

            const returnSheet = XLSX.utils.json_to_sheet(
                safeExcelRows(returnRows, "No sales returns found")
            );

            XLSX.utils.book_append_sheet(
                workbook,
                returnSheet,
                "Sales Returns"
            );

            // SET COLUMN WIDTHS
            const setColumnWidths = (sheet, widths) => {
                sheet["!cols"] = widths.map((width) => ({
                    wch: width
                }));
            };

            setColumnWidths(productSheet, [
                8, 12, 25, 20, 16, 20, 18, 18, 18, 18
            ]);

            setColumnWidths(categorySheet, [
                8, 14, 25, 18, 18, 18, 18, 18
            ]);

            setColumnWidths(invoiceSheet, [
                8, 12, 20, 16, 25, 18, 18, 18, 18, 18, 18, 18
            ]);

            setColumnWidths(customerSheet, [
                8, 14, 25, 16, 18, 18, 18, 18, 18
            ]);

            setColumnWidths(returnSheet, [
                8, 12, 20, 16, 20, 25, 25, 18, 20, 18
            ]);

            // FILE NAME
            const fileName =
                `Sales_Report_${startDate}_to_${endDate}.xlsx`;

            // DOWNLOAD EXCEL
            XLSX.writeFile(workbook, fileName);

        } catch (err) {

            console.error("Excel export error:", err);
            setError("Unable to export Excel report. Please try again.");

        } finally {
            setExporting(false);
        }
    };

    // TABS
    const tabs = [
        { id: "summary", label: "Summary" },
        { id: "product", label: "Product Wise" },
        { id: "category", label: "Category Wise" },
        { id: "invoice", label: "Invoice Wise" },
        { id: "customer", label: "Customer Wise" },
        { id: "returns", label: "Sales Returns" }
    ];

    // SUMMARY CARDS
    const renderSummary = () => {

        const cards = [
            {
                title: "Gross Sales",
                value: summary?.grossSales,
                className: styles.grossCard,
                icon: "₹"
            },
            {
                title: "Total Returns",
                value: summary?.totalReturns,
                className: styles.returnCard,
                icon: "↩"
            },
            {
                title: "Net Sales",
                value: summary?.netSales,
                className: styles.netCard,
                icon: "₹"
            },
            {
                title: "Total Collections",
                value: summary?.totalCollections,
                className: styles.paidCard,
                icon: "✓"
            },
            {
                title: "Outstanding",
                value: summary?.outstanding,
                className: styles.outstandingCard,
                icon: "!"
            }
        ];

        return (
            <div className={styles.summaryGrid}>
                {cards.map((card) => (
                    <div
                        className={`${styles.summaryCard} ${card.className}`}
                        key={card.title}
                    >
                        <div className={styles.summaryTop}>
                            <span>{card.title}</span>
                            <span className={styles.summaryIcon}>
                                {card.icon}
                            </span>
                        </div>

                        <h3>{formatCurrency(card.value)}</h3>
                    </div>
                ))}
            </div>
        );
    };

    // PRODUCT-WISE TABLE
    const renderProductTable = () => (
        <div className={styles.tableWrapper}>
            <table className={styles.reportTable}>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Product</th>
                        <th>Category</th>
                        <th>Qty Sold</th>
                        <th>Average Price</th>
                        <th>Gross Sales</th>
                        <th>Return Qty</th>
                        <th>Return Amount</th>
                        <th>Net Sales</th>
                    </tr>
                </thead>

                <tbody>
                    {products.length === 0 ? (
                        <tr>
                            <td colSpan="9" className={styles.emptyState}>
                                No product sales found.
                            </td>
                        </tr>
                    ) : products.map((item, index) => (
                        <tr key={item.productId || index}>
                            <td>{index + 1}</td>
                            <td className={styles.primaryCell}>
                                {item.productName || "-"}
                            </td>
                            <td>{item.categoryName || "-"}</td>
                            <td>{formatNumber(item.quantitySold)}</td>
                            <td>{formatCurrency(item.averageUnitPrice)}</td>
                            <td>{formatCurrency(item.grossSales)}</td>
                            <td>{formatNumber(item.returnedQuantity)}</td>
                            <td>{formatCurrency(item.returnAmount)}</td>
                            <td className={styles.positiveValue}>
                                {formatCurrency(item.netSales)}
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );

    // CATEGORY-WISE TABLE
    const renderCategoryTable = () => (
        <div className={styles.tableWrapper}>
            <table className={styles.reportTable}>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Category</th>
                        <th>Total Products</th>
                        <th>Quantity Sold</th>
                        <th>Gross Sales</th>
                        <th>Return Amount</th>
                        <th>Net Sales</th>
                    </tr>
                </thead>

                <tbody>
                    {categories.length === 0 ? (
                        <tr>
                            <td colSpan="7" className={styles.emptyState}>
                                No category sales found.
                            </td>
                        </tr>
                    ) : categories.map((item, index) => (
                        <tr key={item.categoryId || index}>
                            <td>{index + 1}</td>
                            <td className={styles.primaryCell}>
                                {item.categoryName || "-"}
                            </td>
                            <td>{formatNumber(item.totalProducts)}</td>
                            <td>{formatNumber(item.quantitySold)}</td>
                            <td>{formatCurrency(item.grossSales)}</td>
                            <td>{formatCurrency(item.returnAmount)}</td>
                            <td className={styles.positiveValue}>
                                {formatCurrency(item.netSales)}
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );

    // INVOICE-WISE TABLE
    const renderInvoiceTable = () => (
        <div className={styles.tableWrapper}>
            <table className={styles.reportTable}>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Invoice No.</th>
                        <th>Date</th>
                        <th>Customer</th>
                        <th>Phone</th>
                        <th>Gross Total</th>
                        <th>Returns</th>
                        <th>Adjusted Total</th>
                        <th>Paid</th>
                        <th>Balance</th>
                        <th>Status</th>
                    </tr>
                </thead>

                <tbody>
                    {invoices.length === 0 ? (
                        <tr>
                            <td colSpan="11" className={styles.emptyState}>
                                No invoices found.
                            </td>
                        </tr>
                    ) : invoices.map((item, index) => (
                        <tr key={item.invoiceId || index}>
                            <td>{index + 1}</td>
                            <td className={styles.primaryCell}>
                                {item.invoiceNumber}
                            </td>
                            <td>{item.invoiceDate}</td>
                            <td>{item.customerName || "-"}</td>
                            <td>{item.customerPhone || "-"}</td>
                            <td>{formatCurrency(item.grossTotal)}</td>
                            <td>{formatCurrency(item.returnAmount)}</td>
                            <td>{formatCurrency(item.adjustedTotal)}</td>
                            <td className={styles.positiveValue}>
                                {formatCurrency(item.totalPaid)}
                            </td>
                            <td className={styles.negativeValue}>
                                {formatCurrency(item.balanceDue)}
                            </td>
                            <td>
                                <span className={`${styles.statusBadge} ${
                                    String(item.paymentStatus || "").toUpperCase() === "PAID"
                                        ? styles.statusPaid
                                        : String(item.paymentStatus || "").toUpperCase() === "PARTIAL"
                                            ? styles.statusPartial
                                            : styles.statusUnpaid
                                }`}>
                                    {item.paymentStatus || "-"}
                                </span>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );

    // CUSTOMER-WISE TABLE
    const renderCustomerTable = () => (
        <div className={styles.tableWrapper}>
            <table className={styles.reportTable}>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Customer</th>
                        <th>Invoices</th>
                        <th>Gross Sales</th>
                        <th>Returns</th>
                        <th>Net Sales</th>
                        <th>Paid</th>
                        <th>Outstanding</th>
                    </tr>
                </thead>

                <tbody>
                    {customers.length === 0 ? (
                        <tr>
                            <td colSpan="8" className={styles.emptyState}>
                                No customer sales found.
                            </td>
                        </tr>
                    ) : customers.map((item, index) => (
                        <tr key={item.customerId || index}>
                            <td>{index + 1}</td>
                            <td className={styles.primaryCell}>
                                {item.customerName || "-"}
                            </td>
                            <td>{formatNumber(item.invoiceCount)}</td>
                            <td>{formatCurrency(item.grossSales)}</td>
                            <td>{formatCurrency(item.returnAmount)}</td>
                            <td className={styles.positiveValue}>
                                {formatCurrency(item.netSales)}
                            </td>
                            <td>{formatCurrency(item.totalPaid)}</td>
                            <td className={styles.negativeValue}>
                                {formatCurrency(item.outstanding)}
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );

    // SALES RETURNS TABLE
    const renderReturnTable = () => (
        <div className={styles.tableWrapper}>
            <table className={styles.reportTable}>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Return No.</th>
                        <th>Return Date</th>
                        <th>Invoice No.</th>
                        <th>Customer</th>
                        <th>Product</th>
                        <th>Return Qty</th>
                        <th>Unit Price</th>
                        <th>Return Amount</th>
                    </tr>
                </thead>

                <tbody>
                    {returns.length === 0 ? (
                        <tr>
                            <td colSpan="9" className={styles.emptyState}>
                                No sales returns found.
                            </td>
                        </tr>
                    ) : returns.map((item, index) => (
                        <tr key={`${item.returnId}-${index}`}>
                            <td>{index + 1}</td>
                            <td className={styles.primaryCell}>
                                {item.returnNumber}
                            </td>
                            <td>{item.returnDate}</td>
                            <td>{item.invoiceNumber}</td>
                            <td>{item.customerName || "-"}</td>
                            <td>{item.productName || "-"}</td>
                            <td>{formatNumber(item.returnQuantity)}</td>
                            <td>{formatCurrency(item.returnUnitPrice)}</td>
                            <td className={styles.negativeValue}>
                                {formatCurrency(item.returnAmount)}
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );

    // ACTIVE REPORT
    const renderActiveReport = () => {

        switch (activeTab) {
            case "summary":
                return renderSummary();

            case "product":
                return renderProductTable();

            case "category":
                return renderCategoryTable();

            case "invoice":
                return renderInvoiceTable();

            case "customer":
                return renderCustomerTable();

            case "returns":
                return renderReturnTable();

            default:
                return null;
        }
    };

    // MAIN UI
    return (
        <div className={styles.page}>

            {/* HEADER */}
            <div className={styles.header}>
                <div>
                    <h2>Sales Reports</h2>
                    <p>
                        Analyze sales, collections, customers and returns.
                    </p>
                </div>

                <div className={styles.headerActions}>

                    <button
                        className={styles.exportButton}
                        onClick={exportAllReports}
                        disabled={loading || exporting}
                    >
                        <span>↓</span>
                        {exporting ? "Exporting..." : "Export Excel"}
                    </button>

                    <button
                        className={styles.refreshButton}
                        onClick={loadReports}
                        disabled={loading}
                    >
                        <span>↻</span>
                        {loading ? "Loading..." : "Refresh"}
                    </button>

                </div>
            </div>

            {/* DATE FILTER */}
            <div className={styles.filterCard}>

                <div className={styles.dateField}>
                    <label>Start Date</label>
                    <input
                        type="date"
                        value={startDate}
                        max={endDate}
                        onChange={(e) => setStartDate(e.target.value)}
                    />
                </div>

                <div className={styles.dateField}>
                    <label>End Date</label>
                    <input
                        type="date"
                        value={endDate}
                        max={getToday()}
                        min={startDate}
                        onChange={(e) => setEndDate(e.target.value)}
                    />
                </div>

                <button
                    className={styles.applyButton}
                    onClick={loadReports}
                    disabled={loading}
                >
                    {loading ? "Applying..." : "Apply Filter"}
                </button>

            </div>

            {/* REPORT TABS */}
            <div className={styles.tabsContainer}>
                <div className={styles.tabs}>
                    {tabs.map((tab) => (
                        <button
                            key={tab.id}
                            className={
                                activeTab === tab.id
                                    ? styles.activeTab
                                    : styles.tabButton
                            }
                            onClick={() => setActiveTab(tab.id)}
                        >
                            {tab.label}
                        </button>
                    ))}
                </div>
            </div>

            {/* ERROR */}
            {error && (
                <div className={styles.errorMessage}>
                    <span>!</span>
                    {error}
                </div>
            )}

            {/* REPORT CONTENT */}
            <div className={styles.content}>

                {loading ? (
                    <div className={styles.loadingState}>
                        <div className={styles.spinner}></div>
                        <p>Loading sales reports...</p>
                    </div>
                ) : (
                    renderActiveReport()
                )}

            </div>

        </div>
    );
};

export default SalesReports;
