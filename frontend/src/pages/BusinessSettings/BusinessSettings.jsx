
import { useEffect, useRef, useState } from "react";
import {
  Building2,
  MapPin,
  Phone,
  Receipt,
  Landmark,
  FileText,
  Image as ImageIcon,
  Upload,
  Trash2,
  Save,
  RefreshCw,
  CheckCircle2,
  AlertCircle,
  Loader2,
  Mail,
  Hash,
  UserRound,
  CreditCard,
  Info,
} from "lucide-react";

import businessSettingsService from "../../services/businessSettingsService";
import styles from "./BusinessSettings.module.css";

const initialForm = {
  businessName: "",
  businessType: "",
  businessAddress: "",
  city: "",
  district: "",
  state: "",
  stateCode: "",
  pincode: "",
  phoneNumber: "",
  alternatePhoneNumber: "",
  email: "",
  gstNumber: "",
  gstRegistrationType: "",
  bankName: "",
  accountHolderName: "",
  accountNumber: "",
  ifscCode: "",
  branchName: "",
  upiId: "",
  invoiceNotes: "",
  termsAndConditions: "",
  authorizedPersonName: "",
};

function Field({
  label,
  name,
  value,
  onChange,
  placeholder,
  type = "text",
  required = false,
  icon: Icon,
  maxLength,
}) {
  return (
    <div className={styles.field}>
      <label htmlFor={name} className={styles.label}>
        {label}
        {required && <span className={styles.required}>*</span>}
      </label>

      <div className={styles.inputWrapper}>
        {Icon && <Icon size={17} className={styles.inputIcon} />}

        <input
          id={name}
          name={name}
          type={type}
          value={value ?? ""}
          onChange={onChange}
          placeholder={placeholder}
          required={required}
          maxLength={maxLength}
          className={`${styles.input} ${Icon ? styles.inputWithIcon : ""}`}
        />
      </div>
    </div>
  );
}

function SelectField({
  label,
  name,
  value,
  onChange,
  options,
  required = false,
}) {
  return (
    <div className={styles.field}>
      <label htmlFor={name} className={styles.label}>
        {label}
        {required && <span className={styles.required}>*</span>}
      </label>

      <select
        id={name}
        name={name}
        value={value ?? ""}
        onChange={onChange}
        required={required}
        className={styles.select}
      >
        <option value="">Select {label}</option>

        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    </div>
  );
}

function TextAreaField({
  label,
  name,
  value,
  onChange,
  placeholder,
  rows = 3,
}) {
  return (
    <div className={styles.field}>
      <label htmlFor={name} className={styles.label}>
        {label}
      </label>

      <textarea
        id={name}
        name={name}
        value={value ?? ""}
        onChange={onChange}
        placeholder={placeholder}
        rows={rows}
        className={styles.textarea}
      />
    </div>
  );
}

function SectionHeader({ icon: Icon, title, description }) {
  return (
    <div className={styles.sectionHeader}>
      <div className={styles.sectionIcon}>
        <Icon size={19} />
      </div>

      <div>
        <h2 className={styles.sectionTitle}>{title}</h2>
        <p className={styles.sectionDescription}>{description}</p>
      </div>
    </div>
  );
}

export default function BusinessSettings() {
  const [form, setForm] = useState(initialForm);
  const [businessId, setBusinessId] = useState(null);

  const [logoUrl, setLogoUrl] = useState("");
  const [logoFile, setLogoFile] = useState(null);
  const [logoPreview, setLogoPreview] = useState("");

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [logoLoading, setLogoLoading] = useState(false);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const fileInputRef = useRef(null);

  useEffect(() => {
    loadBusinessSettings();
  }, []);

  // Generate temporary logo preview
  useEffect(() => {
    if (!logoFile) {
      setLogoPreview("");
      return;
    }

    const previewUrl = URL.createObjectURL(logoFile);

    setLogoPreview(previewUrl);

    return () => URL.revokeObjectURL(previewUrl);
  }, [logoFile]);

  // LOAD BUSINESS SETTINGS
  const loadBusinessSettings = async (showLoader = true) => {
    if (showLoader) {
      setLoading(true);
    }

    setError("");

    try {
      const data = await businessSettingsService.getActive();

      setForm({
        ...initialForm,
        ...data,
      });

      setBusinessId(data.id ?? data.businessSettingsId ?? null);
      setLogoUrl(data.logoUrl ?? "");
    } catch (err) {
      const status = err?.response?.status;

      if (status === 404) {
        setForm(initialForm);
        setBusinessId(null);
        setLogoUrl("");
        setError("");
      } else {
        setError(
          err?.response?.data?.message ||
            err?.response?.data?.detail ||
            "Unable to load business settings. Please try again."
        );
      }
    } finally {
      if (showLoader) {
        setLoading(false);
      }
    }
  };

  // HANDLE INPUT CHANGES
  const handleChange = (event) => {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));

    setError("");
    setSuccess("");
  };

  // CREATE OR UPDATE BUSINESS PROFILE
  const handleSubmit = async (event) => {
    event.preventDefault();

    setSaving(true);
    setError("");
    setSuccess("");

    try {
      let data;

      if (businessId) {
        data = await businessSettingsService.update(form);
      } else {
        data = await businessSettingsService.create(form);
      }

      const savedId =
        data?.id ??
        data?.businessSettingsId ??
        businessId;

      if (savedId) {
        setBusinessId(savedId);
      }

      if (data?.logoUrl) {
        setLogoUrl(data.logoUrl);
      }

      // Upload selected logo after profile creation
      if (logoFile) {
        if (!savedId) {
          throw new Error(
            "Business profile was saved, but its ID was not returned. Please reload and upload the logo."
          );
        }

        const logoData =
          await businessSettingsService.uploadLogo(logoFile);

        setLogoUrl(
          logoData?.logoUrl ??
            logoData?.url ??
            logoUrl
        );

        setLogoFile(null);

        if (fileInputRef.current) {
          fileInputRef.current.value = "";
        }
      }

      setSuccess(
        businessId
          ? "Business settings updated successfully."
          : "Business profile created successfully."
      );

      await loadBusinessSettings(false);
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          err?.response?.data?.detail ||
          err?.message ||
          "Unable to save business settings. Please try again."
      );
    } finally {
      setSaving(false);
    }
  };

  // SELECT LOGO
  const handleSelectLogo = (event) => {
    const file = event.target.files?.[0];

    if (!file) return;

    if (!file.type.startsWith("image/")) {
      setError("Please select a valid image file.");
      event.target.value = "";
      return;
    }

    if (file.size > 5 * 1024 * 1024) {
      setError("Logo size must be less than 5 MB.");
      event.target.value = "";
      return;
    }

    setLogoFile(file);
    setError("");
    setSuccess("");
  };

  // UPLOAD LOGO
  const handleUploadLogo = async () => {
    if (!logoFile) return;

    if (!businessId) {
      setError("Save your business profile before uploading its logo.");
      return;
    }

    setLogoLoading(true);
    setError("");
    setSuccess("");

    try {
      const data =
        await businessSettingsService.uploadLogo(logoFile);

      setLogoUrl(
        data?.logoUrl ??
          data?.url ??
          logoUrl
      );

      setLogoFile(null);

      if (fileInputRef.current) {
        fileInputRef.current.value = "";
      }

      setSuccess("Business logo uploaded successfully.");
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          err?.response?.data?.detail ||
          "Unable to upload logo. Please try again."
      );
    } finally {
      setLogoLoading(false);
    }
  };

  // DELETE LOGO
  const handleDeleteLogo = async () => {
    if (!businessId || !logoUrl) return;

    const confirmed = window.confirm(
      "Are you sure you want to remove the business logo?"
    );

    if (!confirmed) return;

    setLogoLoading(true);
    setError("");
    setSuccess("");

    try {
      await businessSettingsService.deleteLogo();

      setLogoUrl("");
      setLogoFile(null);

      if (fileInputRef.current) {
        fileInputRef.current.value = "";
      }

      setSuccess("Business logo removed successfully.");
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          err?.response?.data?.detail ||
          "Unable to remove logo. Please try again."
      );
    } finally {
      setLogoLoading(false);
    }
  };

  const displayedLogo = logoPreview || logoUrl;

  // INITIAL PAGE LOADING
  if (loading) {
    return (
      <div className={styles.loadingPage}>
        <Loader2 size={30} className={styles.spinner} />
        <p>Loading business settings...</p>
      </div>
    );
  }

  return (
    <div className={styles.page}>
      <div className={styles.container}>
        {/* PAGE HEADER */}
        <div className={styles.pageHeader}>
          <div className={styles.headingContent}>
            <div className={styles.headingIcon}>
              <Building2 size={25} />
            </div>

            <div>
              <div className={styles.breadcrumb}>
                Settings <span>/</span> Business Settings
              </div>

              <h1 className={styles.pageTitle}>
                Business Settings
              </h1>

              <p className={styles.pageSubtitle}>
                Manage your business profile, contact details, tax
                information and invoice preferences.
              </p>
            </div>
          </div>

          <div
            className={`${styles.profileBadge} ${
              businessId ? styles.savedBadge : styles.newBadge
            }`}
          >
            <span className={styles.badgeDot} />
            {businessId ? "Profile Active" : "Initial Setup"}
          </div>
        </div>

        {/* ERROR ALERT */}
        {error && (
          <div className={`${styles.alert} ${styles.errorAlert}`}>
            <AlertCircle size={19} />
            <span>{error}</span>

            <button
              type="button"
              className={styles.alertClose}
              onClick={() => setError("")}
              aria-label="Dismiss error"
            >
              ×
            </button>
          </div>
        )}

        {/* SUCCESS ALERT */}
        {success && (
          <div className={`${styles.alert} ${styles.successAlert}`}>
            <CheckCircle2 size={19} />
            <span>{success}</span>

            <button
              type="button"
              className={styles.alertClose}
              onClick={() => setSuccess("")}
              aria-label="Dismiss message"
            >
              ×
            </button>
          </div>
        )}

        <form onSubmit={handleSubmit} className={styles.form}>
          {/* BUSINESS INFORMATION */}
          <section className={styles.card}>
            <SectionHeader
              icon={Building2}
              title="Business Information"
              description="Enter the basic information about your business."
            />

            <div className={styles.formGrid}>
              <Field
                label="Business Name"
                name="businessName"
                value={form.businessName}
                onChange={handleChange}
                placeholder="Enter business name"
                icon={Building2}
                required
              />

              <Field
                label="Business Type"
                name="businessType"
                value={form.businessType}
                onChange={handleChange}
                placeholder="e.g. Electrical & Hardware"
              />

              <div className={styles.fullWidth}>
                <TextAreaField
                  label="Business Address"
                  name="businessAddress"
                  value={form.businessAddress}
                  onChange={handleChange}
                  placeholder="Enter complete business address"
                  rows={3}
                />
              </div>

              <Field
                label="City"
                name="city"
                value={form.city}
                onChange={handleChange}
                placeholder="Enter city"
                icon={MapPin}
              />

              <Field
                label="District"
                name="district"
                value={form.district}
                onChange={handleChange}
                placeholder="Enter district"
              />

              <Field
                label="State"
                name="state"
                value={form.state}
                onChange={handleChange}
                placeholder="Enter state"
              />

              <Field
                label="State Code"
                name="stateCode"
                value={form.stateCode}
                onChange={handleChange}
                placeholder="e.g. 33"
                maxLength={2}
                icon={Hash}
              />

              <Field
                label="Pincode"
                name="pincode"
                value={form.pincode}
                onChange={handleChange}
                placeholder="Enter pincode"
                maxLength={6}
              />
            </div>
          </section>

          {/* CONTACT INFORMATION */}
          <section className={styles.card}>
            <SectionHeader
              icon={Phone}
              title="Contact Information"
              description="Business phone numbers and email address."
            />

            <div className={styles.formGrid}>
              <Field
                label="Primary Phone Number"
                name="phoneNumber"
                maxLength={10}
                value={form.phoneNumber}
                onChange={handleChange}
                placeholder="Enter phone number"
                icon={Phone}
              />

              <Field
                label="Alternate Phone Number"
                name="alternatePhoneNumber"
                maxLength={10}
                value={form.alternatePhoneNumber}
                onChange={handleChange}
                placeholder="Enter alternate number"
              />

              <Field
                label="Business Email"
                name="email"
                value={form.email}
                onChange={handleChange}
                placeholder="business@example.com"
                type="email"
                icon={Mail}
              />
            </div>
          </section>

          {/* GST INFORMATION */}
          <section className={styles.card}>
            <SectionHeader
              icon={Receipt}
              title="GST & Tax Information"
              description="Configure your GST registration details."
            />

            <div className={styles.formGrid}>
              <Field
                label="GST Number"
                name="gstNumber"
                value={form.gstNumber}
                onChange={handleChange}
                placeholder="Enter GSTIN"
                maxLength={15}
                icon={Hash}
              />

              <SelectField
                label="GST Registration Type"
                name="gstRegistrationType"
                value={form.gstRegistrationType}
                onChange={handleChange}
                required
                options={[
                  { value: "REGULAR", label: "Regular" },
                  { value: "COMPOSITION", label: "Composition" },
                  { value: "UNREGISTERED", label: "Unregistered" },
                ]}
              />
            </div>
          </section>

          {/* BUSINESS LOGO */}
          <section className={styles.card}>
            <SectionHeader
              icon={ImageIcon}
              title="Business Logo"
              description="Your logo can appear on generated sales invoices."
            />

            <div className={styles.logoArea}>
              <div className={styles.logoPreview}>
                {displayedLogo ? (
                  <img
                    src={displayedLogo}
                    alt="Business logo preview"
                    className={styles.logoImage}
                  />
                ) : (
                  <div className={styles.logoPlaceholder}>
                    <ImageIcon size={32} />
                    <span>No logo</span>
                  </div>
                )}
              </div>

              <div className={styles.logoContent}>
                <h3 className={styles.logoTitle}>
                  Upload your business logo
                </h3>

                <p className={styles.logoDescription}>
                  Choose a clear PNG, JPG or WebP image.
                  Maximum file size: 5 MB.
                </p>

                <input
                  ref={fileInputRef}
                  type="file"
                  accept="image/*"
                  onChange={handleSelectLogo}
                  className={styles.hiddenFileInput}
                />

                <div className={styles.logoActions}>
                  <button
                    type="button"
                    className={styles.secondaryButton}
                    onClick={() => fileInputRef.current?.click()}
                    disabled={logoLoading || saving}
                  >
                    <Upload size={16} />
                    Choose Image
                  </button>

                  {logoFile && (
                    <button
                      type="button"
                      className={styles.primaryButton}
                      onClick={handleUploadLogo}
                      disabled={logoLoading || !businessId || saving}
                    >
                      {logoLoading ? (
                        <Loader2 size={16} className={styles.spinner} />
                      ) : (
                        <Save size={16} />
                      )}
                      Upload Logo
                    </button>
                  )}

                  {!logoFile && logoUrl && (
                    <button
                      type="button"
                      className={styles.dangerButton}
                      onClick={handleDeleteLogo}
                      disabled={logoLoading || saving}
                    >
                      <Trash2 size={16} />
                      Remove Logo
                    </button>
                  )}
                </div>

                {logoFile && (
                  <p className={styles.selectedFile}>
                    Selected: {logoFile.name}
                  </p>
                )}

                {!businessId && (
                  <p className={styles.logoHint}>
                    <Info size={14} />
                    Save your business profile first to upload its logo.
                  </p>
                )}
              </div>
            </div>
          </section>

          {/* BANK INFORMATION */}
          <section className={styles.card}>
            <SectionHeader
              icon={Landmark}
              title="Bank & Payment Details"
              description="Bank account and UPI details for invoice payment information."
            />

            <div className={styles.formGrid}>
              <Field
                label="Bank Name"
                name="bankName"
                value={form.bankName}
                onChange={handleChange}
                placeholder="Enter bank name"
                icon={Landmark}
              />

              <Field
                label="Account Holder Name"
                name="accountHolderName"
                value={form.accountHolderName}
                onChange={handleChange}
                placeholder="Enter account holder name"
                icon={UserRound}
              />

              <Field
                label="Account Number"
                name="accountNumber"
                value={form.accountNumber}
                onChange={handleChange}
                placeholder="Enter account number"
                icon={CreditCard}
              />

              <Field
                label="IFSC Code"
                name="ifscCode"
                value={form.ifscCode}
                onChange={handleChange}
                placeholder="e.g. SBIN0001234"
                maxLength={11}
              />

              <Field
                label="Branch Name"
                name="branchName"
                value={form.branchName}
                onChange={handleChange}
                placeholder="Enter bank branch"
              />

              <Field
                label="UPI ID"
                name="upiId"
                value={form.upiId}
                onChange={handleChange}
                placeholder="example@upi"
              />
            </div>
          </section>

          {/* INVOICE INFORMATION */}
          <section className={styles.card}>
            <SectionHeader
              icon={FileText}
              title="Invoice Information"
              description="Set the additional information printed on your invoices."
            />

            <div className={styles.formGrid}>
              <Field
                label="Authorized Person Name"
                name="authorizedPersonName"
                value={form.authorizedPersonName}
                onChange={handleChange}
                placeholder="Enter authorized person's name"
                icon={UserRound}
              />

              <div className={styles.fullWidth}>
                <TextAreaField
                  label="Invoice Notes"
                  name="invoiceNotes"
                  value={form.invoiceNotes}
                  onChange={handleChange}
                  placeholder="Enter additional invoice notes"
                  rows={3}
                />
              </div>

              <div className={styles.fullWidth}>
                <TextAreaField
                  label="Terms & Conditions"
                  name="termsAndConditions"
                  value={form.termsAndConditions}
                  onChange={handleChange}
                  placeholder="Enter invoice terms and conditions"
                  rows={4}
                />
              </div>
            </div>
          </section>

          {/* BOTTOM ACTIONS */}
          <div className={styles.bottomBar}>
            <div className={styles.bottomInfo}>
              <Info size={16} />

              <span>
                {businessId
                  ? "Changes will update your existing business profile."
                  : "Create your business profile to start generating invoices."}
              </span>
            </div>

            <div className={styles.bottomActions}>
              <button
                type="button"
                className={styles.secondaryButton}
                onClick={() => loadBusinessSettings(false)}
                disabled={saving || loading}
              >
                <RefreshCw size={16} />
                Reload
              </button>

              <button
                type="submit"
                className={styles.primaryButton}
                disabled={saving || logoLoading}
              >
                {saving ? (
                  <Loader2 size={17} className={styles.spinner} />
                ) : (
                  <Save size={17} />
                )}

                {saving
                  ? "Saving..."
                  : businessId
                    ? "Save Changes"
                    : "Create Business Profile"}
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
}
