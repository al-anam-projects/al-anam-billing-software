import React, {
    useCallback,
    useEffect,
    useState
} from "react";

import * as XLSX from "xlsx";

import styles from "./purchaseReport.module.css";

import {
    getPurchaseSummary,
    getProductWisePurchases,
    getSupplierWisePurchases,
    getBillWisePurchases
} from "../../../services/purchaseReportService";


const PurchaseReports = () => {

    // DATE HELPERS
    const today = new Date();

    const firstDay = new Date(
        today.getFullYear(),
        today.getMonth(),
        1
    );

    const formatDate = (date) => {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, "0");
        const day = String(date.getDate()).padStart(2, "0");

        return `${year}-${month}-${day}`;
    };

    // STATES
    const [startDate, setStartDate] = useState(
        formatDate(firstDay)
    );

    const [endDate, setEndDate] = useState(
        formatDate(today)
    );

    const [summary, setSummary] = useState(null);

    const [productReport, setProductReport] = useState([]);

    const [supplierReport, setSupplierReport] = useState([]);

    const [billReport, setBillReport] = useState([]);

    const [activeTab, setActiveTab] = useState("summary");

    const [loading, setLoading] = useState(false);

    const [exporting, setExporting] = useState(false);

    const [error, setError] = useState("");

    const [hasLoaded, setHasLoaded] = useState(false);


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

        try {

            setLoading(true);
            setError("");

            const [
                summaryData,
                productData,
                supplierData,
                billData
            ] = await Promise.all([

                getPurchaseSummary(startDate, endDate),

                getProductWisePurchases(startDate, endDate),

                getSupplierWisePurchases(startDate, endDate),

                getBillWisePurchases(startDate, endDate)

            ]);

            setSummary(summaryData);

            setProductReport(
                Array.isArray(productData) ? productData : []
            );

            setSupplierReport(
                Array.isArray(supplierData) ? supplierData : []
            );

            setBillReport(
                Array.isArray(billData) ? billData : []
            );

            setHasLoaded(true);

        } catch (err) {

            console.error("Purchase report error:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load purchase reports. Please try again."
            );

        } finally {

            setLoading(false);

        }

    }, [startDate, endDate]);


    // INITIAL LOAD
    useEffect(() => {

        loadReports();

    }, [loadReports]);


    // FORMAT CURRENCY
    const formatCurrency = (amount) => {

        return new Intl.NumberFormat("en-IN", {
            style: "currency",
            currency: "INR",
            minimumFractionDigits: 2
        }).format(Number(amount || 0));

    };


    // FORMAT DATE
    const displayDate = (date) => {

        if (!date) return "-";

        return new Date(`${date}T00:00:00`).toLocaleDateString("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric"
        });

    };


    // EXCEL EXPORT
    const exportAllReports = () => {

        try {

            setExporting(true);

            const workbook = XLSX.utils.book_new();


            // SUMMARY SHEET
            const summaryData = [

                {
                    Particulars: "Total Purchase Bills",
                    Value: summary?.totalBills || 0
                },

                {
                    Particulars: "Total Item Entries",
                    Value: summary?.totalItems || 0
                },

                {
                    Particulars: "Total Purchase Quantity",
                    Value: Number(summary?.totalQuantity || 0)
                },

                {
                    Particulars: "Total Purchase Amount",
                    Value: Number(summary?.totalPurchaseAmount || 0)
                }

            ];

            const summarySheet = XLSX.utils.json_to_sheet(summaryData);

            XLSX.utils.book_append_sheet(
                workbook,
                summarySheet,
                "Purchase Summary"
            );


            // PRODUCT-WISE SHEET
            const productData = productReport.map((item, index) => ({

                "S.No": index + 1,

                "Product Name": item.productName || "",

                "Total Entries": item.totalEntries || 0,

                "Total Quantity": Number(item.totalQuantity || 0),

                "Total Purchase Amount": Number(
                    item.totalPurchaseAmount || 0
                )

            }));

            const productSheet = XLSX.utils.json_to_sheet(productData);

            XLSX.utils.book_append_sheet(
                workbook,
                productSheet,
                "Product Wise"
            );


            // SUPPLIER-WISE SHEET
            const supplierData = supplierReport.map((item, index) => ({

                "S.No": index + 1,

                "Supplier Name": item.supplierName || "",

                "Total Bills": item.totalBills || 0,

                "Total Purchase Amount": Number(
                    item.totalPurchaseAmount || 0
                )

            }));

            const supplierSheet = XLSX.utils.json_to_sheet(supplierData);

            XLSX.utils.book_append_sheet(
                workbook,
                supplierSheet,
                "Supplier Wise"
            );


            // BILL-WISE SHEET
            const billData = billReport.map((item, index) => ({

                "S.No": index + 1,

                "Supplier Invoice Number": item.supplierInvoiceNumber || "",

                "Supplier Name": item.supplierName || "",

                "Purchase Date": item.purchaseDate || "",

                "Total Amount": Number(item.totalAmount || 0),

                "Payment Date": item.paymentDate || "",

                "Payment Method": item.transactionType || "",

                "Transaction Reference": item.transactionReference || ""

            }));

            const billSheet = XLSX.utils.json_to_sheet(billData);

            XLSX.utils.book_append_sheet(
                workbook,
                billSheet,
                "Bill Wise"
            );


            // DOWNLOAD
            XLSX.writeFile(
                workbook,
                `Purchase_Report_${startDate}_to_${endDate}.xlsx`
            );

        } catch (err) {

            console.error("Excel export error:", err);

            alert("Unable to export Excel report.");

        } finally {

            setExporting(false);

        }

    };


    // TAB CONTENT
    const renderContent = () => {

        if (loading) {

            return (
                <div className={styles.loading}>
                    <div className={styles.spinner}></div>
                    <p>Loading purchase reports...</p>
                </div>
            );

        }


        if (activeTab === "summary") {

            return (

                <div className={styles.summaryGrid}>

                    <div className={styles.summaryCard}>
                        <div className={styles.cardIcon}>📄</div>

                        <p>Total Purchase Bills</p>

                        <h2>{summary?.totalBills || 0}</h2>
                    </div>


                    <div className={styles.summaryCard}>
                        <div className={styles.cardIcon}>📦</div>

                        <p>Total Item Entries</p>

                        <h2>{summary?.totalItems || 0}</h2>
                    </div>


                    <div className={styles.summaryCard}>
                        <div className={styles.cardIcon}>🔢</div>

                        <p>Total Purchase Quantity</p>

                        <h2>
                            {Number(
                                summary?.totalQuantity || 0
                            ).toLocaleString("en-IN")}
                        </h2>
                    </div>


                    <div className={styles.summaryCard}>
                        <div className={styles.cardIcon}>₹</div>

                        <p>Total Purchase Amount</p>

                        <h2>
                            {formatCurrency(
                                summary?.totalPurchaseAmount
                            )}
                        </h2>
                    </div>

                </div>

            );

        }


        if (activeTab === "product") {

            return (

                <div className={styles.tableContainer}>

                    <table className={styles.table}>

                        <thead>
                            <tr>
                                <th>S.No</th>
                                <th>Product Name</th>
                                <th>Total Entries</th>
                                <th>Total Quantity</th>
                                <th>Purchase Amount</th>
                            </tr>
                        </thead>

                        <tbody>

                            {productReport.length === 0 ? (

                                <tr>
                                    <td colSpan="5" className={styles.empty}>
                                        No product purchase records found.
                                    </td>
                                </tr>

                            ) : (

                                productReport.map((item, index) => (

                                    <tr key={`${item.productName}-${index}`}>

                                        <td>{index + 1}</td>

                                        <td className={styles.primaryText}>
                                            {item.productName}
                                        </td>

                                        <td>{item.totalEntries}</td>

                                        <td>
                                            {Number(
                                                item.totalQuantity || 0
                                            ).toLocaleString("en-IN")}
                                        </td>

                                        <td className={styles.amount}>
                                            {formatCurrency(
                                                item.totalPurchaseAmount
                                            )}
                                        </td>

                                    </tr>

                                ))

                            )}

                        </tbody>

                    </table>

                </div>

            );

        }


        if (activeTab === "supplier") {

            return (

                <div className={styles.tableContainer}>

                    <table className={styles.table}>

                        <thead>
                            <tr>
                                <th>S.No</th>
                                <th>Supplier Name</th>
                                <th>Total Bills</th>
                                <th>Purchase Amount</th>
                            </tr>
                        </thead>

                        <tbody>

                            {supplierReport.length === 0 ? (

                                <tr>
                                    <td colSpan="4" className={styles.empty}>
                                        No supplier purchase records found.
                                    </td>
                                </tr>

                            ) : (

                                supplierReport.map((item, index) => (

                                    <tr key={item.supplierId}>

                                        <td>{index + 1}</td>

                                        <td className={styles.primaryText}>
                                            {item.supplierName}
                                        </td>

                                        <td>{item.totalBills}</td>

                                        <td className={styles.amount}>
                                            {formatCurrency(
                                                item.totalPurchaseAmount
                                            )}
                                        </td>

                                    </tr>

                                ))

                            )}

                        </tbody>

                    </table>

                </div>

            );

        }


        if (activeTab === "bill") {

            return (

                <div className={styles.tableContainer}>

                    <table className={styles.table}>

                        <thead>
                            <tr>
                                <th>S.No</th>
                                <th>Invoice Number</th>
                                <th>Supplier</th>
                                <th>Purchase Date</th>
                                <th>Amount</th>
                                <th>Payment Date</th>
                                <th>Payment Method</th>
                                <th>Reference</th>
                            </tr>
                        </thead>

                        <tbody>

                            {billReport.length === 0 ? (

                                <tr>
                                    <td colSpan="8" className={styles.empty}>
                                        No purchase bills found.
                                    </td>
                                </tr>

                            ) : (

                                billReport.map((item, index) => (

                                    <tr key={item.billId}>

                                        <td>{index + 1}</td>

                                        <td className={styles.primaryText}>
                                            {item.supplierInvoiceNumber}
                                        </td>

                                        <td>{item.supplierName}</td>

                                        <td>
                                            {displayDate(item.purchaseDate)}
                                        </td>

                                        <td className={styles.amount}>
                                            {formatCurrency(item.totalAmount)}
                                        </td>

                                        <td>
                                            {displayDate(item.paymentDate)}
                                        </td>

                                        <td>
                                            <span className={styles.paymentBadge}>
                                                {item.transactionType || "-"}
                                            </span>
                                        </td>

                                        <td>
                                            {item.transactionReference || "-"}
                                        </td>

                                    </tr>

                                ))

                            )}

                        </tbody>

                    </table>

                </div>

            );

        }

    };


    return (

        <div className={styles.page}>

            {/* HEADER */}

            <div className={styles.header}>

                <div>
                    <h1>Purchase Reports</h1>

                    <p>
                        Analyse your purchases, products and suppliers.
                    </p>
                </div>

                <button
                    className={styles.exportButton}
                    onClick={exportAllReports}
                    disabled={loading || !hasLoaded || exporting}
                >
                    {exporting ? "Exporting..." : "↓ Export Excel"}
                </button>

            </div>


            {/* FILTERS */}

            <div className={styles.filterCard}>

                <div className={styles.filterTitle}>
                    <h3>Date Filter</h3>

                    <span>Choose purchase date range</span>
                </div>


                <div className={styles.filterControls}>

                    <div className={styles.dateGroup}>

                        <label>Start Date</label>

                        <input
                            type="date"
                            value={startDate}
                            max={endDate}
                            onChange={(e) => setStartDate(e.target.value)}
                        />

                    </div>


                    <div className={styles.dateGroup}>

                        <label>End Date</label>

                        <input
                            type="date"
                            value={endDate}
                            min={startDate}
                            onChange={(e) => setEndDate(e.target.value)}
                        />

                    </div>


                    <button
                        className={styles.filterButton}
                        onClick={loadReports}
                        disabled={loading}
                    >
                        {loading ? "Loading..." : "Apply Filter"}
                    </button>

                </div>

            </div>


            {/* ERROR */}

            {error && (

                <div className={styles.error}>
                    {error}
                </div>

            )}


            {/* REPORT TABS */}

            <div className={styles.reportCard}>

                <div className={styles.reportHeader}>

                    <div>
                        <h2>Purchase Analysis</h2>

                        <p>
                            {startDate} to {endDate}
                        </p>
                    </div>

                </div>


                <div className={styles.tabs}>

                    <button
                        className={activeTab === "summary" ? styles.activeTab : ""}
                        onClick={() => setActiveTab("summary")}
                    >
                        Summary
                    </button>


                    <button
                        className={activeTab === "product" ? styles.activeTab : ""}
                        onClick={() => setActiveTab("product")}
                    >
                        Product Wise
                    </button>


                    <button
                        className={activeTab === "supplier" ? styles.activeTab : ""}
                        onClick={() => setActiveTab("supplier")}
                    >
                        Supplier Wise
                    </button>


                    <button
                        className={activeTab === "bill" ? styles.activeTab : ""}
                        onClick={() => setActiveTab("bill")}
                    >
                        Bill Wise
                    </button>

                </div>


                <div className={styles.content}>

                    {renderContent()}

                </div>

            </div>

        </div>

    );

};

export default PurchaseReports;