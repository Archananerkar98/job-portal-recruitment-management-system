
import React, { useEffect, useState } from "react";
import api from "../services/api";

const AdminReports = () => {
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const fetchReport = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/admin/reports/applications");
      setReport(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load application reports."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchReport();
  }, []);

  const statistics = report
    ? [
        { title: "Total Applications", value: report.totalApplications },
        { title: "Applied", value: report.applied },
        { title: "Under Review", value: report.underReview },
        { title: "Shortlisted", value: report.shortlisted },
        { title: "Selected", value: report.selected },
        { title: "Rejected", value: report.rejected },
        { title: "Withdrawn", value: report.withdrawn },
      ]
    : [];

  if (loading) {
    return <div className="container mt-5">Loading reports...</div>;
  }

  return (
    <div className="container mt-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h2>Reports & Analytics</h2>
          <p className="text-muted">
            Application status and recruitment statistics
          </p>
        </div>

        <button className="btn btn-primary" onClick={fetchReport}>
          Refresh Report
        </button>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      {report && (
        <>
          <div className="row g-3">
            {statistics.map((item) => (
              <div className="col-md-4 col-lg-3" key={item.title}>
                <div className="card shadow-sm h-100">
                  <div className="card-body">
                    <h6 className="text-muted">{item.title}</h6>
                    <h2 className="fw-bold">{item.value}</h2>
                  </div>
                </div>
              </div>
            ))}
          </div>

          <div className="card shadow-sm mt-4">
            <div className="card-body">
              <h5>Application Status Breakdown</h5>

              {statistics.slice(1).map((item) => {
                const percentage =
                  report.totalApplications > 0
                    ? (item.value / report.totalApplications) * 100
                    : 0;

                return (
                  <div className="mb-3" key={item.title}>
                    <div className="d-flex justify-content-between">
                      <span>{item.title}</span>
                      <strong>
                        {item.value} ({percentage.toFixed(1)}%)
                      </strong>
                    </div>

                    <div className="progress" style={{ height: "12px" }}>
                      <div
                        className="progress-bar"
                        role="progressbar"
                        style={{ width: `${percentage}%` }}
                        aria-valuenow={percentage}
                        aria-valuemin="0"
                        aria-valuemax="100"
                      />
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default AdminReports;
