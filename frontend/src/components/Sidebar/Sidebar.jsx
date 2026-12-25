
import { useEffect, useMemo, useState } from "react";
import { NavLink, useLocation, useNavigate } from "react-router-dom";

import {
    LayoutDashboard,
    Layers,
    Package,
    Truck,
    ShoppingCart,
    Users,
    FileText,
    Wallet,
    RotateCcw,
    ChartNoAxesCombined,
    Settings,
    UserPlus,
    LogOut,
    ChevronDown,
    Menu,
    X,
    Receipt,
    ClipboardList
} from "lucide-react";

import styles from "./Sidebar.module.css";
import authService from "../../services/authService.js";

const menuItems = [
    {
        label: "Dashboard",
        icon: LayoutDashboard,
        path: "/home"
    },
    {
        label: "Categories",
        icon: Layers,
        children: [
            { label: "Add Category", path: "/categories/add" },
            { label: "View All Categories", path: "/categories" }
        ]
    },
    {
        label: "Products",
        icon: Package,
        children: [
            { label: "Add Product", path: "/products/add" },
            { label: "View All Products", path: "/products" }
        ]
    },
    {
        label: "Suppliers",
        icon: Truck,
        children: [
            { label: "Add Supplier", path: "/suppliers/add" },
            { label: "View All Suppliers", path: "/suppliers" }
        ]
    },
    {
        label: "Purchase Bills",
        icon: ShoppingCart,
        children: [
            { label: "Add Purchase Bill", path: "/supplier-bills/add" },
            { label: "View All Purchase Bills", path: "/supplier-bills" }
        ]
    },
    {
        label: "Customers",
        icon: Users,
        children: [
            { label: "Add Customer", path: "/customers/add" },
            { label: "View All Customers", path: "/customers" }
        ]
    },
    {
        label: "Sales Invoices",
        icon: FileText,
        children: [
            { label: "Create Invoice", path: "/sales-invoices/create" },
            { label: "View All Invoices", path: "/sales-invoices" }
        ]
    },
    {
        label: "Quotations",
        icon: ClipboardList,
        children: [
            { label: "Create Quotation", path: "/quotations/create" },
            { label: "View All Quotations", path: "/quotations" }
        ]
    },
    {
        label: "Customer Payments",
        icon: Wallet,
        children: [
            { label: "Add Payment", path: "/customer-payments/add" },
            { label: "View All Payments", path: "/customer-payments" }
        ]
    },
    {
        label: "Expenses",
        icon: Receipt,
        children: [
            { label: "Add Expense", path: "/expenses/add" },
            { label: "View All Expenses", path: "/expenses" }
        ]
    },
    {
        label: "Sales Returns",
        icon: RotateCcw,
        children: [
            { label: "Create Return", path: "/sales-returns/add" },
            { label: "View All Returns", path: "/sales-returns" }
        ]
    },
    {
        label: "Reports",
        icon: ChartNoAxesCombined,
        children: [
            { label: "Sales Report", path: "/reports/sales" },
            { label: "Purchase Report", path: "/reports/purchases" },
            { label: "Payment Report", path: "/reports/payments" },
            { label: "Expense Report", path: "/reports/expenses" }
        ]
    }
];

const exactPaths = [
    "/categories",
    "/products",
    "/suppliers",
    "/customers",
    "/supplier-bills",
    "/sales-invoices",
    "/quotations",
    "/customer-payments",
    "/expenses",
    "/sales-returns"
];

function Sidebar() {
    const navigate = useNavigate();
    const location = useLocation();

    const [isOpen, setIsOpen] = useState(false);
    const [expandedMenu, setExpandedMenu] = useState(null);

    const role = localStorage.getItem("role");
    const isAdmin = role === "ADMIN";

    const activeParent = useMemo(() => {
        return menuItems.find(item =>
            item.children?.some(child =>
                location.pathname === child.path ||
                location.pathname.startsWith(child.path + "/")
            )
        );
    }, [location.pathname]);

    useEffect(() => {
        setExpandedMenu(activeParent?.label || null);
    }, [activeParent]);

    useEffect(() => {
        setIsOpen(false);
    }, [location.pathname]);

    useEffect(() => {
        const handleEscape = event => {
            if (event.key === "Escape") {
                setIsOpen(false);
            }
        };

        window.addEventListener("keydown", handleEscape);

        return () => {
            window.removeEventListener("keydown", handleEscape);
        };
    }, []);

    const toggleMenu = label => {
        setExpandedMenu(previous =>
            previous === label ? null : label
        );
    };

    const handleLogout = () => {
        authService.logout();
        localStorage.removeItem("role");

        navigate("/login", { replace: true });
    };

    return (
        <>
            {/* MOBILE HEADER */}
            <header className={styles.mobileHeader}>

                <button
                    type="button"
                    className={styles.mobileMenuButton}
                    onClick={() => setIsOpen(true)}
                    aria-label="Open navigation"
                >
                    <Menu size={21} />
                </button>

                <div className={styles.mobileBrand}>
                    <div className={styles.mobileLogo}>V</div>

                    <span>
                        VYLUX <strong>Billing</strong>
                    </span>
                </div>

                <div className={styles.mobileSpacer} />

            </header>

            {/* MOBILE OVERLAY */}
            <div
                className={`${styles.overlay} ${
                    isOpen ? styles.overlayVisible : ""
                }`}
                onClick={() => setIsOpen(false)}
            />

            {/* SIDEBAR */}
            <aside
                className={`${styles.sidebar} ${
                    isOpen ? styles.sidebarOpen : ""
                }`}
            >

                {/* BRAND */}
                <div className={styles.brandSection}>

                    <div className={styles.brandLogo}>
                        V
                    </div>

                    <div className={styles.brandText}>
                        <h2>
                            VYLUX <span>Billing</span>
                        </h2>

                        <p>BUSINESS MANAGEMENT</p>
                    </div>

                    <button
                        type="button"
                        className={styles.closeButton}
                        onClick={() => setIsOpen(false)}
                        aria-label="Close navigation"
                    >
                        <X size={19} />
                    </button>

                </div>

                {/* WORKSPACE */}
                <div className={styles.workspace}>
                    <span className={styles.workspaceDot} />
                    <span>Workspace</span>
                </div>

                {/* NAVIGATION */}
                <nav className={styles.navigation}>

                    {/* ADMIN MENU */}
                    {isAdmin && (
                        <div className={styles.adminSection}>

                            <p className={styles.sectionLabel}>
                                ADMINISTRATION
                            </p>

                            <NavLink
                                to="/register"
                                className={({ isActive }) =>
                                    `${styles.menuItem} ${
                                        isActive ? styles.active : ""
                                    }`
                                }
                            >
                                <UserPlus size={19} />
                                <span>Add New User</span>
                                <small>ADMIN</small>
                            </NavLink>

                            <NavLink
                                to="/business-settings"
                                className={({ isActive }) =>
                                    `${styles.menuItem} ${
                                        isActive ? styles.active : ""
                                    }`
                                }
                            >
                                <Settings size={19} />
                                <span>Business Settings</span>
                            </NavLink>

                        </div>
                    )}

                    <p className={styles.sectionLabel}>
                        MAIN MENU
                    </p>

                    {menuItems.map(item => {

                        const Icon = item.icon;
                        const hasChildren = Boolean(item.children);

                        const isExpanded =
                            expandedMenu === item.label;

                        const isParentActive =
                            hasChildren &&
                            item.children.some(child =>
                                location.pathname === child.path ||
                                location.pathname.startsWith(child.path + "/")
                            );

                        if (!hasChildren) {
                            return (
                                <NavLink
                                    key={item.label}
                                    to={item.path}
                                    end
                                    className={({ isActive }) =>
                                        `${styles.menuItem} ${
                                            isActive ? styles.active : ""
                                        }`
                                    }
                                >
                                    <Icon size={19} />
                                    <span>{item.label}</span>
                                </NavLink>
                            );
                        }

                        return (
                            <div
                                className={styles.menuGroup}
                                key={item.label}
                            >

                                <button
                                    type="button"
                                    className={`
                                        ${styles.menuItem}
                                        ${styles.parentButton}
                                        ${isExpanded ? styles.expanded : ""}
                                        ${isParentActive ? styles.parentActive : ""}
                                    `}
                                    onClick={() => toggleMenu(item.label)}
                                    aria-expanded={isExpanded}
                                >
                                    <Icon size={19} />

                                    <span>{item.label}</span>

                                    <ChevronDown
                                        size={16}
                                        className={`${styles.arrow} ${
                                            isExpanded ? styles.arrowOpen : ""
                                        }`}
                                    />
                                </button>

                                {/* SUBMENU */}
                                <div
                                    className={`
                                        ${styles.subMenuContainer}
                                        ${isExpanded ? styles.subMenuContainerOpen : ""}
                                    `}
                                >
                                    <div className={styles.subMenu}>

                                        {item.children.map(child => (
                                            <NavLink
                                                key={child.path}
                                                to={child.path}
                                                end={exactPaths.includes(child.path)}
                                                className={({ isActive }) =>
                                                    `${styles.subMenuItem} ${
                                                        isActive
                                                            ? styles.subMenuActive
                                                            : ""
                                                    }`
                                                }
                                            >
                                                <span className={styles.subMenuDot} />
                                                <span>{child.label}</span>
                                            </NavLink>
                                        ))}

                                    </div>
                                </div>

                            </div>
                        );
                    })}

                </nav>

                {/* FOOTER */}
                <div className={styles.sidebarFooter}>

                    <div className={styles.accountCard}>

                        <div className={styles.avatar}>
                            {isAdmin ? "A" : "U"}
                        </div>

                        <div className={styles.accountDetails}>
                            <strong>
                                {isAdmin
                                    ? "Administrator"
                                    : "User Account"}
                            </strong>

                            <span>{role || "USER"}</span>
                        </div>

                        <span className={styles.onlineDot} />

                    </div>

                    {/* LOGOUT */}
                    <button
                        type="button"
                        className={styles.logoutButton}
                        onClick={handleLogout}
                    >
                        <LogOut size={18} />
                        <span>Sign Out</span>
                    </button>

                    <div className={styles.version}>
                        VYLUX Billing · Version 1.0.0
                    </div>

                </div>

            </aside>
        </>
    );
}

export default Sidebar;
