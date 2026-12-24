
import { useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";

import { getAllSalesInvoices } from "../../services/salesInvoiceService";
import { createSalesReturn } from "../../services/salesReturnService";

import styles from "./SalesReturnAdd.module.css";

const money = (value) =>
    Number(value || 0).toLocaleString("en-IN", {
        style: "currency",
        currency: "INR",
        minimumFractionDigits: 2,
    });

const today = new Date().toISOString().split("T")[0];

const SalesReturnAdd = () => {
    const navigate = useNavigate();

    const [invoices, setInvoices] = useState([]);
    const [invoiceSearch, setInvoiceSearch] = useState("");
    const [invoice, setInvoice] = useState(null);
    const [invoiceItems, setInvoiceItems] = useState([]);

    const [dropdownOpen, setDropdownOpen] = useState(false);
    const [loadingInvoices, setLoadingInvoices] = useState(false);
    const [invoicesLoaded, setInvoicesLoaded] = useState(false);

    const [returnDate, setReturnDate] = useState(today);
    const [returnReason, setReturnReason] = useState("");
    const [returnDescription, setReturnDescription] = useState("");
    const [notes, setNotes] = useState("");

    const [returnItems, setReturnItems] = useState({});

    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState("");

    // LOAD INVOICES
    const loadInvoices = async () => {
        if (invoicesLoaded || loadingInvoices) return;

        try {
            setLoadingInvoices(true);
            setError("");

            const response = await getAllSalesInvoices();

            if (!Array.isArray(response)) {
                throw new Error("Invalid sales invoice response.");
            }

            setInvoices(response);
            setInvoicesLoaded(true);
        } catch (err) {
            console.error("Invoice loading failed:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load sales invoices."
            );
        } finally {
            setLoadingInvoices(false);
        }
    };

    // FILTER INVOICES
    const filteredInvoices = useMemo(() => {
        const search = invoiceSearch.trim().toLowerCase();

        if (!search) {
            return invoices.slice(0, 20);
        }

        return invoices
            .filter((item) => {
                const number = String(item.invoiceNumber || "").toLowerCase();
                const customer = String(item.customerName || "").toLowerCase();

                return number.includes(search) || customer.includes(search);
            })
            .slice(0, 20);
    }, [invoices, invoiceSearch]);

    // SELECT INVOICE
    const selectInvoice = (selectedInvoice) => {
        setInvoice(selectedInvoice);
        setInvoiceSearch(selectedInvoice.invoiceNumber || "");

        const items = Array.isArray(selectedInvoice.items)
            ? selectedInvoice.items
            : [];

        setInvoiceItems(items);
        setReturnItems({});
        setDropdownOpen(false);
        setError("");
    };

    // SEARCH INPUT
    const handleInvoiceSearch = (value) => {
        setInvoiceSearch(value);
        setInvoice(null);
        setInvoiceItems([]);
        setReturnItems({});
        setDropdownOpen(true);
        setError("");
    };

    // KEYBOARD SELECTION
    const handleInvoiceKeyDown = (e) => {
        if (e.key === "Enter" && filteredInvoices.length > 0) {
            e.preventDefault();
            selectInvoice(filteredInvoices[0]);
        }

        if (e.key === "Escape") {
            setDropdownOpen(false);
        }
    };

    // UPDATE RETURN ITEM
    const updateReturnItem = (itemId, field, value) => {
        setReturnItems((previous) => ({
            ...previous,
            [itemId]: {
                ...previous[itemId],
                [field]: value,
            },
        }));
    };

    // SOLD QUANTITY
    const getRemainingQuantity = (item) => {
        return Number(item.quantity || 0);
    };

    // SELECTED ITEMS
    const selectedItems = useMemo(() => {
        return invoiceItems
            .filter((item) => returnItems[item.id]?.selected)
            .map((item) => {
                const quantity = Number(
                    returnItems[item.id]?.returnQuantity || 0
                );

                const unitPrice = Number(item.unitPrice || 0);

                return {
                    item,
                    quantity,
                    unitPrice,
                    total: quantity * unitPrice,
                };
            });
    }, [invoiceItems, returnItems]);

    // TOTAL RETURN AMOUNT
    const totalReturnAmount = selectedItems.reduce(
        (total, item) => total + item.total,
        0
    );

    // SUBMIT RETURN
    const handleSubmit = async (e) => {
        e.preventDefault();

        if (submitting) return;

        setError("");

        if (!invoice) {
            setError("Please select an original invoice.");
            return;
        }

        if (!returnDate) {
            setError("Please select a return date.");
            return;
        }

        if (!returnReason) {
            setError("Please select a return reason.");
            return;
        }

        if (selectedItems.length === 0) {
            setError("Please select at least one product to return.");
            return;
        }

        for (const selected of selectedItems) {
            if (
                !Number.isFinite(selected.quantity) ||
                selected.quantity <= 0
            ) {
                setError("Return quantity must be greater than zero.");
                return;
            }

            if (selected.quantity > getRemainingQuantity(selected.item)) {
                setError(
                    `Return quantity exceeds sold quantity for ${selected.item.productName || "this product"}.`
                );
                return;
            }

            if (
                !Number.isFinite(selected.unitPrice) ||
                selected.unitPrice < 0
            ) {
                setError("Invalid original invoice price.");
                return;
            }
        }

        const payload = {
            invoiceNumber: invoice.invoiceNumber,
            returnDate,
            returnReason,
            returnDescription,
            notes,

            items: selectedItems.map((selected) => ({
                salesInvoiceItemId: selected.item.id,
                returnQuantity: selected.quantity,
                returnUnitPrice: selected.unitPrice,
                itemCondition: "GOOD",
                notes: "",
            })),
        };

        try {
            setSubmitting(true);

            const response = await createSalesReturn(payload);

            // VERIFY SAVED RETURN ID
            if (!response?.id) {
                console.error("Unexpected create response:", response);

                throw new Error(
                    "Return may have been saved, but the server did not return its ID. Check the sales returns list before submitting again."
                );
            }

            // OPEN SAVED RETURN DETAILS PAGE
            navigate(`/sales-returns/${response.id}`, {
                replace: true,
            });

        } catch (err) {
            console.error("Sales return creation failed:", err);

            setError(
                err.response?.data?.message ||
                err.message ||
                "Unable to create sales return."
            );
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <div className={styles.page}>

            {/* HEADER */}
            <div className={styles.header}>
                <div>
                    <h1>Create Sales Return</h1>
                    <p>Create a return against an existing sales invoice.</p>
                </div>

                <button
                    type="button"
                    className={styles.backButton}
                    onClick={() => navigate("/sales-returns")}
                >
                    Back
                </button>
            </div>

            {/* ORIGINAL INVOICE */}
            <div className={styles.section}>
                <h2>Original Invoice</h2>

                <div style={{ position: "relative", maxWidth: "600px" }}>
                    <input
                        type="text"
                        placeholder="Search invoice number or customer name..."
                        value={invoiceSearch}
                        autoComplete="off"
                        onFocus={() => {
                            setDropdownOpen(true);
                            loadInvoices();
                        }}
                        onChange={(e) =>
                            handleInvoiceSearch(e.target.value)
                        }
                        onKeyDown={handleInvoiceKeyDown}
                        style={{
                            width: "100%",
                            padding: "12px 14px",
                            border: "1px solid #d1d5db",
                            borderRadius: "8px",
                            fontSize: "14px",
                            boxSizing: "border-box",
                        }}
                    />

                    {dropdownOpen && (
                        <div
                            style={{
                                position: "absolute",
                                top: "calc(100% + 5px)",
                                left: 0,
                                right: 0,
                                background: "#ffffff",
                                border: "1px solid #d1d5db",
                                borderRadius: "8px",
                                maxHeight: "280px",
                                overflowY: "auto",
                                zIndex: 100,
                                boxShadow: "0 5px 15px rgba(0,0,0,0.12)",
                            }}
                        >
                            {loadingInvoices ? (
                                <div style={{ padding: "14px" }}>
                                    Loading invoices...
                                </div>
                            ) : filteredInvoices.length > 0 ? (
                                filteredInvoices.map((item) => (
                                    <div
                                        key={item.id}
                                        onMouseDown={(e) => {
                                            e.preventDefault();
                                            selectInvoice(item);
                                        }}
                                        style={{
                                            padding: "12px 14px",
                                            cursor: "pointer",
                                            borderBottom: "1px solid #eeeeee",
                                        }}
                                    >
                                        <strong>{item.invoiceNumber}</strong>

                                        <div
                                            style={{
                                                display: "flex",
                                                justifyContent: "space-between",
                                                gap: "10px",
                                                marginTop: "5px",
                                                fontSize: "12px",
                                                color: "#6b7280",
                                            }}
                                        >
                                            <span>
                                                {item.customerName || "No customer"}
                                            </span>

                                            <span>
                                                {money(item.grandTotal)}
                                            </span>
                                        </div>
                                    </div>
                                ))
                            ) : (
                                <div style={{ padding: "14px" }}>
                                    No matching invoices found.
                                </div>
                            )}
                        </div>
                    )}
                </div>

                {/* INVOICE DETAILS */}
                {invoice && (
                    <div className={styles.invoiceInfo}>
                        <div>
                            <span>Invoice Number</span>
                            <strong>{invoice.invoiceNumber}</strong>
                        </div>

                        <div>
                            <span>Invoice Date</span>
                            <strong>{invoice.invoiceDate || "-"}</strong>
                        </div>

                        <div>
                            <span>Customer</span>
                            <strong>{invoice.customerName || "-"}</strong>
                        </div>

                        <div>
                            <span>Grand Total</span>
                            <strong>{money(invoice.grandTotal)}</strong>
                        </div>
                    </div>
                )}
            </div>

            {/* RETURN FORM */}
            {invoice && (
                <form onSubmit={handleSubmit}>

                    {/* RETURN DETAILS */}
                    <div className={styles.section}>
                        <h2>Return Details</h2>

                        <div className={styles.formGrid}>
                            <div className={styles.formGroup}>
                                <label>Return Date *</label>

                                <input
                                    type="date"
                                    value={returnDate}
                                    onChange={(e) => setReturnDate(e.target.value)}
                                    required
                                />
                            </div>

                            <div className={styles.formGroup}>
                                <label>Return Reason *</label>

                                <select
                                    value={returnReason}
                                    onChange={(e) => setReturnReason(e.target.value)}
                                    required
                                >
                                    <option value="">Select reason</option>
                                    <option value="DAMAGED">Damaged</option>
                                    <option value="WRONG_PRODUCT">Wrong Product</option>
                                    <option value="DEFECTIVE">Defective</option>
                                    <option value="CUSTOMER_REQUEST">Customer Request</option>
                                    <option value="OTHER">Other</option>
                                </select>
                            </div>

                            <div className={`${styles.formGroup} ${styles.fullWidth}`}>
                                <label>Return Description</label>

                                <textarea
                                    rows="3"
                                    value={returnDescription}
                                    onChange={(e) => setReturnDescription(e.target.value)}
                                    placeholder="Enter return description..."
                                />
                            </div>

                            <div className={`${styles.formGroup} ${styles.fullWidth}`}>
                                <label>Notes</label>

                                <textarea
                                    rows="2"
                                    value={notes}
                                    onChange={(e) => setNotes(e.target.value)}
                                    placeholder="Additional notes..."
                                />
                            </div>
                        </div>
                    </div>

                    {/* PRODUCTS */}
                    <div className={styles.section}>
                        <h2>Products to Return</h2>

                        {invoiceItems.length === 0 ? (
                            <p className={styles.empty}>
                                No invoice items found.
                            </p>
                        ) : (
                            <div className={styles.tableContainer}>
                                <table className={styles.table}>
                                    <thead>
                                        <tr>
                                            <th>Select</th>
                                            <th>Product</th>
                                            <th>Sold Qty</th>
                                            <th>Original Price</th>
                                            <th>Return Qty</th>
                                            <th>Return Price</th>
                                            <th>Return Amount</th>
                                        </tr>
                                    </thead>

                                    <tbody>
                                        {invoiceItems.map((item) => {
                                            const selected = returnItems[item.id] || {};
                                            const quantity = Number(selected.returnQuantity || 0);
                                            const price = Number(item.unitPrice || 0);
                                            const remaining = getRemainingQuantity(item);

                                            return (
                                                <tr key={item.id}>
                                                    <td>
                                                        <input
                                                            type="checkbox"
                                                            checked={Boolean(selected.selected)}
                                                            onChange={(e) =>
                                                                updateReturnItem(
                                                                    item.id,
                                                                    "selected",
                                                                    e.target.checked
                                                                )
                                                            }
                                                        />
                                                    </td>

                                                    <td>
                                                        <strong>
                                                            {item.productName || "-"}
                                                        </strong>

                                                        {item.variantName && (
                                                            <small>{item.variantName}</small>
                                                        )}
                                                    </td>

                                                    <td>{item.quantity}</td>

                                                    <td>{money(item.unitPrice)}</td>

                                                    <td>
                                                        <input
                                                            className={styles.numberInput}
                                                            type="number"
                                                            min="0.001"
                                                            max={remaining}
                                                            step="0.001"
                                                            disabled={!selected.selected}
                                                            value={selected.returnQuantity || ""}
                                                            onChange={(e) =>
                                                                updateReturnItem(
                                                                    item.id,
                                                                    "returnQuantity",
                                                                    e.target.value
                                                                )
                                                            }
                                                        />
                                                    </td>

                                                    <td>
                                                        <strong>
                                                            {money(item.unitPrice)}
                                                        </strong>
                                                    </td>

                                                    <td className={styles.amount}>
                                                        {money(quantity * price)}
                                                    </td>
                                                </tr>
                                            );
                                        })}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </div>

                    {/* TOTAL */}
                    <div className={styles.totalSection}>
                        <div>
                            <span>GST</span>
                            <strong>{money(0)}</strong>
                        </div>

                        <div className={styles.grandTotal}>
                            <span>Total Return Amount</span>
                            <strong>{money(totalReturnAmount)}</strong>
                        </div>
                    </div>

                    {/* ACTIONS */}
                    <div className={styles.actions}>
                        <button
                            type="button"
                            className={styles.cancelButton}
                            onClick={() => navigate("/sales-returns")}
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            className={styles.submitButton}
                            disabled={submitting}
                        >
                            {submitting ? "Creating..." : "Create Sales Return"}
                        </button>
                    </div>
                </form>
            )}

            {error && (
                <div className={styles.errorMessage}>
                    {error}
                </div>
            )}

        </div>
    );
};

export default SalesReturnAdd;
