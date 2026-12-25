
import { useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import { getSalesInvoiceById } from "../../../services/salesInvoiceService";
import { getSalesInvoiceItems } from "../../../services/salesInvoiceItemService";
import { addCustomerPayment } from "../../../services/customerPaymentService";
import { getSalesReturnsByInvoiceId } from "../../../services/salesReturnService";

import styles from "./SalesInvoiceDetails.module.css";

const money = (value) =>
    Number(value || 0).toLocaleString("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2,
    });

const dateFormat = (value) => {
    if (!value) return "-";

    return new Date(value).toLocaleDateString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
    });
};

const getStatusClass = (status) => {
    const value = String(status || "").toUpperCase();

    if (
        value === "PAID" ||
        value === "COMPLETED" ||
        value === "APPROVED"
    ) {
        return styles.success;
    }

    if (value === "PARTIALLY_PAID" || value === "PENDING") {
        return styles.warning;
    }

    if (
        value === "CANCELLED" ||
        value === "REJECTED" ||
        value === "UNPAID"
    ) {
        return styles.danger;
    }

    return styles.neutral;
};

function SalesInvoiceDetails() {
    const { invoiceId } = useParams();
    const navigate = useNavigate();

    const invoiceDocumentRef = useRef(null);

    const [invoice, setInvoice] = useState(null);
    const [items, setItems] = useState([]);
    const [returns, setReturns] = useState([]);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [showPaymentForm, setShowPaymentForm] = useState(false);
    const [paymentAmount, setPaymentAmount] = useState("");
    const [paymentMethod, setPaymentMethod] = useState("CASH");
    const [paymentReference, setPaymentReference] = useState("");
    const [paymentNotes, setPaymentNotes] = useState("");
    const [savingPayment, setSavingPayment] = useState(false);

    const [downloadingPdf, setDownloadingPdf] = useState(false);

    // FULL = Grand Total only
    // BALANCE = Grand Total + Paid Amount + Balance Due
    const [invoicePdfMode, setInvoicePdfMode] = useState("FULL");

    // ==================================================
    // LOAD INVOICE DETAILS
    // ==================================================

    const loadInvoice = async () => {
        try {
            setLoading(true);
            setError("");

            const [
                invoiceResponse,
                itemsResponse,
                returnsResponse,
            ] = await Promise.all([
                getSalesInvoiceById(invoiceId),
                getSalesInvoiceItems(invoiceId),
                getSalesReturnsByInvoiceId(invoiceId).catch(() => ({
                    data: [],
                })),
            ]);

            const invoiceData =
                invoiceResponse?.data ?? invoiceResponse;

            const itemData =
                itemsResponse?.data ?? itemsResponse;

            const returnData =
                returnsResponse?.data ?? returnsResponse;

            setInvoice(invoiceData);

            setItems(
                Array.isArray(itemData)
                    ? itemData
                    : itemData?.content || invoiceData?.items || []
            );

            setReturns(
                Array.isArray(returnData)
                    ? returnData
                    : returnData?.content || []
            );
        } catch (err) {
            console.error("Failed to load invoice:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load invoice details."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadInvoice();
    }, [invoiceId]);

    // ==================================================
    // ADD CUSTOMER PAYMENT
    // ==================================================

    const handleAddPayment = async (event) => {
        event.preventDefault();

        const amount = Number(paymentAmount);

        const balance = Number(
            invoice?.balanceDue ??
            invoice?.outstandingAmount ??
            0
        );

        if (!amount || amount <= 0) {
            setError("Enter a valid payment amount.");
            return;
        }

        if (amount > balance) {
            setError(
                "Payment cannot exceed the outstanding balance."
            );
            return;
        }

        try {
            setSavingPayment(true);
            setError("");

            await addCustomerPayment(invoiceId, {
                amount,
                paymentMethod,
                transactionReference:
                    paymentReference.trim() || null,
                notes: paymentNotes.trim() || null,
            });

            setShowPaymentForm(false);
            setPaymentAmount("");
            setPaymentReference("");
            setPaymentNotes("");

            await loadInvoice();
        } catch (err) {
            console.error("Payment failed:", err);

            setError(
                err.response?.data?.message ||
                "Unable to record payment."
            );
        } finally {
            setSavingPayment(false);
        }
    };

    // ==================================================
    // PRINT NORMAL FULL INVOICE
    // ==================================================

    const handlePrintInvoice = async () => {
    setInvoicePdfMode("FULL");

    await new Promise((resolve) =>
        requestAnimationFrame(() =>
            requestAnimationFrame(resolve)
        )
    );

    window.print();
};

    // ==================================================
    // DOWNLOAD SINGLE-PAGE A4 PDF
    // ==================================================

    const handleDownloadPdf = async (mode) => {
        const element = invoiceDocumentRef.current;

        if (!element) {
            setError("Invoice document is not available.");
            return;
        }

        const originalStyle = element.getAttribute("style");

        try {
            setDownloadingPdf(true);
            setError("");

            setInvoicePdfMode(mode);

            // Wait until React renders the selected PDF mode
            await new Promise((resolve) =>
                requestAnimationFrame(() =>
                    requestAnimationFrame(resolve)
                )
            );

            // Import PDF libraries
            const html2canvasModule = await import("html2canvas");
            const html2canvas =
                html2canvasModule.default || html2canvasModule;

            const jsPDFModule = await import("jspdf");
            const { jsPDF } = jsPDFModule;

            // Apply fixed A4 layout during capture
            element.classList.add(styles.pdfCapture);

            element.style.width = "210mm";
            element.style.minWidth = "210mm";
            element.style.maxWidth = "210mm";
            element.style.minHeight = "297mm";
            element.style.height = "auto";
            element.style.padding = "15mm";
            element.style.boxSizing = "border-box";
            element.style.margin = "0";
            element.style.background = "#ffffff";

            // Wait for layout recalculation
            await new Promise((resolve) =>
                requestAnimationFrame(resolve)
            );

            // Capture the complete invoice
            const canvas = await html2canvas(element, {
                scale: 2,
                useCORS: true,
                backgroundColor: "#ffffff",
                logging: false,
                scrollX: 0,
                scrollY: 0,
                windowWidth: Math.max(
                    document.documentElement.clientWidth,
                    element.scrollWidth
                ),
            });

            if (!canvas.width || !canvas.height) {
                throw new Error("Invoice capture is empty.");
            }

            // Create exactly one A4 PDF page
            const pdf = new jsPDF({
                orientation: "portrait",
                unit: "mm",
                format: "a4",
                compress: true,
            });

            const pageWidth = 210;
            const pageHeight = 297;

            // Equal border inset on all four sides
            const borderInset = 7;

            const availableWidth =
                pageWidth - borderInset * 2;

            const availableHeight =
                pageHeight - borderInset * 2;

            // Preserve the complete invoice aspect ratio
            const imageRatio = canvas.width / canvas.height;
            const availableRatio =
                availableWidth / availableHeight;

            let imageWidth;
            let imageHeight;

            if (imageRatio > availableRatio) {
                imageWidth = availableWidth;
                imageHeight = imageWidth / imageRatio;
            } else {
                imageHeight = availableHeight;
                imageWidth = imageHeight * imageRatio;
            }

            // Center the invoice image on the A4 page
            const imageX =
                (pageWidth - imageWidth) / 2;

            const imageY =
                (pageHeight - imageHeight) / 2;

            const imageData = canvas.toDataURL(
                "image/jpeg",
                0.95
            );

            pdf.addImage(
                imageData,
                "JPEG",
                imageX,
                imageY,
                imageWidth,
                imageHeight,
                undefined,
                "FAST"
            );

            // Draw the four-sided border directly in the PDF
            pdf.setDrawColor(0, 0, 0);
            pdf.setLineWidth(0.4);

            pdf.rect(
                borderInset,
                borderInset,
                availableWidth,
                availableHeight
            );

            // File name
            const invoiceNumber =
                invoice?.invoiceNumber ||
                invoice?.invoiceNo ||
                "VYLUX-Invoice";

            const suffix =
                mode === "BALANCE"
                    ? "Balance_Due"
                    : "Full_Invoice";

            const filename =
                `${invoiceNumber}_${suffix}`
                    .replace(/[^\w-]/g, "_") + ".pdf";

            pdf.save(filename);

        } catch (err) {
            console.error("PDF download failed:", err);

            setError(
                "Unable to download PDF. Please try printing the invoice instead."
            );

        } finally {
            // Restore original screen layout
            if (element) {
                element.classList.remove(styles.pdfCapture);

                if (originalStyle === null) {
                    element.removeAttribute("style");
                } else {
                    element.setAttribute("style", originalStyle);
                }
            }

            setInvoicePdfMode("FULL");
            setDownloadingPdf(false);
        }
    };

    // ==================================================
    // LOADING
    // ==================================================

    if (loading) {
        return (
            <div className={styles.loadingPage}>
                <div className={styles.loader}></div>
                <p>Loading invoice details...</p>
            </div>
        );
    }

    // ==================================================
    // NOT FOUND
    // ==================================================

    if (!invoice) {
        return (
            <div className={styles.page}>
                <div className={styles.errorCard}>
                    <h2>Invoice not found</h2>

                    <p>
                        {error ||
                            "The requested invoice could not be found."}
                    </p>

                    <button
                        onClick={() => navigate("/sales-invoices")}
                    >
                        Back to Invoices
                    </button>
                </div>
            </div>
        );
    }

    // ==================================================
    // INVOICE DETAILS
    // ==================================================

    const invoiceNumber =
        invoice.invoiceNumber ||
        invoice.invoiceNo ||
        "-";

    const customerName =
        invoice.customerName ||
        invoice.customer?.shopName ||
        invoice.customer?.ownerName ||
        "-";

    const customerPhone =
        invoice.customerPhone ||
        invoice.customerPhoneNumber ||
        invoice.customer?.phoneNumber ||
        "-";

    const customerAddress =
        invoice.customerAddress ||
        invoice.customer?.address ||
        "-";

    const businessName =
        invoice.businessName ||
        invoice.businessSettings?.businessName ||
        "Business";

    const businessAddress =
        invoice.businessAddress ||
        invoice.businessSettings?.businessAddress ||
        "";

    const businessCity =
        invoice.businessCity ||
        invoice.businessSettings?.city ||
        "";

    const businessDistrict =
        invoice.businessDistrict ||
        invoice.businessSettings?.district ||
        "";

    const businessState =
        invoice.businessState ||
        invoice.businessSettings?.state ||
        "";

    const businessPincode =
        invoice.businessPincode ||
        invoice.businessSettings?.pincode ||
        "";

    const businessPhone =
        invoice.businessPhone ||
        invoice.businessPhoneNumber ||
        invoice.businessSettings?.phoneNumber ||
        "-";

    // GST STATUS FROM SAVED INVOICE
    const gstEnabled =
        invoice.gstEnabled === true;

    const businessGstNumber =
        invoice.businessGstNumber ||
        invoice.businessSettings?.gstNumber ||
        "";

    const customerGstNumber =
        invoice.customerGstNumber ||
        invoice.customer?.gstNumber ||
        "";

    // ==================================================
    // TOTALS
    // ==================================================

    const subtotal = Number(invoice.subtotal || 0);

    const discount = Number(
        invoice.totalDiscount || 0
    );

    const taxable = Number(
        invoice.totalTaxableAmount ??
        subtotal - discount
    );

    const cgst = Number(invoice.cgstAmount || 0);
    const sgst = Number(invoice.sgstAmount || 0);
    const igst = Number(invoice.igstAmount || 0);

    const totalTax = Number(
        invoice.totalTaxAmount ??
        cgst + sgst + igst
    );

    const roundOff = Number(invoice.roundOff || 0);

    const grandTotal = Number(invoice.grandTotal || 0);

    const totalPaid = Number(invoice.totalPaid || 0);

    const balanceDue = Number(
        invoice.balanceDue ??
        invoice.outstandingAmount ??
        grandTotal - totalPaid
    );

    const payments =
        invoice.payments ||
        invoice.customerPayments ||
        invoice.paymentHistory ||
        [];

    // ==================================================
    // UI
    // ==================================================

    return (
        <div className={styles.page}>

            {/* PAGE HEADER */}
            <div
                className={`${styles.header} ${styles.noPrint}`}
            >
                <div>
                    <div className={styles.breadcrumb}>
                        Sales Invoices <span>/</span> {invoiceNumber}
                    </div>

                    <h1>Invoice Details</h1>

                    <p>
                        View invoice information, payments and returns.
                    </p>
                </div>

                <div className={styles.headerActions}>
                    <button
                        className={styles.secondaryButton}
                        onClick={() =>
                            navigate("/sales-invoices")
                        }
                    >
                        ← Back
                    </button>

                    <button
                        className={styles.secondaryButton}
                        onClick={handlePrintInvoice}
                    >
                        Print A4 Invoice
                    </button>

                    <button
                        className={styles.primaryButton}
                        onClick={() => handleDownloadPdf("FULL")}
                        disabled={downloadingPdf}
                    >
                        {downloadingPdf
                            ? "Preparing PDF..."
                            : "Download Full Invoice"}
                    </button>

                    <button
                        className={styles.primaryButton}
                        onClick={() => handleDownloadPdf("BALANCE")}
                        disabled={downloadingPdf}
                    >
                        {downloadingPdf
                            ? "Preparing PDF..."
                            : "Download Balance Due"}
                    </button>

                    <button
                        className={styles.primaryButton}
                        onClick={() =>
                            setShowPaymentForm((value) => !value)
                        }
                        disabled={balanceDue <= 0}
                    >
                        + Add Payment
                    </button>

                    <button
                        className={styles.returnButton}
                        onClick={() =>
                            navigate(
                                `/sales-returns/add?invoiceNumber=${encodeURIComponent(
                                    invoiceNumber
                                )}`
                            )
                        }
                    >
                        Create Return
                    </button>
                </div>
            </div>

            {/* ERROR MESSAGE */}
            {error && (
                <div
                    className={`${styles.errorBanner} ${styles.noPrint}`}
                >
                    {error}

                    <button onClick={() => setError("")}>
                        ×
                    </button>
                </div>
            )}

            {/* PAYMENT FORM */}
            {showPaymentForm && (
                <section
                    className={`${styles.card} ${styles.paymentForm} ${styles.noPrint}`}
                >
                    <div className={styles.sectionHeading}>
                        <div>
                            <h2>Record Customer Payment</h2>

                            <p>
                                Outstanding balance: {money(balanceDue)}
                            </p>
                        </div>

                        <button
                            type="button"
                            className={styles.closeButton}
                            onClick={() =>
                                setShowPaymentForm(false)
                            }
                        >
                            ×
                        </button>
                    </div>

                    <form onSubmit={handleAddPayment}>
                        <div className={styles.paymentGrid}>

                            <label className={styles.field}>
                                <span>Payment Amount (₹) *</span>

                                <input
                                    type="number"
                                    min="0.01"
                                    max={balanceDue}
                                    step="0.01"
                                    value={paymentAmount}
                                    onChange={(e) =>
                                        setPaymentAmount(e.target.value)
                                    }
                                    required
                                />
                            </label>

                            <label className={styles.field}>
                                <span>Payment Method *</span>

                                <select
                                    value={paymentMethod}
                                    onChange={(e) =>
                                        setPaymentMethod(e.target.value)
                                    }
                                >
                                    <option value="CASH">Cash</option>
                                    <option value="UPI">UPI</option>
                                    <option value="BANK_TRANSFER">
                                        Bank Transfer
                                    </option>
                                </select>
                            </label>

                            <label className={styles.field}>
                                <span>Transaction Reference</span>

                                <input
                                    value={paymentReference}
                                    onChange={(e) =>
                                        setPaymentReference(e.target.value)
                                    }
                                    placeholder="Optional reference number"
                                />
                            </label>

                            <label className={styles.field}>
                                <span>Notes</span>

                                <input
                                    value={paymentNotes}
                                    onChange={(e) =>
                                        setPaymentNotes(e.target.value)
                                    }
                                    placeholder="Optional notes"
                                />
                            </label>
                        </div>

                        <div className={styles.formActions}>
                            <button
                                type="button"
                                className={styles.secondaryButton}
                                onClick={() =>
                                    setShowPaymentForm(false)
                                }
                            >
                                Cancel
                            </button>

                            <button
                                type="submit"
                                className={styles.primaryButton}
                                disabled={savingPayment}
                            >
                                {savingPayment
                                    ? "Saving..."
                                    : "Save Payment"}
                            </button>
                        </div>
                    </form>
                </section>
            )}

            {/* A4 INVOICE DOCUMENT */}
            <div
                ref={invoiceDocumentRef}
                className={styles.invoiceDocument}
            >
                {/* BUSINESS AND INVOICE HEADER */}
                <section className={styles.invoiceTop}>
                    <div className={styles.businessDetails}>
                        <span className={styles.invoiceLabel}>
                            SALES INVOICE
                        </span>

                        <h2>{businessName}</h2>

                        {businessAddress && (
                            <p>{businessAddress}</p>
                        )}

                        {(businessCity || businessDistrict) && (
                            <p>
                                {[businessCity, businessDistrict]
                                    .filter(Boolean)
                                    .join(", ")}
                            </p>
                        )}

                        {(businessState || businessPincode) && (
                            <p>
                                {[businessState, businessPincode]
                                    .filter(Boolean)
                                    .join(" - ")}
                            </p>
                        )}

                        <p>
                            <strong>Phone:</strong>{" "}
                            {businessPhone}
                        </p>

                        {gstEnabled && businessGstNumber && (
                            <p>
                                <strong>GSTIN:</strong>{" "}
                                {businessGstNumber}
                            </p>
                        )}
                    </div>

                    <div className={styles.invoiceMeta}>
                        <h3>{invoiceNumber}</h3>

                        <p>
                            Invoice Date:{" "}
                            <strong>
                                {dateFormat(invoice.invoiceDate)}
                            </strong>
                        </p>

                        <p>
                            Price Type:{" "}
                            <strong>
                                {invoice.priceType || "-"}
                            </strong>
                        </p>

                        <p>
                            Invoice Status:{" "}
                            <span
                                className={`${styles.status} ${getStatusClass(
                                    invoice.invoiceStatus
                                )}`}
                            >
                                {invoice.invoiceStatus || "-"}
                            </span>
                        </p>

                        <p>
                            Payment Status:{" "}
                            <span
                                className={`${styles.status} ${getStatusClass(
                                    invoice.paymentStatus
                                )}`}
                            >
                                {invoice.paymentStatus || "-"}
                            </span>
                        </p>
                    </div>
                </section>

                <div className={styles.divider}></div>

                {/* CUSTOMER AND INVOICE INFORMATION */}
                <section className={styles.customerSection}>
                    <div>
                        <h3>Bill To</h3>

                        <strong>{customerName}</strong>

                        <p>{customerAddress}</p>

                        <p>
                            Phone: {customerPhone}
                        </p>

                        {gstEnabled && customerGstNumber && (
                            <p>
                                <strong>GSTIN:</strong>{" "}
                                {customerGstNumber}
                            </p>
                        )}
                    </div>

                    <div>
                        <h3>Invoice Information</h3>

                        <p>
                            Invoice Number:{" "}
                            <strong>{invoiceNumber}</strong>
                        </p>

                        <p>
                            Date:{" "}
                            <strong>
                                {dateFormat(invoice.invoiceDate)}
                            </strong>
                        </p>

                        <p>
                            Place of Supply:{" "}
                            <strong>
                                {invoice.placeOfSupply ||
                                    invoice.customerState ||
                                    "-"}
                            </strong>
                        </p>

                        {invoice.purchaseOrderNumber && (
                            <p>
                                PO Number:{" "}
                                <strong>
                                    {invoice.purchaseOrderNumber}
                                </strong>
                            </p>
                        )}
                    </div>
                </section>

                {/* PRODUCT TABLE */}
                <section className={styles.productSection}>
                    <div className={styles.tableWrapper}>
                        <table className={styles.productTable}>
                            <thead>
                                <tr>
                                    <th>#</th>
                                    <th>Product</th>
                                    <th>SKU</th>
                                    <th>Qty</th>
                                    <th>Unit Price</th>
                                    <th>Discount</th>
                                    <th className={styles.right}>
                                        Amount
                                    </th>
                                </tr>
                            </thead>

                            <tbody>
                                {items.map((item, index) => (
                                    <tr key={item.id || index}>
                                        <td>{index + 1}</td>

                                        <td>
                                            <strong>
                                                {item.productName ||
                                                    item.product?.productName ||
                                                    "-"}
                                            </strong>

                                            {item.variantName && (
                                                <small>
                                                    {item.variantName}
                                                </small>
                                            )}
                                        </td>

                                        <td>{item.sku || "-"}</td>

                                        <td>
                                            {item.quantity ?? 0}
                                        </td>

                                        <td>
                                            {money(item.unitPrice)}
                                        </td>

                                        <td>
                                            {money(item.discountAmount)}
                                        </td>

                                        <td className={styles.right}>
                                            {money(
                                                item.lineTotal ??
                                                item.taxableAmount
                                            )}
                                        </td>
                                    </tr>
                                ))}

                                {items.length === 0 && (
                                    <tr>
                                        <td
                                            colSpan="7"
                                            className={styles.emptyRow}
                                        >
                                            No invoice items found.
                                        </td>
                                    </tr>
                                )}
                            </tbody>
                        </table>
                    </div>
                </section>

                {/* NOTES AND TOTALS */}
                <section className={styles.totalsSection}>
                    <div className={styles.notes}>
                        <h3>Notes</h3>

                        <p>
                            {invoice.invoiceNotes ||
                                "Thank you for your business."}
                        </p>

                        {invoice.termsAndConditions && (
                            <>
                                <h3>Terms & Conditions</h3>

                                <p>
                                    {invoice.termsAndConditions}
                                </p>
                            </>
                        )}
                    </div>

                    <div className={styles.totals}>
                        <div>
                            <span>Subtotal</span>
                            <strong>{money(subtotal)}</strong>
                        </div>

                        <div>
                            <span>Discount</span>
                            <strong>
                                - {money(discount)}
                            </strong>
                        </div>

                        <div>
                            <span>Taxable Amount</span>
                            <strong>{money(taxable)}</strong>
                        </div>

                        {gstEnabled && (
                            <>
                                {cgst > 0 && (
                                    <div>
                                        <span>CGST</span>
                                        <strong>{money(cgst)}</strong>
                                    </div>
                                )}

                                {sgst > 0 && (
                                    <div>
                                        <span>SGST</span>
                                        <strong>{money(sgst)}</strong>
                                    </div>
                                )}

                                {igst > 0 && (
                                    <div>
                                        <span>IGST</span>
                                        <strong>{money(igst)}</strong>
                                    </div>
                                )}

                                <div>
                                    <span>Total Tax</span>
                                    <strong>{money(totalTax)}</strong>
                                </div>
                            </>
                        )}

                        <div>
                            <span>Round Off</span>
                            <strong>{money(roundOff)}</strong>
                        </div>

                        {/* GRAND TOTAL */}
                        <div className={styles.grandTotal}>
                            <span>Grand Total</span>
                            <strong>{money(grandTotal)}</strong>
                        </div>

                        {/* BALANCE DUE PDF MODE */}
                        {invoicePdfMode === "BALANCE" && (
                            <>
                                <div className={styles.balance}>
                                    <span>Paid Amount</span>
                                    <strong>{money(totalPaid)}</strong>
                                </div>

                                <div className={styles.balance}>
                                    <span>Balance Due</span>
                                    <strong>{money(balanceDue)}</strong>
                                </div>
                            </>
                        )}
                    </div>
                </section>

                {/* AUTHORIZED SIGNATURE */}
                <section className={styles.signatureSection}>
                    <div className={styles.authorizedSignature}>
                        <strong>
                            {invoice.authorizedPersonName || ""}
                        </strong>

                        <p>Authorized Signatory</p>
                    </div>
                </section>
            </div>

            {/* PAYMENT HISTORY - NOT PRINTED */}
            <section
                className={`${styles.card} ${styles.historyCard} ${styles.noPrint}`}
            >
                <div className={styles.sectionHeading}>
                    <div>
                        <h2>Payment History</h2>

                        <p>
                            Payments recorded against this invoice.
                        </p>
                    </div>
                </div>

                {payments.length > 0 ? (
                    <div className={styles.tableWrapper}>
                        <table className={styles.historyTable}>
                            <thead>
                                <tr>
                                    <th>Payment Date</th>
                                    <th>Method</th>
                                    <th>Reference</th>
                                    <th>Amount</th>
                                </tr>
                            </thead>

                            <tbody>
                                {payments.map((payment, index) => (
                                    <tr key={payment.id || index}>
                                        <td>
                                            {dateFormat(
                                                payment.paymentDate ||
                                                payment.createdAt
                                            )}
                                        </td>

                                        <td>
                                            {payment.paymentMethod || "-"}
                                        </td>

                                        <td>
                                            {payment.transactionReference || "-"}
                                        </td>

                                        <td>
                                            {money(payment.amount)}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                ) : (
                    <div className={styles.emptyState}>
                        Payment history is not included in the invoice
                        response. Add a payment-history endpoint to
                        display individual payment records here.
                    </div>
                )}
            </section>

            {/* SALES RETURN HISTORY - NOT PRINTED */}
            <section
                className={`${styles.card} ${styles.historyCard} ${styles.noPrint}`}
            >
                <div className={styles.sectionHeading}>
                    <div>
                        <h2>Sales Return History</h2>

                        <p>
                            Returns associated with this invoice.
                        </p>
                    </div>
                </div>

                {returns.length > 0 ? (
                    <div className={styles.tableWrapper}>
                        <table className={styles.historyTable}>
                            <thead>
                                <tr>
                                    <th>Return Number</th>
                                    <th>Date</th>
                                    <th>Reason</th>
                                    <th>Return Amount</th>
                                    <th>Status</th>
                                </tr>
                            </thead>

                            <tbody>
                                {returns.map((item, index) => (
                                    <tr key={item.id || index}>
                                        <td>
                                            {item.returnNumber || "-"}
                                        </td>

                                        <td>
                                            {dateFormat(item.returnDate)}
                                        </td>

                                        <td>
                                            {item.returnReason || "-"}
                                        </td>

                                        <td>
                                            {money(item.totalReturnAmount)}
                                        </td>

                                        <td>
                                            <span
                                                className={`${styles.status} ${getStatusClass(
                                                    item.returnStatus
                                                )}`}
                                            >
                                                {item.returnStatus || "-"}
                                            </span>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                ) : (
                    <div className={styles.emptyState}>
                        No sales returns found for this invoice.
                    </div>
                )}
            </section>
        </div>
    );
}

export default SalesInvoiceDetails;
