
import React, { useEffect, useState } from "react";
import api from "../services/api";

function AdminJobs() {
  const [jobs, setJobs] = useState([]);
  const [pendingJobs, setPendingJobs] = useState([]);
  const [selectedJob, setSelectedJob] = useState(null);

  const [loading, setLoading] = useState(true);
  const [pendingLoading, setPendingLoading] = useState(true);
  const [detailsLoading, setDetailsLoading] = useState(false);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [deletingId, setDeletingId] = useState(null);
  const [processingId, setProcessingId] = useState(null);

  useEffect(() => {
    fetchJobs();
    fetchPendingJobs();
  }, []);

  // Get all jobs
  const fetchJobs = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/jobs");
      const data = response.data;

      setJobs(Array.isArray(data) ? data : data.content || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to load jobs."
      );
    } finally {
      setLoading(false);
    }
  };

  // Get pending approval jobs
  const fetchPendingJobs = async () => {
    try {
      setPendingLoading(true);

      const response = await api.get("/admin/jobs/pending");
      setPendingJobs(Array.isArray(response.data) ? response.data : []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to load pending jobs."
      );
    } finally {
      setPendingLoading(false);
    }
  };

  // Refresh both sections
  const refreshJobs = () => {
    fetchJobs();
    fetchPendingJobs();
  };

  // Approve job
  const handleApproveJob = async (id) => {
    const confirmed = window.confirm(
      "Are you sure you want to approve this job?"
    );

    if (!confirmed) return;

    try {
      setProcessingId(id);
      setError("");
      setSuccess("");

      await api.put(`/admin/jobs/${id}/approve`);

      setSuccess(`Job ID ${id} approved successfully.`);

      await refreshJobs();

      if (selectedJob?.id === id) {
        const response = await api.get(`/jobs/${id}`);
        setSelectedJob(response.data);
      }
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to approve job."
      );
    } finally {
      setProcessingId(null);
    }
  };

  // Reject job
  const handleRejectJob = async (id) => {
    const confirmed = window.confirm(
      "Are you sure you want to reject this job?"
    );

    if (!confirmed) return;

    try {
      setProcessingId(id);
      setError("");
      setSuccess("");

      await api.put(`/admin/jobs/${id}/reject`);

      setSuccess(`Job ID ${id} rejected successfully.`);

      await refreshJobs();

      if (selectedJob?.id === id) {
        setSelectedJob(null);
      }
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to reject job."
      );
    } finally {
      setProcessingId(null);
    }
  };

  // View job details
  const handleViewJob = async (id) => {
    try {
      setDetailsLoading(true);
      setSelectedJob(null);
      setError("");

      const response = await api.get(`/jobs/${id}`);
      setSelectedJob(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to load job details."
      );
    } finally {
      setDetailsLoading(false);
    }
  };

  // Delete job
  const handleDeleteJob = async (id) => {
    const confirmed = window.confirm(
      "Are you sure you want to delete this job?"
    );

    if (!confirmed) return;

    try {
      setDeletingId(id);
      setError("");
      setSuccess("");

      await api.delete(`/jobs/${id}`);

      setJobs((previousJobs) =>
        previousJobs.filter((job) => job.id !== id)
      );

      setPendingJobs((previousJobs) =>
        previousJobs.filter((job) => job.id !== id)
      );

      if (selectedJob?.id === id) {
        setSelectedJob(null);
      }

      setSuccess("Job deleted successfully.");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to delete job. It may have associated applications."
      );
    } finally {
      setDeletingId(null);
    }
  };

  const getStatusBadge = (status) => {
    switch (status?.toUpperCase()) {
      case "ACTIVE":
        return "bg-success";
      case "PENDING_APPROVAL":
        return "bg-warning text-dark";
      case "REJECTED":
        return "bg-danger";
      default:
        return "bg-secondary";
    }
  };

  return (
    <div className="container-fluid py-4 px-4">

      {/* Header */}
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h2 className="fw-bold mb-1">Job Management</h2>
          <p className="text-muted mb-0">
            Review, approve and manage registered jobs.
          </p>
        </div>

        <button
          className="btn btn-outline-primary"
          onClick={refreshJobs}
          disabled={loading || pendingLoading}
        >
          Refresh Jobs
        </button>
      </div>

      {/* Messages */}
      {error && (
        <div className="alert alert-danger alert-dismissible">
          {error}
          <button
            type="button"
            className="btn-close"
            onClick={() => setError("")}
          />
        </div>
      )}

      {success && (
        <div className="alert alert-success alert-dismissible">
          {success}
          <button
            type="button"
            className="btn-close"
            onClick={() => setSuccess("")}
          />
        </div>
      )}

      {/* Dashboard Cards */}
      <div className="row mb-4">
        <div className="col-md-4 mb-3">
          <div className="card border-0 shadow-sm">
            <div className="card-body">
              <p className="text-muted mb-1">Total Jobs</p>
              <h3 className="fw-bold mb-0">{jobs.length}</h3>
            </div>
          </div>
        </div>

        <div className="col-md-4 mb-3">
          <div className="card border-0 shadow-sm">
            <div className="card-body">
              <p className="text-muted mb-1">Pending Approval</p>
              <h3 className="fw-bold text-warning mb-0">
                {pendingJobs.length}
              </h3>
            </div>
          </div>
        </div>

        <div className="col-md-4 mb-3">
          <div className="card border-0 shadow-sm">
            <div className="card-body">
              <p className="text-muted mb-1">Active Jobs</p>
              <h3 className="fw-bold text-success mb-0">
                {jobs.filter(
                  (job) => job.status?.toUpperCase() === "ACTIVE"
                ).length}
              </h3>
            </div>
          </div>
        </div>
      </div>

      {/* Pending Approval Section */}
      <div className="card border-0 shadow-sm mb-4">
        <div className="card-header bg-warning-subtle py-3">
          <h5 className="fw-bold mb-0">
            Pending Job Approvals
          </h5>
        </div>

        <div className="card-body">
          {pendingLoading ? (
            <div className="text-center py-4">
              <div className="spinner-border text-primary" />
              <p className="mt-2 text-muted">
                Loading pending jobs...
              </p>
            </div>
          ) : pendingJobs.length === 0 ? (
            <div className="text-center py-4">
              <h6>No pending jobs</h6>
              <p className="text-muted mb-0">
                Newly submitted jobs will appear here.
              </p>
            </div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover align-middle">
                <thead className="table-light">
                  <tr>
                    <th>ID</th>
                    <th>Job Title</th>
                    <th>Company</th>
                    <th>Location</th>
                    <th>Salary</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {pendingJobs.map((job) => (
                    <tr key={job.id}>
                      <td>{job.id}</td>
                      <td className="fw-semibold">{job.title}</td>
                      <td>
                        {job.company?.companyName ||
                          job.companyName ||
                          "N/A"}
                      </td>
                      <td>{job.location || "N/A"}</td>
                      <td>{job.salary ?? "N/A"}</td>
                      <td>
                        <div className="d-flex gap-2 flex-wrap">
                          <button
                            className="btn btn-sm btn-success"
                            onClick={() => handleApproveJob(job.id)}
                            disabled={processingId === job.id}
                          >
                            {processingId === job.id
                              ? "Processing..."
                              : "Approve"}
                          </button>

                          <button
                            className="btn btn-sm btn-danger"
                            onClick={() => handleRejectJob(job.id)}
                            disabled={processingId === job.id}
                          >
                            Reject
                          </button>

                          <button
                            className="btn btn-sm btn-outline-primary"
                            onClick={() => handleViewJob(job.id)}
                          >
                            View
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

      {/* All Jobs Section */}
      <div className="card border-0 shadow-sm">
        <div className="card-header bg-white py-3">
          <h5 className="fw-bold mb-0">All Jobs</h5>
        </div>

        <div className="card-body">
          {loading ? (
            <div className="text-center py-5">
              <div className="spinner-border text-primary" />
              <p className="mt-2 text-muted">Loading jobs...</p>
            </div>
          ) : jobs.length === 0 ? (
            <div className="text-center py-5">
              <h5>No jobs found</h5>
            </div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover align-middle">
                <thead className="table-light">
                  <tr>
                    <th>ID</th>
                    <th>Job Title</th>
                    <th>Company</th>
                    <th>Location</th>
                    <th>Employment Type</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {jobs.map((job) => (
                    <tr key={job.id}>
                      <td>{job.id}</td>
                      <td className="fw-semibold">{job.title}</td>
                      <td>
                        {job.company?.companyName ||
                          job.companyName ||
                          "N/A"}
                      </td>
                      <td>{job.location || "N/A"}</td>
                      <td>{job.employmentType || "N/A"}</td>
                      <td>
                        <span className={`badge ${getStatusBadge(job.status)}`}>
                          {job.status || "N/A"}
                        </span>
                      </td>
                      <td>
                        <div className="d-flex gap-2">
                          <button
                            className="btn btn-sm btn-outline-primary"
                            onClick={() => handleViewJob(job.id)}
                          >
                            View
                          </button>

                          <button
                            className="btn btn-sm btn-outline-danger"
                            onClick={() => handleDeleteJob(job.id)}
                            disabled={deletingId === job.id}
                          >
                            {deletingId === job.id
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

      {/* Job Details */}
      {detailsLoading && (
        <div className="text-center mt-4">
          <div className="spinner-border text-primary" />
          <p>Loading job details...</p>
        </div>
      )}

      {selectedJob && (
        <div className="card border-0 shadow-sm mt-4">
          <div className="card-header bg-primary text-white d-flex justify-content-between align-items-center">
            <h5 className="mb-0">Job Details</h5>

            <button
              className="btn-close btn-close-white"
              onClick={() => setSelectedJob(null)}
              aria-label="Close"
            />
          </div>

          <div className="card-body">
            <p><strong>Job ID:</strong> {selectedJob.id}</p>
            <p><strong>Title:</strong> {selectedJob.title || "N/A"}</p>
            <p>
              <strong>Company:</strong>{" "}
              {selectedJob.company?.companyName ||
                selectedJob.companyName ||
                "N/A"}
            </p>
            <p><strong>Description:</strong> {selectedJob.description || "N/A"}</p>
            <p><strong>Location:</strong> {selectedJob.location || "N/A"}</p>
            <p><strong>Employment Type:</strong> {selectedJob.employmentType || "N/A"}</p>
            <p><strong>Experience:</strong> {selectedJob.experience || "N/A"}</p>
            <p><strong>Salary:</strong> {selectedJob.salary ?? "N/A"}</p>
            <p className="mb-0">
              <strong>Status:</strong>{" "}
              <span className={`badge ${getStatusBadge(selectedJob.status)}`}>
                {selectedJob.status || "N/A"}
              </span>
            </p>
          </div>
        </div>
      )}

    </div>
  );
}

export default AdminJobs;
