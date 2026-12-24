
import { useEffect, useState } from "react";
import {
  Plus,
  Search,
  RefreshCw,
  Edit,
  UserRound,
  Store,
  Phone,
  MapPin,
  X,
  Save,
  Loader2,
  AlertCircle,
  CheckCircle2,
  Power,
  Receipt,
} from "lucide-react";

import customerService from "../../services/customerService";
import styles from "./Customer.module.css";

const initialForm = {
  customerType: "SHOP",
  shopName: "",
  ownerName: "",
  phoneNumber: "",
  alternatePhoneNumber: "",
  address: "",
  city: "",
  district: "",
  state: "",
  pincode: "",
  gstNumber: "",
};

function getErrorMessage(error) {
  return (
    error?.response?.data?.message ||
    error?.response?.data?.detail ||
    error?.message ||
    "Something went wrong. Please try again."
  );
}

export default function Customer() {
  const [customers, setCustomers] = useState([]);
  const [searchKeyword, setSearchKeyword] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [modalOpen, setModalOpen] = useState(false);
  const [editingCustomer, setEditingCustomer] = useState(null);
  const [form, setForm] = useState(initialForm);

  const [formError, setFormError] = useState("");

  // Load customers and handle search
  const loadCustomers = async (keyword = "") => {
    try {
      setLoading(true);
      setError("");

      const response = keyword.trim()
        ? await customerService.searchCustomers(keyword.trim())
        : await customerService.getAllCustomers();

      setCustomers(Array.isArray(response) ? response : []);
    } catch (err) {
      setError(getErrorMessage(err));
      setCustomers([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const timer = setTimeout(() => {
      loadCustomers(searchKeyword);
    }, searchKeyword.trim() ? 400 : 0);

    return () => clearTimeout(timer);
  }, [searchKeyword]);

  const handleRefresh = () => {
    loadCustomers(searchKeyword);
  };

  const openCreateModal = () => {
    setEditingCustomer(null);
    setForm({ ...initialForm });
    setFormError("");
    setModalOpen(true);
  };

  const openEditModal = (customer) => {
    setEditingCustomer(customer);

    setForm({
      customerType: customer.customerType || "SHOP",
      shopName: customer.shopName || "",
      ownerName: customer.ownerName || "",
      phoneNumber: customer.phoneNumber || "",
      alternatePhoneNumber: customer.alternatePhoneNumber || "",
      address: customer.address || "",
      city: customer.city || "",
      district: customer.district || "",
      state: customer.state || "",
      pincode: customer.pincode || "",
      gstNumber: customer.gstNumber || "",
    });

    setFormError("");
    setModalOpen(true);
  };

  const closeModal = () => {
    if (saving) return;

    setModalOpen(false);
    setEditingCustomer(null);
    setForm({ ...initialForm });
    setFormError("");
  };

  const handleChange = (event) => {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  // GSTIN: uppercase, remove spaces, maximum 15 characters
  const handleGstChange = (event) => {
    const value = event.target.value
      .toUpperCase()
      .replace(/\s/g, "")
      .slice(0, 15);

    setForm((previous) => ({
      ...previous,
      gstNumber: value,
    }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    setFormError("");
    setSuccess("");

    const phone = form.phoneNumber.trim();
    const alternatePhone = form.alternatePhoneNumber.trim();
    const pincode = form.pincode.trim();
    const gstNumber = form.gstNumber.trim().toUpperCase();

    if (!/^[0-9]{10,15}$/.test(phone)) {
      setFormError("Enter a valid phone number (10–15 digits).");
      return;
    }

    if (
      alternatePhone &&
      !/^[0-9]{10,15}$/.test(alternatePhone)
    ) {
      setFormError("Enter a valid alternate phone number.");
      return;
    }

    if (pincode && !/^[0-9]{6}$/.test(pincode)) {
      setFormError("Pincode must contain exactly 6 digits.");
      return;
    }

    if (
      gstNumber &&
      !/^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$/.test(
        gstNumber
      )
    ) {
      setFormError("Enter a valid 15-character GST number.");
      return;
    }

    const payload = {
      ...form,
      customerType: form.customerType,
      shopName: form.shopName.trim(),
      ownerName: form.ownerName.trim(),
      phoneNumber: phone,
      alternatePhoneNumber: alternatePhone,
      address: form.address.trim(),
      city: form.city.trim(),
      district: form.district.trim(),
      state: form.state.trim(),
      pincode,
      gstNumber,
    };

    try {
      setSaving(true);

      if (editingCustomer) {
        await customerService.updateCustomer(
          editingCustomer.id,
          payload
        );
        setSuccess("Customer updated successfully.");
      } else {
        await customerService.createCustomer(payload);
        setSuccess("Customer created successfully.");
      }

      setModalOpen(false);
      setEditingCustomer(null);
      setForm({ ...initialForm });

      await loadCustomers(searchKeyword);
    } catch (err) {
      setFormError(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleToggleStatus = async (customer) => {
    const action =
      customer.status === "ACTIVE" ? "deactivate" : "activate";

    const confirmed = window.confirm(
      `Are you sure you want to ${action} ${customer.shopName}?`
    );

    if (!confirmed) return;

    try {
      setError("");
      setSuccess("");

      await customerService.toggleCustomerStatus(customer.id);

      setSuccess(`Customer ${action}d successfully.`);
      await loadCustomers(searchKeyword);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const activeCount = customers.filter(
    (customer) => customer.status === "ACTIVE"
  ).length;

  const inactiveCount = customers.filter(
    (customer) => customer.status === "INACTIVE"
  ).length;

  const shopCount = customers.filter(
    (customer) => customer.customerType === "SHOP"
  ).length;

  return (
    <div className={styles.customersPage}>
      {/* Header */}
      <div className={styles.pageHeader}>
        <div>
          <h1>Customers</h1>
          <p>Manage your shops and customer information.</p>
        </div>

        <button
          type="button"
          className={styles.primaryButton}
          onClick={openCreateModal}
        >
          <Plus size={18} />
          Add Customer
        </button>
      </div>

      {/* Alerts */}
      {error && (
        <div className={`${styles.alert} ${styles.errorAlert}`}>
          <AlertCircle size={18} />
          <span>{error}</span>
          <button type="button" onClick={() => setError("")}>
            <X size={16} />
          </button>
        </div>
      )}

      {success && (
        <div className={`${styles.alert} ${styles.successAlert}`}>
          <CheckCircle2 size={18} />
          <span>{success}</span>
          <button type="button" onClick={() => setSuccess("")}>
            <X size={16} />
          </button>
        </div>
      )}

      {/* Statistics */}
      <div className={styles.statsGrid}>
        <div className={styles.statCard}>
          <div className={`${styles.statIcon} ${styles.blueIcon}`}>
            <UserRound size={22} />
          </div>
          <div>
            <p>Displayed Customers</p>
            <h2>{customers.length}</h2>
          </div>
        </div>

        <div className={styles.statCard}>
          <div className={`${styles.statIcon} ${styles.greenIcon}`}>
            <CheckCircle2 size={22} />
          </div>
          <div>
            <p>Active</p>
            <h2>{activeCount}</h2>
          </div>
        </div>

        <div className={styles.statCard}>
          <div className={`${styles.statIcon} ${styles.orangeIcon}`}>
            <Store size={22} />
          </div>
          <div>
            <p>Shop Customers</p>
            <h2>{shopCount}</h2>
          </div>
        </div>

        <div className={styles.statCard}>
          <div className={`${styles.statIcon} ${styles.redIcon}`}>
            <Power size={22} />
          </div>
          <div>
            <p>Inactive</p>
            <h2>{inactiveCount}</h2>
          </div>
        </div>
      </div>

      {/* Toolbar */}
      <div className={styles.toolbar}>
        <div className={styles.searchBox}>
          <Search size={19} />
          <input
            type="text"
            placeholder="Search by customer name or phone..."
            value={searchKeyword}
            onChange={(event) => setSearchKeyword(event.target.value)}
          />

          {searchKeyword && (
            <button
              type="button"
              onClick={() => setSearchKeyword("")}
              aria-label="Clear search"
            >
              <X size={17} />
            </button>
          )}
        </div>

        <button
          type="button"
          className={styles.refreshButton}
          onClick={handleRefresh}
          disabled={loading}
        >
          <RefreshCw
            size={17}
            className={loading ? styles.spinning : ""}
          />
          Refresh
        </button>
      </div>

      {/* Customer Table */}
      <div className={styles.tableContainer}>
        <div className={styles.tableHeader}>
          <div>
            <h2>Customer List</h2>
            <p>View and manage your customers.</p>
          </div>

          <span className={styles.recordCount}>
            {customers.length} records
          </span>
        </div>

        {loading ? (
          <div className={styles.loadingState}>
            <Loader2 size={30} className={styles.spinning} />
            <p>Loading customers...</p>
          </div>
        ) : customers.length === 0 ? (
          <div className={styles.emptyState}>
            <div className={styles.emptyIcon}>
              <Receipt size={30} />
            </div>

            <h3>No customers found</h3>

            <p>
              {searchKeyword
                ? "Try another search keyword."
                : "Add your first customer to get started."}
            </p>

            {!searchKeyword && (
              <button
                type="button"
                className={styles.primaryButton}
                onClick={openCreateModal}
              >
                <Plus size={17} />
                Add Customer
              </button>
            )}
          </div>
        ) : (
          <div className={styles.tableScroll}>
            <table className={styles.customerTable}>
              <thead>
                <tr>
                  <th>Customer</th>
                  <th>Type</th>
                  <th>Phone</th>
                  <th>Location</th>
                  <th>GST Details</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {customers.map((customer) => (
                  <tr key={customer.id}>
                    <td>
                      <div className={styles.customerName}>
                        <div className={styles.avatar}>
                          {customer.customerType === "SHOP" ? (
                            <Store size={19} />
                          ) : (
                            <UserRound size={19} />
                          )}
                        </div>

                        <div>
                          <strong>{customer.shopName}</strong>
                          <span>{customer.ownerName || "—"}</span>
                        </div>
                      </div>
                    </td>

                    <td>
                      <span
                        className={`${styles.typeBadge} ${
                          customer.customerType === "SHOP"
                            ? styles.shopBadge
                            : styles.individualBadge
                        }`}
                      >
                        {customer.customerType === "SHOP"
                          ? "Shop"
                          : "Individual"}
                      </span>
                    </td>

                    <td>
                      <div className={styles.phoneCell}>
                        <Phone size={15} />
                        {customer.phoneNumber}
                      </div>
                    </td>

                    <td>
                      <div className={styles.locationCell}>
                        <MapPin size={15} />
                        <span>
                          {[customer.city, customer.district]
                            .filter(Boolean)
                            .join(", ") || "—"}
                        </span>
                      </div>
                    </td>

                    {/* GST Number and automatically derived state code */}
                    <td>
                      {customer.gstNumber ? (
                        <div className={styles.gstDetails}>
                          <strong>{customer.gstNumber}</strong>
                          <span className={styles.gstStateCode}>
                            State Code: {customer.gstStateCode || "—"}
                          </span>
                        </div>
                      ) : (
                        "—"
                      )}
                    </td>

                    <td>
                      <span
                        className={`${styles.statusBadge} ${
                          customer.status === "ACTIVE"
                            ? styles.activeStatus
                            : styles.inactiveStatus
                        }`}
                      >
                        {customer.status}
                      </span>
                    </td>

                    <td>
                      <div className={styles.actionButtons}>
                        <button
                          type="button"
                          className={styles.editButton}
                          onClick={() => openEditModal(customer)}
                          title="Edit customer"
                        >
                          <Edit size={16} />
                        </button>

                        <button
                          type="button"
                          className={
                            customer.status === "ACTIVE"
                              ? styles.deactivateButton
                              : styles.activateButton
                          }
                          onClick={() => handleToggleStatus(customer)}
                          title={
                            customer.status === "ACTIVE"
                              ? "Deactivate customer"
                              : "Activate customer"
                          }
                        >
                          <Power size={16} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Create / Edit Modal */}
      {modalOpen && (
        <div
          className={styles.modalOverlay}
          onMouseDown={(event) => {
            if (event.target === event.currentTarget) closeModal();
          }}
        >
          <div className={styles.modal}>
            <div className={styles.modalHeader}>
              <div>
                <h2>
                  {editingCustomer ? "Edit Customer" : "Add Customer"}
                </h2>

                <p>
                  {editingCustomer
                    ? "Update customer information."
                    : "Enter the customer details below."}
                </p>
              </div>

              <button
                type="button"
                className={styles.closeButton}
                onClick={closeModal}
                disabled={saving}
              >
                <X size={20} />
              </button>
            </div>

            <form onSubmit={handleSubmit}>
              <div className={styles.modalBody}>
                {formError && (
                  <div className={`${styles.alert} ${styles.errorAlert}`}>
                    <AlertCircle size={17} />
                    <span>{formError}</span>
                  </div>
                )}

                <div className={styles.formGrid}>
                  <div className={styles.formGroup}>
                    <label htmlFor="customerType">
                      Customer Type <span>*</span>
                    </label>

                    <select
                      id="customerType"
                      name="customerType"
                      value={form.customerType}
                      onChange={handleChange}
                      required
                    >
                      <option value="SHOP">Shop</option>
                      <option value="INDIVIDUAL">Individual</option>
                    </select>
                  </div>

                  <div className={styles.formGroup}>
                    <label htmlFor="shopName">
                      {form.customerType === "SHOP"
                        ? "Shop Name"
                        : "Customer Name"}{" "}
                      <span>*</span>
                    </label>

                    <input
                      id="shopName"
                      name="shopName"
                      value={form.shopName}
                      onChange={handleChange}
                      placeholder={
                        form.customerType === "SHOP"
                          ? "Enter shop name"
                          : "Enter customer name"
                      }
                      maxLength={150}
                      required
                    />
                  </div>

                  <div className={styles.formGroup}>
                    <label htmlFor="ownerName">
                      Owner / Contact Person
                    </label>

                    <input
                      id="ownerName"
                      name="ownerName"
                      value={form.ownerName}
                      onChange={handleChange}
                      placeholder="Enter contact person"
                      maxLength={150}
                    />
                  </div>

                  <div className={styles.formGroup}>
                    <label htmlFor="phoneNumber">
                      Phone Number <span>*</span>
                    </label>

                    <input
                      id="phoneNumber"
                      name="phoneNumber"
                      value={form.phoneNumber}
                      onChange={handleChange}
                      placeholder="Enter phone number"
                      inputMode="numeric"
                      maxLength={10}
                      required
                    />
                  </div>

                  <div className={styles.formGroup}>
                    <label htmlFor="alternatePhoneNumber">
                      Alternate Phone Number
                    </label>

                    <input
                      id="alternatePhoneNumber"
                      name="alternatePhoneNumber"
                      value={form.alternatePhoneNumber}
                      onChange={handleChange}
                      placeholder="Optional"
                      inputMode="numeric"
                      maxLength={10}
                    />
                  </div>

                  {/* GSTIN input - state code is derived by backend */}
                  <div className={styles.formGroup}>
                    <label htmlFor="gstNumber">GST Number</label>

                    <input
                      id="gstNumber"
                      name="gstNumber"
                      value={form.gstNumber}
                      onChange={handleGstChange}
                      placeholder="Enter 15-character GSTIN"
                      maxLength={15}
                      autoCapitalize="characters"
                    />

                    <small>
                      GST state code is automatically extracted from the
                      first 2 digits.
                    </small>
                  </div>

                  <div className={`${styles.formGroup} ${styles.fullWidth}`}>
                    <label htmlFor="address">Address</label>

                    <textarea
                      id="address"
                      name="address"
                      value={form.address}
                      onChange={handleChange}
                      placeholder="Enter full address"
                      rows={2}
                      maxLength={255}
                    />
                  </div>

                  <div className={styles.formGroup}>
                    <label htmlFor="city">City</label>

                    <input
                      id="city"
                      name="city"
                      value={form.city}
                      onChange={handleChange}
                      placeholder="Enter city"
                      maxLength={100}
                    />
                  </div>

                  <div className={styles.formGroup}>
                    <label htmlFor="district">District</label>

                    <input
                      id="district"
                      name="district"
                      value={form.district}
                      onChange={handleChange}
                      placeholder="Enter district"
                      maxLength={100}
                    />
                  </div>

                  <div className={styles.formGroup}>
                    <label htmlFor="state">State</label>

                    <input
                      id="state"
                      name="state"
                      value={form.state}
                      onChange={handleChange}
                      placeholder="Enter state"
                      maxLength={100}
                    />
                  </div>

                  <div className={styles.formGroup}>
                    <label htmlFor="pincode">Pincode</label>

                    <input
                      id="pincode"
                      name="pincode"
                      value={form.pincode}
                      onChange={handleChange}
                      placeholder="6-digit pincode"
                      inputMode="numeric"
                      maxLength={6}
                    />
                  </div>
                </div>
              </div>

              <div className={styles.modalFooter}>
                <button
                  type="button"
                  className={styles.cancelButton}
                  onClick={closeModal}
                  disabled={saving}
                >
                  Cancel
                </button>

                <button
                  type="submit"
                  className={styles.primaryButton}
                  disabled={saving}
                >
                  {saving ? (
                    <>
                      <Loader2 size={17} className={styles.spinning} />
                      Saving...
                    </>
                  ) : (
                    <>
                      <Save size={17} />
                      {editingCustomer
                        ? "Update Customer"
                        : "Save Customer"}
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
