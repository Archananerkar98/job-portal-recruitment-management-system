
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";

function Jobs() {
  const navigate = useNavigate();

  const [jobs, setJobs] = useState([]);
  const [searchTitle, setSearchTitle] = useState("");
  const [searchLocation, setSearchLocation] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchJobs = async () => {
      try {
        const response = await api.get("/jobs");
        setJobs(response.data);
      } catch (err) {
        setError(
          err.response?.status === 401
            ? "Please login to view jobs."
            : "Unable to load jobs. Please try again."
        );
      } finally {
        setLoading(false);
      }
    };

    fetchJobs();
  }, []);

  const filteredJobs = jobs.filter((job) => {
    const titleMatch = job.title
      ?.toLowerCase()
      .includes(searchTitle.toLowerCase());

    const locationMatch = job.location
      ?.toLowerCase()
      .includes(searchLocation.toLowerCase());

    return titleMatch && locationMatch;
  });

  if (loading) {
    return <div className="container py-5">Loading jobs...</div>;
  }

  if (error) {
    return <div className="container py-5 text-danger">{error}</div>;
  }

  return (
    <div className="container py-5">
      <h2 className="fw-bold mb-2">Explore Jobs</h2>

      <p className="text-muted mb-4">
        Find your next career opportunity.
      </p>

      {/* Search and Location Filter */}
      <div className="row g-3 mb-4">
        <div className="col-md-6">
          <input
            type="text"
            className="form-control form-control-lg"
            placeholder="Search by job title..."
            value={searchTitle}
            onChange={(e) => setSearchTitle(e.target.value)}
          />
        </div>

        <div className="col-md-6">
          <input
            type="text"
            className="form-control form-control-lg"
            placeholder="Filter by location..."
            value={searchLocation}
            onChange={(e) => setSearchLocation(e.target.value)}
          />
        </div>
      </div>

      <p className="text-muted">
        Showing {filteredJobs.length} jobs
      </p>

      {/* Job Cards */}
      <div className="row g-4">
        {filteredJobs.length > 0 ? (
          filteredJobs.map((job) => (
            <div className="col-md-6 col-lg-4" key={job.id}>
              <div className="card h-100 shadow-sm border-0 p-3">
                <div className="card-body">

                  <span className="badge bg-success mb-3">
                    {job.status}
                  </span>

                  <h5 className="fw-bold">
                    {job.title}
                  </h5>

                  <p className="text-primary fw-semibold">
                    {job.companyName}
                  </p>

                  <p className="text-muted">
                    {job.description}
                  </p>

                  <p>📍 {job.location}</p>
                  <p>💼 {job.employmentType}</p>
                  <p>⭐ {job.experience}</p>

                  <h5 className="text-success fw-bold">
                    ₹{Number(job.salary).toLocaleString("en-IN")}
                  </h5>

                  <button
                    className="btn btn-primary w-100 mt-3"
                    onClick={() => navigate(`/jobs/${job.id}`)}
                  >
                    View Details
                  </button>

                </div>
              </div>
            </div>
          ))
        ) : (
          <div className="col-12 text-center py-5">
            <h5>No jobs found</h5>
            <p className="text-muted">
              Try another job title or location.
            </p>
          </div>
        )}
      </div>
    </div>
  );
}

export default Jobs;
