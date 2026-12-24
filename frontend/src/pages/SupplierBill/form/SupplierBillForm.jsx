
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import supplierBillService from "../../../services/suppliers/supplierBillService";
import supplierService from "../../../services/suppliers/supplierService";

import styles from "./SupplierBillForm.module.css";

function SupplierBillForm({ bill, onSuccess }) {

    const navigate = useNavigate();

    const [suppliers, setSuppliers] = useState([]);
    const [loadingSuppliers, setLoadingSuppliers] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");

    const [formData, setFormData] = useState({
        supplierId: bill?.supplierId || "",
        supplierInvoiceNumber: bill?.supplierInvoiceNumber || "",
        purchaseDate: bill?.purchaseDate || "",
        paymentDate: bill?.paymentDate || "",
        transactionType: bill?.transactionType || "",
        transactionReference: bill?.transactionReference || "",
        totalAmount: bill?.totalAmount || ""
    });

    const [billFile, setBillFile] = useState(null);

    // Fetch suppliers
    useEffect(() => {
        fetchSuppliers();
    }, []);

   const fetchSuppliers = async () => {
    try {
        setLoadingSuppliers(true);

        const response = await supplierService.getAllSuppliers(0, 100);

        const supplierList = response.data.content || [];

        setSuppliers(supplierList);

    } catch (error) {
        console.error("Failed to fetch suppliers:", error);
        setError("Unable to load suppliers.");
    } finally {
        setLoadingSuppliers(false);
    }
};

    // Cancel navigation
    const handleCancel = () => {

        if (saving) return;

        if (bill?.id) {
            navigate(`/supplier-bills/${bill.id}`);
        } else {
            navigate("/supplier-bills");
        }
    };

    // Handle input changes
    const handleChange = (e) => {
        const { name, value } = e.target;

        setFormData((previous) => ({
            ...previous,
            [name]: value
        }));
    };

    // Handle file selection
    const handleFileChange = (e) => {
        const file = e.target.files[0];

        if (!file) {
            setBillFile(null);
            return;
        }

        const allowedTypes = [
            "image/jpeg",
            "image/png",
            "image/webp",
            "application/pdf"
        ];

        if (!allowedTypes.includes(file.type)) {
            setError("Only JPG, PNG, WEBP or PDF files are allowed.");
            e.target.value = "";
            return;
        }

        if (file.size > 10 * 1024 * 1024) {
            setError("File size must not exceed 10 MB.");
            e.target.value = "";
            return;
        }

        setError("");
        setBillFile(file);
    };

    // Validate form
    const validateForm = () => {

        if (!formData.supplierId) {
            return "Please select a supplier.";
        }

        if (!formData.supplierInvoiceNumber.trim()) {
            return "Supplier invoice number is required.";
        }

        if (!formData.purchaseDate) {
            return "Purchase date is required.";
        }

        if (!formData.paymentDate) {
            return "Payment date is required.";
        }

        const today = new Date().toISOString().split("T")[0];

        if (formData.paymentDate > today) {
            return "Payment date cannot be in the future.";
        }

        if (formData.purchaseDate > today) {
            return "Purchase date cannot be in the future.";
        }

        if (formData.paymentDate < formData.purchaseDate) {
            return "Payment date cannot be before purchase date.";
        }

        if (!formData.transactionType) {
            return "Please select a payment method.";
        }

        return null;
    };

    // Submit form
    const handleSubmit = async (e) => {
        e.preventDefault();

        setError("");

        const validationError = validateForm();

        if (validationError) {
            setError(validationError);
            return;
        }

        try {
            setSaving(true);

            if (bill?.id) {

                // UPDATE EXISTING BILL
                const updateData = {
                    supplierId: Number(formData.supplierId),
                    supplierInvoiceNumber:
                        formData.supplierInvoiceNumber.trim(),
                    purchaseDate: formData.purchaseDate,
                    totalAmount: Number(formData.totalAmount),
                    paymentDate: formData.paymentDate,
                    transactionType: formData.transactionType,
                    transactionReference:
                        formData.transactionReference.trim()
                };

                await supplierBillService.updateSupplierBill(
                    bill.id,
                    updateData
                );

                // Update attachment if a new file is selected
                if (billFile) {
                    await supplierBillService.updateSupplierBillImage(
                        bill.id,
                        billFile
                    );
                }

                // Navigate to updated bill details
                navigate(`/supplier-bills/${bill.id}`, {
                    replace: true
                });

            } else {

                // CREATE NEW BILL
                const data = new FormData();

                data.append("supplierId", formData.supplierId);

                data.append(
                    "supplierInvoiceNumber",
                    formData.supplierInvoiceNumber.trim()
                );

                data.append("purchaseDate", formData.purchaseDate);

                // Temporary initial value.
                // Backend updates this from bill items.
                data.append("totalAmount", "0.01");

                data.append("paymentDate", formData.paymentDate);
                data.append("transactionType", formData.transactionType);

                data.append(
                    "transactionReference",
                    formData.transactionReference.trim()
                );

                if (billFile) {
                    data.append("billFile", billFile);
                }

                // Create bill
                const response =
                    await supplierBillService.createSupplierBill(data);

                const createdBill = response.data;

                // Navigate to newly created bill details
                if (createdBill?.id) {
                    navigate(`/supplier-bills/${createdBill.id}`, {
                        replace: true
                    });
                } else {
                    onSuccess?.(createdBill);
                }
            }

        } catch (error) {
            console.error("Failed to save supplier bill:", error);

            setError(
                error.response?.data?.message ||
                "Failed to save supplier bill."
            );

        } finally {
            setSaving(false);
        }
    };

    return (
        <div className={styles.page}>

            {/* HEADER */}
            <div className={styles.header}>
                <div>
                    <h2>
                        {bill ? "Edit Purchase Bill" : "Add Purchase Bill"}
                    </h2>

                    <p>
                        Enter supplier invoice and payment details.
                    </p>
                </div>
            </div>

            <form onSubmit={handleSubmit} className={styles.form}>

                {/* ERROR */}
                {error && (
                    <div className={styles.error}>
                        {error}
                    </div>
                )}

                {/* SUPPLIER DETAILS */}
                <section className={styles.section}>

                    <h3>Supplier Details</h3>

                    <div className={styles.grid}>

                        <div className={styles.field}>
                            <label>Supplier *</label>

                            <select
                                name="supplierId"
                                value={formData.supplierId}
                                onChange={handleChange}
                                disabled={loadingSuppliers || !!bill}
                                required
                            >
                                <option value="">
                                    {loadingSuppliers
                                        ? "Loading suppliers..."
                                        : "Select supplier"}
                                </option>

                                {suppliers.map((supplier) => (
                                    <option
                                        key={supplier.id}
                                        value={supplier.id}
                                    >
                                        {supplier.supplierName}
                                        {supplier.status === "INACTIVE"
                                            ? " (Inactive)"
                                            : ""}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div className={styles.field}>
                            <label>Supplier Invoice Number *</label>

                            <input
                                type="text"
                                name="supplierInvoiceNumber"
                                value={formData.supplierInvoiceNumber}
                                onChange={handleChange}
                                maxLength={100}
                                placeholder="Enter invoice number"
                                required
                            />
                        </div>

                        <div className={styles.field}>
                            <label>Purchase Date *</label>

                            <input
                                type="date"
                                name="purchaseDate"
                                value={formData.purchaseDate}
                                onChange={handleChange}
                                max={new Date().toISOString().split("T")[0]}
                                required
                            />
                        </div>

                    </div>

                </section>

                {/* PAYMENT DETAILS */}
                <section className={styles.section}>

                    <h3>Payment Details</h3>

                    <div className={styles.grid}>

                        <div className={styles.field}>
                            <label>Payment Date *</label>

                            <input
                                type="date"
                                name="paymentDate"
                                value={formData.paymentDate}
                                onChange={handleChange}
                                max={new Date().toISOString().split("T")[0]}
                                required
                            />
                        </div>

                        <div className={styles.field}>
                            <label>Payment Method *</label>

                            <select
                                name="transactionType"
                                value={formData.transactionType}
                                onChange={handleChange}
                                required
                            >
                                <option value="">
                                    Select payment method
                                </option>

                                <option value="CASH">Cash</option>
                                <option value="UPI">UPI</option>
                                <option value="BANK_TRANSFER">
                                    Bank Transfer
                                </option>
                                <option value="CHEQUE">Cheque</option>
                                <option value="CARD">Card</option>
                            </select>
                        </div>

                        <div className={styles.field}>
                            <label>Transaction Reference</label>

                            <input
                                type="text"
                                name="transactionReference"
                                value={formData.transactionReference}
                                onChange={handleChange}
                                maxLength={150}
                                placeholder="Optional transaction reference"
                            />
                        </div>

                    </div>

                </section>

                {/* BILL ATTACHMENT */}
                <section className={styles.section}>

                    <h3>Supplier Invoice Attachment</h3>

                    {bill?.billImageUrl && (
                        <p className={styles.existingFile}>
                            Existing attachment:{" "}

                            <a
                                href={bill.billImageUrl}
                                target="_blank"
                                rel="noreferrer"
                            >
                                View invoice
                            </a>
                        </p>
                    )}

                    <div className={styles.field}>

                        <label>
                            {bill
                                ? "Replace Invoice File"
                                : "Upload Invoice File"}
                        </label>

                        <input
                            type="file"
                            accept=".jpg,.jpeg,.png,.webp,.pdf"
                            onChange={handleFileChange}
                        />

                        <small>
                            JPG, PNG, WEBP or PDF. Maximum 10 MB.
                        </small>

                        {billFile && (
                            <span className={styles.fileName}>
                                Selected: {billFile.name}
                            </span>
                        )}

                    </div>

                </section>

                {/* ACTION BUTTONS */}
                <div className={styles.actions}>

                    <button
                        type="button"
                        className={styles.cancelButton}
                        onClick={handleCancel}
                        disabled={saving}
                    >
                        Cancel
                    </button>

                    <button
                        type="submit"
                        className={styles.saveButton}
                        disabled={saving || loadingSuppliers}
                    >
                        {saving
                            ? "Saving..."
                            : bill
                                ? "Update Bill"
                                : "Create Bill"}
                    </button>

                </div>

            </form>

        </div>
    );
}

export default SupplierBillForm;
