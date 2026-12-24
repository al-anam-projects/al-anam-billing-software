
import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import productService from "../../services/productService";
import categoryService from "../../services/categoryService";

import styles from "./Product.module.css";

function Product() {

    const navigate = useNavigate();

    const [products, setProducts] = useState([]);
    const [categories, setCategories] = useState([]);

    const [search, setSearch] = useState("");
    const [categoryId, setCategoryId] = useState("");
    const [status, setStatus] = useState("ALL");

    const [page, setPage] = useState(0);
    const [size] = useState(12);

    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);

    const [loading, setLoading] = useState(true);
    const [loadingCategories, setLoadingCategories] = useState(true);
    const [error, setError] = useState("");

    const [updatingId, setUpdatingId] = useState(null);

    // PRODUCT DETAILS
    const [selectedProduct, setSelectedProduct] = useState(null);
    const [detailsLoading, setDetailsLoading] = useState(false);
    const [detailsError, setDetailsError] = useState("");
    const [activeImage, setActiveImage] = useState("");

    // LOAD CATEGORIES
    useEffect(() => {

        const fetchCategories = async () => {

            try {

                const response = await categoryService.getAllCategories();
                const data = response.data;

                setCategories(
                    Array.isArray(data) ? data : data?.content || []
                );

            } catch (err) {

                console.error("Category loading failed:", err);

            } finally {

                setLoadingCategories(false);

            }

        };

        fetchCategories();

    }, []);

    // LOAD PRODUCTS
    const fetchProducts = useCallback(async () => {

        try {

            setLoading(true);
            setError("");

            let response;

            // SEARCH PRODUCTS
            if (search.trim()) {

                response = await productService.searchProducts(
                    search.trim(),
                    page,
                    size,
                    status
                );

            }

            // CATEGORY FILTER
            else if (categoryId) {

                response = await productService.getProductsByCategory(
                    categoryId,
                    page,
                    size,
                    status
                );

            }

            // ALL PRODUCTS
            else {

                response = await productService.getAllProducts(
                    page,
                    size,
                    status
                );

            }

            const data = response.data;

            setProducts(data.content || []);
            setTotalPages(data.totalPages || 0);
            setTotalElements(data.totalElements || 0);

        } catch (err) {

            console.error("Product loading failed:", err);

            setProducts([]);
            setTotalPages(0);
            setTotalElements(0);

            setError(
                err.response?.data?.message ||
                "Unable to load products. Please try again."
            );

        } finally {

            setLoading(false);

        }

    }, [search, categoryId, status, page, size]);

    useEffect(() => {

        fetchProducts();

    }, [fetchProducts]);

    // SEARCH
    const handleSearch = (value) => {
        setSearch(value);
        setPage(0);
    };

    // CATEGORY FILTER
    const handleCategoryChange = (value) => {
        setCategoryId(value);
        setPage(0);
    };

    // STATUS FILTER
    const handleStatusChange = (value) => {
        setStatus(value);
        setPage(0);
    };

    // CLEAR FILTERS
    const handleClearFilters = () => {
        setSearch("");
        setCategoryId("");
        setStatus("ALL");
        setPage(0);
    };

    // OPEN PRODUCT DETAILS
    const handleViewDetails = async (id) => {

        try {

            setSelectedProduct(null);
            setDetailsError("");
            setDetailsLoading(true);
            setActiveImage("");

            const response = await productService.getProductById(id);
            const product = response.data;

            setSelectedProduct(product);
            setActiveImage(product.mainImageUrl || "");

        } catch (err) {

            console.error("Product details loading failed:", err);

            setDetailsError(
                err.response?.data?.message ||
                "Unable to load product details."
            );

        } finally {

            setDetailsLoading(false);

        }

    };

    // CLOSE DETAILS
    const handleCloseDetails = () => {
        setSelectedProduct(null);
        setDetailsError("");
        setActiveImage("");
    };

    // STATUS TOGGLE
    const handleToggleStatus = async (id) => {

        try {

            setUpdatingId(id);

            await productService.toggleProductStatus(id);

            await fetchProducts();

            if (selectedProduct?.id === id) {

                setSelectedProduct(prev => ({
                    ...prev,
                    status: !prev.status
                }));

            }

        } catch (err) {

            console.error("Status update failed:", err);

            alert(
                err.response?.data?.message ||
                "Unable to update product status."
            );

        } finally {

            setUpdatingId(null);

        }

    };

    // FORMAT PRICE
    const formatPrice = (price) => {

        return new Intl.NumberFormat("en-IN", {
            style: "currency",
            currency: "INR",
            maximumFractionDigits: 2
        }).format(Number(price) || 0);

    };

    // PRODUCT IMAGES
    const getProductImages = (product) => {

        if (!product) return [];

        return [
            product.mainImageUrl,
            product.subImage1Url,
            product.subImage2Url
        ].filter(Boolean);

    };

    // PAGINATION
    const handlePrevious = () => {
        if (page > 0) setPage(prev => prev - 1);
    };

    const handleNext = () => {
        if (page < totalPages - 1) setPage(prev => prev + 1);
    };

    return (

        <div className={styles.container}>

            {/* HEADER */}

            <div className={styles.header}>

                <div className={styles.headerContent}>
                    <h1>Products</h1>
                    <p>Explore and manage your product inventory.</p>
                </div>

                <button
                    className={styles.addButton}
                    onClick={() => navigate("/products/add")}
                >
                    <span>+</span>
                    Add Product
                </button>

            </div>

            {/* SUMMARY */}

            <div className={styles.summary}>

                <div className={styles.summaryCard}>
                    <span>Total Products</span>
                    <strong>{totalElements}</strong>
                </div>

                <div className={styles.summaryCard}>
                    <span>Current Page</span>
                    <strong>
                        {totalPages === 0 ? 0 : page + 1} / {totalPages}
                    </strong>
                </div>

                <div className={styles.summaryCard}>
                    <span>Products Per Page</span>
                    <strong>{size}</strong>
                </div>

            </div>

            {/* SEARCH AND FILTER */}

            <div className={styles.filterSection}>

                {/* SEARCH */}

                <div className={styles.searchBox}>

                    <span className={styles.searchIcon}>⌕</span>

                    <input
                        type="text"
                        placeholder="Search product name, SKU or brand..."
                        value={search}
                        onChange={(e) => handleSearch(e.target.value)}
                    />

                    {search && (
                        <button
                            type="button"
                            onClick={() => handleSearch("")}
                            className={styles.clearButton}
                            title="Clear search"
                        >
                            ×
                        </button>
                    )}

                </div>

                {/* CATEGORY FILTER */}

                <div className={styles.categoryFilter}>

                    <select
                        value={categoryId}
                        onChange={(e) => handleCategoryChange(e.target.value)}
                        disabled={loadingCategories}
                    >
                        <option value="">
                            {loadingCategories
                                ? "Loading categories..."
                                : "All Categories"}
                        </option>

                        {categories.map(category => (

                            <option key={category.id} value={category.id}>
                                {category.categoryName}
                            </option>

                        ))}

                    </select>

                </div>

                {/* STATUS FILTER */}

                <div className={styles.statusFilter}>

                    <select
                        value={status}
                        onChange={(e) => handleStatusChange(e.target.value)}
                    >
                        <option value="ALL">All Status</option>
                        <option value="ACTIVE">Active Products</option>
                        <option value="DISABLED">Disabled Products</option>
                    </select>

                </div>

                {/* CLEAR FILTERS */}

                {(search || categoryId || status !== "ALL") && (

                    <button
                        type="button"
                        className={styles.resetButton}
                        onClick={handleClearFilters}
                    >
                        Clear Filters
                    </button>

                )}

            </div>

            {/* PRODUCT GALLERY */}

            <div className={styles.galleryContainer}>

                <div className={styles.galleryHeader}>

                    <div>
                        <h3>Product Catalogue</h3>
                        <p>Click any product to view its complete details.</p>
                    </div>

                    <span className={styles.productCount}>
                        {totalElements} products found
                    </span>

                </div>

                {loading ? (

                    <div className={styles.loading}>
                        <div className={styles.spinner}></div>
                        <p>Loading products...</p>
                    </div>

                ) : error ? (

                    <div className={styles.error}>
                        <p>{error}</p>
                        <button onClick={fetchProducts}>
                            Try Again
                        </button>
                    </div>

                ) : products.length === 0 ? (

                    <div className={styles.emptyState}>
                        <div className={styles.emptyIcon}>📦</div>
                        <h3>No Products Found</h3>
                        <p>Try changing your search or category filter.</p>
                        <button onClick={handleClearFilters}>
                            Clear Filters
                        </button>
                    </div>

                ) : (

                    <div className={styles.productGrid}>

                        {products.map(product => (

                            <article
                                key={product.id}
                                className={styles.productCard}
                                role="button"
                                tabIndex={0}
                                onClick={() => handleViewDetails(product.id)}
                                onKeyDown={(e) => {

                                    if (e.key === "Enter" || e.key === " ") {
                                        e.preventDefault();
                                        handleViewDetails(product.id);
                                    }

                                }}
                            >

                                {/* IMAGE */}

                                <div className={styles.cardImage}>

                                    {product.mainImageUrl ? (

                                        <img
                                            src={product.mainImageUrl}
                                            alt={product.productName}
                                            loading="lazy"
                                        />

                                    ) : (

                                        <div className={styles.imagePlaceholder}>
                                            📦
                                            <span>No Image</span>
                                        </div>

                                    )}

                                    <span
                                        className={
                                            product.status
                                                ? styles.activeBadge
                                                : styles.inactiveBadge
                                        }
                                    >
                                        {product.status ? "Active" : "Inactive"}
                                    </span>

                                </div>

                                {/* PRODUCT INFORMATION */}

                                <div className={styles.cardBody}>

                                    <span className={styles.cardCategory}>
                                        {product.categoryName || "Uncategorized"}
                                    </span>

                                    <h3>{product.productName}</h3>

                                    <p className={styles.cardVariant}>
                                        {product.variantName || "Standard Product"}
                                    </p>

                                    <div className={styles.cardSku}>
                                        SKU: {product.sku || "-"}
                                    </div>

                                    <div className={styles.cardFooter}>

                                        <div className={styles.cardPrice}>
                                            <small>Retail Price</small>
                                            <strong>
                                                {formatPrice(product.retailPrice)}
                                            </strong>
                                        </div>

                                        <span className={styles.viewDetails}>
                                            View Details →
                                        </span>

                                    </div>

                                    {/* CARD ACTIONS */}

                                    <div className={styles.cardActions}>

                                        <button
                                            className={styles.editButton}
                                            onClick={(e) => {
                                                e.stopPropagation();
                                                navigate(`/products/edit/${product.id}`);
                                            }}
                                        >
                                            Edit Product
                                        </button>

                                        <button
                                            className={
                                                product.status
                                                    ? styles.deactivateButton
                                                    : styles.activateButton
                                            }
                                            disabled={updatingId === product.id}
                                            onClick={(e) => {
                                                e.stopPropagation();
                                                handleToggleStatus(product.id);
                                            }}
                                        >
                                            {updatingId === product.id
                                                ? "Updating..."
                                                : product.status
                                                    ? "Disable"
                                                    : "Enable"}
                                        </button>

                                    </div>

                                </div>

                            </article>

                        ))}

                    </div>

                )}

                {/* PAGINATION */}

                {!loading && !error && totalPages > 0 && (

                    <div className={styles.pagination}>

                        <span className={styles.paginationInfo}>
                            Showing {page * size + 1} -{" "}
                            {Math.min((page + 1) * size, totalElements)}{" "}
                            of {totalElements}
                        </span>

                        <div className={styles.paginationButtons}>

                            <button
                                onClick={handlePrevious}
                                disabled={page === 0}
                            >
                                Previous
                            </button>

                            <span>
                                {page + 1} / {totalPages}
                            </span>

                            <button
                                onClick={handleNext}
                                disabled={page >= totalPages - 1}
                            >
                                Next
                            </button>

                        </div>

                    </div>

                )}

            </div>

            {/* PRODUCT DETAILS POPUP */}

            {(detailsLoading || detailsError || selectedProduct) && (

                <div
                    className={styles.modalOverlay}
                    onClick={handleCloseDetails}
                >

                    <div
                        className={styles.detailsModal}
                        onClick={(e) => e.stopPropagation()}
                    >

                        <div className={styles.modalHeader}>

                            <div>
                                <span>PRODUCT INFORMATION</span>
                                <h2>Product Details</h2>
                            </div>

                            <button
                                className={styles.closeModalButton}
                                onClick={handleCloseDetails}
                                aria-label="Close product details"
                            >
                                ×
                            </button>

                        </div>

                        {detailsLoading ? (

                            <div className={styles.detailsLoading}>
                                <div className={styles.spinner}></div>
                                <p>Loading product details...</p>
                            </div>

                        ) : detailsError ? (

                            <div className={styles.detailsError}>
                                <p>{detailsError}</p>
                                <button onClick={handleCloseDetails}>
                                    Close
                                </button>
                            </div>

                        ) : selectedProduct && (

                            <div className={styles.detailsContent}>

                                {/* IMAGE GALLERY */}

                                <div className={styles.detailsGallery}>

                                    <div className={styles.mainDetailImage}>

                                        {activeImage ? (

                                            <img
                                                src={activeImage}
                                                alt={selectedProduct.productName}
                                            />

                                        ) : (

                                            <div className={styles.imagePlaceholder}>
                                                📦
                                                <span>No Product Image</span>
                                            </div>

                                        )}

                                    </div>

                                    <div className={styles.thumbnailList}>

                                        {getProductImages(selectedProduct).map(
                                            (image, index) => (

                                                <button
                                                    key={image}
                                                    className={
                                                        activeImage === image
                                                            ? styles.activeThumbnail
                                                            : styles.thumbnail
                                                    }
                                                    onClick={() => setActiveImage(image)}
                                                >
                                                    <img
                                                        src={image}
                                                        alt={`Product image ${index + 1}`}
                                                    />
                                                </button>

                                            )
                                        )}

                                    </div>

                                </div>

                                {/* DETAILS */}

                                <div className={styles.detailsInformation}>

                                    <div className={styles.detailsTitleRow}>

                                        <div>
                                            <span className={styles.detailCategory}>
                                                {selectedProduct.categoryName || "Uncategorized"}
                                            </span>

                                            <h2>{selectedProduct.productName}</h2>

                                            <p>{selectedProduct.variantName}</p>
                                        </div>

                                        <span
                                            className={
                                                selectedProduct.status
                                                    ? styles.activeBadge
                                                    : styles.inactiveBadge
                                            }
                                        >
                                            {selectedProduct.status ? "Active" : "Inactive"}
                                        </span>

                                    </div>

                                    {/* BASIC INFORMATION */}

                                    <div className={styles.detailSection}>

                                        <h3>Basic Information</h3>

                                        <div className={styles.detailGrid}>

                                            <div className={styles.detailItem}>
                                                <span>SKU</span>
                                                <strong>
                                                    {selectedProduct.sku || "-"}
                                                </strong>
                                            </div>

                                            <div className={styles.detailItem}>
                                                <span>Brand</span>
                                                <strong>
                                                    {selectedProduct.brand || "-"}
                                                </strong>
                                            </div>

                                            <div className={styles.detailItem}>
                                                <span>Model Number</span>
                                                <strong>
                                                    {selectedProduct.modelNumber || "-"}
                                                </strong>
                                            </div>

                                            <div className={styles.detailItem}>
                                                <span>Category</span>
                                                <strong>
                                                    {selectedProduct.categoryName || "-"}
                                                </strong>
                                            </div>

                                        </div>

                                    </div>

                                    {/* PRICING */}

                                    <div className={styles.detailSection}>

                                        <h3>Pricing Information</h3>

                                        <div className={styles.priceGrid}>

                                            <div>
                                                <span>Purchase Price</span>
                                                <strong>
                                                    {formatPrice(selectedProduct.purchasePrice)}
                                                </strong>
                                            </div>

                                            <div>
                                                <span>Wholesale Price</span>
                                                <strong>
                                                    {formatPrice(selectedProduct.wholesalePrice)}
                                                </strong>
                                            </div>

                                            <div>
                                                <span>Retail Price</span>
                                                <strong>
                                                    {formatPrice(selectedProduct.retailPrice)}
                                                </strong>
                                            </div>

                                            <div>
                                                <span>MRP</span>
                                                <strong>
                                                    {formatPrice(selectedProduct.mrp)}
                                                </strong>
                                            </div>

                                        </div>

                                    </div>

                                    {/* SPECIFICATIONS */}

                                    <div className={styles.detailSection}>

                                        <div className={styles.specificationTitle}>
                                            <h3>Product Specifications</h3>

                                            <span>
                                                {selectedProduct.specifications?.length || 0} properties
                                            </span>
                                        </div>

                                        {selectedProduct.specifications?.length > 0 ? (

                                            <div className={styles.specificationGrid}>

                                                {selectedProduct.specifications.map(spec => (

                                                    <div
                                                        className={styles.specificationItem}
                                                        key={spec.id || spec.specKey}
                                                    >
                                                        <span>{spec.specKey}</span>
                                                        <strong>{spec.specValue}</strong>
                                                    </div>

                                                ))}

                                            </div>

                                        ) : (

                                            <p className={styles.noSpecifications}>
                                                No specifications added for this product.
                                            </p>

                                        )}

                                    </div>

                                    {/* ACTIONS */}

                                    <div className={styles.detailActions}>

                                        <button
                                            className={styles.detailEditButton}
                                            onClick={() => navigate(
                                                `/products/edit/${selectedProduct.id}`
                                            )}
                                        >
                                            Edit Product
                                        </button>

                                        <button
                                            className={styles.detailCloseButton}
                                            onClick={handleCloseDetails}
                                        >
                                            Close
                                        </button>

                                    </div>

                                </div>

                            </div>

                        )}

                    </div>

                </div>

            )}

        </div>

    );

}

export default Product;
