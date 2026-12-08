
import { useEffect, useState } from "react";
import api from "../services/api";

function JobSeekerDashboard() {
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchDashboard = async () => {
      try {
        const response = await api.get("/jobseeker/dashboard");
        setDashboard(response.data);
      } catch (err) {
        setError(
          err.response?.status === 403
            ? "Access denied. Please login as Job Seeker."
            : "Unable to load dashboard data."
        );
      } finally {
        setLoading(false);
      }
    };

    fetchDashboard();
  }, []);

  if (loading) {
    return <div className="container mt-4">Loading dashboard...</div>;
  }

  if (error) {
    return <div className="alert alert-danger m-4">{error}</div>;
  }

  if (!dashboard) return null;

  return (
    <div className="container mt-4">
      <h2 className="mb-4">Job Seeker Dashboard</h2>

      <div className="row g-4">
        {Object.entries(dashboard).map(([key, value]) => (
          <div className="col-md-4" key={key}>
            <div className="card shadow-sm p-4 h-100">
              <h6 className="text-muted">
                {key.replace(/([A-Z])/g, " $1")}
              </h6>
              <h2>{value ?? 0}</h2>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export default JobSeekerDashboard;
