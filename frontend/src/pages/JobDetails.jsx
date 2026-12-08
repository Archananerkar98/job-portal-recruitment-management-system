
import { useEffect, useState } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import api from "../services/api";

function JobDetails() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [job, setJob] = useState(null);
  const [coverLetter, setCoverLetter] = useState("");
  const [resumeFileName, setResumeFileName] = useState("");

  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  useEffect(() => {
    const fetchJob = async () => {
      try {
        const response = await api.get(`/jobs/${id}`);
        setJob(response.data);
      } catch (err) {
        setError("Unable to load job details.");
      } finally {
        setLoading(false);
      }
    };

    fetchJob();
  }, [id]);

  const handleApply = async (e) => {
    e.preventDefault();

    const token = localStorage.getItem("token");

    if (!token) {
      alert("Please login as a Job Seeker to apply.");
      navigate("/login");
      return;
    }

    if (!coverLetter.trim() || !resumeFileName.trim()) {
      setMessage("Please fill all application fields.");
      return;
    }

    setSubmitting(true);
    setMessage("");

    try {
      const response = await api.post("/applications", {
        jobId: Number(id),
        coverLetter: coverLetter,
        resumeFileName: resumeFileName
      });

      setMessage("Application submitted successfully!");

      setCoverLetter("");
      setResumeFileName("");

    } catch (err) {
      setMessage(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Unable to submit application. Please check your login and try again."
      );
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return <div className="container py-5">Loading job details...</div>;
  }

  if (error || !job) {
    return (
      <div className="container py-5">
        <h4 className="text-danger">{error || "Job not found."}</h4>
        <Link to="/jobs" className="btn btn-primary mt-3">
          Back to Jobs
        </Link>
      </div>
    );
  }

  return (
    <div className="container py-5">
      <div className="card shadow-sm border-0 p-4">

        <span className="badge bg-success mb-3 align-self-start">
          {job.status}
        </span>

        <h2 className="fw-bold">{job.title}</h2>

        <h5 className="text-primary mb-4">
          {job.companyName}
        </h5>

        <hr />

        <h5 className="fw-bold">Job Description</h5>
        <p className="text-muted">{job.description}</p>

        <h5 className="fw-bold mt-3">Job Information</h5>

        <p>📍 Location: {job.location}</p>
        <p>💼 Employment Type: {job.employmentType}</p>
        <p>⭐ Experience: {job.experience}</p>

        <h4 className="text-success fw-bold mt-3">
          Salary: ₹{Number(job.salary).toLocaleString("en-IN")}
        </h4>

        <hr className="my-4" />

        <h4 className="fw-bold mb-3">Apply for this Job</h4>

        {message && (
          <div className="alert alert-info">
            {message}
          </div>
        )}

        <form onSubmit={handleApply}>

          <div className="mb-3">
            <label className="form-label fw-semibold">
              Cover Letter
            </label>

            <textarea
              className="form-control"
              rows="5"
              placeholder="Write your cover letter..."
              value={coverLetter}
              onChange={(e) => setCoverLetter(e.target.value)}
            />
          </div>

          <div className="mb-3">
            <label className="form-label fw-semibold">
              Resume File Name
            </label>

            <input
              type="text"
              className="form-control"
              placeholder="Example: Archana_Resume.pdf"
              value={resumeFileName}
              onChange={(e) => setResumeFileName(e.target.value)}
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary px-5"
            disabled={submitting}
          >
            {submitting ? "Submitting..." : "Apply Now"}
          </button>

        </form>

        <Link
          to="/jobs"
          className="btn btn-outline-primary mt-4 align-self-start"
        >
          Back to Jobs
        </Link>

      </div>
    </div>
  );
}

export default JobDetails;
