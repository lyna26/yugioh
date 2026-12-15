import React from "react";
import { Navigate, Outlet } from "react-router-dom";
import Navbar from "./Navbar";
import "./Layout.css";

export default function AuthenticatedLayout() {
    const isAuthenticated = Boolean(localStorage.getItem("accessToken"));

    if (!isAuthenticated) {
        return <Navigate to="/login" replace />;
    }

    return (
        <div className="app-layout">
            <Navbar />

            <main className="app-content">
                <Outlet />
            </main>
        </div>
    );
}
