
import React, { useEffect, useState } from "react";
import api from "../services/api";

function AdminCompanies() {
  const [companies, setCompanies] = useState([]);
  const [selectedCompany, setSelectedCompany] = useState(null);
  const [loading, setLoading] = useState(true);
  const [detailsLoading, setDetailsLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [deletingId, setDeletingId] = useState(null);

  useEffect(() => {
    fetchCompanies();
  }, []);

  // Get All Companies
  const fetchCompanies = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/admin/companies");
      setCompanies(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to load companies. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  // Get Company Details
  const handleViewCompany = async (id) => {
    try {
      setDetailsLoading(true);
      setSelectedCompany(null);
      setError("");

      const response = await api.get(`/admin/companies/${id}`);
      setSelectedCompany(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to load company details."
      );
    } finally {
      setDetailsLoading(false);
    }
  };

  // Delete Company
  const handleDeleteCompany = async (id) => {
    const confirmed = window.confirm(
      "Are you sure you want to delete this company?"
    );

    if (!confirmed) return;

    try {
      setDeletingId(id);
      setError("");
      setSuccess("");

      await api.delete(`/admin/companies/${id}`);

      setCompanies((previousCompanies) =>
        previousCompanies.filter((company) => company.id !== id)
      );

      if (selectedCompany?.id === id) {
        setSelectedCompany(null);
      }

      setSuccess("Company deleted successfully.");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to delete company. It may have assigned recruiters or jobs."
      );
    } finally {
      setDeletingId(null);
    }
  };

  return (
    <div className="container-fluid py-4 px-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h2 className="fw-bold mb-1">Company Management</h2>
          <p className="text-muted mb-0">
            View and manage registered companies.
          </p>
        </div>

        <button
          className="btn btn-outline-primary"
          onClick={fetchCompanies}
          disabled={loading}
        >
          Refresh Companies
        </button>
      </div>

      {error && (
        <div className="alert alert-danger alert-dismissible">
          {error}
          <button
            type="button"
            className="btn-close"
            onClick={() => setError("")}
          ></button>
        </div>
      )}

      {success && (
        <div className="alert alert-success alert-dismissible">
          {success}
          <button
            type="button"
            className="btn-close"
            onClick={() => setSuccess("")}
          ></button>
        </div>
      )}

      <div className="row mb-4">
        <div className="col-md-4">
          <div className="card border-0 shadow-sm">
            <div className="card-body">
              <p className="text-muted mb-1">Total Registered Companies</p>
              <h3 className="fw-bold mb-0">{companies.length}</h3>
            </div>
          </div>
        </div>
      </div>

      <div className="card border-0 shadow-sm">
        <div className="card-header bg-white py-3">
          <h5 className="fw-bold mb-0">All Companies</h5>
        </div>

        <div className="card-body">
          {loading ? (
            <div className="text-center py-5">
              <div className="spinner-border text-primary"></div>
              <p className="mt-2 text-muted">Loading companies...</p>
            </div>
          ) : companies.length === 0 ? (
            <div className="text-center py-5">
              <h5>No companies found</h5>
              <p className="text-muted">
                Registered companies will appear here.
              </p>
            </div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover align-middle">
                <thead className="table-light">
                  <tr>
                    <th>ID</th>
                    <th>Company Name</th>
                    <th>Industry</th>
                    <th>Location</th>
                    <th>Contact Email</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {companies.map((company) => (
                    <tr key={company.id}>
                      <td>{company.id}</td>

                      <td className="fw-semibold">
                        {company.companyName}
                      </td>

                      <td>{company.industry || "N/A"}</td>

                      <td>{company.location || "N/A"}</td>

                      <td>{company.contactEmail || "N/A"}</td>

                      <td>
                        <div className="d-flex gap-2">
                          <button
                            className="btn btn-sm btn-outline-primary"
                            onClick={() => handleViewCompany(company.id)}
                          >
                            View
                          </button>

                          <button
                            className="btn btn-sm btn-outline-danger"
                            onClick={() => handleDeleteCompany(company.id)}
                            disabled={deletingId === company.id}
                          >
                            {deletingId === company.id
                              ? "Deleting..."
                              : "Delete"}
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {detailsLoading && (
        <div className="text-center mt-4">
          <div className="spinner-border text-primary"></div>
          <p>Loading company details...</p>
        </div>
      )}

      {selectedCompany && (
        <div className="card border-0 shadow-sm mt-4">
          <div className="card-header bg-primary text-white d-flex justify-content-between align-items-center">
            <h5 className="mb-0">Company Details</h5>

            <button
              className="btn-close btn-close-white"
              onClick={() => setSelectedCompany(null)}
              aria-label="Close"
            ></button>
          </div>

          <div className="card-body">
            <p><strong>Company ID:</strong> {selectedCompany.id}</p>
            <p><strong>Company Name:</strong> {selectedCompany.companyName}</p>
            <p><strong>Description:</strong> {selectedCompany.description || "N/A"}</p>
            <p><strong>Website:</strong> {selectedCompany.website || "N/A"}</p>
            <p><strong>Industry:</strong> {selectedCompany.industry || "N/A"}</p>
            <p><strong>Location:</strong> {selectedCompany.location || "N/A"}</p>
            <p><strong>Contact Email:</strong> {selectedCompany.contactEmail || "N/A"}</p>
            <p className="mb-0">
              <strong>Contact Phone:</strong> {selectedCompany.contactPhone || "N/A"}
            </p>
          </div>
        </div>
      )}
    </div>
  );
}

export default AdminCompanies;
