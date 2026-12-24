
import React, {
    useCallback,
    useEffect,
    useMemo,
    useState,
} from "react";

import styles from "./Dashboard.module.css";
import dashboardService from "../../services/dashboardService";

// --------------------------------------------------
// FORMATTERS
// --------------------------------------------------

const formatCurrency = (value) =>
    new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2,
    }).format(Number(value) || 0);

const formatNumber = (value) =>
    new Intl.NumberFormat("en-IN", {
        maximumFractionDigits: 2,
    }).format(Number(value) || 0);

const getToday = () => {
    const date = new Date();

    return [
        date.getFullYear(),
        String(date.getMonth() + 1).padStart(2, "0"),
        String(date.getDate()).padStart(2, "0"),
    ].join("-");
};

const getMonthStart = () => {
    const date = new Date();

    return `${date.getFullYear()}-${String(
        date.getMonth() + 1
    ).padStart(2, "0")}-01`;
};

// --------------------------------------------------
// STAT CARD
// --------------------------------------------------

function StatCard({
    title,
    value,
    subtitle,
    icon,
    variant = "green",
}) {
    return (
        <div className={`${styles.statCard} ${styles[variant]}`}>
            <div className={styles.statTop}>
                <div className={styles.statIcon}>{icon}</div>

                <span className={styles.statLabel}>
                    {title}
                </span>
            </div>

            <div className={styles.statValue}>
                {value}
            </div>

            {subtitle && (
                <div className={styles.statSubtitle}>
                    {subtitle}
                </div>
            )}
        </div>
    );
}

// --------------------------------------------------
// SECTION HEADER
// --------------------------------------------------

function SectionHeader({ title, subtitle, action }) {
    return (
        <div className={styles.sectionHeader}>
            <div>
                <h2>{title}</h2>

                {subtitle && <p>{subtitle}</p>}
            </div>

            {action}
        </div>
    );
}

// --------------------------------------------------
// PRODUCT TABLE
// --------------------------------------------------

function ProductTable({ title, products, type }) {
    const emptyText =
        type === "never"
            ? "No never-sold products found."
            : "No product data available for this period.";

    return (
        <section className={styles.panel}>
            <SectionHeader
                title={title}
                subtitle="Product performance"
            />

            {!products || products.length === 0 ? (
                <div className={styles.emptyState}>
                    {emptyText}
                </div>
            ) : (
                <div className={styles.tableWrapper}>
                    <table className={styles.table}>
                        <thead>
                            <tr>
                                <th>Product</th>
                                <th>SKU</th>
                                <th>Qty Sold</th>
                                <th>Sales Amount</th>
                            </tr>
                        </thead>

                        <tbody>
                            {products.map((product, index) => (
                                <tr
                                    key={
                                        product.productId ?? index
                                    }
                                >
                                    <td>
                                        <div className={styles.productName}>
                                            <span className={styles.rank}>
                                                {index + 1}
                                            </span>

                                            <span>
                                                {product.productName ||
                                                    "Unnamed product"}
                                            </span>
                                        </div>
                                    </td>

                                    <td>
                                        {product.sku || "—"}
                                    </td>

                                    <td>
                                        {formatNumber(
                                            product.quantitySold
                                        )}
                                    </td>

                                    <td className={styles.amountCell}>
                                        {formatCurrency(
                                            product.salesAmount
                                        )}
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </section>
    );
}

// --------------------------------------------------
// CATEGORY PERFORMANCE
// --------------------------------------------------

function CategoryPerformance({ categories }) {
    const maxSales = Math.max(
        1,
        ...(categories || []).map(
            (item) => Number(item.salesAmount) || 0
        )
    );

    return (
        <section className={styles.panel}>
            <SectionHeader
                title="Category Performance"
                subtitle="Sales contribution by category"
            />

            {!categories || categories.length === 0 ? (
                <div className={styles.emptyState}>
                    No category sales available for this period.
                </div>
            ) : (
                <div className={styles.categoryList}>
                    {categories.map((category, index) => {
                        const amount =
                            Number(category.salesAmount) || 0;

                        const percentage =
                            (amount / maxSales) * 100;

                        return (
                            <div
                                className={styles.categoryItem}
                                key={
                                    category.categoryId ?? index
                                }
                            >
                                <div className={styles.categoryInfo}>
                                    <span>
                                        {category.categoryName}
                                    </span>

                                    <strong>
                                        {formatCurrency(amount)}
                                    </strong>
                                </div>

                                <div className={styles.progressTrack}>
                                    <div
                                        className={styles.progressFill}
                                        style={{
                                            width: `${percentage}%`,
                                        }}
                                    />
                                </div>

                                <div className={styles.categoryMeta}>
                                    <span>
                                        {formatNumber(
                                            category.quantitySold
                                        )}{" "}
                                        units sold
                                    </span>
                                </div>
                            </div>
                        );
                    })}
                </div>
            )}
        </section>
    );
}

// --------------------------------------------------
// DASHBOARD
// --------------------------------------------------

export default function Dashboard() {
    const [dashboard, setDashboard] = useState(null);

    const [startDate, setStartDate] = useState(
        getMonthStart
    );

    const [endDate, setEndDate] = useState(
        getToday
    );

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // --------------------------------------------------
    // API CALL
    // --------------------------------------------------

    const fetchDashboard = useCallback(async () => {
        if (
            startDate &&
            endDate &&
            startDate > endDate
        ) {
            setError(
                "Start date cannot be after end date."
            );
            return;
        }

        setLoading(true);
        setError("");

        try {
            const result =
                await dashboardService.getDashboard(
                    startDate,
                    endDate
                );

            setDashboard(result);

        } catch (err) {
            console.error(
                "Dashboard API Error:",
                err
            );

            setError(
                err.response?.data?.message ||
                (typeof err.response?.data === "string"
                    ? err.response.data
                    : "") ||
                err.message ||
                "Unable to load dashboard data."
            );
        } finally {
            setLoading(false);
        }
    }, [startDate, endDate]);

    useEffect(() => {
        fetchDashboard();
    }, [fetchDashboard]);

    // --------------------------------------------------
    // RESPONSE DATA
    // --------------------------------------------------

    const overview = dashboard?.overview || {};
    const sales = dashboard?.sales || {};
    const products = dashboard?.products || {};
    const purchases = dashboard?.purchases || {};
    const customers = dashboard?.customers || {};

    const topProducts =
        dashboard?.topSellingProducts || [];

    const leastProducts =
        dashboard?.leastSellingProducts || [];

    const neverProducts =
        dashboard?.neverSoldProducts || [];

    const categories =
        dashboard?.categoryPerformance || [];

    // --------------------------------------------------
    // PAYMENT STATUS
    // --------------------------------------------------

    const invoiceStatusTotal = useMemo(
        () =>
            Number(sales.paidInvoices || 0) +
            Number(sales.partiallyPaidInvoices || 0) +
            Number(sales.unpaidInvoices || 0),
        [sales]
    );

    const paidPercentage = invoiceStatusTotal
        ? (Number(sales.paidInvoices || 0) /
              invoiceStatusTotal) *
          100
        : 0;

    const partialPercentage = invoiceStatusTotal
        ? (Number(sales.partiallyPaidInvoices || 0) /
              invoiceStatusTotal) *
          100
        : 0;

    const unpaidPercentage = invoiceStatusTotal
        ? (Number(sales.unpaidInvoices || 0) /
              invoiceStatusTotal) *
          100
        : 0;

    // --------------------------------------------------
    // LOADING SCREEN
    // --------------------------------------------------

    if (loading && !dashboard) {
        return (
            <div className={styles.dashboard}>
                <div className={styles.loadingState}>
                    <div className={styles.loader} />

                    <h3>Loading Dashboard</h3>

                    <p>
                        Preparing your business overview...
                    </p>
                </div>
            </div>
        );
    }

    // --------------------------------------------------
    // MAIN UI
    // --------------------------------------------------

    return (
        <div className={styles.dashboard}>
            {/* PAGE HEADER */}

            <div className={styles.pageHeader}>
                <div>
                    <div className={styles.eyebrow}>
                        VYLUX BUSINESS MANAGEMENT
                    </div>

                    <h1>Dashboard</h1>

                    <p>
                        Monitor your sales, products,
                        purchases and customers.
                    </p>
                </div>

                <button
                    type="button"
                    className={styles.refreshButton}
                    onClick={fetchDashboard}
                    disabled={loading}
                >
                    <span
                        className={
                            loading ? styles.spinning : ""
                        }
                    >
                        ↻
                    </span>

                    {loading ? "Loading..." : "Refresh"}
                </button>
            </div>

            {/* DATE FILTER */}

            <div className={styles.filterBar}>
                <div className={styles.filterTitle}>
                    <span className={styles.filterIcon}>
                        ▦
                    </span>

                    Dashboard Period
                </div>

                <div className={styles.dateFilters}>
                    <label>
                        <span>From Date</span>

                        <input
                            type="date"
                            value={startDate}
                            max={endDate || undefined}
                            onChange={(event) =>
                                setStartDate(
                                    event.target.value
                                )
                            }
                        />
                    </label>

                    <label>
                        <span>To Date</span>

                        <input
                            type="date"
                            value={endDate}
                            min={startDate || undefined}
                            max={getToday()}
                            onChange={(event) =>
                                setEndDate(
                                    event.target.value
                                )
                            }
                        />
                    </label>

                    <button
                        type="button"
                        className={styles.applyButton}
                        onClick={fetchDashboard}
                        disabled={loading}
                    >
                        Apply Filter
                    </button>
                </div>
            </div>

            {/* ERROR */}

            {error && (
                <div className={styles.errorBox}>
                    <span className={styles.errorIcon}>
                        !
                    </span>

                    <div>
                        <strong>
                            Unable to load dashboard
                        </strong>

                        <p>{error}</p>
                    </div>

                    <button
                        type="button"
                        onClick={fetchDashboard}
                    >
                        Retry
                    </button>
                </div>
            )}

            {/* REFRESH LOADING */}

            {loading && dashboard && (
                <div className={styles.refreshLoading}>
                    Updating dashboard data...
                </div>
            )}

            {/* DASHBOARD CONTENT */}

            {dashboard && (
                <>
                    {/* BUSINESS OVERVIEW */}

                    <section className={styles.section}>
                        <SectionHeader
                            title="Business Overview"
                            subtitle="Your overall business summary"
                        />

                        <div className={styles.statsGrid}>
                            <StatCard
                                title="Total Sales"
                                value={formatCurrency(
                                    overview.totalSalesAmount
                                )}
                                subtitle="Confirmed sales, net of returns"
                                icon="₹"
                                variant="green"
                            />

                            <StatCard
                                title="Total Purchases"
                                value={formatCurrency(
                                    overview.totalPurchaseAmount
                                )}
                                subtitle="Supplier purchase bills"
                                icon="↗"
                                variant="blue"
                            />

                            <StatCard
                                title="Total Products"
                                value={formatNumber(
                                    overview.totalProducts
                                )}
                                subtitle="Registered products"
                                icon="▦"
                                variant="purple"
                            />

                            <StatCard
                                title="Total Categories"
                                value={formatNumber(
                                    overview.totalCategories
                                )}
                                subtitle="Product categories"
                                icon="▤"
                                variant="orange"
                            />

                            <StatCard
                                title="Total Customers"
                                value={formatNumber(
                                    overview.totalCustomers
                                )}
                                subtitle="Registered customers"
                                icon="♙"
                                variant="cyan"
                            />

                            <StatCard
                                title="Total Suppliers"
                                value={formatNumber(
                                    overview.totalSuppliers
                                )}
                                subtitle="Registered suppliers"
                                icon="♧"
                                variant="pink"
                            />
                        </div>
                    </section>

                    {/* SALES ANALYTICS */}

                    <section className={styles.section}>
                        <SectionHeader
                            title="Sales Analytics"
                            subtitle="Sales and payment performance"
                        />

                        <div className={styles.statsGrid}>
                            <StatCard
                                title="Today's Sales"
                                value={formatCurrency(
                                    sales.todaySales
                                )}
                                subtitle="Today's confirmed net sales"
                                icon="₹"
                                variant="green"
                            />

                            <StatCard
                                title="This Month"
                                value={formatCurrency(
                                    sales.monthSales
                                )}
                                subtitle="Current month net sales"
                                icon="▥"
                                variant="blue"
                            />

                            <StatCard
                                title="Total Invoices"
                                value={formatNumber(
                                    sales.totalInvoices
                                )}
                                subtitle="Confirmed invoices"
                                icon="▧"
                                variant="purple"
                            />

                            <StatCard
                                title="Payments Received"
                                value={formatCurrency(
                                    sales.totalPaymentsReceived
                                )}
                                subtitle="Completed customer payments"
                                icon="✓"
                                variant="cyan"
                            />

                            <StatCard
                                title="Outstanding"
                                value={formatCurrency(
                                    sales.outstandingAmount
                                )}
                                subtitle="Customer balance due"
                                icon="!"
                                variant="orange"
                            />

                            <StatCard
                                title="Total Returns"
                                value={formatCurrency(
                                    sales.totalReturns
                                )}
                                subtitle="Returned invoice amount"
                                icon="↩"
                                variant="pink"
                            />
                        </div>
                    </section>

                    {/* PRODUCT ANALYTICS */}

                    <section className={styles.section}>
                        <SectionHeader
                            title="Product Analytics"
                            subtitle="Understand which products are performing"
                        />

                        <div className={styles.productSummaryGrid}>
                            <div className={styles.miniCard}>
                                <span className={styles.miniIcon}>
                                    ▦
                                </span>

                                <div>
                                    <p>Total Products</p>

                                    <strong>
                                        {formatNumber(
                                            products.totalProducts
                                        )}
                                    </strong>
                                </div>
                            </div>

                            <div className={styles.miniCard}>
                                <span className={styles.miniIcon}>
                                    ↗
                                </span>

                                <div>
                                    <p>Total Quantity Sold</p>

                                    <strong>
                                        {formatNumber(
                                            products.totalQuantitySold
                                        )}
                                    </strong>
                                </div>
                            </div>

                            <div className={styles.miniCard}>
                                <span className={styles.miniIcon}>
                                    ◎
                                </span>

                                <div>
                                    <p>Products Never Sold</p>

                                    <strong>
                                        {formatNumber(
                                            products.productsNeverSold
                                        )}
                                    </strong>
                                </div>
                            </div>
                        </div>

                        <div className={styles.twoColumn}>
                            <ProductTable
                                title="Top Selling Products"
                                products={topProducts}
                                type="top"
                            />

                            <ProductTable
                                title="Least Selling Products"
                                products={leastProducts}
                                type="least"
                            />
                        </div>

                        <ProductTable
                            title="Never Sold Products"
                            products={neverProducts}
                            type="never"
                        />
                    </section>

                    {/* CATEGORY AND PAYMENT */}

                    <section className={styles.section}>
                        <div className={styles.twoColumn}>
                            <CategoryPerformance
                                categories={categories}
                            />

                            <div className={styles.panel}>
                                <SectionHeader
                                    title="Invoice Payment Status"
                                    subtitle="Confirmed invoice breakdown"
                                />

                                <div className={styles.paymentTotal}>
                                    <strong>
                                        {formatNumber(
                                            invoiceStatusTotal
                                        )}
                                    </strong>

                                    <span>
                                        Total confirmed invoices
                                    </span>
                                </div>

                                <div className={styles.paymentBar}>
                                    <div
                                        className={styles.paidSegment}
                                        style={{
                                            width: `${paidPercentage}%`,
                                        }}
                                    />

                                    <div
                                        className={styles.partialSegment}
                                        style={{
                                            width: `${partialPercentage}%`,
                                        }}
                                    />

                                    <div
                                        className={styles.unpaidSegment}
                                        style={{
                                            width: `${unpaidPercentage}%`,
                                        }}
                                    />
                                </div>

                                <div className={styles.paymentLegend}>
                                    <div>
                                        <span
                                            className={
                                                styles.legendDotPaid
                                            }
                                        />

                                        <span>Paid</span>

                                        <strong>
                                            {formatNumber(
                                                sales.paidInvoices
                                            )}
                                        </strong>
                                    </div>

                                    <div>
                                        <span
                                            className={
                                                styles.legendDotPartial
                                            }
                                        />

                                        <span>Partially Paid</span>

                                        <strong>
                                            {formatNumber(
                                                sales.partiallyPaidInvoices
                                            )}
                                        </strong>
                                    </div>

                                    <div>
                                        <span
                                            className={
                                                styles.legendDotUnpaid
                                            }
                                        />

                                        <span>Unpaid</span>

                                        <strong>
                                            {formatNumber(
                                                sales.unpaidInvoices
                                            )}
                                        </strong>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </section>

                    {/* PURCHASE AND CUSTOMER */}

                    <section className={styles.section}>
                        <SectionHeader
                            title="Purchase & Customer Overview"
                            subtitle="Supplier purchases and customer balances"
                        />

                        <div className={styles.statsGrid}>
                            <StatCard
                                title="Purchase Bills"
                                value={formatNumber(
                                    purchases.totalPurchaseBills
                                )}
                                subtitle="Total supplier bills"
                                icon="▤"
                                variant="blue"
                            />

                            <StatCard
                                title="Purchase Amount"
                                value={formatCurrency(
                                    purchases.totalPurchaseAmount
                                )}
                                subtitle="All recorded purchases"
                                icon="₹"
                                variant="purple"
                            />

                            <StatCard
                                title="This Month Purchases"
                                value={formatCurrency(
                                    purchases.thisMonthPurchaseAmount
                                )}
                                subtitle="Current month purchases"
                                icon="▥"
                                variant="cyan"
                            />

                            <StatCard
                                title="Customer Outstanding"
                                value={formatCurrency(
                                    customers.outstandingAmount
                                )}
                                subtitle="Pending customer balances"
                                icon="!"
                                variant="orange"
                            />

                            <StatCard
                                title="Customer Payments"
                                value={formatCurrency(
                                    customers.totalPaymentsReceived
                                )}
                                subtitle="Completed payments received"
                                icon="✓"
                                variant="green"
                            />

                            <StatCard
                                title="Total Customers"
                                value={formatNumber(
                                    customers.totalCustomers
                                )}
                                subtitle="Registered customers"
                                icon="♙"
                                variant="pink"
                            />
                        </div>
                    </section>

                    <div className={styles.footerNote}>
                        Dashboard data is based on your recorded
                        business transactions.
                    </div>
                </>
            )}

            {/* EMPTY STATE */}

            {!dashboard && !loading && !error && (
                <div className={styles.emptyDashboard}>
                    No dashboard data available.
                </div>
            )}
        </div>
    );
}
