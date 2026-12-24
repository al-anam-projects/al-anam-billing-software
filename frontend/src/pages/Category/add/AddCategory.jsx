
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import categoryService from "../../../services/categoryService";

import styles from "./AddCategory.module.css";

function AddCategory() {

    const navigate = useNavigate();
    const { id } = useParams();

    const isEdit = Boolean(id);

    const [loading, setLoading] = useState(isEdit);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");

    const [formData, setFormData] = useState({
        categoryName: "",
        description: ""
    });

    const [image, setImage] = useState(null);
    const [preview, setPreview] = useState("");
    const [existingImage, setExistingImage] = useState("");

    useEffect(() => {
        if (isEdit) {
            fetchCategory();
        }
    }, [id]);

    // GET CATEGORY DETAILS
    const fetchCategory = async () => {

        try {
            setLoading(true);

            const response =
                await categoryService.getCategoryById(id);

            const category = response.data;

            setFormData({
                categoryName: category.categoryName || "",
                description: category.description || ""
            });

            setExistingImage(category.imageUrl || "");

        } catch (error) {
            console.error("Failed to load category:", error);
            setError("Unable to load category details.");
        } finally {
            setLoading(false);
        }
    };

    // HANDLE INPUT CHANGE
    const handleChange = (e) => {

        const { name, value } = e.target;

        setFormData((previous) => ({
            ...previous,
            [name]: value
        }));
    };

    // HANDLE IMAGE SELECTION
    const handleImageChange = (e) => {

        const file = e.target.files[0];

        if (!file) return;

        const allowedTypes = [
            "image/jpeg",
            "image/png",
            "image/webp"
        ];

        if (!allowedTypes.includes(file.type)) {
            setError("Only JPG, PNG and WEBP images are allowed.");
            e.target.value = "";
            return;
        }

        if (file.size > 5 * 1024 * 1024) {
            setError("Image size must not exceed 5 MB.");
            e.target.value = "";
            return;
        }

        setError("");
        setImage(file);

        setPreview(URL.createObjectURL(file));
    };

    // REMOVE SELECTED IMAGE
    const handleRemoveSelectedImage = () => {

        setImage(null);
        setPreview("");
    };

    // CANCEL
    const handleCancel = () => {

        if (saving) return;

        navigate("/categories");
    };

    // CREATE / UPDATE CATEGORY
    const handleSubmit = async (e) => {

        e.preventDefault();
        setError("");

        const categoryName = formData.categoryName.trim();

        if (!categoryName) {
            setError("Category name is required.");
            return;
        }

        if (categoryName.length > 150) {
            setError("Category name cannot exceed 150 characters.");
            return;
        }

        if (formData.description.length > 500) {
            setError("Description cannot exceed 500 characters.");
            return;
        }

        try {

            setSaving(true);

            const data = new FormData();

            // CATEGORY JSON DATA
            const categoryData = {
                categoryName: categoryName,
                description: formData.description.trim()
            };

            data.append(
                "category",
                new Blob(
                    [JSON.stringify(categoryData)],
                    { type: "application/json" }
                )
            );

            // OPTIONAL IMAGE
            if (image) {
                data.append("image", image);
            }

            // UPDATE
            if (isEdit) {

                await categoryService.updateCategory(id, data);

            } else {

                // CREATE
                await categoryService.createCategory(data);
            }

            navigate("/categories", {
                replace: true
            });

        } catch (error) {

            console.error("Category save failed:", error);
            console.error("Backend response:", error.response?.data);

            setError(
                error.response?.data?.message ||
                "Failed to save category."
            );

        } finally {
            setSaving(false);
        }
    };

    if (loading) {
        return (
            <div className={styles.loading}>
                Loading category...
            </div>
        );
    }

    return (

        <div className={styles.page}>

            {/* HEADER */}
            <div className={styles.header}>

                <div>
                    <h2>
                        {isEdit ? "Edit Category" : "Add Category"}
                    </h2>

                    <p>
                        {isEdit
                            ? "Update your category information."
                            : "Create a new category for your products."}
                    </p>
                </div>

                <button
                    type="button"
                    className={styles.backButton}
                    onClick={handleCancel}
                    disabled={saving}
                >
                    ← Back
                </button>

            </div>

            <form
                className={styles.form}
                onSubmit={handleSubmit}
            >

                {error && (
                    <div className={styles.error}>
                        {error}
                    </div>
                )}

                {/* BASIC INFORMATION */}
                <section className={styles.section}>

                    <div className={styles.sectionHeading}>
                        <div className={styles.sectionIcon}>▦</div>

                        <div>
                            <h3>Category Information</h3>
                            <p>Enter the basic category details.</p>
                        </div>
                    </div>

                    <div className={styles.field}>

                        <label>
                            Category Name <span>*</span>
                        </label>

                        <input
                            type="text"
                            name="categoryName"
                            value={formData.categoryName}
                            onChange={handleChange}
                            placeholder="Example: Electrical Items"
                            maxLength={150}
                            required
                        />

                    </div>

                    <div className={styles.field}>

                        <label>Description</label>

                        <textarea
                            name="description"
                            value={formData.description}
                            onChange={handleChange}
                            placeholder="Enter category description..."
                            maxLength={500}
                            rows={4}
                        />

                        <small>
                            {formData.description.length}/500 characters
                        </small>

                    </div>

                </section>

                {/* IMAGE UPLOAD */}
                <section className={styles.section}>

                    <div className={styles.sectionHeading}>
                        <div className={styles.sectionIcon}>▧</div>

                        <div>
                            <h3>Category Image</h3>
                            <p>Upload an image to represent this category.</p>
                        </div>
                    </div>

                    <div className={styles.uploadArea}>

                        {(preview || existingImage) ? (

                            <div className={styles.previewContainer}>

                                <img
                                    src={preview || existingImage}
                                    alt="Category preview"
                                />

                                {preview && (
                                    <button
                                        type="button"
                                        onClick={handleRemoveSelectedImage}
                                    >
                                        Remove Selected Image
                                    </button>
                                )}

                            </div>

                        ) : (

                            <div className={styles.uploadPlaceholder}>
                                <div className={styles.uploadIcon}>↑</div>
                                <h4>Upload Category Image</h4>
                                <p>JPG, PNG or WEBP · Maximum 5 MB</p>
                            </div>

                        )}

                        <input
                            type="file"
                            accept="image/jpeg,image/png,image/webp"
                            onChange={handleImageChange}
                        />

                    </div>

                    {isEdit && existingImage && !preview && (
                        <p className={styles.imageNote}>
                            Select a new image to replace the existing one.
                        </p>
                    )}

                </section>

                {/* ACTIONS */}
                <div className={styles.actions}>

                    <button
                        type="button"
                        className={styles.cancelButton}
                        onClick={handleCancel}
                        disabled={saving}
                    >
                        Cancel
                    </button>

                    <button
                        type="submit"
                        className={styles.saveButton}
                        disabled={saving}
                    >
                        {saving
                            ? "Saving..."
                            : isEdit
                                ? "Update Category"
                                : "Create Category"}
                    </button>

                </div>

            </form>

        </div>
    );
}

export default AddCategory;
