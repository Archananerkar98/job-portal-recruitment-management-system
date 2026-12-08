
import React from "react";
import { Routes, Route } from "react-router-dom";

import Navbar from "./components/Navbar";
import ProtectedRoute from "./components/ProtectedRoute";

// Public Pages
import Home from "./pages/Home";
import Jobs from "./pages/Jobs";
import JobDetails from "./pages/JobDetails";
import Companies from "./pages/Companies";
import Login from "./pages/Login";
import Register from "./pages/Register";
import ForgotPassword from "./pages/ForgotPassword";
import ResetPassword from "./pages/ResetPassword";
import RecruiterApplications from "./pages/RecruiterApplications";
// Job Seeker Pages
import JobSeekerDashboard from "./pages/JobSeekerDashboard";
import MyApplications from "./pages/MyApplications";
import MyInterviews from "./pages/MyInterviews";

// Recruiter Pages
import RecruiterDashboard from "./pages/RecruiterDashboard";
import RecruiterJobs from "./pages/RecruiterJobs";
import RecruiterInterviews from "./pages/RecruiterInterviews";

// Admin Pages
import AdminDashboard from "./pages/AdminDashboard";
import AdminUsers from "./pages/AdminUsers";
import AdminCompanies from "./pages/AdminCompanies";
import AdminJobs from "./pages/AdminJobs";
import AdminReports from "./pages/AdminReports";
import AdminCategories from "./pages/AdminCategories";

// Common Pages
import Notifications from "./pages/Notifications";

function App() {
  return (
    <>
      <Navbar />

      <Routes>

        {/* PUBLIC ROUTES */}
        <Route path="/" element={<Home />} />
        <Route path="/jobs" element={<Jobs />} />
        <Route path="/jobs/:id" element={<JobDetails />} />
        <Route path="/companies" element={<Companies />} />

        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route
          path="/forgot-password"
          element={<ForgotPassword />}
        />

        <Route
          path="/reset-password"
          element={<ResetPassword />}
        />

        {/* JOB SEEKER PROTECTED ROUTES */}
        <Route
          element={
            <ProtectedRoute allowedRoles={["JOB_SEEKER"]} />
          }
        >
          <Route
            path="/jobseeker/dashboard"
            element={<JobSeekerDashboard />}
          />

          <Route
            path="/my-applications"
            element={<MyApplications />}
          />

          <Route
            path="/my-interviews"
            element={<MyInterviews />}
          />
        </Route>

        {/* RECRUITER PROTECTED ROUTES */}
        <Route
          element={
            <ProtectedRoute allowedRoles={["RECRUITER"]} />
          }
        >
          <Route
            path="/recruiter/dashboard"
            element={<RecruiterDashboard />}
          />

          <Route
            path="/recruiter/jobs"
            element={<RecruiterJobs />}
          />

          <Route
            path="/recruiter/interviews"
            element={<RecruiterInterviews />}
          />
        </Route>

        {/* ADMIN PROTECTED ROUTES */}
        <Route
          element={
            <ProtectedRoute allowedRoles={["ADMIN"]} />
          }
        >
          <Route
            path="/admin/dashboard"
            element={<AdminDashboard />}
          />

          <Route
            path="/admin/users"
            element={<AdminUsers />}
          />

          <Route
            path="/admin/companies"
            element={<AdminCompanies />}
          />

          <Route
            path="/admin/jobs"
            element={<AdminJobs />}
          />

          <Route
            path="/admin-reports"
            element={<AdminReports />}
          />

          <Route
            path="/admin-categories"
            element={<AdminCategories />}
          />
        </Route>

        {/* COMMON AUTHENTICATED ROUTES */}
        <Route
          element={
            <ProtectedRoute
              allowedRoles={[
                "JOB_SEEKER",
                "RECRUITER",
                "ADMIN"
              ]}
            />
          }
        >
          <Route
            path="/notifications"
            element={<Notifications />}
          />
        </Route>
<Route
  path="/recruiter/applications"
  element={<RecruiterApplications />}
/>
      </Routes>
    </>
  );
}

export default App;
