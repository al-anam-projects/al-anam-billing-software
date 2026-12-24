
import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";

import categoryService from "../../services/categoryService";
import styles from "./Category.module.css";

function Category() {
    const navigate = useNavigate();

    const [categories, setCategories] = useState([]);
    const [search, setSearch] = useState("");
    const [filter, setFilter] = useState("ALL");

    const [page, setPage] = useState(0);
    const [pageSize] = useState(10);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [updatingId, setUpdatingId] = useState(null);
    const [imageDeletingId, setImageDeletingId] = useState(null);

    // FETCH CATEGORIES
    const fetchCategories = async (currentPage = page, keyword = search) => {
        try {
            setLoading(true);
            setError("");

            let response;

            if (keyword.trim()) {
                response = await categoryService.searchCategories(
                    keyword.trim(),
                    currentPage,
                    pageSize
                );
            } else {
                response = await categoryService.getAllCategoriesForAdmin(
                    currentPage,
                    pageSize
                );
            }

            const data = response.data;

            setCategories(data.content || []);
            setTotalPages(data.totalPages || 0);
            setTotalElements(data.totalElements || 0);
        } catch (error) {
            console.error("Failed to fetch categories:", error);

            setCategories([]);
            setTotalPages(0);
            setTotalElements(0);
            setError("Unable to load categories.");
        } finally {
            setLoading(false);
        }
    };

    // INITIAL LOAD AND PAGE / SEARCH CHANGES
    useEffect(() => {
        fetchCategories(page, search);
    }, [page, search]);

    // SEARCH
    const handleSearch = (value) => {
        setSearch(value);
        setPage(0);
        setFilter("ALL");
    };

    // ACTIVATE / DEACTIVATE
    const handleToggleStatus = async (category) => {
        if (updatingId !== null) return;

        const action = category.status ? "deactivate" : "activate";

        const confirmed = window.confirm(
            `Are you sure you want to ${action} "${category.categoryName}"?`
        );

        if (!confirmed) return;

        try {
            setUpdatingId(category.id);
            setError("");

            await categoryService.toggleCategoryStatus(category.id);
            await fetchCategories(page, search);
        } catch (error) {
            console.error("Status update failed:", error);
            setError("Unable to update category status.");
        } finally {
            setUpdatingId(null);
        }
    };

    // DELETE CATEGORY IMAGE
    const handleDeleteImage = async (category) => {
        const confirmed = window.confirm(
            `Remove image for "${category.categoryName}"?`
        );

        if (!confirmed) return;

        try {
            setImageDeletingId(category.id);
            setError("");

            await categoryService.deleteCategoryImage(category.id);
            await fetchCategories(page, search);
        } catch (error) {
            console.error("Image deletion failed:", error);
            setError("Unable to remove category image.");
        } finally {
            setImageDeletingId(null);
        }
    };

    // REFRESH
    const handleRefresh = () => {
        setSearch("");
        setFilter("ALL");
        setPage(0);
    };

    // PAGINATION
    const handlePreviousPage = () => {
        if (page > 0) {
            setPage((prev) => prev - 1);
        }
    };

    const handleNextPage = () => {
        if (page < totalPages - 1) {
            setPage((prev) => prev + 1);
        }
    };

    // SUMMARY COUNTS
    const totalCount = totalElements;

    const activeCount = categories.filter(
        (category) => category.status === true
    ).length;

    const inactiveCount = categories.filter(
        (category) => category.status === false
    ).length;

    // FILTER CURRENT PAGE
    const filteredCategories = useMemo(() => {
        if (filter === "ACTIVE") {
            return categories.filter(
                (category) => category.status === true
            );
        }

        if (filter === "INACTIVE") {
            return categories.filter(
                (category) => category.status === false
            );
        }

        return categories;
    }, [categories, filter]);

    // DISPLAY RANGE
    const startRecord = totalElements === 0
        ? 0
        : page * pageSize + 1;

    const endRecord = Math.min(
        (page + 1) * pageSize,
        totalElements
    );

    return (
        <div className={styles.page}>

            {/* HEADER */}
            <div className={styles.header}>
                <div className={styles.headerText}>
                    <div className={styles.eyebrow}>
                        INVENTORY MANAGEMENT
                    </div>

                    <h2>Categories</h2>

                    <p>
                        Organize and manage your product categories.
                    </p>
                </div>

                <button
                    className={styles.addButton}
                    onClick={() => navigate("/categories/add")}
                >
                    <span>＋</span>
                    Add Category
                </button>
            </div>

            {/* SUMMARY */}
            <div className={styles.stats}>
                <div className={styles.statCard}>
                    <div className={styles.statTop}>
                        <span className={styles.statIcon}>▦</span>
                        <span className={styles.statLabel}>
                            TOTAL CATEGORIES
                        </span>
                    </div>

                    <strong>{totalCount}</strong>
                    <small>All matching categories</small>
                </div>

                <div className={`${styles.statCard} ${styles.activeStat}`}>
                    <div className={styles.statTop}>
                        <span className={styles.statIcon}>✓</span>
                        <span className={styles.statLabel}>
                            ACTIVE ON THIS PAGE
                        </span>
                    </div>

                    <strong>{activeCount}</strong>
                    <small>Current page only</small>
                </div>

                <div className={`${styles.statCard} ${styles.inactiveStat}`}>
                    <div className={styles.statTop}>
                        <span className={styles.statIcon}>◷</span>
                        <span className={styles.statLabel}>
                            INACTIVE ON THIS PAGE
                        </span>
                    </div>

                    <strong>{inactiveCount}</strong>
                    <small>Current page only</small>
                </div>
            </div>

            {/* TOOLBAR */}
            <div className={styles.toolbar}>
                <div className={styles.searchBox}>
                    <span className={styles.searchIcon}>⌕</span>

                    <input
                        type="text"
                        placeholder="Search category name..."
                        value={search}
                        onChange={(e) => handleSearch(e.target.value)}
                    />

                    {search && (
                        <button
                            className={styles.clearButton}
                            onClick={() => handleSearch("")}
                            type="button"
                        >
                            ×
                        </button>
                    )}
                </div>

                <button
                    className={styles.refreshButton}
                    onClick={handleRefresh}
                    type="button"
                >
                    ↻ Refresh
                </button>
            </div>

            {/* FILTERS */}
            <div className={styles.filterSection}>
                <div className={styles.filterHeading}>
                    <h3>Category Overview</h3>
                    <span>Filter categories on this page</span>
                </div>

                <div className={styles.filterTabs}>
                    <button
                        className={`${styles.filterTab} ${
                            filter === "ALL" ? styles.selectedTab : ""
                        }`}
                        onClick={() => setFilter("ALL")}
                    >
                        All Categories
                        <span>{categories.length}</span>
                    </button>

                    <button
                        className={`${styles.filterTab} ${
                            filter === "ACTIVE" ? styles.selectedTab : ""
                        }`}
                        onClick={() => setFilter("ACTIVE")}
                    >
                        <i className={styles.activeDot}></i>
                        Active
                        <span>{activeCount}</span>
                    </button>

                    <button
                        className={`${styles.filterTab} ${
                            filter === "INACTIVE" ? styles.selectedTab : ""
                        }`}
                        onClick={() => setFilter("INACTIVE")}
                    >
                        <i className={styles.inactiveDot}></i>
                        Inactive
                        <span>{inactiveCount}</span>
                    </button>
                </div>
            </div>

            {/* ERROR */}
            {error && (
                <div className={styles.error}>
                    <span>!</span>
                    {error}
                </div>
            )}

            {/* CATEGORY LIST */}
            {loading ? (
                <div className={styles.message}>
                    <div className={styles.loader}></div>
                    Loading categories...
                </div>
            ) : filteredCategories.length === 0 ? (
                <div className={styles.emptyState}>
                    <div className={styles.emptyIcon}>▦</div>

                    <h3>
                        {search
                            ? "No Matching Categories"
                            : filter === "ACTIVE"
                                ? "No Active Categories"
                                : filter === "INACTIVE"
                                    ? "No Inactive Categories"
                                    : "No Categories Found"}
                    </h3>

                    <p>
                        {search
                            ? "Try another search keyword."
                            : filter === "INACTIVE"
                                ? "No inactive categories on this page."
                                : filter === "ACTIVE"
                                    ? "No active categories on this page."
                                    : "Create your first product category."}
                    </p>

                    {!search && filter === "ALL" && (
                        <button
                            className={styles.emptyAddButton}
                            onClick={() => navigate("/categories/add")}
                        >
                            ＋ Create Category
                        </button>
                    )}
                </div>
            ) : (
                <div className={styles.categoryGrid}>
                    {filteredCategories.map((category) => (
                        <div
                            key={category.id}
                            className={`${styles.categoryCard} ${
                                !category.status ? styles.inactiveCard : ""
                            }`}
                        >
                            {/* SQUARE IMAGE */}
                            <div className={styles.categoryImage}>
                                {category.imageUrl ? (
                                    <img
                                        src={category.imageUrl}
                                        alt={category.categoryName}
                                    />
                                ) : (
                                    <div className={styles.imagePlaceholder}>
                                        <span>▦</span>
                                        <small>No Image</small>
                                    </div>
                                )}

                                <span
                                    className={`${styles.statusBadge} ${
                                        category.status
                                            ? styles.activeBadge
                                            : styles.inactiveBadge
                                    }`}
                                >
                                    <i></i>
                                    {category.status ? "Active" : "Inactive"}
                                </span>
                            </div>

                            {/* DETAILS */}
                            <div className={styles.cardContent}>
                                <div className={styles.categoryTitle}>
                                    <h3 title={category.categoryName}>
                                        {category.categoryName}
                                    </h3>
                                    <span>#{category.id}</span>
                                </div>

                                <p
                                    className={styles.description}
                                    title={category.description || ""}
                                >
                                    {category.description ||
                                        "No description available."}
                                </p>

                                <div className={styles.slug}>
                                    <span>SLUG</span>
                                    <strong title={category.slug}>
                                        /{category.slug}
                                    </strong>
                                </div>

                                <div className={styles.cardActions}>
                                    <button
                                        className={styles.editButton}
                                        onClick={() =>
                                            navigate(
                                                `/categories/edit/${category.id}`
                                            )
                                        }
                                    >
                                        ✎ Edit
                                    </button>

                                    <button
                                        className={`${styles.statusButton} ${
                                            category.status
                                                ? styles.deactivateButton
                                                : styles.activateButton
                                        }`}
                                        onClick={() =>
                                            handleToggleStatus(category)
                                        }
                                        disabled={updatingId === category.id}
                                    >
                                        {updatingId === category.id
                                            ? "Updating..."
                                            : category.status
                                                ? "Deactivate"
                                                : "Activate"}
                                    </button>
                                </div>

                                {category.imageUrl && (
                                    <button
                                        className={styles.removeImageButton}
                                        onClick={() =>
                                            handleDeleteImage(category)
                                        }
                                        disabled={
                                            imageDeletingId === category.id
                                        }
                                    >
                                        {imageDeletingId === category.id
                                            ? "Removing image..."
                                            : "Remove Image"}
                                    </button>
                                )}
                            </div>
                        </div>
                    ))}
                </div>
            )}

            {/* PAGINATION */}
            {!loading && totalPages > 0 && (
                <div className={styles.pagination}>
                    <div className={styles.paginationInfo}>
                        Showing <strong>{startRecord}-{endRecord}</strong>
                        {" "}of <strong>{totalElements}</strong> categories
                    </div>

                    <div className={styles.paginationControls}>
                        <button
                            className={styles.pageButton}
                            onClick={handlePreviousPage}
                            disabled={page === 0}
                        >
                            ← Previous
                        </button>

                        <span className={styles.pageNumber}>
                            Page <strong>{page + 1}</strong> of{" "}
                            <strong>{totalPages}</strong>
                        </span>

                        <button
                            className={styles.pageButton}
                            onClick={handleNextPage}
                            disabled={page >= totalPages - 1}
                        >
                            Next →
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
}

export default Category;
