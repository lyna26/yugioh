import React, { useState } from "react";
import { uploadProfileImage } from "@/shared/api";

const ALLOWED_TYPES = ["image/png", "image/jpeg", "image/gif", "image/webp"];
const MAX_FILE_SIZE = 5 * 1024 * 1024;

export default function ProfileImageUploader({
    type,
    label,
    imageUrl,
    onUploaded,
}) {
    const [isUploading, setIsUploading] = useState(false);
    const [error, setError] = useState("");
    const inputId = `profile-image-${type}`;

    const handleFileChange = async (event) => {
        const file = event.target.files?.[0];
        event.target.value = "";

        if (!file) {
            return;
        }

        if (!ALLOWED_TYPES.includes(file.type)) {
            setError("PNG, JPEG, GIF or WebP only");
            return;
        }

        if (file.size > MAX_FILE_SIZE) {
            setError("Image must be 5 MB or smaller");
            return;
        }

        setIsUploading(true);
        setError("");

        try {
            const updatedUser = await uploadProfileImage(type, file);
            onUploaded(updatedUser);
        } catch (uploadError) {
            setError(uploadError.message || "Unable to upload image");
        } finally {
            setIsUploading(false);
        }
    };

    return (
        <div className={`profile-image-slot profile-image-slot--${type}`}>
            <div className="profile-image-preview">
                {imageUrl ? (
                    <img src={imageUrl} alt={label} />
                ) : (
                    <span className="profile-image-placeholder">{label}</span>
                )}
            </div>

            <div className="profile-image-meta">
                <span className="profile-image-label">{label}</span>

                <label
                    htmlFor={inputId}
                    className={`profile-upload-btn${
                        isUploading ? " is-disabled" : ""
                    }`}
                >
                    {isUploading
                        ? "Uploading..."
                        : imageUrl
                          ? "Change image"
                          : "Choose image"}
                </label>

                <input
                    id={inputId}
                    className="profile-file-input"
                    type="file"
                    accept={ALLOWED_TYPES.join(",")}
                    onChange={handleFileChange}
                    disabled={isUploading}
                />

                {error && <p className="profile-upload-error">{error}</p>}
            </div>
        </div>
    );
}
