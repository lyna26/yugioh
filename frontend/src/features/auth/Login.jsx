
import React, { useState } from "react";
import { useNavigate } from "react-router-dom";

export default function Login({ onSuccess }) {

    const navigate = useNavigate();

    const [errors, setErrors] = useState({});
    const [isLoading, setIsLoading] = useState(false);

    const [loginData, setLoginData] = useState({
        email: "",
        password: ""
    });

    const handleChange = (e) => {
        const { name, value } = e.target;

        setLoginData(prev => ({
            ...prev,
            [name]: value
        }));

        setErrors(prev => ({
            ...prev,
            [name]: ""
        }));
    };

    const validate = () => {

        const validationErrors = {};

        if (
            !loginData.email ||
            !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(loginData.email)
        ) {
            validationErrors.email = "Invalid email address";
        }

        if (!loginData.password || loginData.password.length < 8) {
            validationErrors.password = "Password must contain at least 8 characters";
        }

        setErrors(validationErrors);

        return Object.keys(validationErrors).length === 0;
    };

    const handleSubmit = async (e) => {

        e.preventDefault();

        if (!validate()) {
            return;
        }

        setIsLoading(true);

        try {

            const response = await fetch(
                "/api/auth/login",
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    credentials: "include",
                    body: JSON.stringify(loginData)
                }
            );

            const data = await response.json();

            if (!response.ok) {
                setErrors({
                    general: data.message || "Invalid email or password"
                });
                return;
            }

            if (!data.accessToken || !data.user?.role) {
                throw new Error("Invalid login response from server");
            }

            // Store authentication information
            localStorage.setItem("accessToken", data.accessToken);
            localStorage.setItem("role", data.user.role);
            localStorage.setItem("username", data.user.username);
            localStorage.setItem("email", data.user.email);
            localStorage.setItem("avatarUrl", data.user.avatarUrl ?? "");
            localStorage.setItem("playmateUrl", data.user.playmateUrl ?? "");
            localStorage.setItem("sleevesUrl", data.user.sleevesUrl ?? "");

            // Notify parent component if callback exists
            onSuccess?.();

            // Navigate according to user role
            switch (data.user.role) {

                case "PLAYER":
                    navigate("/home", { replace: true });
                    break;

                default:
                    throw new Error("Unsupported user role: " + data.user.role);
            }

        } catch (error) {

            console.error("Login error:", error);

            setErrors({
                general: error.message || "Unable to contact the server."
            });

        } finally {

            setIsLoading(false);

        }
    };

    return (
        <div className="container">

            <img
                src="/images/dn-logo.0468c98.png"
                alt="Dueling Nexus Logo"
                className="logo"
            />

            <h2>ACCOUNT LOGIN</h2>

            <form onSubmit={handleSubmit}>

                <div>
                    <input
                        name="email"
                        type="email"
                        placeholder="EMAIL"
                        value={loginData.email}
                        onChange={handleChange}
                        required
                    />

                    {errors.email && (
                        <div className="error-message">
                            {errors.email}
                        </div>
                    )}
                </div>

                <div>
                    <input
                        name="password"
                        type="password"
                        placeholder="PASSWORD"
                        value={loginData.password}
                        onChange={handleChange}
                        required
                    />

                    {errors.password && (
                        <div className="error-message">
                            {errors.password}
                        </div>
                    )}
                </div>

                {errors.general && (
                    <div className="error-message">
                        {errors.general}
                    </div>
                )}

                <div className="buttons">
                    <button
                        type="submit"
                        className="btn"
                        disabled={isLoading}
                    >
                        {isLoading ? "LOGGING IN..." : "LOGIN"}
                    </button>
                </div>

            </form>

        </div>
    );
}
