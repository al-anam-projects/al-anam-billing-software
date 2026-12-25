
import { useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import { getQuotationById } from "../../../services/quotationService";

import styles from "./quotationdetails.module.css";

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

    if (["ACCEPTED", "CONVERTED"].includes(value)) {
        return styles.success;
    }

    if (["SENT", "DRAFT"].includes(value)) {
        return styles.warning;
    }

    if (["REJECTED", "EXPIRED"].includes(value)) {
        return styles.danger;
    }

    return styles.neutral;
};

const isExpired = (validUntil, status) => {
    if (!validUntil || status === "CONVERTED") return false;

    const expiry = new Date(validUntil);
    expiry.setHours(23, 59, 59, 999);

    return expiry < new Date();
};

function QuotationDetails() {
    const { quotationId } = useParams();
    const navigate = useNavigate();

    const documentRef = useRef(null);

    const [quotation, setQuotation] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [downloadingPdf, setDownloadingPdf] = useState(false);

    const loadQuotation = async () => {
        try {
            setLoading(true);
            setError("");

            const response = await getQuotationById(quotationId);
            const data = response?.data ?? response;

            setQuotation(data);
        } catch (err) {
            console.error("Failed to load quotation:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load quotation details."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadQuotation();
    }, [quotationId]);

    const handlePrint = async () => {
        await new Promise((resolve) =>
            requestAnimationFrame(() =>
                requestAnimationFrame(resolve)
            )
        );

        window.print();
    };

    const handleDownloadPdf = async () => {
        const element = documentRef.current;

        if (!element) {
            setError("Quotation document is not available.");
            return;
        }

        const originalStyle = element.getAttribute("style");

        try {
            setDownloadingPdf(true);
            setError("");

            await new Promise((resolve) =>
                requestAnimationFrame(() =>
                    requestAnimationFrame(resolve)
                )
            );

            const html2canvasModule = await import("html2canvas");
            const html2canvas =
                html2canvasModule.default || html2canvasModule;

            const jsPDFModule = await import("jspdf");
            const { jsPDF } = jsPDFModule;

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

            await new Promise((resolve) =>
                requestAnimationFrame(resolve)
            );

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
                throw new Error("Quotation capture is empty.");
            }

            const pdf = new jsPDF({
                orientation: "portrait",
                unit: "mm",
                format: "a4",
                compress: true,
            });

            const pageWidth = 210;
            const pageHeight = 297;
            const borderInset = 5;

            const availableWidth = pageWidth - borderInset * 2;
            const availableHeight = pageHeight - borderInset * 2;

            const imageRatio = canvas.width / canvas.height;
            const availableRatio = availableWidth / availableHeight;

            let imageWidth;
            let imageHeight;

            if (imageRatio > availableRatio) {
                imageWidth = availableWidth;
                imageHeight = imageWidth / imageRatio;
            } else {
                imageHeight = availableHeight;
                imageWidth = imageHeight * imageRatio;
            }

            const imageX = (pageWidth - imageWidth) / 2;
            const imageY = (pageHeight - imageHeight) / 2;

            pdf.addImage(
                canvas.toDataURL("image/jpeg", 0.95),
                "JPEG",
                imageX,
                imageY,
                imageWidth,
                imageHeight,
                undefined,
                "FAST"
            );

            pdf.setDrawColor(0, 0, 0);
            pdf.setLineWidth(0.4);

            pdf.rect(
                borderInset,
                borderInset,
                availableWidth,
                availableHeight
            );

            const quotationNumber =
                quotation?.quotationNumber ||
                quotation?.quotationNo ||
                "VYLUX-Quotation";

            const filename =
                `${quotationNumber}_Quotation`
                    .replace(/[^\w-]/g, "_") + ".pdf";

            pdf.save(filename);

        } catch (err) {
            console.error("Quotation PDF failed:", err);

            setError(
                "Unable to download PDF. Please try printing instead."
            );
        } finally {
            if (element) {
                element.classList.remove(styles.pdfCapture);

                if (originalStyle === null) {
                    element.removeAttribute("style");
                } else {
                    element.setAttribute("style", originalStyle);
                }
            }

            setDownloadingPdf(false);
        }
    };

    if (loading) {
        return (
            <div className={styles.loadingPage}>
                <div className={styles.loader}></div>
                <p>Loading quotation details...</p>
            </div>
        );
    }

    if (!quotation) {
        return (
            <div className={styles.page}>
                <div className={styles.errorCard}>
                    <h2>Quotation not found</h2>

                    <p>
                        {error ||
                            "The requested quotation could not be found."}
                    </p>

                    <button onClick={() => navigate("/quotations")}>
                        Back to Quotations
                    </button>
                </div>
            </div>
        );
    }

    const quotationNumber =
        quotation.quotationNumber ||
        quotation.quotationNo ||
        "-";

    const quotationStatus = "DRAFT";

    const expired = isExpired(
        quotation.validUntil,
        quotationStatus
    );

    const displayedStatus = expired ? "EXPIRED" : "DRAFT";

    const items = Array.isArray(quotation.items)
        ? quotation.items
        : quotation.quotationItems || [];

    const customerName =
        quotation.customerName ||
        quotation.customer?.shopName ||
        quotation.customer?.ownerName ||
        quotation.customer?.name ||
        "-";

    const customerPhone =
        quotation.customerPhone ||
        quotation.customer?.phoneNumber ||
        quotation.customer?.phone ||
        "-";

    const customerAddress =
        quotation.customerAddress ||
        quotation.customer?.address ||
        "-";

    const customerGstNumber =
        quotation.customerGstNumber ||
        quotation.customer?.gstNumber ||
        "";

    const businessName = "VYLUX ELECTRICALS";

    const businessAddress =
        quotation.businessAddress ||
        quotation.businessSettings?.businessAddress ||
        "";

    const businessCity =
        quotation.businessCity ||
        quotation.businessSettings?.city ||
        "";

    const businessDistrict =
        quotation.businessDistrict ||
        quotation.businessSettings?.district ||
        "";

    const businessState =
        quotation.businessState ||
        quotation.businessSettings?.state ||
        "";

    const businessPincode =
        quotation.businessPincode ||
        quotation.businessSettings?.pincode ||
        "";

    const businessPhone =
        quotation.businessPhone ||
        quotation.businessSettings?.phoneNumber ||
        "-";

    const gstEnabled = quotation.gstEnabled === true;

    const businessGstNumber =
        quotation.businessGstNumber ||
        quotation.businessSettings?.gstNumber ||
        "";

    const subtotal = Number(quotation.subtotal || 0);
    const discount = Number(quotation.totalDiscount || 0);

    const taxable = Number(
        quotation.totalTaxableAmount ??
        subtotal - discount
    );

    const cgst = Number(quotation.cgstAmount || 0);
    const sgst = Number(quotation.sgstAmount || 0);
    const igst = Number(quotation.igstAmount || 0);

    const totalTax = Number(
        quotation.totalTaxAmount ??
        cgst + sgst + igst
    );

    const roundOff = Number(quotation.roundOff || 0);
    const grandTotal = Number(quotation.grandTotal || 0);

    return (
        <div className={styles.page}>

            {/* HEADER ACTIONS */}
            <div className={`${styles.header} ${styles.noPrint}`}>
                <div>
                    <div className={styles.breadcrumb}>
                        Quotations <span>/</span> {quotationNumber}
                    </div>

                    <h1>Quotation Details</h1>

                    <p>
                        View, print and manage this customer quotation.
                    </p>
                </div>

                <div className={styles.headerActions}>
                    <button
                        className={styles.secondaryButton}
                        onClick={() => navigate("/quotations")}
                    >
                        ← Back
                    </button>

                    <button
                        className={styles.secondaryButton}
                        onClick={() =>
                            navigate(`/quotations/edit/${quotationId}`)
                        }
                    >
                        Edit Quotation
                    </button>

                    <button
                        className={styles.secondaryButton}
                        onClick={handlePrint}
                    >
                        Print A4
                    </button>

                    <button
                        className={styles.primaryButton}
                        onClick={handleDownloadPdf}
                        disabled={downloadingPdf}
                    >
                        {downloadingPdf
                            ? "Preparing PDF..."
                            : "Download PDF"}
                    </button>
                </div>
            </div>

            {error && (
                <div className={`${styles.errorBanner} ${styles.noPrint}`}>
                    {error}
                    <button onClick={() => setError("")}>×</button>
                </div>
            )}

            {/* QUOTATION DOCUMENT */}
            <div
                ref={documentRef}
                className={styles.quotationDocument}
            >

                {/* BUSINESS HEADER */}
                <section className={styles.quotationTop}>
                    <div className={styles.businessDetails}>
                        <span className={styles.quotationLabel}>
                            QUOTATION
                        </span>

                        <h2>{businessName}</h2>

                        <p className={styles.authorizationText}>
                            OFFICIAL QUOTATION
                            <span>
                                AUTHORIZED BY VYLUX ELECTRICALS
                            </span>
                        </p>

                        {businessAddress && <p>{businessAddress}</p>}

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
                            <strong>Phone:</strong> {businessPhone}
                        </p>

                        {gstEnabled && businessGstNumber && (
                            <p>
                                <strong>GSTIN:</strong> {businessGstNumber}
                            </p>
                        )}
                    </div>

                    <div className={styles.quotationMeta}>
                        <h3>{quotationNumber}</h3>

                        <p>
                            Quotation Date:{" "}
                            <strong>
                                {dateFormat(quotation.quotationDate)}
                            </strong>
                        </p>

                        <p>
                            Valid Until:{" "}
                            <strong>
                                {dateFormat(quotation.validUntil)}
                            </strong>
                        </p>

                        <p>
                            Price Type:{" "}
                            <strong>{quotation.priceType || "-"}</strong>
                        </p>

                        <p>
                            Status:{" "}
                            <span
                                className={`${styles.status} ${getStatusClass(displayedStatus)}`}
                            >
                                {displayedStatus}
                            </span>
                        </p>
                    </div>
                </section>

                <div className={styles.divider}></div>

                {/* CUSTOMER DETAILS */}
                <section className={styles.customerSection}>
                    <div>
                        <h3>Prepared For</h3>

                        <strong>{customerName}</strong>

                        <p>{customerAddress}</p>
                        <p>Phone: {customerPhone}</p>

                        {gstEnabled && customerGstNumber && (
                            <p>
                                <strong>GSTIN:</strong> {customerGstNumber}
                            </p>
                        )}
                    </div>

                    <div>
                        <h3>Quotation Information</h3>

                        <p>
                            Quotation Number:{" "}
                            <strong>{quotationNumber}</strong>
                        </p>

                        <p>
                            Date:{" "}
                            <strong>
                                {dateFormat(quotation.quotationDate)}
                            </strong>
                        </p>

                        <p>
                            Valid Until:{" "}
                            <strong>
                                {dateFormat(quotation.validUntil)}
                            </strong>
                        </p>

                        <p>
                            Place of Supply:{" "}
                            <strong>
                                {quotation.placeOfSupply || "-"}
                            </strong>
                        </p>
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

                                        <td>{item.quantity ?? 0}</td>

                                        <td>{money(item.unitPrice)}</td>

                                        <td>{money(item.discountAmount)}</td>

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
                                            No quotation items found.
                                        </td>
                                    </tr>
                                )}
                            </tbody>
                        </table>
                    </div>
                </section>

                {/* TOTALS AND NOTES */}
                <section className={styles.totalsSection}>
                    <div className={styles.notes}>
                        <h3>Notes</h3>

                        <p>
                            {quotation.quotationNotes ||
                                "Thank you for giving us the opportunity to serve you."}
                        </p>

                        {quotation.termsAndConditions && (
                            <>
                                <h3>Terms & Conditions</h3>
                                <p>{quotation.termsAndConditions}</p>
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
                            <strong>- {money(discount)}</strong>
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

                        <div className={styles.grandTotal}>
                            <span>Quotation Total</span>
                            <strong>{money(grandTotal)}</strong>
                        </div>
                    </div>
                </section>

                {/* AUTHORIZATION SECTION */}
                <section className={styles.signatureSection}>
                    <div className={styles.authorizedSignature}>
                        <strong>
                            For VYLUX ELECTRICALS
                        </strong>

                        <p>Authorized Signatory</p>
                    </div>
                </section>

                {/* FOOTER */}
                <div className={styles.footerNote}>
                    This is a computer-generated quotation issued by
                    VYLUX ELECTRICALS. It does not require a physical
                    signature unless specifically requested.
                    <p>
                        This document is a quotation only and is not a sales invoice.
                    </p>
                </div>

            </div>
        </div>
    );
}

export default QuotationDetails;
