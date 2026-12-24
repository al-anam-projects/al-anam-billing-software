
import { useState } from "react";
import authService from "../../services/authService";
import styles from "./Register.module.css";

function Register() {
    const [formData, setFormData] = useState({
        fullName: "",
        email: "",
        phoneNumber: "",
        password: "",
        pinNumber: ""
    });

    const [confirmPassword, setConfirmPassword] = useState("");

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);
    const [showPin, setShowPin] = useState(false);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    const handleChange = (e) => {
        const { name, value } = e.target;

        if (name === "pinNumber") {
            const numericValue = value.replace(/\D/g, "").slice(0, 8);

            setFormData((prev) => ({
                ...prev,
                [name]: numericValue
            }));

            return;
        }

        setFormData((prev) => ({
            ...prev,
            [name]: value
        }));
    };

    const resetForm = () => {
        setFormData({
            fullName: "",
            email: "",
            phoneNumber: "",
            password: "",
            pinNumber: ""
        });

        setConfirmPassword("");
        setShowPassword(false);
        setShowConfirmPassword(false);
        setShowPin(false);
        setError("");
        setSuccess("");
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        setError("");
        setSuccess("");

        if (formData.password !== confirmPassword) {
            setError("Passwords do not match.");
            return;
        }

        if (!/^\d{8}$/.test(formData.pinNumber)) {
            setError("PIN must contain exactly 8 digits.");
            return;
        }

        try {
            setLoading(true);

            await authService.register({
                ...formData,
                role: "USER"
            });

            setSuccess("User account created successfully.");

            setFormData({
                fullName: "",
                email: "",
                phoneNumber: "",
                password: "",
                pinNumber: ""
            });

            setConfirmPassword("");

        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                "Unable to create user account."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className={styles.page}>

            {/* Page Header */}
            <div className={styles.header}>
                <div>
                    <h1>Register User</h1>
                    <p>Create a new VLX Billing user account.</p>
                </div>
            </div>

            {/* Registration Card */}
            <div className={styles.card}>

                <div className={styles.cardHeader}>
                    <div className={styles.icon}>＋</div>

                    <div>
                        <h2>New User Details</h2>
                        <p>Enter the details to create an account.</p>
                    </div>
                </div>

                <form onSubmit={handleSubmit}>

                    <div className={styles.formGrid}>

                        {/* Full Name */}
                        <div className={styles.formGroup}>
                            <label>Full Name</label>

                            <input
                                type="text"
                                name="fullName"
                                placeholder="Enter full name"
                                value={formData.fullName}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        {/* Email */}
                        <div className={styles.formGroup}>
                            <label>Email Address</label>

                            <input
                                type="email"
                                name="email"
                                placeholder="Enter email address"
                                value={formData.email}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        {/* Phone */}
                        <div className={styles.formGroup}>
                            <label>Phone Number</label>

                            <input
                                type="tel"
                                name="phoneNumber"
                                placeholder="Enter phone number"
                                value={formData.phoneNumber}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        {/* PIN */}
                        <div className={styles.formGroup}>
                            <label>8 Digit PIN</label>

                            <div className={styles.passwordWrapper}>
                                <input
                                    type={showPin ? "text" : "password"}
                                    name="pinNumber"
                                    placeholder="Enter 8 digit PIN"
                                    value={formData.pinNumber}
                                    onChange={handleChange}
                                    inputMode="numeric"
                                    maxLength={8}
                                    autoComplete="new-password"
                                    required
                                />

                                <button
                                    type="button"
                                    className={styles.toggleButton}
                                    onClick={() => setShowPin(!showPin)}
                                    aria-label={showPin ? "Hide PIN" : "Show PIN"}
                                >
                                    {showPin ? "🙈" : "👁"}
                                </button>
                            </div>

                            <small>
                                PIN must contain exactly 8 digits.
                            </small>
                        </div>

                        {/* Password */}
                        <div className={styles.formGroup}>
                            <label>Password</label>

                            <div className={styles.passwordWrapper}>
                                <input
                                    type={
                                        showPassword ? "text" : "password"
                                    }
                                    name="password"
                                    placeholder="Create password"
                                    value={formData.password}
                                    onChange={handleChange}
                                    autoComplete="new-password"
                                    required
                                />

                                <button
                                    type="button"
                                    className={styles.toggleButton}
                                    onClick={() =>
                                        setShowPassword(!showPassword)
                                    }
                                    aria-label={
                                        showPassword
                                            ? "Hide password"
                                            : "Show password"
                                    }
                                >
                                    {showPassword ? "🙈" : "👁"}
                                </button>
                            </div>
                        </div>

                        {/* Confirm Password */}
                        <div className={styles.formGroup}>
                            <label>Confirm Password</label>

                            <div className={styles.passwordWrapper}>
                                <input
                                    type={
                                        showConfirmPassword
                                            ? "text"
                                            : "password"
                                    }
                                    placeholder="Confirm password"
                                    value={confirmPassword}
                                    onChange={(e) =>
                                        setConfirmPassword(e.target.value)
                                    }
                                    autoComplete="new-password"
                                    required
                                />

                                <button
                                    type="button"
                                    className={styles.toggleButton}
                                    onClick={() =>
                                        setShowConfirmPassword(
                                            !showConfirmPassword
                                        )
                                    }
                                    aria-label={
                                        showConfirmPassword
                                            ? "Hide password"
                                            : "Show password"
                                    }
                                >
                                    {showConfirmPassword ? "🙈" : "👁"}
                                </button>
                            </div>
                        </div>

                    </div>

                    {/* Role */}
                    <div className={styles.roleInfo}>
                        <span>Account Role</span>
                        <strong>USER</strong>
                    </div>

                    {/* Error */}
                    {error && (
                        <div className={styles.error}>
                            {error}
                        </div>
                    )}

                    {/* Success */}
                    {success && (
                        <div className={styles.success}>
                            {success}
                        </div>
                    )}

                    {/* Actions */}
                    <div className={styles.actions}>

                        <button
                            type="button"
                            className={styles.resetButton}
                            onClick={resetForm}
                            disabled={loading}
                        >
                            Clear
                        </button>

                        <button
                            type="submit"
                            className={styles.submitButton}
                            disabled={loading}
                        >
                            {loading
                                ? "Creating Account..."
                                : "Create User"}
                        </button>

                    </div>

                </form>
            </div>
        </div>
    );
}

export default Register;
