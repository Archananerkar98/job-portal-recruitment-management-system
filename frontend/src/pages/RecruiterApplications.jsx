
import { useState } from "react";
import api from "../services/api";

function RecruiterApplications() {
  const [applications, setApplications] = useState([]);
  const [jobId, setJobId] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [updatingId, setUpdatingId] = useState(null);
  const [downloadingId, setDownloadingId] = useState(null);

  // Fetch applications by Job ID
  const fetchApplications = async (e) => {
    e.preventDefault();

    if (!jobId.trim()) {
      setError("Please enter a Job ID.");
      return;
    }

    try {
      setLoading(true);
      setError("");
      setMessage("");
      setApplications([]);

      const response = await api.get(
        `/applications/job/${jobId}`
      );

      setApplications(response.data);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load applications. Please check Job ID and permissions."
      );
    } finally {
      setLoading(false);
    }
  };

  // Update application status
  const updateStatus = async (applicationId, status) => {
    try {
      setUpdatingId(applicationId);
      setError("");
      setMessage("");

      const response = await api.put(
        `/applications/${applicationId}/status`,
        null,
        {
          params: { status }
        }
      );

      setApplications((previousApplications) =>
        previousApplications.map((application) =>
          application.id === applicationId
            ? {
                ...application,
                status: response.data.status
              }
            : application
        )
      );

      setMessage(
        `Application ${applicationId} status updated to ${status.replaceAll("_", " ")} successfully.`
      );
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to update application status."
      );
    } finally {
      setUpdatingId(null);
    }
  };

  // Download candidate resume
  const downloadResume = async (application) => {
    try {
      setDownloadingId(application.id);
      setError("");
      setMessage("");

      const response = await api.get(
        `/resume/download/application/${application.id}`,
        {
          responseType: "blob"
        }
      );

      const blob = new Blob([response.data], {
        type: "application/pdf"
      });

      const downloadUrl = window.URL.createObjectURL(blob);
      const link = document.createElement("a");

      link.href = downloadUrl;
      link.download =
        application.resumeFileName ||
        `resume-${application.id}.pdf`;

      document.body.appendChild(link);
      link.click();
      link.remove();

      window.URL.revokeObjectURL(downloadUrl);

      setMessage(
        `Resume for Application ${application.id} downloaded successfully.`
      );
    } catch (err) {
      setError(
        "Unable to download resume. Please check your permissions and try again."
      );
    } finally {
      setDownloadingId(null);
    }
  };

  // Status badge styling
  const getStatusClass = (status) => {
    switch (status?.toUpperCase()) {
      case "SHORTLISTED":
        return "bg-success";
      case "REJECTED":
        return "bg-danger";
      case "WITHDRAWN":
        return "bg-secondary";
      case "SELECTED":
        return "bg-primary";
      case "INTERVIEW_SCHEDULED":
        return "bg-info text-dark";
      case "UNDER_REVIEW":
        return "bg-warning text-dark";
      default:
        return "bg-secondary";
    }
  };

  // Format status text
  const formatStatus = (status) => {
    return status?.replaceAll("_", " ") || "N/A";
  };

  return (
    <div className="container mt-5 mb-5">

      <h2 className="fw-bold mb-4">
        Recruiter - Manage Applications
      </h2>

      {/* Search Applications */}
      <div className="card shadow-sm p-4 mb-4">
        <form onSubmit={fetchApplications} className="row g-3">

          <div className="col-md-7">
            <label className="form-label fw-semibold">
              Enter Job ID
            </label>

            <input
              type="number"
              className="form-control"
              placeholder="Enter Job ID"
              value={jobId}
              onChange={(e) => setJobId(e.target.value)}
              min="1"
              required
            />
          </div>

          <div className="col-md-5 d-flex align-items-end">
            <button
              type="submit"
              className="btn btn-primary w-100"
              disabled={loading}
            >
              {loading ? "Loading..." : "View Applicants"}
            </button>
          </div>

        </form>
      </div>

      {/* Success Message */}
      {message && (
        <div className="alert alert-success">
          {message}
        </div>
      )}

      {/* Error Message */}
      {error && (
        <div className="alert alert-danger">
          {error}
        </div>
      )}

      {/* Loading */}
      {loading && (
        <div className="text-center mt-4">
          <div className="spinner-border text-primary"></div>
          <p className="mt-2">Loading applications...</p>
        </div>
      )}

      {/* Applicants List */}
      {!loading && applications.length > 0 && (
        <>
          <h4 className="fw-bold mb-3">
            Applicants List
          </h4>

          <div className="table-responsive">
            <table className="table table-bordered table-hover align-middle">

              <thead className="table-dark">
                <tr>
                  <th>Application ID</th>
                  <th>Job ID</th>
                  <th>Candidate ID</th>
                  <th>Resume</th>
                  <th>Status</th>
                  <th>Download Resume</th>
                  <th style={{ minWidth: "240px" }}>
                    Update Status
                  </th>
                </tr>
              </thead>

              <tbody>
                {applications.map((application) => (
                  <tr key={application.id}>

                    <td>{application.id}</td>

                    <td>{application.jobId}</td>

                    <td>{application.userId}</td>

                    <td>
                      {application.resumeFileName || "N/A"}
                    </td>

                    <td>
                      <span
                        className={`badge ${getStatusClass(application.status)}`}
                      >
                        {formatStatus(application.status)}
                      </span>
                    </td>

                    <td>
                      <button
                        type="button"
                        className="btn btn-success btn-sm"
                        disabled={
                          !application.resumeFileName ||
                          downloadingId === application.id
                        }
                        onClick={() => downloadResume(application)}
                      >
                        {downloadingId === application.id
                          ? "Downloading..."
                          : "Download PDF"}
                      </button>
                    </td>

                    <td>
                      <select
                        className="form-select"
                        style={{
                          minWidth: "220px",
                          padding: "10px",
                          fontSize: "14px"
                        }}
                        value={application.status}
                        disabled={
                          updatingId === application.id ||
                          application.status?.toUpperCase() === "WITHDRAWN"
                        }
                        onChange={(e) =>
                          updateStatus(
                            application.id,
                            e.target.value
                          )
                        }
                      >
                        <option value="APPLIED">Applied</option>
                        <option value="UNDER_REVIEW">Under Review</option>
                        <option value="SHORTLISTED">Shortlisted</option>
                        <option value="INTERVIEW_SCHEDULED">
                          Interview Scheduled
                        </option>
                        <option value="SELECTED">Selected</option>
                        <option value="REJECTED">Rejected</option>
                      </select>

                      {updatingId === application.id && (
                        <small className="text-primary">
                          Updating...
                        </small>
                      )}

                      {application.status?.toUpperCase() === "WITHDRAWN" && (
                        <small className="text-muted">
                          Application withdrawn
                        </small>
                      )}
                    </td>

                  </tr>
                ))}
              </tbody>

            </table>
          </div>
        </>
      )}

      {/* No Applications */}
      {!loading &&
        !error &&
        jobId &&
        applications.length === 0 && (
          <div className="alert alert-info">
            No applications found for this job.
          </div>
        )}

    </div>
  );
}

export default RecruiterApplications;
