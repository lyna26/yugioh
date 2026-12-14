import React, { useState } from "react";
import "../assets/css/Generale.css";
import { useNavigate } from "react-router-dom"; // for redirection after registration

export default function Register() {
  const [errors, setErrors] = useState({});
  const [registerData, setRegisterData] = useState({
      username: "",
      email: "",
      password: "",
      confirmPassword: ""
  });

  const navigate = useNavigate();

    const handleChange = (e) => {

          const { name, value } = e.target;

          setRegisterData(prev => ({
              ...prev,
              [name]: value
          }));

          if (errors[name]) {
              setErrors(prev => ({
                  ...prev,
                  [name]: ""
              }));
          }

      };

      const validate = () => {

          const e = {};

          if (!registerData.username || registerData.username.length < 2)
              e.username = "Username is required";

          if (
              !registerData.email ||
              !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(registerData.email)
          )
              e.email = "Invalid email";

          if (!registerData.password || registerData.password.length < 8)
              e.password = "Password must contain at least 8 characters";

          if (registerData.password !== registerData.confirmPassword)
              e.confirm = "Passwords must match";

          setErrors(e);

          return Object.keys(e).length === 0;
      };

  const handleSubmit = async () => {
    if (!validate())
              return;


    try {
      const response = await fetch("http://localhost:8080/api/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username: registerData.username, email: registerData.email, password: registerData.password, confirmPassword : registerData.confirmPassword}),
        credentials: "include"
      });

      if (response.ok) {
        //alert("Registration successful!");
        //navigate("/");

         setRegisterData({
                        nom: "",
                        prenom: "",
                        email: "",
                        telephone: "",
                        password: "",
                        confirm: ""
                    });
                navigate("/");
      } else {
        //const data = await response.json();
        //alert("Registration failed: " + (data.message || "Unknown error"));
         const error = await response.json();

                        alert(error.message);

                        return;
      }
    } catch (error) {
      console.error("Error:", error);
      alert("Registration failed: " + error.message);
    }
  };

  return (
    <div className="container">
      <img
        src="/images/dn-logo.0468c98.png"
        alt="Dueling Nexus Logo"
        className="logo"
      />

      <h2>ACCOUNT REGISTRATION</h2>

      <form onSubmit={handleSubmit}>
        <div>
          <input
            name = "username"
            type="text"
            value={registerData.username}
            placeholder="USERNAME"
            onChange={handleChange}
            required
          />
        </div>

        <div>
          <input
            name= "email"
            type="email"
            value={registerData.email}
            onChange={handleChange}
            placeholder="EMAIL"
            required
          />
        </div>

        <div >
          <input
            name="password"
            type="password"
            value={registerData.password}
            onChange={handleChange}
            placeholder="PASSWORD"
            required
          />
        </div>

        <div >
                  <input
                    name="confirmPassword"
                    type="password"
                    value={registerData.confirmPassword}
                     onChange={handleChange}
                    placeholder="PASSWORD"
                    required
                  />
                </div>

        <div className="buttons">
          <button type="submit" className="btn">
            REGISTER
          </button>
        </div>
      </form>
    </div>
  );
}