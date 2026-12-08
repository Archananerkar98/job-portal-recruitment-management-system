
import React, { useEffect, useState } from "react";
import api from "../services/api";

function AdminDashboard() {
  const [dashboard, setDashboard] = useState({
    totalUsers: 0,
    totalCompanies: 0,
    totalJobs: 0,
    totalApplications: 0,
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    fetchDashboard();
  }, []);

  const fetchDashboard = async () => {
    try {
      const response = await api.get("/admin/dashboard");
      setDashboard(response.data);
      setError("");
    } catch (err) {
      setError("Unable to load dashboard data.");
    } finally {
      setLoading(false);
    }
  };

  const cards = [
    {
      title: "Total Users",
      value: dashboard.totalUsers,
      icon: "👥",
      color: "#e8f0ff",
    },
    {
      title: "Total Companies",
      value: dashboard.totalCompanies,
      icon: "🏢",
      color: "#e6f7ef",
    },
    {
      title: "Total Jobs",
      value: dashboard.totalJobs,
      icon: "💼",
      color: "#f1eaff",
    },
    {
      title: "Total Applications",
      value: dashboard.totalApplications,
      icon: "📄",
      color: "#fff2df",
    },
  ];

  if (loading) {
    return <div className="container mt-5">Loading dashboard...</div>;
  }

  if (error) {
    return <div className="container mt-5 alert alert-danger">{error}</div>;
  }

  return (
    <div className="container-fluid py-4">
      <h2 className="mb-2">Admin Dashboard</h2>
      <p className="text-muted mb-4">
        Welcome to Job Portal Administration
      </p>

      <div className="row g-4">
        {cards.map((card) => (
          <div className="col-md-6 col-xl-3" key={card.title}>
            <div className="card border-0 shadow-sm h-100">
              <div className="card-body d-flex align-items-center gap-3">
                <div
                  style={{
                    backgroundColor: card.color,
                    width: "60px",
                    height: "60px",
                    borderRadius: "12px",
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                    fontSize: "28px",
                  }}
                >
                  {card.icon}
                </div>

                <div>
                  <h3 className="fw-bold mb-1">{card.value}</h3>
                  <p className="text-muted mb-0">{card.title}</p>
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export default AdminDashboard;
