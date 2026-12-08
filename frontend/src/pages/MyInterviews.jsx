
import { useEffect, useState } from "react";
import api from "../services/api";

function MyInterviews() {
  const [interviews, setInterviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    fetchMyInterviews();
  }, []);

  const fetchMyInterviews = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get("/interviews");
      setInterviews(response.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load interviews. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container py-5">
      <h2 className="fw-bold text-primary mb-4">My Interviews</h2>

      {loading && <p>Loading interviews...</p>}

      {error && (
        <div className="alert alert-danger">{error}</div>
      )}

      {!loading && !error && interviews.length === 0 && (
        <div className="alert alert-info">
          You have no scheduled interviews.
        </div>
      )}

      {!loading && interviews.length > 0 && (
        <div className="table-responsive">
          <table className="table table-bordered table-hover align-middle">
            <thead className="table-light">
              <tr>
                <th>Interview ID</th>
                <th>Application ID</th>
                <th>Date</th>
                <th>Time</th>
                <th>Mode</th>
                <th>Location / Meeting Link</th>
                <th>Status</th>
                <th>Remarks</th>
              </tr>
            </thead>

            <tbody>
              {interviews.map((interview) => (
                <tr key={interview.id}>
                  <td>{interview.id}</td>
                  <td>{interview.applicationId}</td>
                  <td>{interview.interviewDate}</td>
                  <td>{interview.interviewTime}</td>
                  <td>{interview.interviewMode}</td>
                  <td>
                    {interview.interviewMode === "ONLINE" &&
                    interview.meetingLink ? (
                      <a
                        href={interview.meetingLink}
                        target="_blank"
                        rel="noreferrer"
                      >
                        Join Meeting
                      </a>
                    ) : (
                      interview.interviewLocation || "N/A"
                    )}
                  </td>
                  <td>
                    <span className="badge bg-primary">
                      {interview.status}
                    </span>
                  </td>
                  <td>{interview.remarks || "N/A"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <button
        className="btn btn-outline-primary mt-3"
        onClick={fetchMyInterviews}
        disabled={loading}
      >
        Refresh Interviews
      </button>
    </div>
  );
}

export default MyInterviews;
