
import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import authService from "../../services/authService.js";
import styles from "./Login.module.css";

function Login() {
    const navigate = useNavigate();

    const [loginMethod, setLoginMethod] = useState("PASSWORD");

    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [phoneNumber, setPhoneNumber] = useState("");
    const [pinNumber, setPinNumber] = useState("");

    const [showPassword, setShowPassword] = useState(false);
    const [showPin, setShowPin] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    // Redirect already logged-in users to Home
    useEffect(() => {
        if (authService.isLoggedIn()) {
            const role = localStorage.getItem("role");

            if (role === "ADMIN" || role === "USER") {
                navigate("/home", { replace: true });
            } else {
                authService.logout();
                localStorage.removeItem("role");
            }
        }
    }, [navigate]);

    // Switch between Password and PIN login
    const handleMethodChange = (method) => {
        setLoginMethod(method);

        setUsername("");
        setPassword("");
        setPhoneNumber("");
        setPinNumber("");

        setShowPassword(false);
        setShowPin(false);
        setError("");
    };

    // Login
    const handleLogin = async (e) => {
        e.preventDefault();
        setError("");

        if (
            loginMethod === "PASSWORD" &&
            (!username.trim() || !password)
        ) {
            setError("Please enter your email/phone and password.");
            return;
        }

        if (
            loginMethod === "PIN" &&
            (!phoneNumber.trim() || !pinNumber.trim())
        ) {
            setError("Please enter your phone number and PIN.");
            return;
        }

        try {
            setLoading(true);

            let user;

            if (loginMethod === "PASSWORD") {
                user = await authService.login(
                    username.trim(),
                    password
                );
            } else {
                user = await authService.pinLogin(
                    phoneNumber.trim(),
                    pinNumber.trim()
                );
            }

            // Read actual role returned by backend
            const role = user.role?.toUpperCase();

            if (role !== "ADMIN" && role !== "USER") {
                authService.logout();
                localStorage.removeItem("role");
                setError("Invalid user role.");
                return;
            }

            // Save authenticated user's role
            localStorage.setItem("role", role);

            // Both ADMIN and USER go to Home
            navigate("/home", { replace: true });

        } catch (err) {
            authService.logout();
            localStorage.removeItem("role");

            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                err.message ||
                "Login failed. Please check your credentials."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className={styles.loginPage}>
            <div className={styles.loginContainer}>

                {/* Brand */}
                <div className={styles.brandSection}>
                    <div className={styles.logo}>V</div>
                    <h1>VLX Billing</h1>
                    <p>
                        Manage your business, invoices and payments
                        in one place.
                    </p>
                </div>

                <div className={styles.loginCard}>

                    {/* Heading */}
                    <div className={styles.loginHeading}>
                        <h2>Welcome Back</h2>
                        <p>
                            Sign in to continue to your account.
                        </p>
                    </div>

                    {/* Login Methods */}
                    <div className={styles.loginMethods}>
                        <button
                            type="button"
                            className={
                                loginMethod === "PASSWORD"
                                    ? styles.activeMethod
                                    : ""
                            }
                            onClick={() =>
                                handleMethodChange("PASSWORD")
                            }
                        >
                            Email / Password
                        </button>

                        <button
                            type="button"
                            className={
                                loginMethod === "PIN"
                                    ? styles.activeMethod
                                    : ""
                            }
                            onClick={() =>
                                handleMethodChange("PIN")
                            }
                        >
                            Phone / PIN
                        </button>
                    </div>

                    <form onSubmit={handleLogin}>

                        {/* Password Login */}
                        {loginMethod === "PASSWORD" ? (
                            <>
                                <div className={styles.formGroup}>
                                    <label>Email or Phone Number</label>

                                    <input
                                        type="text"
                                        placeholder="Enter email or phone number"
                                        value={username}
                                        onChange={(e) =>
                                            setUsername(e.target.value)
                                        }
                                        autoComplete="username"
                                    />
                                </div>

                                <div className={styles.formGroup}>
                                    <label>Password</label>

                                    <div className={styles.passwordWrapper}>
                                        <input
                                            type={
                                                showPassword
                                                    ? "text"
                                                    : "password"
                                            }
                                            placeholder="Enter your password"
                                            value={password}
                                            onChange={(e) =>
                                                setPassword(e.target.value)
                                            }
                                            autoComplete="current-password"
                                        />

                                        <button
                                            type="button"
                                            className={styles.toggleButton}
                                            onClick={() =>
                                                setShowPassword(!showPassword)
                                            }
                                        >
                                            {showPassword ? "Hide" : "Show"}
                                        </button>
                                    </div>
                                </div>
                            </>
                        ) : (
                            /* PIN Login */
                            <>
                                <div className={styles.formGroup}>
                                    <label>Phone Number</label>

                                    <input
                                        type="tel"
                                        placeholder="Enter registered phone number"
                                        value={phoneNumber}
                                        onChange={(e) =>
                                            setPhoneNumber(e.target.value)
                                        }
                                        autoComplete="tel"
                                    />
                                </div>

                                <div className={styles.formGroup}>
                                    <label>PIN Number</label>

                                    <div className={styles.passwordWrapper}>
                                        <input
                                            type={
                                                showPin
                                                    ? "text"
                                                    : "password"
                                            }
                                            placeholder="Enter your PIN"
                                            value={pinNumber}
                                            onChange={(e) =>
                                                setPinNumber(
                                                    e.target.value
                                                        .replace(/\D/g, "")
                                                        .slice(0, 8)
                                                )
                                            }
                                            inputMode="numeric"
                                            maxLength={8}
                                            autoComplete="off"
                                        />

                                        <button
                                            type="button"
                                            className={styles.toggleButton}
                                            onClick={() =>
                                                setShowPin(!showPin)
                                            }
                                        >
                                            {showPin ? "Hide" : "Show"}
                                        </button>
                                    </div>
                                </div>
                            </>
                        )}

                        {/* Error */}
                        {error && (
                            <div className={styles.errorMessage}>
                                {error}
                            </div>
                        )}

                        {/* Submit */}
                        <button
                            type="submit"
                            className={styles.loginButton}
                            disabled={loading}
                        >
                            {loading ? "Signing in..." : "Login"}
                        </button>

                    </form>

                    {/* Footer */}
                    <div className={styles.footer}>
                        <span>VLX Billing</span>
                        <span>Secure Business Management</span>
                    </div>

                </div>

                <p className={styles.copyright}>
                    © {new Date().getFullYear()} VLX Billing.
                    All rights reserved.
                </p>

            </div>
        </div>
    );
}

export default Login;
