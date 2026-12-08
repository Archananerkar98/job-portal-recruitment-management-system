
import React from "react";
import { Link, useNavigate } from "react-router-dom";

function Navbar() {
  const navigate = useNavigate();

  const token = localStorage.getItem("token");
  const role = localStorage.getItem("role");

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("role");
    localStorage.removeItem("email");
    localStorage.removeItem("userId");

    navigate("/login");
    window.location.reload();
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark">
      <div className="container">
        <Link className="navbar-brand fw-bold" to="/">
          JobPortal
        </Link>

        <button
          className="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#navbarContent"
          aria-controls="navbarContent"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span className="navbar-toggler-icon"></span>
        </button>

        <div
          className="collapse navbar-collapse"
          id="navbarContent"
        >
          <ul className="navbar-nav me-auto mb-2 mb-lg-0">

            {/* Common Links */}
            <li className="nav-item">
              <Link className="nav-link" to="/">
                Home
              </Link>
            </li>

            <li className="nav-item">
              <Link className="nav-link" to="/jobs">
                Jobs
              </Link>
            </li>

            <li className="nav-item">
              <Link className="nav-link" to="/companies">
                Companies
              </Link>
            </li>

            {/* Job Seeker Links */}
            {token && role === "JOB_SEEKER" && (
              <>
                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/jobseeker/dashboard"
                  >
                    Dashboard
                  </Link>
                </li>

                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/my-applications"
                  >
                    My Applications
                  </Link>
                </li>

                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/my-interviews"
                  >
                    My Interviews
                  </Link>
                </li>
              </>
            )}

            {/* Recruiter Links */}
            {token && role === "RECRUITER" && (
              <>
                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/recruiter/dashboard"
                  >
                    Dashboard
                  </Link>
                </li>

                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/recruiter/interviews"
                  >
                    Manage Interviews
                  </Link>
                </li>
              </>
            )}

            {/* Admin Links */}
            {token && role === "ADMIN" && (
              <>
                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/admin/dashboard"
                  >
                    Dashboard
                  </Link>
                </li>

                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/admin/users"
                  >
                    Manage Users
                  </Link>
                </li>

                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/admin/companies"
                  >
                    Manage Companies
                  </Link>
                </li>

                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/admin/jobs"
                  >
                    Manage Jobs
                  </Link>
                </li>

                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/admin-categories"
                  >
                    Manage Categories
                  </Link>
                </li>

                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/admin-reports"
                  >
                    Reports & Analytics
                  </Link>
                </li>
              </>
            )}

            {/* Notifications */}
            {token && (
              <li className="nav-item">
                <Link
                  className="nav-link"
                  to="/notifications"
                >
                  Notifications
                </Link>
              </li>
            )}
          </ul>

          {/* Right Side */}
          <ul className="navbar-nav">
            {!token ? (
              <>
                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/login"
                  >
                    Login
                  </Link>
                </li>

                <li className="nav-item">
                  <Link
                    className="nav-link"
                    to="/register"
                  >
                    Register
                  </Link>
                </li>
              </>
            ) : (
              <li className="nav-item">
                <button
                  className="btn btn-danger btn-sm mt-1"
                  onClick={handleLogout}
                >
                  Logout
                </button>
              </li>
            )}
          </ul>
        </div>
      </div>
    </nav>
  );
}

export default Navbar;
