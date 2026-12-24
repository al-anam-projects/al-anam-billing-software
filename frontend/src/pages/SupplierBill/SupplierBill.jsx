
import { useEffect, useState } from "react";
import { useLocation, useNavigate, useParams } from "react-router-dom";

import supplierBillService from "../../services/suppliers/supplierBillService";
import supplierBillItemService from "../../services/suppliers/supplierBillItemService";
import SupplierBillForm from "./form/SupplierBillForm";

import styles from "./SupplierBill.module.css";

function SupplierBill() {
    const navigate = useNavigate();
    const location = useLocation();
    const { id } = useParams();

    const isAddPage = location.pathname === "/supplier-bills/add";
    const isDetailsPage = Boolean(id);

    const [bills, setBills] = useState([]);
    const [bill, setBill] = useState(null);
    const [items, setItems] = useState([]);

    const [search, setSearch] = useState("");
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);
    const [pageAmount, setPageAmount] = useState(0);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [editingBill, setEditingBill] = useState(false);
    const [editingItemId, setEditingItemId] = useState(null);

    const [itemForm, setItemForm] = useState({
        supplierProductName: "",
        quantity: "",
        unitPrice: "",
        gstPercentage: "0"
    });

    const [itemLoading, setItemLoading] = useState(false);

    // -------------------------------
    // PAGE DATA
    // -------------------------------

    useEffect(() => {
        if (isAddPage) return;

        if (isDetailsPage) {
            fetchBillDetails();
        } else {
            fetchBills();
        }
    }, [id, isAddPage, isDetailsPage, page, search]);

    // -------------------------------
    // FETCH BILLS WITH PAGINATION
    // -------------------------------

    const fetchBills = async () => {
        try {
            setLoading(true);
            setError("");

            let response;

            if (search.trim()) {
                response = await supplierBillService.searchSupplierBills(
                    search.trim(),
                    page,
                    10
                );
            } else {
                response = await supplierBillService.getAllSupplierBills(
                    page,
                    10
                );
            }

            const data = response.data;

            setBills(data.content || []);
            setTotalPages(data.totalPages || 0);
            setTotalElements(data.totalElements || 0);

            const amount = (data.content || []).reduce(
                (total, item) => total + Number(item.totalAmount || 0),
                0
            );

            setPageAmount(amount);

        } catch (error) {
            console.error(error);

            setError(
                error.response?.data?.message ||
                "Unable to load purchase bills."
            );
        } finally {
            setLoading(false);
        }
    };

    // -------------------------------
    // FETCH BILL DETAILS AND ITEMS
    // -------------------------------

    const fetchBillDetails = async () => {
        try {
            setLoading(true);
            setError("");

            const [billResponse, itemsResponse] = await Promise.all([
                supplierBillService.getSupplierBillById(id),
                supplierBillItemService.getItemsByBillId(id)
            ]);

            setBill(billResponse.data);

            setItems(
                Array.isArray(itemsResponse.data)
                    ? itemsResponse.data
                    : []
            );

        } catch (error) {
            console.error(error);

            setError(
                error.response?.data?.message ||
                "Unable to load purchase bill details."
            );
        } finally {
            setLoading(false);
        }
    };

    // -------------------------------
    // BILL FORM SUCCESS
    // -------------------------------

    const handleBillSuccess = async (result) => {
        setEditingBill(false);

        if (result?.id) {
            navigate(`/supplier-bills/${result.id}`);
            return;
        }

        if (isDetailsPage) {
            await fetchBillDetails();
        } else {
            setPage(0);
            navigate("/supplier-bills");
        }
    };

    const handleCancel = () => {
        if (isDetailsPage) {
            setEditingBill(false);
        } else {
            navigate("/supplier-bills");
        }
    };

    // -------------------------------
    // DELETE BILL
    // -------------------------------

    const handleDeleteBill = async (billId) => {
        const confirmed = window.confirm(
            "Delete this purchase bill and all its items?"
        );

        if (!confirmed) return;

        try {
            await supplierBillService.deleteSupplierBill(billId);

            if (isDetailsPage) {
                navigate("/supplier-bills");
                return;
            }

            if (bills.length === 1 && page > 0) {
                setPage(previous => previous - 1);
            } else {
                await fetchBills();
            }

        } catch (error) {
            alert(
                error.response?.data?.message ||
                "Failed to delete purchase bill."
            );
        }
    };

    // -------------------------------
    // ITEM FORM
    // -------------------------------

    const handleItemChange = (e) => {
        const { name, value } = e.target;

        setItemForm(previous => ({
            ...previous,
            [name]: value
        }));
    };

    const resetItemForm = () => {
        setItemForm({
            supplierProductName: "",
            quantity: "",
            unitPrice: "",
            gstPercentage: "0"
        });

        setEditingItemId(null);
    };

    // -------------------------------
    // ADD / UPDATE ITEM
    // -------------------------------

    const handleItemSubmit = async (e) => {
        e.preventDefault();

        if (!itemForm.supplierProductName.trim()) {
            alert("Enter product name.");
            return;
        }

        if (!itemForm.quantity || Number(itemForm.quantity) <= 0) {
            alert("Enter a valid quantity.");
            return;
        }

        if (
            itemForm.unitPrice === "" ||
            Number(itemForm.unitPrice) < 0
        ) {
            alert("Enter a valid unit price.");
            return;
        }

        if (
            itemForm.gstPercentage === "" ||
            Number(itemForm.gstPercentage) < 0 ||
            Number(itemForm.gstPercentage) > 100
        ) {
            alert("GST must be between 0 and 100.");
            return;
        }

        const requestData = {
            supplierProductName: itemForm.supplierProductName.trim(),
            quantity: Number(itemForm.quantity),
            unitPrice: Number(itemForm.unitPrice),
            gstPercentage: Number(itemForm.gstPercentage)
        };

        try {
            setItemLoading(true);

            if (editingItemId) {
                await supplierBillItemService.updateSupplierBillItem(
                    editingItemId,
                    requestData
                );
            } else {
                await supplierBillItemService.addSupplierBillItem(
                    id,
                    requestData
                );
            }

            resetItemForm();
            await fetchBillDetails();

        } catch (error) {
            console.error(error);

            alert(
                error.response?.data?.message ||
                "Unable to save purchase item."
            );
        } finally {
            setItemLoading(false);
        }
    };

    // -------------------------------
    // EDIT ITEM
    // -------------------------------

    const handleEditItem = (item) => {
        setEditingItemId(item.id);

        setItemForm({
            supplierProductName: item.supplierProductName || "",
            quantity: item.quantity ?? "",
            unitPrice: item.unitPrice ?? "",
            gstPercentage: item.gstPercentage ?? "0"
        });

        window.scrollTo({
            top: document.body.scrollHeight,
            behavior: "smooth"
        });
    };

    // -------------------------------
    // DELETE ITEM
    // -------------------------------

    const handleDeleteItem = async (itemId) => {
        const confirmed = window.confirm(
            "Are you sure you want to delete this item?"
        );

        if (!confirmed) return;

        try {
            await supplierBillItemService.deleteSupplierBillItem(itemId);
            await fetchBillDetails();

            if (editingItemId === itemId) {
                resetItemForm();
            }

        } catch (error) {
            alert(
                error.response?.data?.message ||
                "Unable to delete item."
            );
        }
    };

    // -------------------------------
    // SEARCH
    // -------------------------------

    const handleSearchChange = (e) => {
        setSearch(e.target.value);
        setPage(0);
    };

    // -------------------------------
    // PAGINATION
    // -------------------------------

    const handlePreviousPage = () => {
        if (page > 0) {
            setPage(previous => previous - 1);
        }
    };

    const handleNextPage = () => {
        if (page + 1 < totalPages) {
            setPage(previous => previous + 1);
        }
    };

    // -------------------------------
    // FORMAT HELPERS
    // -------------------------------

    const formatDate = (date) => {
        if (!date) return "-";

        return new Date(date).toLocaleDateString("en-IN");
    };

    const formatAmount = (amount) => {
        return Number(amount || 0).toLocaleString("en-IN", {
            style: "currency",
            currency: "INR",
            minimumFractionDigits: 2
        });
    };

    // -------------------------------
    // ADD BILL PAGE
    // -------------------------------

    if (isAddPage) {
        return (
            <SupplierBillForm
                onSuccess={handleBillSuccess}
                onCancel={handleCancel}
            />
        );
    }

    // -------------------------------
    // LOADING / ERROR
    // -------------------------------

    if (loading) {
        return (
            <div className={styles.page}>
                <div className={styles.message}>
                    Loading purchase bill...
                </div>
            </div>
        );
    }

    if (error) {
        return (
            <div className={styles.page}>
                <div className={styles.error}>
                    {error}

                    <button
                        onClick={
                            isDetailsPage
                                ? fetchBillDetails
                                : fetchBills
                        }
                    >
                        Try Again
                    </button>
                </div>
            </div>
        );
    }

    // -------------------------------
    // EDIT BILL PAGE
    // -------------------------------

    if (isDetailsPage && editingBill && bill) {
        return (
            <SupplierBillForm
                bill={bill}
                onSuccess={handleBillSuccess}
                onCancel={handleCancel}
            />
        );
    }

    // -------------------------------
    // FULL BILL DETAILS PAGE
    // -------------------------------

    if (isDetailsPage && bill) {
        const imageUrl = bill.billImageUrl;

        const isPdf = imageUrl
            ?.toLowerCase()
            .split("?")[0]
            .endsWith(".pdf");

        return (
            <div className={styles.page}>

                <div className={styles.header}>
                    <div>
                        <h1>Purchase Bill Details</h1>
                        <p>Bill #{bill.id}</p>
                    </div>

                    <div className={styles.headerActions}>
                        <button
                            className={styles.secondaryButton}
                            onClick={() => navigate("/supplier-bills")}
                        >
                            Back
                        </button>

                        <button
                            className={styles.editButton}
                            onClick={() => setEditingBill(true)}
                        >
                            Edit Bill
                        </button>

                        <button
                            className={styles.deleteButton}
                            onClick={() => handleDeleteBill(bill.id)}
                        >
                            Delete
                        </button>
                    </div>
                </div>

                {/* BILL INFORMATION */}

                <section className={styles.section}>
                    <h2>Bill Information</h2>

                    <div className={styles.detailsGrid}>
                        <div className={styles.detail}>
                            <span>Supplier Name</span>
                            <strong>{bill.supplierName || "-"}</strong>
                        </div>

                        <div className={styles.detail}>
                            <span>Invoice Number</span>
                            <strong>{bill.supplierInvoiceNumber || "-"}</strong>
                        </div>

                        <div className={styles.detail}>
                            <span>Purchase Date</span>
                            <strong>{formatDate(bill.purchaseDate)}</strong>
                        </div>

                        <div className={styles.detail}>
                            <span>Bill ID</span>
                            <strong>#{bill.id}</strong>
                        </div>
                    </div>
                </section>

                {/* PAYMENT INFORMATION */}

                <section className={styles.section}>
                    <h2>Payment Information</h2>

                    <div className={styles.detailsGrid}>
                        <div className={styles.detail}>
                            <span>Payment Date</span>
                            <strong>{formatDate(bill.paymentDate)}</strong>
                        </div>

                        <div className={styles.detail}>
                            <span>Payment Method</span>
                            <strong>{bill.transactionType || "-"}</strong>
                        </div>

                        <div className={styles.detail}>
                            <span>Transaction Reference</span>
                            <strong>{bill.transactionReference || "-"}</strong>
                        </div>

                        <div className={styles.detail}>
                            <span>Total Purchase Amount</span>
                            <strong className={styles.totalAmount}>
                                {formatAmount(bill.totalAmount)}
                            </strong>
                        </div>
                    </div>
                </section>

                {/* BILL ATTACHMENT */}

                <section className={styles.section}>
                    <h2>Purchase Bill Attachment</h2>

                    {imageUrl ? (
                        <div className={styles.attachment}>
                            {isPdf ? (
                                <iframe
                                    src={imageUrl}
                                    title="Purchase Bill PDF"
                                    className={styles.pdfPreview}
                                />
                            ) : (
                                <img
                                    src={imageUrl}
                                    alt="Purchase bill"
                                    className={styles.billImage}
                                />
                            )}

                            <a
                                href={imageUrl}
                                target="_blank"
                                rel="noopener noreferrer"
                                className={styles.openAttachment}
                            >
                                Open Attachment
                            </a>
                        </div>
                    ) : (
                        <p className={styles.emptyText}>
                            No attachment uploaded.
                        </p>
                    )}
                </section>

                {/* PURCHASE ITEMS */}

                <section className={styles.section}>
                    <div className={styles.sectionHeader}>
                        <h2>Purchase Items</h2>
                        <span>{items.length} Items</span>
                    </div>

                    {items.length === 0 ? (
                        <p className={styles.emptyText}>
                            No products added to this purchase bill yet.
                        </p>
                    ) : (
                        <div className={styles.tableContainer}>
                            <table className={styles.table}>
                                <thead>
                                    <tr>
                                        <th>Product</th>
                                        <th>Quantity</th>
                                        <th>Unit Price</th>
                                        <th>GST %</th>
                                        <th>GST Amount</th>
                                        <th>Total</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {items.map((item) => (
                                        <tr key={item.id}>
                                            <td className={styles.productName}>
                                                {item.supplierProductName}
                                            </td>

                                            <td>{item.quantity}</td>

                                            <td>{formatAmount(item.unitPrice)}</td>

                                            <td>
                                                {Number(item.gstPercentage || 0)}%
                                            </td>

                                            <td>{formatAmount(item.gstAmount)}</td>

                                            <td className={styles.amount}>
                                                {formatAmount(item.totalAmount)}
                                            </td>

                                            <td>
                                                <div className={styles.actions}>
                                                    <button
                                                        className={styles.viewButton}
                                                        onClick={() => handleEditItem(item)}
                                                    >
                                                        Edit
                                                    </button>

                                                    <button
                                                        className={styles.deleteButton}
                                                        onClick={() => handleDeleteItem(item.id)}
                                                    >
                                                        Delete
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}

                    {/* ADD / EDIT ITEM FORM */}

                    <form
                        className={styles.itemForm}
                        onSubmit={handleItemSubmit}
                    >
                        <h3>
                            {editingItemId
                                ? "Edit Purchase Item"
                                : "Add Purchase Item"}
                        </h3>

                        <div className={styles.itemGrid}>
                            <div className={styles.field}>
                                <label>Product Name *</label>

                                <input
                                    type="text"
                                    name="supplierProductName"
                                    value={itemForm.supplierProductName}
                                    onChange={handleItemChange}
                                    placeholder="Enter product name"
                                    maxLength={255}
                                    required
                                />
                            </div>

                            <div className={styles.field}>
                                <label>Quantity *</label>

                                <input
                                    type="number"
                                    name="quantity"
                                    value={itemForm.quantity}
                                    onChange={handleItemChange}
                                    placeholder="Enter quantity"
                                    min="0.01"
                                    step="0.01"
                                    required
                                />
                            </div>

                            <div className={styles.field}>
                                <label>Unit Price *</label>

                                <input
                                    type="number"
                                    name="unitPrice"
                                    value={itemForm.unitPrice}
                                    onChange={handleItemChange}
                                    placeholder="Enter unit price"
                                    min="0"
                                    step="0.01"
                                    required
                                />
                            </div>

                            <div className={styles.field}>
                                <label>GST Percentage</label>

                                <input
                                    type="number"
                                    name="gstPercentage"
                                    value={itemForm.gstPercentage}
                                    onChange={handleItemChange}
                                    placeholder="GST %"
                                    min="0"
                                    max="100"
                                    step="0.01"
                                    required
                                />
                            </div>
                        </div>

                        <div className={styles.formActions}>
                            <button
                                type="submit"
                                className={styles.addButton}
                                disabled={itemLoading}
                            >
                                {itemLoading
                                    ? "Saving..."
                                    : editingItemId
                                        ? "Update Item"
                                        : "Add Item"}
                            </button>

                            {editingItemId && (
                                <button
                                    type="button"
                                    className={styles.secondaryButton}
                                    onClick={resetItemForm}
                                >
                                    Cancel Edit
                                </button>
                            )}
                        </div>
                    </form>

                    <div className={styles.billTotal}>
                        <span>Bill Total</span>
                        <strong>{formatAmount(bill.totalAmount)}</strong>
                    </div>
                </section>
            </div>
        );
    }

    // -------------------------------
    // BILL LIST PAGE
    // -------------------------------

    return (
        <div className={styles.page}>

            <div className={styles.header}>
                <div>
                    <h1>Purchase Bills</h1>
                    <p>Manage supplier purchase bills and payments.</p>
                </div>

                <button
                    className={styles.addButton}
                    onClick={() => navigate("/supplier-bills/add")}
                >
                    + Add Purchase Bill
                </button>
            </div>

            {/* SUMMARY */}

            <div className={styles.summaryGrid}>
                <div className={styles.summaryCard}>
                    <span>Total Bills</span>
                    <h2>{totalElements}</h2>
                </div>

                <div className={styles.summaryCard}>
                    <span>Current Page Purchase Amount</span>
                    <h2>{formatAmount(pageAmount)}</h2>
                </div>
            </div>

            {/* SEARCH */}

            <div className={styles.toolbar}>
                <input
                    type="text"
                    placeholder="Search by invoice number..."
                    value={search}
                    onChange={handleSearchChange}
                />

                <button
                    className={styles.secondaryButton}
                    onClick={() => {
                        setSearch("");
                        setPage(0);
                    }}
                >
                    Clear Search
                </button>

                <button
                    className={styles.secondaryButton}
                    onClick={fetchBills}
                >
                    Refresh
                </button>
            </div>

            {/* BILL TABLE */}

            <div className={styles.tableContainer}>
                {bills.length === 0 ? (
                    <div className={styles.message}>
                        {search
                            ? "No matching purchase bills found."
                            : "No purchase bills added yet."}
                    </div>
                ) : (
                    <table className={styles.table}>
                        <thead>
                            <tr>
                                <th>Bill ID</th>
                                <th>Supplier</th>
                                <th>Invoice Number</th>
                                <th>Purchase Date</th>
                                <th>Payment Date</th>
                                <th>Payment Method</th>
                                <th>Total Amount</th>
                                <th>Actions</th>
                            </tr>
                        </thead>

                        <tbody>
                            {bills.map((item) => (
                                <tr key={item.id}>
                                    <td>#{item.id}</td>

                                    <td className={styles.supplierName}>
                                        {item.supplierName || "-"}
                                    </td>

                                    <td>
                                        {item.supplierInvoiceNumber || "-"}
                                    </td>

                                    <td>{formatDate(item.purchaseDate)}</td>

                                    <td>{formatDate(item.paymentDate)}</td>

                                    <td>{item.transactionType || "-"}</td>

                                    <td className={styles.amount}>
                                        {formatAmount(item.totalAmount)}
                                    </td>

                                    <td>
                                        <div className={styles.actions}>
                                            <button
                                                className={styles.viewButton}
                                                onClick={() =>
                                                    navigate(`/supplier-bills/${item.id}`)
                                                }
                                            >
                                                View
                                            </button>

                                            <button
                                                className={styles.deleteButton}
                                                onClick={() =>
                                                    handleDeleteBill(item.id)
                                                }
                                            >
                                                Delete
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </div>

            {/* PAGINATION */}

            <div className={styles.pagination}>
                <div className={styles.paginationInfo}>
                    Showing{" "}
                    {totalElements === 0 ? 0 : page * 10 + 1}
                    {" - "}
                    {Math.min((page + 1) * 10, totalElements)}
                    {" of "}
                    {totalElements} bills
                </div>

                <div className={styles.paginationActions}>
                    <button
                        className={styles.pageButton}
                        onClick={handlePreviousPage}
                        disabled={page === 0 || loading}
                    >
                        Previous
                    </button>

                    <span className={styles.pageNumber}>
                        Page {totalPages === 0 ? 0 : page + 1}
                        {" / "}
                        {totalPages}
                    </span>

                    <button
                        className={styles.pageButton}
                        onClick={handleNextPage}
                        disabled={page + 1 >= totalPages || loading}
                    >
                        Next
                    </button>
                </div>
            </div>

        </div>
    );
}

export default SupplierBill;
