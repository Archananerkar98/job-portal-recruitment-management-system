
import { useEffect, useState } from "react";
import api from "../services/api";

function RecruiterInterviews() {
  const [applications, setApplications] = useState([]);
  const [interviews, setInterviews] = useState([]);
  const [jobId, setJobId] = useState("");

  const initialFormData = {
    applicationId: "",
    interviewDate: "",
    interviewTime: "",
    interviewMode: "ONLINE",
    interviewLocation: "",
    meetingLink: "",
    remarks: ""
  };

  const [formData, setFormData] = useState(initialFormData);
  const [editingInterviewId, setEditingInterviewId] = useState(null);

  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  // Fetch recruiter interviews
  const fetchInterviews = async () => {
    try {
      const response = await api.get("/interviews");
      setInterviews(response.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load interviews."
      );
    }
  };

  useEffect(() => {
    fetchInterviews();
  }, []);

  // Fetch applications by Job ID
  const fetchApplications = async (e) => {
    e.preventDefault();

    try {
      setLoading(true);
      setError("");
      setMessage("");
      setApplications([]);

      const response = await api.get(
        `/applications/job/${jobId}`
      );

      setApplications(response.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to load applications."
      );
    } finally {
      setLoading(false);
    }
  };

  // Handle form input
  const handleChange = (e) => {
    const { name, value } = e.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value
    }));
  };

  // Reset form
  const resetForm = () => {
    setFormData(initialFormData);
    setEditingInterviewId(null);
  };

  // Schedule or update interview
  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      setSaving(true);
      setError("");
      setMessage("");

      if (
        formData.interviewMode === "ONLINE" &&
        !formData.meetingLink.trim()
      ) {
        setError("Meeting link is required for online interviews.");
        return;
      }

      if (
        formData.interviewMode === "OFFLINE" &&
        !formData.interviewLocation.trim()
      ) {
        setError("Interview location is required for offline interviews.");
        return;
      }

      const payload = {
        applicationId: Number(formData.applicationId),
        interviewDate: formData.interviewDate,
        interviewTime: formData.interviewTime,
        interviewMode: formData.interviewMode,
        interviewLocation: formData.interviewLocation,
        meetingLink: formData.meetingLink,
        remarks: formData.remarks
      };

      let response;

      if (editingInterviewId) {
        response = await api.put(
          `/interviews/${editingInterviewId}`,
          payload
        );

        setMessage(
          `Interview ID ${response.data.id} updated successfully!`
        );
      } else {
        response = await api.post("/interviews", payload);

        setMessage(
          `Interview scheduled successfully! Interview ID: ${response.data.id}`
        );
      }

      resetForm();
      await fetchInterviews();

    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to save interview."
      );
    } finally {
      setSaving(false);
    }
  };

  // Edit interview
  const handleEdit = (interview) => {
    if (
      interview.status === "CANCELLED" ||
      interview.status === "COMPLETED"
    ) {
      setError("Cancelled or completed interviews cannot be edited.");
      return;
    }

    setError("");
    setMessage("");

    setEditingInterviewId(interview.id);

    setFormData({
      applicationId: String(interview.applicationId),
      interviewDate: interview.interviewDate || "",
      interviewTime: interview.interviewTime?.substring(0, 5) || "",
      interviewMode: interview.interviewMode || "ONLINE",
      interviewLocation: interview.interviewLocation || "",
      meetingLink: interview.meetingLink || "",
      remarks: interview.remarks || ""
    });

    window.scrollTo({
      top: 0,
      behavior: "smooth"
    });
  };

  // Cancel interview
  const handleCancel = async (id) => {
    const confirmed = window.confirm(
      "Are you sure you want to cancel this interview?"
    );

    if (!confirmed) {
      return;
    }

    try {
      setError("");
      setMessage("");

      await api.put(`/interviews/${id}/cancel`);

      setMessage(`Interview ID ${id} cancelled successfully!`);

      if (editingInterviewId === id) {
        resetForm();
      }

      await fetchInterviews();

    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to cancel interview."
      );
    }
  };

  // Mark interview as completed
  const handleComplete = async (id) => {
    const confirmed = window.confirm(
      "Mark this interview as completed?"
    );

    if (!confirmed) {
      return;
    }

    try {
      setError("");
      setMessage("");

      await api.put(
        `/interviews/${id}/status`,
        null,
        {
          params: {
            status: "COMPLETED"
          }
        }
      );

      setMessage(`Interview ID ${id} marked as completed!`);

      if (editingInterviewId === id) {
        resetForm();
      }

      await fetchInterviews();

    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to update interview status."
      );
    }
  };

  return (
    <div className="container mt-5 mb-5">

      <h2 className="fw-bold mb-4">
        Recruiter - Interview Management
      </h2>

      {/* Messages */}
      {message && (
        <div className="alert alert-success">
          {message}
        </div>
      )}

      {error && (
        <div className="alert alert-danger">
          {error}
        </div>
      )}

      {/* Search Applications */}
      <div className="card shadow-sm p-4 mb-4">

        <h5 className="fw-bold mb-3">
          Find Candidates
        </h5>

        <form onSubmit={fetchApplications} className="row g-3">

          <div className="col-md-8">
            <label className="form-label">Job ID</label>

            <input
              type="number"
              className="form-control"
              min="1"
              value={jobId}
              onChange={(e) => setJobId(e.target.value)}
              placeholder="Enter Job ID"
              required
            />
          </div>

          <div className="col-md-4 d-flex align-items-end">
            <button
              type="submit"
              className="btn btn-primary w-100"
              disabled={loading}
            >
              {loading ? "Loading..." : "Find Candidates"}
            </button>
          </div>

        </form>
      </div>

      {/* Candidate Applications */}
      {!loading && applications.length > 0 && (
        <div className="card shadow-sm p-4 mb-4">

          <h5 className="fw-bold mb-3">
            Select Candidate
          </h5>

          <div className="table-responsive">
            <table className="table table-bordered table-hover">

              <thead className="table-dark">
                <tr>
                  <th>Application ID</th>
                  <th>Candidate ID</th>
                  <th>Application Status</th>
                  <th>Select</th>
                </tr>
              </thead>

              <tbody>
                {applications.map((application) => (
                  <tr key={application.id}>
                    <td>{application.id}</td>
                    <td>{application.userId}</td>
                    <td>{application.status}</td>

                    <td>
                      <button
                        type="button"
                        className="btn btn-outline-primary btn-sm"
                        onClick={() =>
                          setFormData((previous) => ({
                            ...previous,
                            applicationId: String(application.id)
                          }))
                        }
                      >
                        Select Candidate
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>

            </table>
          </div>
        </div>
      )}

      {/* Schedule / Update Form */}
      <div className="card shadow-sm p-4 mb-5">

        <h5 className="fw-bold mb-4">
          {editingInterviewId
            ? `Update Interview - ID ${editingInterviewId}`
            : "Schedule New Interview"}
        </h5>

        <form onSubmit={handleSubmit}>

          <div className="row g-3">

            <div className="col-md-6">
              <label className="form-label">
                Application ID
              </label>

              <input
                type="number"
                name="applicationId"
                className="form-control"
                value={formData.applicationId}
                onChange={handleChange}
                placeholder="Enter Application ID"
                min="1"
                required
              />
            </div>

            <div className="col-md-6">
              <label className="form-label">
                Interview Date
              </label>

              <input
                type="date"
                name="interviewDate"
                className="form-control"
                value={formData.interviewDate}
                onChange={handleChange}
                min={new Date().toLocaleDateString("en-CA")}
                required
              />
            </div>

            <div className="col-md-6">
              <label className="form-label">
                Interview Time
              </label>

              <input
                type="time"
                name="interviewTime"
                className="form-control"
                value={formData.interviewTime}
                onChange={handleChange}
                required
              />
            </div>

            <div className="col-md-6">
              <label className="form-label">
                Interview Mode
              </label>

              <select
                name="interviewMode"
                className="form-select"
                value={formData.interviewMode}
                onChange={handleChange}
              >
                <option value="ONLINE">Online</option>
                <option value="OFFLINE">Offline</option>
              </select>
            </div>

            {formData.interviewMode === "ONLINE" && (
              <div className="col-12">
                <label className="form-label">
                  Meeting Link
                </label>

                <input
                  type="url"
                  name="meetingLink"
                  className="form-control"
                  value={formData.meetingLink}
                  onChange={handleChange}
                  placeholder="https://meet.google.com/..."
                  required
                />
              </div>
            )}

            {formData.interviewMode === "OFFLINE" && (
              <div className="col-12">
                <label className="form-label">
                  Interview Location
                </label>

                <input
                  type="text"
                  name="interviewLocation"
                  className="form-control"
                  value={formData.interviewLocation}
                  onChange={handleChange}
                  placeholder="Enter office address"
                  required
                />
              </div>
            )}

            <div className="col-12">
              <label className="form-label">
                Remarks
              </label>

              <textarea
                name="remarks"
                className="form-control"
                rows="3"
                value={formData.remarks}
                onChange={handleChange}
                placeholder="Enter interview instructions or remarks"
              />
            </div>

          </div>

          <div className="d-flex gap-2 mt-4">

            <button
              type="submit"
              className="btn btn-success"
              disabled={saving}
            >
              {saving
                ? "Saving..."
                : editingInterviewId
                ? "Update Interview"
                : "Schedule Interview"}
            </button>

            {editingInterviewId && (
              <button
                type="button"
                className="btn btn-secondary"
                onClick={resetForm}
              >
                Clear Edit
              </button>
            )}

          </div>

        </form>
      </div>

      {/* Manage Existing Interviews */}
      <div className="card shadow-sm p-4">

        <div className="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">

          <h5 className="fw-bold mb-0">
            Manage Scheduled Interviews
          </h5>

          <button
            type="button"
            className="btn btn-outline-primary btn-sm"
            onClick={fetchInterviews}
          >
            Refresh
          </button>

        </div>

        {interviews.length === 0 ? (
          <div className="alert alert-info mb-0">
            No interviews found.
          </div>
        ) : (

          <div className="table-responsive">

            <table className="table table-bordered table-hover align-middle">

              <thead className="table-dark">
                <tr>
                  <th>ID</th>
                  <th>Application ID</th>
                  <th>Date</th>
                  <th>Time</th>
                  <th>Mode</th>
                  <th>Status</th>
                  <th>Actions</th>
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
                      <span
                        className={`badge ${
                          interview.status === "SCHEDULED"
                            ? "bg-primary"
                            : interview.status === "COMPLETED"
                            ? "bg-success"
                            : "bg-danger"
                        }`}
                      >
                        {interview.status}
                      </span>
                    </td>

                    <td>
                      <div className="d-flex gap-2 flex-wrap">

                        {interview.status === "SCHEDULED" && (
                          <>
                            <button
                              type="button"
                              className="btn btn-warning btn-sm"
                              onClick={() => handleEdit(interview)}
                            >
                              Edit
                            </button>

                            <button
                              type="button"
                              className="btn btn-success btn-sm"
                              onClick={() => handleComplete(interview.id)}
                            >
                              Complete
                            </button>

                            <button
                              type="button"
                              className="btn btn-danger btn-sm"
                              onClick={() => handleCancel(interview.id)}
                            >
                              Cancel
                            </button>
                          </>
                        )}

                        {interview.status === "COMPLETED" && (
                          <span className="text-success">
                            Completed
                          </span>
                        )}

                        {interview.status === "CANCELLED" && (
                          <span className="text-danger">
                            Cancelled
                          </span>
                        )}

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
  );
}

export default RecruiterInterviews;
