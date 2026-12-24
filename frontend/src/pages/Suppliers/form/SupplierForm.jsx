
import { useState } from "react";
import supplierService from "../../../services/suppliers/supplierService";
import styles from "./SupplierForm.module.css";

function SupplierForm({ supplier, onSuccess, onCancel }) {

    const [formData, setFormData] = useState({
        supplierName: supplier?.supplierName || "",
        contactPerson: supplier?.contactPerson || "",
        phoneNumber: supplier?.phoneNumber || "",
        alternatePhoneNumber: supplier?.alternatePhoneNumber || "",
        email: supplier?.email || "",
        address: supplier?.address || "",
        city: supplier?.city || "",
        district: supplier?.district || "",
        state: supplier?.state || "",
        pincode: supplier?.pincode || "",
        gstNumber: supplier?.gstNumber || ""
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleChange = (e) => {
        const { name, value } = e.target;

        setFormData((prev) => ({
            ...prev,
            [name]: value
        }));

        setError("");
    };

    const validateForm = () => {

        const phone = formData.phoneNumber.trim();
        const alternatePhone = formData.alternatePhoneNumber.trim();
        const gst = formData.gstNumber.trim();
        const pincode = formData.pincode.trim();
        const email = formData.email.trim();

        if (!/^[0-9]{10}$/.test(phone)) {
            return "Phone number must contain exactly 10 digits.";
        }

        if (alternatePhone) {
            if (!/^[0-9]{10}$/.test(alternatePhone)) {
                return "Alternate phone number must contain exactly 10 digits.";
            }

            if (phone === alternatePhone) {
                return "Primary and alternate phone numbers must be different.";
            }
        }

        if (gst && !/^[A-Za-z0-9]{15}$/.test(gst)) {
            return "GST number must contain exactly 15 alphanumeric characters.";
        }

        if (!/^[0-9]{6}$/.test(pincode)) {
            return "Pincode must contain exactly 6 digits.";
        }

        if (
            email &&
            !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
        ) {
            return "Please enter a valid email address.";
        }

        return null;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        const validationError = validateForm();

        if (validationError) {
            setError(validationError);
            return;
        }

        try {
            setLoading(true);
            setError("");

            const supplierData = {
                ...formData,
                supplierName: formData.supplierName.trim(),
                phoneNumber: formData.phoneNumber.trim(),
                alternatePhoneNumber: formData.alternatePhoneNumber.trim(),
                email: formData.email.trim(),
                gstNumber: formData.gstNumber.trim().toUpperCase(),
                pincode: formData.pincode.trim()
            };

            if (supplier) {
                await supplierService.updateSupplier(
                    supplier.id,
                    supplierData
                );
            } else {
                await supplierService.createSupplier(supplierData);
            }

            onSuccess();

        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.response?.data ||
                "Unable to save supplier. Please check your details."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className={styles.formContainer}>

            <div className={styles.header}>
                <div>
                    <h2>
                        {supplier ? "Edit Supplier" : "Add New Supplier"}
                    </h2>
                    <p>Enter the supplier information below.</p>
                </div>

                <button
                    type="button"
                    className={styles.closeButton}
                    onClick={onCancel}
                >
                    ×
                </button>
            </div>

            {error && (
                <div className={styles.error}>
                    {error}
                </div>
            )}

            <form onSubmit={handleSubmit}>

                <div className={styles.formGrid}>

                    <div className={styles.formGroup}>
                        <label>Supplier Name *</label>
                        <input
                            type="text"
                            name="supplierName"
                            value={formData.supplierName}
                            onChange={handleChange}
                            placeholder="Enter supplier name"
                            maxLength={150}
                            required
                        />
                    </div>

                    <div className={styles.formGroup}>
                        <label>Contact Person</label>
                        <input
                            type="text"
                            name="contactPerson"
                            value={formData.contactPerson}
                            onChange={handleChange}
                            placeholder="Enter contact person"
                            maxLength={150}
                        />
                    </div>

                    <div className={styles.formGroup}>
                        <label>Phone Number *</label>
                        <input
                            type="tel"
                            name="phoneNumber"
                            value={formData.phoneNumber}
                            onChange={handleChange}
                            placeholder="10-digit phone number"
                            maxLength={10}
                            inputMode="numeric"
                            required
                        />
                    </div>

                    <div className={styles.formGroup}>
                        <label>Alternate Phone Number</label>
                        <input
                            type="tel"
                            name="alternatePhoneNumber"
                            value={formData.alternatePhoneNumber}
                            onChange={handleChange}
                            placeholder="Optional 10-digit number"
                            maxLength={10}
                            inputMode="numeric"
                        />
                    </div>

                    <div className={styles.formGroup}>
                        <label>Email</label>
                        <input
                            type="email"
                            name="email"
                            value={formData.email}
                            onChange={handleChange}
                            placeholder="Enter email address"
                            maxLength={150}
                        />
                    </div>

                    <div className={styles.formGroup}>
                        <label>GST Number</label>
                        <input
                            type="text"
                            name="gstNumber"
                            value={formData.gstNumber}
                            onChange={handleChange}
                            placeholder="15-character GST number"
                            maxLength={15}
                        />
                    </div>

                    <div className={`${styles.formGroup} ${styles.fullWidth}`}>
                        <label>Address *</label>
                        <textarea
                            name="address"
                            value={formData.address}
                            onChange={handleChange}
                            placeholder="Enter full address"
                            rows="3"
                            required
                        />
                    </div>

                    <div className={styles.formGroup}>
                        <label>City *</label>
                        <input
                            type="text"
                            name="city"
                            value={formData.city}
                            onChange={handleChange}
                            placeholder="Enter city"
                            maxLength={100}
                            required
                        />
                    </div>

                    <div className={styles.formGroup}>
                        <label>District</label>
                        <input
                            type="text"
                            name="district"
                            value={formData.district}
                            onChange={handleChange}
                            placeholder="Enter district"
                            maxLength={100}
                        />
                    </div>

                    <div className={styles.formGroup}>
                        <label>State *</label>
                        <input
                            type="text"
                            name="state"
                            value={formData.state}
                            onChange={handleChange}
                            placeholder="Enter state"
                            maxLength={100}
                            required
                        />
                    </div>

                    <div className={styles.formGroup}>
                        <label>Pincode *</label>
                        <input
                            type="text"
                            name="pincode"
                            value={formData.pincode}
                            onChange={handleChange}
                            placeholder="6-digit pincode"
                            maxLength={6}
                            inputMode="numeric"
                            required
                        />
                    </div>

                </div>

                <div className={styles.footer}>
                    <button
                        type="button"
                        className={styles.cancelButton}
                        onClick={onCancel}
                        disabled={loading}
                    >
                        Cancel
                    </button>

                    <button
                        type="submit"
                        className={styles.submitButton}
                        disabled={loading}
                    >
                        {loading
                            ? "Saving..."
                            : supplier
                                ? "Update Supplier"
                                : "Save Supplier"}
                    </button>
                </div>

            </form>
        </div>
    );
}

export default SupplierForm;
