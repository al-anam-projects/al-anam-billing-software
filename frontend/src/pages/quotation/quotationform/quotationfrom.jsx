
import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";

import api from "../../../services/apiService";
import { createQuotation } from "../../../services/quotationService";

import styles from "./quotationform.module.css";

const money = (value) =>
    Number(value || 0).toLocaleString("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2,
    });

const today = () => {
    const date = new Date();
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;
};

const getDefaultValidity = () => {
    const date = new Date();
    date.setDate(date.getDate() + 15);

    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;
};

const getStateCodeFromGstin = (gstNumber) => {
    const gstin = String(gstNumber || "").trim().toUpperCase();

    return /^[0-9]{2}[A-Z0-9]{13}$/.test(gstin)
        ? gstin.substring(0, 2)
        : "";
};

const getCustomerStateCode = (customer) => {
    const savedCode = String(customer?.gstStateCode || "").trim();

    if (/^[0-9]{2}$/.test(savedCode)) return savedCode;

    const gstinCode = getStateCodeFromGstin(customer?.gstNumber);

    if (gstinCode) return gstinCode;

    const fallbackCode = String(customer?.stateCode || "").trim();

    return /^[0-9]{2}$/.test(fallbackCode) ? fallbackCode : "";
};

const getBusinessStateCode = (business) => {
    const savedCode = String(business?.stateCode || "").trim();

    if (/^[0-9]{2}$/.test(savedCode)) return savedCode;

    return getStateCodeFromGstin(business?.gstNumber);
};

const initialItem = () => ({
    productId: "",
    quantity: "1",
    unitPrice: "",
    discountAmount: "0",
});

function QuotationForm() {
    const navigate = useNavigate();

    const [customers, setCustomers] = useState([]);
    const [products, setProducts] = useState([]);
    const [businessSettings, setBusinessSettings] = useState(null);

    const [customerId, setCustomerId] = useState("");
    const [quotationDate, setQuotationDate] = useState(today());
    const [validUntil, setValidUntil] = useState(getDefaultValidity());

    const [priceType, setPriceType] = useState("WHOLESALE");
    const [gstEnabled, setGstEnabled] = useState(false);

    const [quotationNotes, setQuotationNotes] = useState("");
    const [termsAndConditions, setTermsAndConditions] = useState("");

    const [items, setItems] = useState([initialItem()]);

    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");

    useEffect(() => {
        const loadData = async () => {
            setLoading(true);
            setError("");

            try {
                const [
                    customerResponse,
                    productResponse,
                    businessResponse,
                ] = await Promise.all([
                    api.get("/customers"),
                    api.get("/products"),
                    api.get("/business-settings/active"),
                ]);

                const customerData = customerResponse.data;
                const productData = productResponse.data;

                setCustomers(
                    Array.isArray(customerData)
                        ? customerData
                        : customerData?.content || []
                );

                setProducts(
                    Array.isArray(productData)
                        ? productData
                        : productData?.content || []
                );

                setBusinessSettings(businessResponse.data || null);
            } catch (err) {
                console.error(err);
                setError(
                    err.response?.data?.message ||
                    "Unable to load customers, products or business settings."
                );
            } finally {
                setLoading(false);
            }
        };

        loadData();
    }, []);

    const selectedCustomer = customers.find(
        (customer) => String(customer.id) === String(customerId)
    );

    const customerStateCode = getCustomerStateCode(selectedCustomer);
    const businessStateCode = getBusinessStateCode(businessSettings);

    const isSameState =
        Boolean(customerStateCode) &&
        Boolean(businessStateCode) &&
        customerStateCode === businessStateCode;

    const isInterState =
        Boolean(customerStateCode) &&
        Boolean(businessStateCode) &&
        customerStateCode !== businessStateCode;

    const getProductPrice = (product, selectedType = priceType) => {
        if (!product) return 0;

        return Number(
            selectedType === "RETAIL"
                ? product.retailPrice ?? 0
                : product.wholesalePrice ?? 0
        );
    };

    const updateItem = (index, field, value) => {
        setItems((previous) =>
            previous.map((item, itemIndex) =>
                itemIndex === index
                    ? { ...item, [field]: value }
                    : item
            )
        );
    };

    const handleProductChange = (index, productId) => {
        const product = products.find(
            (item) => String(item.id) === String(productId)
        );

        setItems((previous) =>
            previous.map((item, itemIndex) => {
                if (itemIndex !== index) return item;

                return {
                    ...item,
                    productId: product ? product.id : "",
                    unitPrice: product
                        ? String(getProductPrice(product))
                        : "",
                };
            })
        );
    };

    const changePriceType = (value) => {
        setPriceType(value);

        setItems((previous) =>
            previous.map((item) => {
                const product = products.find(
                    (product) =>
                        String(product.id) === String(item.productId)
                );

                return {
                    ...item,
                    unitPrice: product
                        ? String(getProductPrice(product, value))
                        : item.unitPrice,
                };
            })
        );
    };

    const addItem = () => {
        setItems((previous) => [...previous, initialItem()]);
    };

    const removeItem = (index) => {
        setItems((previous) =>
            previous.length === 1
                ? previous
                : previous.filter((_, i) => i !== index)
        );
    };

    const calculations = useMemo(() => {
        const calculatedItems = items.map((item) => {
            const quantity = Math.max(0, Number(item.quantity || 0));
            const unitPrice = Math.max(0, Number(item.unitPrice || 0));

            const grossAmount = quantity * unitPrice;

            const discountAmount = Math.min(
                grossAmount,
                Math.max(0, Number(item.discountAmount || 0))
            );

            return {
                ...item,
                quantity,
                unitPrice,
                grossAmount,
                discountAmount,
                taxableAmount: grossAmount - discountAmount,
            };
        });

        const subtotal = calculatedItems.reduce(
            (sum, item) => sum + item.grossAmount,
            0
        );

        const totalDiscount = calculatedItems.reduce(
            (sum, item) => sum + item.discountAmount,
            0
        );

        const taxableAmount = calculatedItems.reduce(
            (sum, item) => sum + item.taxableAmount,
            0
        );

        const cgstAmount =
            gstEnabled && isSameState ? taxableAmount * 0.09 : 0;

        const sgstAmount =
            gstEnabled && isSameState ? taxableAmount * 0.09 : 0;

        const igstAmount =
            gstEnabled && isInterState ? taxableAmount * 0.18 : 0;

        const totalTaxAmount =
            cgstAmount + sgstAmount + igstAmount;

        const beforeRoundOff = taxableAmount + totalTaxAmount;
        const grandTotal = Math.round(beforeRoundOff);
        const roundOff = grandTotal - beforeRoundOff;

        return {
            calculatedItems,
            subtotal,
            totalDiscount,
            taxableAmount,
            cgstAmount,
            sgstAmount,
            igstAmount,
            totalTaxAmount,
            roundOff,
            grandTotal,
        };
    }, [items, gstEnabled, isSameState, isInterState]);

    const quotationNumberFormat = `VLX/${quotationDate.substring(0, 4)}/QT/00001`;

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError("");

        if (!customerId) {
            setError("Please select a customer.");
            return;
        }

        if (!quotationDate || !validUntil) {
            setError("Please select quotation date and validity date.");
            return;
        }

        if (validUntil < quotationDate) {
            setError("Validity date cannot be earlier than quotation date.");
            return;
        }

        if (!items.length || items.some((item) => !item.productId)) {
            setError("Please select a product for every quotation item.");
            return;
        }

        if (calculations.calculatedItems.some((item) => item.quantity <= 0)) {
            setError("Product quantity must be greater than zero.");
            return;
        }

        if (calculations.calculatedItems.some((item) => item.unitPrice <= 0)) {
            setError("Product price must be greater than zero.");
            return;
        }

        if (
            calculations.calculatedItems.some(
                (item) => item.discountAmount > item.grossAmount
            )
        ) {
            setError("A line discount cannot exceed its product amount.");
            return;
        }

        if (gstEnabled) {
            if (!businessStateCode) {
                setError("Business GST state code is missing. Check Business Settings.");
                return;
            }

            if (!customerStateCode) {
                setError("Customer GST state code is missing. Check customer details.");
                return;
            }
        }

        try {
            setSaving(true);

            const payload = {
                customerId: Number(customerId),
                quotationDate,
                validUntil,
                priceType,
                gstEnabled: Boolean(gstEnabled),

                placeOfSupply: gstEnabled
                    ? selectedCustomer?.state || null
                    : null,

                placeOfSupplyStateCode: gstEnabled
                    ? customerStateCode
                    : null,

                quotationNotes: quotationNotes.trim() || null,
                termsAndConditions: termsAndConditions.trim() || null,

                items: calculations.calculatedItems.map((item) => ({
                    productId: Number(item.productId),
                    quantity: Number(item.quantity),
                    discountAmount: Number(item.discountAmount),
                })),
            };

            const response = await createQuotation(payload);
            const quotation = response?.data ?? response;

            if (quotation?.id) {
                navigate(`/quotations/${quotation.id}`);
            } else {
                navigate("/quotations");
            }
        } catch (err) {
            console.error("Quotation creation failed:", err);
            console.error("Backend response:", err.response?.data);

            const backendError = err.response?.data;

            setError(
                typeof backendError === "string"
                    ? backendError
                    : backendError?.message ||
                      backendError?.error ||
                      "Unable to create quotation. Please check the backend."
            );
        } finally {
            setSaving(false);
        }
    };

    return (
        <div className={styles.page}>
            <div className={styles.header}>
                <div>
                    <div className={styles.breadcrumb}>
                        Quotations <span>/</span> Create Quotation
                    </div>

                    <h1>Create Quotation</h1>

                    <p>
                        Prepare a price quotation for your customer.
                    </p>
                </div>

                <button
                    type="button"
                    className={styles.backButton}
                    onClick={() => navigate("/quotations")}
                >
                    ← Back to Quotations
                </button>
            </div>

            {error && (
                <div className={styles.errorBanner}>
                    <span>⚠</span>
                    {error}
                </div>
            )}

            <form onSubmit={handleSubmit}>
                <section className={styles.card}>
                    <div className={styles.sectionHeading}>
                        <div>
                            <h2>Quotation Information</h2>
                            <p>Select the customer and quotation details.</p>
                        </div>
                        <span className={styles.step}>01</span>
                    </div>

                    <div className={styles.formGrid}>
                        <label className={styles.field}>
                            <span>Customer <b>*</b></span>

                            <select
                                value={customerId}
                                onChange={(e) => setCustomerId(e.target.value)}
                                required
                                disabled={loading}
                            >
                                <option value="">Select customer</option>

                                {customers.map((customer) => (
                                    <option key={customer.id} value={customer.id}>
                                        {customer.shopName ||
                                            customer.customerName ||
                                            customer.name}
                                        {customer.phoneNumber
                                            ? ` - ${customer.phoneNumber}`
                                            : ""}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <label className={styles.field}>
                            <span>Quotation Date <b>*</b></span>
                            <input
                                type="date"
                                value={quotationDate}
                                onChange={(e) => setQuotationDate(e.target.value)}
                                required
                            />
                        </label>

                        <label className={styles.field}>
                            <span>Valid Until <b>*</b></span>
                            <input
                                type="date"
                                min={quotationDate}
                                value={validUntil}
                                onChange={(e) => setValidUntil(e.target.value)}
                                required
                            />
                        </label>

                        <label className={styles.field}>
                            <span>Price Type <b>*</b></span>

                            <select
                                value={priceType}
                                onChange={(e) => changePriceType(e.target.value)}
                            >
                                <option value="WHOLESALE">Wholesale</option>
                                <option value="RETAIL">Retail</option>
                            </select>
                        </label>

                        <div className={styles.customerInfo}>
                            <strong>Quotation Number Format</strong>
                            <div className={styles.customerDetails}>
                                <span>{quotationNumberFormat}</span>
                                <small>
                                    The backend generates the actual sequential quotation number.
                                </small>
                            </div>
                        </div>

                        <div className={styles.customerInfo}>
                            <strong>Selected Customer Details</strong>

                            {selectedCustomer ? (
                                <div className={styles.customerDetails}>
                                    <span>
                                        {selectedCustomer.ownerName ||
                                            selectedCustomer.customerName ||
                                            selectedCustomer.shopName ||
                                            "Name not available"}
                                    </span>

                                    <span>
                                        {selectedCustomer.phoneNumber ||
                                            "Phone not available"}
                                    </span>

                                    <span>
                                        {[
                                            selectedCustomer.city,
                                            selectedCustomer.state,
                                        ].filter(Boolean).join(", ") ||
                                            "Address not available"}
                                    </span>

                                    <span>
                                        GSTIN: {selectedCustomer.gstNumber || "Not provided"}
                                    </span>

                                    <span>
                                        GST State Code: {customerStateCode || "Not available"}
                                    </span>
                                </div>
                            ) : (
                                <small>Select a customer to view details.</small>
                            )}
                        </div>
                    </div>
                </section>

                <section className={styles.card}>
                    <div className={styles.sectionHeading}>
                        <div>
                            <h2>Products</h2>
                            <p>Add products, quantities and line discounts.</p>
                        </div>
                        <span className={styles.step}>02</span>
                    </div>

                    {loading ? (
                        <div className={styles.loading}>Loading products...</div>
                    ) : (
                        <>
                            <div className={styles.itemTableWrapper}>
                                <table className={styles.itemTable}>
                                    <thead>
                                        <tr>
                                            <th>Product</th>
                                            <th>Quantity</th>
                                            <th>Unit Price</th>
                                            <th>Discount</th>
                                            <th>Line Total</th>
                                            <th></th>
                                        </tr>
                                    </thead>

                                    <tbody>
                                        {items.map((item, index) => {
                                            const calculated =
                                                calculations.calculatedItems[index];

                                            return (
                                                <tr key={index}>
                                                    <td>
                                                        <select
                                                            value={item.productId}
                                                            onChange={(e) =>
                                                                handleProductChange(
                                                                    index,
                                                                    e.target.value
                                                                )
                                                            }
                                                            required
                                                        >
                                                            <option value="">
                                                                Select product
                                                            </option>

                                                            {products.map((product) => (
                                                                <option
                                                                    key={product.id}
                                                                    value={product.id}
                                                                >
                                                                    {product.productName ||
                                                                        product.name}
                                                                    {product.sku
                                                                        ? ` (${product.sku})`
                                                                        : ""}
                                                                </option>
                                                            ))}
                                                        </select>
                                                    </td>

                                                    <td>
                                                        <input
                                                            type="number"
                                                            min="0.001"
                                                            step="0.001"
                                                            value={item.quantity}
                                                            onChange={(e) =>
                                                                updateItem(
                                                                    index,
                                                                    "quantity",
                                                                    e.target.value
                                                                )
                                                            }
                                                            required
                                                        />
                                                    </td>

                                                    <td>
                                                        <input
                                                            type="number"
                                                            min="0.01"
                                                            step="0.01"
                                                            value={item.unitPrice}
                                                            readOnly
                                                        />
                                                    </td>

                                                    <td>
                                                        <input
                                                            type="number"
                                                            min="0"
                                                            step="0.01"
                                                            value={item.discountAmount}
                                                            onChange={(e) =>
                                                                updateItem(
                                                                    index,
                                                                    "discountAmount",
                                                                    e.target.value
                                                                )
                                                            }
                                                        />
                                                    </td>

                                                    <td className={styles.lineTotal}>
                                                        {money(calculated.taxableAmount)}
                                                    </td>

                                                    <td>
                                                        <button
                                                            type="button"
                                                            className={styles.removeButton}
                                                            onClick={() => removeItem(index)}
                                                            disabled={items.length === 1}
                                                            aria-label="Remove product"
                                                        >
                                                            ×
                                                        </button>
                                                    </td>
                                                </tr>
                                            );
                                        })}
                                    </tbody>
                                </table>
                            </div>

                            <button
                                type="button"
                                className={styles.addItemButton}
                                onClick={addItem}
                            >
                                ＋ Add Another Product
                            </button>
                        </>
                    )}
                </section>

                <div className={styles.bottomGrid}>
                    <section className={styles.card}>
                        <div className={styles.sectionHeading}>
                            <div>
                                <h2>Tax & Notes</h2>
                                <p>Configure GST and quotation conditions.</p>
                            </div>
                            <span className={styles.step}>03</span>
                        </div>

                        <label className={styles.gstToggle}>
                            <input
                                type="checkbox"
                                checked={gstEnabled}
                                onChange={(e) => setGstEnabled(e.target.checked)}
                            />

                            <span>
                                <strong>Enable GST</strong>
                                <small>
                                    Apply 18% GST automatically based on state.
                                </small>
                            </span>
                        </label>

                        {gstEnabled && (
                            <div className={styles.gstInfo}>
                                {!businessStateCode
                                    ? "Business GST state code is unavailable. Check Business Settings."
                                    : !customerId
                                        ? `Business State Code: ${businessStateCode}. Select a customer.`
                                        : !customerStateCode
                                            ? "Customer GST state code is unavailable."
                                            : (
                                                <>
                                                    <strong>Business:</strong>{" "}
                                                    {businessSettings?.state} ({businessStateCode})
                                                    <br />
                                                    <strong>Customer:</strong>{" "}
                                                    {selectedCustomer?.state} ({customerStateCode})
                                                    <br />
                                                    <strong>Tax Type:</strong>{" "}
                                                    {isSameState
                                                        ? "CGST 9% + SGST 9%"
                                                        : "IGST 18%"}
                                                </>
                                            )}
                            </div>
                        )}

                        <label className={styles.field}>
                            <span>Quotation Notes</span>
                            <textarea
                                rows="3"
                                maxLength="500"
                                value={quotationNotes}
                                onChange={(e) => setQuotationNotes(e.target.value)}
                                placeholder="Enter quotation notes (optional)"
                            />
                        </label>

                        <label className={styles.field}>
                            <span>Terms and Conditions</span>
                            <textarea
                                rows="4"
                                maxLength="1000"
                                value={termsAndConditions}
                                onChange={(e) => setTermsAndConditions(e.target.value)}
                                placeholder="Enter terms and conditions"
                            />
                        </label>
                    </section>

                    <section className={`${styles.card} ${styles.summaryCard}`}>
                        <div className={styles.sectionHeading}>
                            <div>
                                <h2>Quotation Summary</h2>
                                <p>Automatically calculated amounts.</p>
                            </div>
                            <span className={styles.step}>04</span>
                        </div>

                        <div className={styles.summaryRows}>
                            <div>
                                <span>Subtotal</span>
                                <strong>{money(calculations.subtotal)}</strong>
                            </div>

                            <div>
                                <span>Discount</span>
                                <strong className={styles.discount}>
                                    - {money(calculations.totalDiscount)}
                                </strong>
                            </div>

                            <div>
                                <span>Taxable Amount</span>
                                <strong>{money(calculations.taxableAmount)}</strong>
                            </div>

                            {gstEnabled && isSameState && (
                                <>
                                    <div>
                                        <span>CGST (9%)</span>
                                        <strong>{money(calculations.cgstAmount)}</strong>
                                    </div>
                                    <div>
                                        <span>SGST (9%)</span>
                                        <strong>{money(calculations.sgstAmount)}</strong>
                                    </div>
                                </>
                            )}

                            {gstEnabled && isInterState && (
                                <div>
                                    <span>IGST (18%)</span>
                                    <strong>{money(calculations.igstAmount)}</strong>
                                </div>
                            )}

                            {gstEnabled && !isSameState && !isInterState && (
                                <div>
                                    <span>GST (18%)</span>
                                    <strong>Waiting for state codes</strong>
                                </div>
                            )}

                            {gstEnabled && calculations.roundOff !== 0 && (
                                <div>
                                    <span>Round Off</span>
                                    <strong>{money(calculations.roundOff)}</strong>
                                </div>
                            )}
                        </div>

                        <div className={styles.grandTotal}>
                            <span>Grand Total</span>
                            <strong>{money(calculations.grandTotal)}</strong>
                        </div>

                        <button
                            type="submit"
                            className={styles.submitButton}
                            disabled={saving || loading}
                        >
                            {saving ? "Saving Quotation..." : "Save Quotation"}
                        </button>

                        <p className={styles.submitNote}>
                            Saving a quotation does not create a sale or reduce stock.
                        </p>
                    </section>
                </div>
            </form>
        </div>
    );
}

export default QuotationForm;
