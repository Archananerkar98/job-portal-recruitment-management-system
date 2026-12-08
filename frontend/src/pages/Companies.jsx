
import { useEffect, useState } from "react";
import api from "../services/api";

function Companies() {
  const [companies, setCompanies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    fetchCompanies();
  }, []);

  const fetchCompanies = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/companies");

      const data = Array.isArray(response.data)
        ? response.data
        : response.data.content || [];

      setCompanies(data);
    } catch (err) {
      console.error("Companies loading error:", err);
      setError(
        err.response?.data?.message ||
        "Unable to load companies. Please check the backend API."
      );
    } finally {
      setLoading(false);
    }
  };

  const getCompanyName = (company) =>
    company.companyName || company.name || "Company";

  const getCompanyLocation = (company) =>
    company.location || company.address || "Location not available";

  return (
    <div className="container py-5">
      <div className="text-center mb-5">
        <h2 className="fw-bold text-primary">Explore Companies</h2>
        <p className="text-muted">
          Discover companies and explore exciting career opportunities.
        </p>
      </div>

      {loading && (
        <div className="text-center py-5">
          <div className="spinner-border text-primary"></div>
          <p className="mt-3">Loading companies...</p>
        </div>
      )}

      {error && !loading && (
        <div className="alert alert-danger text-center">
          {error}
          <br />
          <button
            className="btn btn-outline-danger mt-3"
            onClick={fetchCompanies}
          >
            Try Again
          </button>
        </div>
      )}

      {!loading && !error && companies.length === 0 && (
        <div className="alert alert-info text-center">
          No companies available.
        </div>
      )}

      {!loading && !error && companies.length > 0 && (
        <>
          <div className="mb-4">
            <h5>Total Companies: {companies.length}</h5>
          </div>

          <div className="row g-4">
            {companies.map((company) => (
              <div className="col-md-6 col-lg-4" key={company.id}>
                <div className="card h-100 shadow-sm border-0">
                  <div className="card-body p-4">
                    <div className="rounded bg-primary-subtle text-primary d-flex align-items-center justify-content-center mb-3"
                      style={{ width: "55px", height: "55px", fontSize: "25px" }}
                    >
                      {getCompanyName(company).charAt(0).toUpperCase()}
                    </div>

                    <h5 className="fw-bold">
                      {getCompanyName(company)}
                    </h5>

                    <p className="text-muted mb-2">
                      <strong>Location:</strong>{" "}
                      {getCompanyLocation(company)}
                    </p>

                    {company.industry && (
                      <p className="text-muted mb-2">
                        <strong>Industry:</strong> {company.industry}
                      </p>
                    )}

                    {company.description && (
                      <p className="text-secondary mt-3">
                        {company.description}
                      </p>
                    )}

                    {company.website && (
                      <a
                        href={company.website}
                        target="_blank"
                        rel="noreferrer"
                        className="btn btn-outline-primary btn-sm mt-2"
                      >
                        Visit Website
                      </a>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        </>
      )}
    </div>
  );
}

export default Companies;
