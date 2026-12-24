
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import productService from "../../../services/productService";
import categoryService from "../../../services/categoryService";

import styles from "./ProductForm.module.css";

const initialForm = {
    productName: "",
    variantName: "",
    sku: "",
    brand: "Vylux",
    modelNumber: "",
    categoryId: "",
    purchasePrice: "",
    wholesalePrice: "",
    retailPrice: "",
    mrp: ""
};

const imageTypes = {
    mainImage: "main",
    subImage1: "sub1",
    subImage2: "sub2"
};

const emptySpecification = {
    specKey: "",
    specValue: ""
};

// GENERATE SKU FROM PRODUCT NAME + VARIANT
const generateSku = (productName, variantName) => {

    return `${productName}-${variantName}`
        .toLowerCase()
        .trim()
        .replace(/[^a-z0-9]+/g, "-")
        .replace(/^-|-$/g, "");
};

function ProductForm() {

    const navigate = useNavigate();
    const { id } = useParams();

    const isEdit = Boolean(id);

    const [form, setForm] = useState(initialForm);
    const [categories, setCategories] = useState([]);

    const [specifications, setSpecifications] = useState([]);

    const [mainImage, setMainImage] = useState(null);
    const [subImage1, setSubImage1] = useState(null);
    const [subImage2, setSubImage2] = useState(null);

    const [previews, setPreviews] = useState({
        mainImage: "",
        subImage1: "",
        subImage2: ""
    });

    const [removedImages, setRemovedImages] = useState([]);

    const [loading, setLoading] = useState(false);
    const [fetching, setFetching] = useState(isEdit);
    const [error, setError] = useState("");

    // LOAD CATEGORIES AND PRODUCT
    useEffect(() => {

        let mounted = true;

        const loadData = async () => {

            try {

                const categoryResponse =
                    await categoryService.getAllCategories();

                const categoryData = categoryResponse.data;

                if (!mounted) return;

                setCategories(
                    Array.isArray(categoryData)
                        ? categoryData
                        : categoryData?.content || []
                );

                if (isEdit) {

                    const response =
                        await productService.getProductById(id);

                    if (!mounted) return;

                    const product = response.data;

                    setForm({
                        productName: product.productName || "",
                        variantName: product.variantName || "",
                        sku: product.sku || "",
                        brand: product.brand || "",
                        modelNumber: product.modelNumber || "",
                        categoryId: product.categoryId || "",
                        purchasePrice: product.purchasePrice ?? "",
                        wholesalePrice: product.wholesalePrice ?? "",
                        retailPrice: product.retailPrice ?? "",
                        mrp: product.mrp ?? ""
                    });

                    setPreviews({
                        mainImage: product.mainImageUrl || "",
                        subImage1: product.subImage1Url || "",
                        subImage2: product.subImage2Url || ""
                    });

                    setSpecifications(
                        Array.isArray(product.specifications)
                            ? product.specifications.map(spec => ({
                                id: spec.id,
                                specKey: spec.specKey || "",
                                specValue: spec.specValue || ""
                            }))
                            : []
                    );
                }

            } catch (err) {

                console.error("Product loading failed:", err);

                if (mounted) {
                    setError(
                        err.response?.data?.message ||
                        "Unable to load product information."
                    );
                }

            } finally {

                if (mounted) {
                    setFetching(false);
                }
            }
        };

        loadData();

        return () => {
            mounted = false;
        };

    }, [id, isEdit]);

    // INPUT CHANGE + AUTOMATIC SKU
    const handleChange = (e) => {

        const { name, value } = e.target;

        setForm(prev => {

            const updated = {
                ...prev,
                [name]: value
            };

            // Generate SKU only when creating a new product
            if (!isEdit &&
                (name === "productName" || name === "variantName")) {

                updated.sku = generateSku(
                    updated.productName,
                    updated.variantName
                );
            }

            return updated;
        });

        setError("");
    };

    // ADD SPECIFICATION
    const handleAddSpecification = () => {

        setSpecifications(prev => [
            ...prev,
            { ...emptySpecification }
        ]);

        setError("");
    };

    // UPDATE SPECIFICATION
    const handleSpecificationChange = (index, field, value) => {

        setSpecifications(prev =>
            prev.map((spec, i) =>
                i === index
                    ? { ...spec, [field]: value }
                    : spec
            )
        );

        setError("");
    };

    // REMOVE SPECIFICATION
    const handleRemoveSpecification = (index) => {

        setSpecifications(prev =>
            prev.filter((_, i) => i !== index)
        );

        setError("");
    };

    // IMAGE CHANGE
    const handleImageChange = (e, imageType) => {

        const file = e.target.files?.[0];

        if (!file) return;

        if (!file.type.startsWith("image/")) {

            setError("Please select a valid image file.");
            e.target.value = "";
            return;
        }

        if (file.size > 5 * 1024 * 1024) {

            setError("Image size must be less than 5 MB.");
            e.target.value = "";
            return;
        }

        setError("");

        const previewUrl = URL.createObjectURL(file);

        setPreviews(prev => {

            if (prev[imageType]?.startsWith("blob:")) {
                URL.revokeObjectURL(prev[imageType]);
            }

            return {
                ...prev,
                [imageType]: previewUrl
            };
        });

        if (imageType === "mainImage") {
            setMainImage(file);
        }

        if (imageType === "subImage1") {
            setSubImage1(file);
        }

        if (imageType === "subImage2") {
            setSubImage2(file);
        }

        setRemovedImages(prev =>
            prev.filter(item => item !== imageType)
        );
    };

    // REMOVE IMAGE
    const handleRemoveImage = (imageType) => {

        setPreviews(prev => {

            if (prev[imageType]?.startsWith("blob:")) {
                URL.revokeObjectURL(prev[imageType]);
            }

            return {
                ...prev,
                [imageType]: ""
            };
        });

        if (imageType === "mainImage") {
            setMainImage(null);
        }

        if (imageType === "subImage1") {
            setSubImage1(null);
        }

        if (imageType === "subImage2") {
            setSubImage2(null);
        }

        if (isEdit) {

            setRemovedImages(prev =>
                prev.includes(imageType)
                    ? prev
                    : [...prev, imageType]
            );
        }
    };

    // CLEANUP PREVIEW URLS
    useEffect(() => {

        return () => {

            Object.values(previews).forEach(url => {

                if (url?.startsWith("blob:")) {
                    URL.revokeObjectURL(url);
                }
            });
        };

    }, [previews]);

    // PRICE CALCULATION
    const mrpValue = Number(form.mrp || 0);
    const retailValue = Number(form.retailPrice || 0);

    const discountAmount = Math.max(0, mrpValue - retailValue);

    const discountPercentage =
        mrpValue > 0
            ? (discountAmount / mrpValue) * 100
            : 0;

    // VALIDATION
    const validateForm = () => {

        if (!form.productName.trim()) {
            return "Product name is required.";
        }

        if (!form.variantName.trim()) {
            return "Variant name is required.";
        }

        if (!form.sku.trim()) {
            return "SKU could not be generated. Check product and variant names.";
        }

        if (!form.brand.trim()) {
            return "Brand is required.";
        }

        if (!form.categoryId) {
            return "Please select a category.";
        }

        const prices = [
            form.purchasePrice,
            form.wholesalePrice,
            form.retailPrice,
            form.mrp
        ];

        if (prices.some(price =>
            price === "" ||
            !Number.isFinite(Number(price)) ||
            Number(price) < 0
        )) {
            return "Please enter valid non-negative prices.";
        }

        if (Number(form.wholesalePrice) < Number(form.purchasePrice)) {
            return "Wholesale price cannot be less than purchase price.";
        }

        if (retailValue < Number(form.wholesalePrice)) {
            return "Retail price cannot be less than wholesale price.";
        }

        if (retailValue > mrpValue) {
            return "Retail price cannot be greater than MRP.";
        }

        // SPECIFICATION VALIDATION
        const usedKeys = new Set();

        for (const spec of specifications) {

            if (!spec.specKey.trim() || !spec.specValue.trim()) {
                return "Please enter both specification name and value, or remove the empty row.";
            }

            if (spec.specKey.trim().length > 150) {
                return "Specification name cannot exceed 150 characters.";
            }

            if (spec.specValue.trim().length > 500) {
                return "Specification value cannot exceed 500 characters.";
            }

            const normalizedKey = spec.specKey.trim().toLowerCase();

            if (usedKeys.has(normalizedKey)) {
                return `Duplicate specification name: ${spec.specKey}`;
            }

            usedKeys.add(normalizedKey);
        }

        return "";
    };

    // SUBMIT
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

            const formData = new FormData();

            // PRODUCT DETAILS
            Object.entries(form).forEach(([key, value]) => {
                formData.append(key, value);
            });

            // SPECIFICATIONS
            specifications.forEach((spec, index) => {

                formData.append(
                    `specifications[${index}].specKey`,
                    spec.specKey.trim()
                );

                formData.append(
                    `specifications[${index}].specValue`,
                    spec.specValue.trim()
                );
            });

            // IMAGES
            if (mainImage) {
                formData.append("mainImage", mainImage);
            }

            if (subImage1) {
                formData.append("subImage1", subImage1);
            }

            if (subImage2) {
                formData.append("subImage2", subImage2);
            }

            if (isEdit) {

                await productService.updateProduct(id, formData);

                // DELETE REMOVED IMAGES
                for (const image of removedImages) {

                    await productService.deleteProductImage(
                        id,
                        imageTypes[image]
                    );
                }

            } else {

                await productService.createProduct(formData);
            }

            navigate("/products");

        } catch (err) {

            console.error("Product saving failed:", err);

            setError(
                err.response?.data?.message ||
                "Unable to save product. Please try again."
            );

        } finally {

            setLoading(false);
        }
    };

    // FORMAT PRICE
    const formatPrice = (value) => {

        return Number(value || 0).toLocaleString("en-IN", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    };

    // LOADING SCREEN
    if (fetching) {

        return (
            <div className={styles.loadingContainer}>
                <div className={styles.loadingSpinner}></div>
                <p>Loading product details...</p>
            </div>
        );
    }

    return (

        <div className={styles.container}>

            {/* HEADER */}

            <div className={styles.header}>

                <div>
                    <div className={styles.breadcrumb}>
                        Inventory <span>/</span> Products <span>/</span>
                        <strong>{isEdit ? "Edit" : "Add New"}</strong>
                    </div>

                    <h1>
                        {isEdit ? "Edit Product" : "Add New Product"}
                    </h1>

                    <p>
                        {isEdit
                            ? "Update your product information and pricing."
                            : "Create a product and add it to your inventory."}
                    </p>
                </div>

                <button
                    type="button"
                    className={styles.backButton}
                    onClick={() => navigate("/products")}
                >
                    ← Back to Products
                </button>

            </div>

            {/* ERROR */}

            {error && (

                <div className={styles.error}>
                    <span>!</span>
                    <p>{error}</p>

                    <button
                        type="button"
                        onClick={() => setError("")}
                    >
                        ×
                    </button>
                </div>
            )}

            <form onSubmit={handleSubmit}>

                {/* BASIC INFORMATION */}

                <section className={styles.section}>

                    <div className={styles.sectionHeader}>

                        <div className={styles.sectionIcon}>
                            01
                        </div>

                        <div>
                            <h2>Basic Information</h2>
                            <p>Enter product identification details.</p>
                        </div>

                    </div>

                    <div className={styles.formGrid}>

                        <div className={styles.field}>
                            <label>Product Name <span>*</span></label>

                            <input
                                name="productName"
                                value={form.productName}
                                onChange={handleChange}
                                maxLength={200}
                                placeholder="Enter product name"
                                required
                            />
                        </div>

                        <div className={styles.field}>
                            <label>Variant Name <span>*</span></label>

                            <input
                                name="variantName"
                                value={form.variantName}
                                onChange={handleChange}
                                maxLength={150}
                                placeholder="Example: 10W Warm White"
                                required
                            />
                        </div>

                        <div className={styles.field}>
                            <label>SKU <span>*</span></label>

                            <input
                                name="sku"
                                value={form.sku}
                                readOnly
                                placeholder="Automatically generated"
                            />

                            <small>
                                Automatically generated from product name and variant.
                            </small>
                        </div>

                        <div className={styles.field}>
                            <label>Brand <span>*</span></label>

                            <input
                                name="brand"
                                value={form.brand}
                                onChange={handleChange}
                                maxLength={100}
                                placeholder="Enter brand"
                                required
                            />
                        </div>

                        <div className={styles.field}>
                            <label>Model Number</label>

                            <input
                                name="modelNumber"
                                value={form.modelNumber}
                                onChange={handleChange}
                                maxLength={100}
                                placeholder="Enter manufacturer's model number"
                            />

                            <small>
                                Optional. Enter the manufacturer's model number.
                            </small>
                        </div>

                        <div className={styles.field}>
                            <label>Category <span>*</span></label>

                            <select
                                name="categoryId"
                                value={form.categoryId}
                                onChange={handleChange}
                                required
                            >
                                <option value="">Select Category</option>

                                {categories.map(category => (

                                    <option
                                        key={category.id}
                                        value={category.id}
                                    >
                                        {category.categoryName}
                                    </option>
                                ))}

                            </select>
                        </div>

                    </div>

                </section>

                {/* PRICING */}

                <section className={styles.section}>

                    <div className={styles.sectionHeader}>

                        <div className={styles.sectionIcon}>02</div>

                        <div>
                            <h2>Product Pricing</h2>
                            <p>Set purchase, wholesale and retail prices.</p>
                        </div>

                    </div>

                    <div className={styles.formGrid}>

                        <div className={styles.field}>
                            <label>Purchase Price (₹) <span>*</span></label>
                            <input
                                type="number"
                                name="purchasePrice"
                                value={form.purchasePrice}
                                onChange={handleChange}
                                min="0"
                                step="0.01"
                                placeholder="0.00"
                                required
                            />
                        </div>

                        <div className={styles.field}>
                            <label>Wholesale Price (₹) <span>*</span></label>
                            <input
                                type="number"
                                name="wholesalePrice"
                                value={form.wholesalePrice}
                                onChange={handleChange}
                                min="0"
                                step="0.01"
                                placeholder="0.00"
                                required
                            />
                        </div>

                        <div className={styles.field}>
                            <label>Retail Price (₹) <span>*</span></label>
                            <input
                                type="number"
                                name="retailPrice"
                                value={form.retailPrice}
                                onChange={handleChange}
                                min="0"
                                step="0.01"
                                placeholder="0.00"
                                required
                            />
                        </div>

                        <div className={styles.field}>
                            <label>MRP (₹) <span>*</span></label>
                            <input
                                type="number"
                                name="mrp"
                                value={form.mrp}
                                onChange={handleChange}
                                min="0"
                                step="0.01"
                                placeholder="0.00"
                                required
                            />
                        </div>

                    </div>

                    <div className={styles.discountCard}>

                        <div className={styles.discountInfo}>
                            <span>Discount Amount</span>
                            <strong>₹ {formatPrice(discountAmount)}</strong>
                        </div>

                        <div className={styles.discountDivider}></div>

                        <div className={styles.discountInfo}>
                            <span>Discount Percentage</span>
                            <strong>{discountPercentage.toFixed(2)}%</strong>
                        </div>

                    </div>

                </section>

                {/* PRODUCT SPECIFICATIONS */}

                <section className={styles.section}>

                    <div className={styles.sectionHeader}>

                        <div className={styles.sectionIcon}>03</div>

                        <div>
                            <h2>Product Specifications</h2>
                            <p>Add product-specific details as key-value pairs.</p>
                        </div>

                    </div>

                    <div className={styles.specificationHeader}>

                        <div>
                            <strong>Specifications</strong>
                            <small>
                                Example: Wattage → 12W, Voltage → 220V
                            </small>
                        </div>

                        <button
                            type="button"
                            className={styles.addSpecificationButton}
                            onClick={handleAddSpecification}
                        >
                            + Add Specification
                        </button>

                    </div>

                    {specifications.length === 0 ? (

                        <div className={styles.emptySpecifications}>
                            <span>≡</span>
                            <strong>No specifications added</strong>
                            <p>
                                Add details such as wattage, voltage,
                                colour, material or size.
                            </p>
                            <button
                                type="button"
                                onClick={handleAddSpecification}
                            >
                                + Add First Specification
                            </button>
                        </div>

                    ) : (

                        <div className={styles.specificationList}>

                            {specifications.map((spec, index) => (

                                <div
                                    className={styles.specificationRow}
                                    key={index}
                                >

                                    <div className={styles.specificationNumber}>
                                        {String(index + 1).padStart(2, "0")}
                                    </div>

                                    <div className={styles.specificationField}>
                                        <label>Specification Name</label>
                                        <input
                                            type="text"
                                            value={spec.specKey}
                                            onChange={(e) =>
                                                handleSpecificationChange(
                                                    index,
                                                    "specKey",
                                                    e.target.value
                                                )
                                            }
                                            maxLength={150}
                                            placeholder="Example: Wattage"
                                        />
                                    </div>

                                    <div className={styles.specificationField}>
                                        <label>Specification Value</label>
                                        <input
                                            type="text"
                                            value={spec.specValue}
                                            onChange={(e) =>
                                                handleSpecificationChange(
                                                    index,
                                                    "specValue",
                                                    e.target.value
                                                )
                                            }
                                            maxLength={500}
                                            placeholder="Example: 12W"
                                        />
                                    </div>

                                    <button
                                        type="button"
                                        className={styles.removeSpecificationButton}
                                        onClick={() =>
                                            handleRemoveSpecification(index)
                                        }
                                        title="Remove specification"
                                    >
                                        ×
                                    </button>

                                </div>

                            ))}

                        </div>

                    )}

                    <div className={styles.specificationNote}>
                        <span>ⓘ</span>
                        Specifications are optional. You can add different
                        specifications for every product.
                    </div>

                </section>

                {/* PRODUCT IMAGES */}

                <section className={styles.section}>

                    <div className={styles.sectionHeader}>

                        <div className={styles.sectionIcon}>04</div>

                        <div>
                            <h2>Product Images</h2>
                            <p>Upload a main image and two additional images.</p>
                        </div>

                    </div>

                    <div className={styles.imageGrid}>

                        {[
                            {
                                key: "mainImage",
                                label: "Main Product Image",
                                file: mainImage
                            },
                            {
                                key: "subImage1",
                                label: "Additional Image 1",
                                file: subImage1
                            },
                            {
                                key: "subImage2",
                                label: "Additional Image 2",
                                file: subImage2
                            }
                        ].map(item => (

                            <div
                                className={styles.imageCard}
                                key={item.key}
                            >

                                <div className={styles.imageCardHeader}>
                                    <label>{item.label}</label>

                                    {item.key === "mainImage" && (
                                        <span className={styles.mainBadge}>
                                            Main
                                        </span>
                                    )}
                                </div>

                                <div className={styles.imagePreview}>

                                    {previews[item.key] ? (

                                        <img
                                            src={previews[item.key]}
                                            alt={item.label}
                                        />

                                    ) : (

                                        <div className={styles.imagePlaceholder}>
                                            <span>＋</span>
                                            <small>Preview will appear here</small>
                                        </div>

                                    )}

                                </div>

                                <input
                                    type="file"
                                    accept="image/jpeg,image/png,image/webp"
                                    id={item.key}
                                    onChange={(e) =>
                                        handleImageChange(e, item.key)
                                    }
                                />

                                <label
                                    htmlFor={item.key}
                                    className={styles.uploadButton}
                                >
                                    {previews[item.key]
                                        ? "Change Image"
                                        : "＋ Choose Image"}
                                </label>

                                {previews[item.key] && (

                                    <button
                                        type="button"
                                        className={styles.removeButton}
                                        onClick={() =>
                                            handleRemoveImage(item.key)
                                        }
                                    >
                                        Remove Image
                                    </button>
                                )}

                                {item.file && (
                                    <small className={styles.fileName}>
                                        {item.file.name}
                                    </small>
                                )}

                            </div>
                        ))}

                    </div>

                    <div className={styles.imageNote}>
                        <span>ⓘ</span>
                        JPG, PNG and WEBP formats supported. Maximum 5 MB per image.
                    </div>

                </section>

                {/* FORM ACTIONS */}

                <div className={styles.footer}>

                    <button
                        type="button"
                        className={styles.cancelButton}
                        onClick={() => navigate("/products")}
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
                            ? "Saving Product..."
                            : isEdit
                                ? "Update Product →"
                                : "Save Product →"
                        }
                    </button>

                </div>

            </form>

        </div>
    );
}

export default ProductForm;
