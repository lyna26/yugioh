import React from "react";
import useCurrentUser, { notifyCurrentUserUpdated } from "@/shared/useCurrentUser";
import ProfileImageUploader from "./ProfileImageUploader";
import "./Profile.css";

const ROLE_LABELS = {
    PLAYER: "Player",
};

const PROFILE_IMAGES = [
    { type: "avatar", label: "Avatar", field: "avatarUrl" },
    { type: "playmate", label: "Playmate", field: "playmateUrl" },
    { type: "sleeves", label: "Sleeves", field: "sleevesUrl" },
];

export default function Profile() {
    const { username: currentUsername, email, role, avatarUrl, playmateUrl, sleevesUrl } =
        useCurrentUser();
    const username = currentUsername || "Player";
    const roleLabel = ROLE_LABELS[role] || role || "Player";
    const initial = username.trim().charAt(0).toUpperCase() || "?";

    const images = {
        avatarUrl: avatarUrl ?? "",
        playmateUrl: playmateUrl ?? "",
        sleevesUrl: sleevesUrl ?? "",
    };

    const handleUploaded = (updatedUser) => {
        if (!updatedUser) {
            return;
        }

        notifyCurrentUserUpdated(updatedUser);
    };

    return (
        <div className="profile-page">
            <section className="profile-card">
                <span className="profile-avatar" aria-hidden="true">
                    {images.avatarUrl ? (
                        <img
                            src={images.avatarUrl}
                            alt=""
                            className="profile-avatar-img"
                        />
                    ) : (
                        initial
                    )}
                </span>

                <h1 className="profile-name">{username}</h1>

                <p className="profile-role">
                    {roleLabel}
                </p>

                <dl className="profile-details">
                    {email && (
                        <>
                            <dt>Email</dt>
                            <dd>{email}</dd>
                        </>
                    )}

                    <dt>Username</dt>
                    <dd>{username}</dd>
                </dl>

                <div className="profile-images">
                    <h2 className="profile-images-title">Profile images</h2>

                    <div className="profile-images-grid">
                        {PROFILE_IMAGES.map((image) => (
                            <ProfileImageUploader
                                key={image.type}
                                type={image.type}
                                label={image.label}
                                imageUrl={images[image.field]}
                                onUploaded={handleUploaded}
                            />
                        ))}
                    </div>
                </div>
            </section>
        </div>
    );
}
