
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
  FaEnvelope,
  FaLock,
  FaBriefcase
} from "react-icons/fa";
import api from "../services/api";

function Login() {
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    email: "",
    password: ""
  });

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    setError("");
    setLoading(true);

    try {
      const response = await api.post("/auth/login", {
        email: formData.email,
        password: formData.password
      });

      const token = response.data?.token || response.data?.accessToken;

      if (!token) {
        setError("Login response does not contain a JWT token.");
        return;
      }

      localStorage.setItem("token", token);

      if (response.data?.role) {
        localStorage.setItem("role", response.data.role);
      }

      if (response.data?.email) {
        localStorage.setItem("email", response.data.email);
      }

      if (response.data?.userId) {
        localStorage.setItem("userId", response.data.userId);
      }

      navigate("/");

    } catch (err) {
      const data = err.response?.data;

      setError(
        typeof data === "string"
          ? data
          : data?.message ||
            data?.error ||
            "Invalid email or password. Please try again."
      );

      console.error("Login error:", err);

    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">

        <Link to="/" className="auth-brand">
          <FaBriefcase /> JobPortal
        </Link>

        <h2 className="fw-bold mt-4">Welcome Back!</h2>

        <p className="text-muted">
          Login to access your JobPortal account.
        </p>

        {error && (
          <div className="alert alert-danger">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit}>

          <label className="form-label">Email Address</label>

          <div className="auth-input">
            <FaEnvelope />
            <input
              type="email"
              name="email"
              placeholder="Enter your email"
              value={formData.email}
              onChange={handleChange}
              required
            />
          </div>

          <label className="form-label mt-3">Password</label>

          <div className="auth-input">
            <FaLock />
            <input
              type="password"
              name="password"
              placeholder="Enter your password"
              value={formData.password}
              onChange={handleChange}
              required
            />
          </div>

          <div className="text-end mt-2">
            <Link to="/forgot-password">
              Forgot Password?
            </Link>
          </div>

          <button
            type="submit"
            className="btn btn-primary w-100 mt-4"
            disabled={loading}
          >
            {loading ? "Logging in..." : "Login"}
          </button>

        </form>

        <p className="text-center mt-4">
          Don't have an account?{" "}
          <Link to="/register">Create Account</Link>
        </p>

      </div>
    </div>
  );
}

export default Login;
