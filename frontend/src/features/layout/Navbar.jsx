import React, { useEffect, useRef, useState } from "react";
import { Link, NavLink, useNavigate } from "react-router-dom";
import useCurrentUser from "@/shared/useCurrentUser";
import "./Navbar.css";

function navLinkClass({ isActive }) {
    return `navbar-link${isActive ? " is-active" : ""}`;
}

export default function Navbar() {
    const navigate = useNavigate();

    const [menuOpen, setMenuOpen] = useState(false);
    const menuRef = useRef(null);

    const currentUser = useCurrentUser();
    const username = currentUser.username || "Player";
    const avatarUrl = currentUser.avatarUrl || "";
    const initial = username.trim().charAt(0).toUpperCase() || "?";

    useEffect(() => {
        if (!menuOpen) {
            return;
        }

        const handlePointerDown = (event) => {
            if (menuRef.current && !menuRef.current.contains(event.target)) {
                setMenuOpen(false);
            }
        };

        const handleKeyDown = (event) => {
            if (event.key === "Escape") {
                setMenuOpen(false);
            }
        };

        document.addEventListener("mousedown", handlePointerDown);
        document.addEventListener("keydown", handleKeyDown);

        return () => {
            document.removeEventListener("mousedown", handlePointerDown);
            document.removeEventListener("keydown", handleKeyDown);
        };
    }, [menuOpen]);

    const handleLogout = async () => {
        setMenuOpen(false);

        try {
            await fetch("/api/auth/logout", {
                method: "POST",
                credentials: "include",
            });
        } catch {
            // The local session is cleared even if the server call fails.
        }

        localStorage.removeItem("accessToken");
        localStorage.removeItem("role");
        localStorage.removeItem("username");
        localStorage.removeItem("email");
        localStorage.removeItem("avatarUrl");
        localStorage.removeItem("playmateUrl");
        localStorage.removeItem("sleevesUrl");

        navigate("/login", { replace: true });
    };

    return (
        <header className="navbar">
            <div className="navbar-inner">
                <nav className="navbar-nav" aria-label="Main navigation">
                    <NavLink to="/duel" className={navLinkClass}>
                        Duel
                    </NavLink>
                    <NavLink to="/decks" className={navLinkClass}>
                        Decks
                    </NavLink>
                </nav>

                <div className="navbar-profile" ref={menuRef}>
                    <button
                        type="button"
                        className={`navbar-profile-btn${
                            menuOpen ? " is-open" : ""
                        }`}
                        aria-haspopup="menu"
                        aria-expanded={menuOpen}
                        onClick={() => setMenuOpen((open) => !open)}
                    >
                        <span className="navbar-avatar" aria-hidden="true">
                            {avatarUrl ? (
                                <img
                                    src={avatarUrl}
                                    alt=""
                                    className="navbar-avatar-img"
                                />
                            ) : (
                                initial
                            )}
                        </span>
                        <span className="navbar-username">{username}</span>
                        <span
                            className={`navbar-caret${
                                menuOpen ? " is-open" : ""
                            }`}
                            aria-hidden="true"
                        >
                            &#9662;
                        </span>
                    </button>

                    {menuOpen && (
                        <div className="navbar-menu" role="menu">
                            <Link
                                to="/profile"
                                role="menuitem"
                                className="navbar-menu-item"
                                onClick={() => setMenuOpen(false)}
                            >
                                Profile
                            </Link>

                            <button
                                type="button"
                                role="menuitem"
                                className="navbar-menu-item is-danger"
                                onClick={handleLogout}
                            >
                                Logout
                            </button>
                        </div>
                    )}
                </div>
            </div>
        </header>
    );
}
