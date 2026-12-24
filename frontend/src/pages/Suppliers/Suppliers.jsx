import { useEffect, useState } from "react";
import supplierService from "../../services/suppliers/supplierService";
import SupplierForm from "../Suppliers/form/SupplierForm";
import styles from "./Supplier.module.css";

function Suppliers() {
    const [suppliers, setSuppliers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [search, setSearch] = useState("");
    const [statusFilter, setStatusFilter] = useState("ALL");

    // Pagination
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);
    const pageSize = 10;

    const [showForm, setShowForm] = useState(false);
    const [editingSupplier, setEditingSupplier] = useState(null);
    const [selectedSupplier, setSelectedSupplier] = useState(null);

    const [theme, setTheme] = useState(() => {
        return localStorage.getItem("supplierTheme") || "dark";
    });

    useEffect(() => {
        localStorage.setItem("supplierTheme", theme);
    }, [theme]);

    const loadSuppliers = async () => {
        try {
            setLoading(true);
            setError("");

            const response = await supplierService.getAllSuppliers(
                page,
                pageSize
            );

            const data = response.data;

            setSuppliers(
                Array.isArray(data.content) ? data.content : []
            );

            setTotalPages(data.totalPages ?? 0);
            setTotalElements(data.totalElements ?? 0);

        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to load suppliers."
            );

            setSuppliers([]);
            setTotalPages(0);
            setTotalElements(0);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadSuppliers();
    }, [page]);

    // Search and status filtering on the currently loaded page
    const filteredSuppliers = suppliers.filter((supplier) => {
        const keyword = search.toLowerCase().trim();

        const matchesSearch =
            supplier.supplierName?.toLowerCase().includes(keyword) ||
            supplier.phoneNumber?.toLowerCase().includes(keyword) ||
            supplier.gstNumber?.toLowerCase().includes(keyword) ||
            supplier.city?.toLowerCase().includes(keyword);

        const matchesStatus =
            statusFilter === "ALL" ||
            supplier.status === statusFilter;

        return matchesSearch && matchesStatus;
    });

    const activeCount = suppliers.filter(
        (supplier) => supplier.status === "ACTIVE"
    ).length;

    const inactiveCount = suppliers.filter(
        (supplier) => supplier.status === "INACTIVE"
    ).length;

    const handleAdd = () => {
        setEditingSupplier(null);
        setShowForm(true);
    };

    const handleEdit = (supplier) => {
        setEditingSupplier(supplier);
        setSelectedSupplier(null);
        setShowForm(true);
    };

    const handleFormSuccess = async () => {
        setShowForm(false);
        setEditingSupplier(null);
        await loadSuppliers();
    };

    const handleToggleStatus = async (supplier) => {
        const newStatus =
            supplier.status === "ACTIVE" ? "INACTIVE" : "ACTIVE";

        const confirmed = window.confirm(
            `Are you sure you want to ${
                newStatus === "ACTIVE" ? "activate" : "deactivate"
            } ${supplier.supplierName}?`
        );

        if (!confirmed) return;

        try {
            await supplierService.toggleSupplierStatus(supplier.id);
            await loadSuppliers();
        } catch (err) {
            alert(
                err.response?.data?.message ||
                "Unable to update supplier status."
            );
        }
    };

    return (
        <div className={`${styles.page} ${theme === "dark" ? styles.dark : styles.light}`}>

            {/* Header */}
            <div className={styles.header}>
                <div>
                    <h1>Suppliers</h1>
                    <p>Manage your suppliers and their information.</p>
                </div>

                <div className={styles.headerActions}>
                    <button
                        className={styles.themeButton}
                        onClick={() =>
                            setTheme(theme === "dark" ? "light" : "dark")
                        }
                    >
                        {theme === "dark" ? "☀ Light Mode" : "☾ Dark Mode"}
                    </button>

                    <button
                        className={styles.addButton}
                        onClick={handleAdd}
                    >
                        + Add Supplier
                    </button>
                </div>
            </div>

            {/* Summary Cards */}
            <div className={styles.summaryGrid}>
                <div className={styles.summaryCard}>
                    <span>Total Suppliers</span>
                    <strong>{totalElements}</strong>
                </div>

                <div className={styles.summaryCard}>
                    <span>Active Suppliers (This Page)</span>
                    <strong className={styles.activeNumber}>
                        {activeCount}
                    </strong>
                </div>

                <div className={styles.summaryCard}>
                    <span>Inactive Suppliers (This Page)</span>
                    <strong className={styles.inactiveNumber}>
                        {inactiveCount}
                    </strong>
                </div>
            </div>

            {/* Toolbar */}
            <div className={styles.toolbar}>
                <input
                    type="text"
                    placeholder="Search name, phone, GST or city on this page..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                />

                <select
                    value={statusFilter}
                    onChange={(e) => setStatusFilter(e.target.value)}
                >
                    <option value="ALL">All Suppliers</option>
                    <option value="ACTIVE">Active Suppliers</option>
                    <option value="INACTIVE">Inactive Suppliers</option>
                </select>

                <span className={styles.count}>
                    {filteredSuppliers.length} shown on this page
                </span>
            </div>

            {/* Error */}
            {error && (
                <div className={styles.error}>
                    {error}
                </div>
            )}

            {/* Supplier Table */}
            <div className={styles.tableContainer}>
                {loading ? (
                    <div className={styles.message}>
                        Loading suppliers...
                    </div>
                ) : filteredSuppliers.length === 0 ? (
                    <div className={styles.message}>
                        No suppliers found.
                    </div>
                ) : (
                    <table className={styles.table}>
                        <thead>
                            <tr>
                                <th>Supplier Name</th>
                                <th>Phone Number</th>
                                <th>City</th>
                                <th>GST Number</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>

                        <tbody>
                            {filteredSuppliers.map((supplier) => (
                                <tr key={supplier.id}>
                                    <td className={styles.name}>
                                        {supplier.supplierName}
                                    </td>

                                    <td>{supplier.phoneNumber}</td>

                                    <td>{supplier.city}</td>

                                    <td>{supplier.gstNumber || "-"}</td>

                                    <td>
                                        <span
                                            className={
                                                supplier.status === "ACTIVE"
                                                    ? styles.active
                                                    : styles.inactive
                                            }
                                        >
                                            {supplier.status}
                                        </span>
                                    </td>

                                    <td>
                                        <div className={styles.actions}>
                                            <button
                                                className={styles.viewButton}
                                                onClick={() =>
                                                    setSelectedSupplier(supplier)
                                                }
                                            >
                                                View
                                            </button>

                                            <button
                                                className={styles.editButton}
                                                onClick={() =>
                                                    handleEdit(supplier)
                                                }
                                            >
                                                Edit
                                            </button>

                                            <button
                                                className={
                                                    supplier.status === "ACTIVE"
                                                        ? styles.deactivateButton
                                                        : styles.activateButton
                                                }
                                                onClick={() =>
                                                    handleToggleStatus(supplier)
                                                }
                                            >
                                                {supplier.status === "ACTIVE"
                                                    ? "Deactivate"
                                                    : "Activate"}
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </div>

            {/* Pagination */}
            {!loading && totalPages > 0 && (
                <div className={styles.pagination}>
                    <button
                        disabled={page === 0}
                        onClick={() => setPage((current) => current - 1)}
                    >
                        ← Previous
                    </button>

                    <span>
                        Page {page + 1} of {totalPages}
                        {" · "}
                        {totalElements} suppliers
                    </span>

                    <button
                        disabled={page + 1 >= totalPages}
                        onClick={() => setPage((current) => current + 1)}
                    >
                        Next →
                    </button>
                </div>
            )}

            {/* Add / Edit Supplier Modal */}
            {showForm && (
                <div className={styles.modalOverlay}>
                    <div className={styles.formModal}>
                        <SupplierForm
                            supplier={editingSupplier}
                            onSuccess={handleFormSuccess}
                            onCancel={() => {
                                setShowForm(false);
                                setEditingSupplier(null);
                            }}
                        />
                    </div>
                </div>
            )}

            {/* Supplier Details Modal */}
            {selectedSupplier && (
                <div
                    className={styles.modalOverlay}
                    onClick={() => setSelectedSupplier(null)}
                >
                    <div
                        className={styles.detailsModal}
                        onClick={(e) => e.stopPropagation()}
                    >
                        <div className={styles.detailsHeader}>
                            <div>
                                <h2>Supplier Details</h2>
                                <p>Complete supplier information</p>
                            </div>

                            <button
                                onClick={() => setSelectedSupplier(null)}
                            >
                                ×
                            </button>
                        </div>

                        <div className={styles.detailsGrid}>
                            {[
                                ["Supplier Name", selectedSupplier.supplierName],
                                ["Contact Person", selectedSupplier.contactPerson],
                                ["Phone", selectedSupplier.phoneNumber],
                                ["Alternate Phone", selectedSupplier.alternatePhoneNumber],
                                ["Email", selectedSupplier.email],
                                ["Address", selectedSupplier.address],
                                ["City", selectedSupplier.city],
                                ["District", selectedSupplier.district],
                                ["State", selectedSupplier.state],
                                ["Pincode", selectedSupplier.pincode],
                                ["GST Number", selectedSupplier.gstNumber],
                                ["Status", selectedSupplier.status]
                            ].map(([label, value]) => (
                                <div
                                    className={styles.detailItem}
                                    key={label}
                                >
                                    <span>{label}</span>
                                    <strong>{value || "-"}</strong>
                                </div>
                            ))}
                        </div>

                        <div className={styles.detailsFooter}>
                            <button
                                className={styles.editButton}
                                onClick={() => handleEdit(selectedSupplier)}
                            >
                                Edit Supplier
                            </button>

                            <button
                                className={styles.cancelButton}
                                onClick={() => setSelectedSupplier(null)}
                            >
                                Close
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}

export default Suppliers;