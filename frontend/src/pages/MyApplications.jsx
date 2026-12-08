
import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";

function MyApplications() {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [withdrawingId, setWithdrawingId] = useState(null);
  const [downloadingId, setDownloadingId] = useState(null);

  const fetchApplications = async () => {
    try {
      const userId = localStorage.getItem("userId");

      if (!userId) {
        setError("User ID not found. Please login again.");
        return;
      }

      const response = await api.get(`/applications/user/${userId}`);
      setApplications(response.data);
      setError("");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load your applications."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchApplications();
  }, []);

  const handleWithdraw = async (applicationId) => {
    const confirmed = window.confirm(
      "Are you sure you want to withdraw this application?"
    );

    if (!confirmed) return;

    try {
      setWithdrawingId(applicationId);
      setError("");
      setMessage("");

      const response = await api.put(
        `/applications/${applicationId}/withdraw`
      );

      setApplications((previousApplications) =>
        previousApplications.map((application) =>
          application.id === applicationId
            ? { ...application, status: response.data.status }
            : application
        )
      );

      setMessage("Application withdrawn successfully.");
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to withdraw application."
      );
    } finally {
      setWithdrawingId(null);
    }
  };

  const handleDownloadResume = async (application) => {
    try {
      setDownloadingId(application.id);
      setError("");
      setMessage("");

      const fileName = encodeURIComponent(application.resumeFileName);

      const response = await api.get(
        `/resume/download/${fileName}`,
        { responseType: "blob" }
      );

      const blob = new Blob([response.data], {
        type: "application/pdf",
      });

      const downloadUrl = window.URL.createObjectURL(blob);
      const link = document.createElement("a");

      link.href = downloadUrl;
      link.download = application.resumeFileName;

      document.body.appendChild(link);
      link.click();
      link.remove();

      window.URL.revokeObjectURL(downloadUrl);

      setMessage("Resume downloaded successfully.");
    } catch (err) {
      setError("Unable to download resume. Please try again.");
    } finally {
      setDownloadingId(null);
    }
  };

  const getStatusClass = (status) => {
    switch (status?.toUpperCase()) {
      case "SHORTLISTED":
        return "bg-success";
      case "REJECTED":
        return "bg-danger";
      case "WITHDRAWN":
        return "bg-secondary";
      case "INTERVIEW_SCHEDULED":
        return "bg-info text-dark";
      case "SELECTED":
        return "bg-primary";
      default:
        return "bg-warning text-dark";
    }
  };

  if (loading) {
    return (
      <div className="container text-center mt-5">
        <div className="spinner-border text-primary"></div>
        <p className="mt-2">Loading applications...</p>
      </div>
    );
  }

  return (
    <div className="container mt-5 mb-5">
      <h2 className="fw-bold mb-4">My Applications</h2>

      {message && (
        <div className="alert alert-success">{message}</div>
      )}

      {error && (
        <div className="alert alert-danger">{error}</div>
      )}

      {!error && applications.length === 0 && (
        <div className="alert alert-info">
          You have not applied for any jobs yet.
          <br />
          <Link to="/jobs" className="btn btn-primary mt-3">
            Browse Jobs
          </Link>
        </div>
      )}

      {applications.length > 0 && (
        <div className="table-responsive">
          <table className="table table-bordered table-hover align-middle">
            <thead className="table-dark">
              <tr>
                <th>Application ID</th>
                <th>Job ID</th>
                <th>Resume</th>
                <th>Status</th>
                <th>Cover Letter</th>
                <th>Action</th>
              </tr>
            </thead>

            <tbody>
              {applications.map((application) => (
                <tr key={application.id}>
                  <td>{application.id}</td>
                  <td>{application.jobId}</td>
                  <td>{application.resumeFileName || "N/A"}</td>
                  <td>
                    <span
                      className={`badge ${getStatusClass(application.status)}`}
                    >
                      {application.status}
                    </span>
                  </td>
                  <td>{application.coverLetter || "N/A"}</td>
                  <td>
                    {application.resumeFileName && (
                      <button
                        className="btn btn-sm btn-primary me-2 mb-1"
                        onClick={() => handleDownloadResume(application)}
                        disabled={downloadingId === application.id}
                      >
                        {downloadingId === application.id
                          ? "Downloading..."
                          : "Download Resume"}
                      </button>
                    )}

                    {application.status?.toUpperCase() === "APPLIED" && (
                      <button
                        className="btn btn-sm btn-danger mb-1"
                        onClick={() => handleWithdraw(application.id)}
                        disabled={withdrawingId === application.id}
                      >
                        {withdrawingId === application.id
                          ? "Withdrawing..."
                          : "Withdraw"}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default MyApplications;
