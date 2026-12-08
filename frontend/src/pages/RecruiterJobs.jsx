
import { useEffect, useState } from "react";
import api from "../services/api";

const initialForm = {
  title: "",
  description: "",
  location: "",
  employmentType: "",
  experience: "",
  salary: "",
  status: "ACTIVE"
};

function RecruiterJobs() {
  const [jobs, setJobs] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [editingId, setEditingId] = useState(null);
  const [selectedJob, setSelectedJob] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    fetchJobs();
  }, []);

  const fetchJobs = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/jobs");
      setJobs(Array.isArray(response.data) ? response.data : []);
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

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((previous) => ({
      ...previous,
      [name]: value
    }));
  };

  const resetForm = () => {
    setForm(initialForm);
    setEditingId(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      setSaving(true);
      setError("");
      setSuccess("");

      const payload = {
        ...form,
        salary: Number(form.salary)
      };

      if (editingId) {
        const response = await api.put(`/jobs/${editingId}`, payload);

        setJobs((previous) =>
          previous.map((job) =>
            job.id === editingId ? response.data : job
          )
        );

        setSuccess("Job updated successfully.");
      } else {
        const response = await api.post("/jobs", payload);

        setJobs((previous) => [response.data, ...previous]);
        setSuccess("Job created successfully.");
      }

      resetForm();
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to save job. Please check your permissions."
      );
    } finally {
      setSaving(false);
    }
  };

  const handleEdit = (job) => {
    setEditingId(job.id);

    setForm({
      title: job.title || "",
      description: job.description || "",
      location: job.location || "",
      employmentType: job.employmentType || "",
      experience: job.experience || "",
      salary: job.salary ?? "",
      status: job.status || "ACTIVE"
    });

    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const handleDelete = async (id) => {
    const confirmed = window.confirm(
      "Are you sure you want to delete this job?"
    );

    if (!confirmed) return;

    try {
      setError("");
      setSuccess("");

      await api.delete(`/jobs/${id}`);

      setJobs((previous) =>
        previous.filter((job) => job.id !== id)
      );

      setSuccess("Job deleted successfully.");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to delete job. It may have existing applications or belong to another company."
      );
    }
  };

  const handleView = (job) => {
    setSelectedJob(job);
  };

  return (
    <div className="container py-5">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h2 className="fw-bold">Recruiter Job Management</h2>
          <p className="text-muted mb-0">
            Create and manage job opportunities.
          </p>
        </div>

        <button
          className="btn btn-outline-primary"
          onClick={fetchJobs}
          disabled={loading}
        >
          Refresh Jobs
        </button>
      </div>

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

      {/* Create / Edit Job Form */}
      <div className="card shadow-sm border-0 mb-5">
        <div className="card-header bg-primary text-white py-3">
          <h5 className="mb-0">
            {editingId ? "Update Job" : "Create New Job"}
          </h5>
        </div>

        <div className="card-body p-4">
          <form onSubmit={handleSubmit}>
            <div className="row g-3">
              <div className="col-md-6">
                <label className="form-label fw-semibold">Job Title</label>
                <input
                  type="text"
                  name="title"
                  className="form-control"
                  value={form.title}
                  onChange={handleChange}
                  placeholder="Enter job title"
                  required
                />
              </div>

              <div className="col-md-6">
                <label className="form-label fw-semibold">Location</label>
                <input
                  type="text"
                  name="location"
                  className="form-control"
                  value={form.location}
                  onChange={handleChange}
                  placeholder="Enter location"
                  required
                />
              </div>

              <div className="col-md-6">
                <label className="form-label fw-semibold">
                  Employment Type
                </label>
                <select
                  name="employmentType"
                  className="form-select"
                  value={form.employmentType}
                  onChange={handleChange}
                  required
                >
                  <option value="">Select employment type</option>
                  <option value="FULL_TIME">Full Time</option>
                  <option value="PART_TIME">Part Time</option>
                  <option value="CONTRACT">Contract</option>
                  <option value="INTERNSHIP">Internship</option>
                  <option value="REMOTE">Remote</option>
                </select>
              </div>

              <div className="col-md-6">
                <label className="form-label fw-semibold">Experience</label>
                <input
                  type="text"
                  name="experience"
                  className="form-control"
                  value={form.experience}
                  onChange={handleChange}
                  placeholder="Example: 0-2 Years"
                  required
                />
              </div>

              <div className="col-md-6">
                <label className="form-label fw-semibold">
                  Salary (₹)
                </label>
                <input
                  type="number"
                  name="salary"
                  className="form-control"
                  value={form.salary}
                  onChange={handleChange}
                  placeholder="Enter salary"
                  min="0"
                  required
                />
              </div>

              <div className="col-md-6">
                <label className="form-label fw-semibold">Status</label>
                <select
                  name="status"
                  className="form-select"
                  value={form.status}
                  onChange={handleChange}
                >
                  <option value="ACTIVE">ACTIVE</option>
                  <option value="INACTIVE">INACTIVE</option>
                  <option value="CLOSED">CLOSED</option>
                </select>
              </div>

              <div className="col-12">
                <label className="form-label fw-semibold">
                  Job Description
                </label>
                <textarea
                  name="description"
                  className="form-control"
                  rows="4"
                  value={form.description}
                  onChange={handleChange}
                  placeholder="Enter job description"
                  required
                />
              </div>
            </div>

            <div className="d-flex gap-2 mt-4">
              <button
                type="submit"
                className="btn btn-primary px-4"
                disabled={saving}
              >
                {saving
                  ? "Saving..."
                  : editingId
                  ? "Update Job"
                  : "Create Job"}
              </button>

              {editingId && (
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={resetForm}
                >
                  Cancel
                </button>
              )}
            </div>
          </form>
        </div>
      </div>

      {/* Jobs List */}
      <div className="card shadow-sm border-0">
        <div className="card-header bg-white py-3">
          <h5 className="fw-bold mb-0">
            Available Jobs ({jobs.length})
          </h5>
        </div>

        <div className="card-body">
          {loading ? (
            <div className="text-center py-5">
              <div className="spinner-border text-primary" />
              <p className="mt-2">Loading jobs...</p>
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
                      <td>
                        <span className="badge bg-success">
                          {job.status || "N/A"}
                        </span>
                      </td>
                      <td>
                        <div className="d-flex gap-2">
                          <button
                            className="btn btn-sm btn-outline-primary"
                            onClick={() => handleView(job)}
                          >
                            View
                          </button>

                          <button
                            className="btn btn-sm btn-outline-warning"
                            onClick={() => handleEdit(job)}
                          >
                            Edit
                          </button>

                          <button
                            className="btn btn-sm btn-outline-danger"
                            onClick={() => handleDelete(job.id)}
                          >
                            Delete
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
      {selectedJob && (
        <div className="card shadow-sm border-0 mt-4">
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
            <p><strong>Title:</strong> {selectedJob.title}</p>
            <p>
              <strong>Company:</strong>{" "}
              {selectedJob.company?.companyName ||
                selectedJob.companyName ||
                "N/A"}
            </p>
            <p><strong>Description:</strong> {selectedJob.description}</p>
            <p><strong>Location:</strong> {selectedJob.location}</p>
            <p><strong>Employment Type:</strong> {selectedJob.employmentType}</p>
            <p><strong>Experience:</strong> {selectedJob.experience}</p>
            <p><strong>Salary:</strong> ₹{selectedJob.salary}</p>
            <p className="mb-0"><strong>Status:</strong> {selectedJob.status}</p>
          </div>
        </div>
      )}
    </div>
  );
}

export default RecruiterJobs;
