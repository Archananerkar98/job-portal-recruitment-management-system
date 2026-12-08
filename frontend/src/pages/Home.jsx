
import {
  FaSearch,
  FaMapMarkerAlt,
  FaBriefcase,
  FaLaptopCode,
  FaChartLine,
  FaBullhorn,
  FaUsers,
  FaBuilding
} from "react-icons/fa";

function Home() {
  const categories = [
    { name: "IT & Software", jobs: "120+ Jobs", icon: <FaLaptopCode /> },
    { name: "Finance", jobs: "80+ Jobs", icon: <FaChartLine /> },
    { name: "Marketing", jobs: "65+ Jobs", icon: <FaBullhorn /> },
    { name: "Human Resources", jobs: "45+ Jobs", icon: <FaUsers /> }
  ];

  const jobs = [
    {
      title: "Java Backend Developer",
      company: "TechNova Solutions",
      location: "Pune, Maharashtra",
      type: "Full Time",
      salary: "₹4–6 LPA"
    },
    {
      title: "React Frontend Developer",
      company: "Digital Solutions",
      location: "Mumbai, Maharashtra",
      type: "Full Time",
      salary: "₹3–5 LPA"
    },
    {
      title: "Full Stack Developer",
      company: "Innovate Technologies",
      location: "Bangalore",
      type: "Remote",
      salary: "₹5–8 LPA"
    }
  ];

  return (
    <>
      <section className="hero-section">
        <div className="container">
          <div className="row align-items-center">
            <div className="col-lg-7">
              <span className="hero-badge">YOUR CAREER STARTS HERE</span>
              <h1 className="display-4 fw-bold mt-4">
                Find Your <span className="text-warning">Dream Job</span>
                <br />Build Your Future
              </h1>
              <p className="lead mt-3">
                Discover thousands of job opportunities and connect
                with companies that match your skills and ambitions.
              </p>

              <div className="search-box mt-4">
                <div className="search-field">
                  <FaSearch />
                  <input placeholder="Job title or keywords" />
                </div>
                <div className="search-field">
                  <FaMapMarkerAlt />
                  <input placeholder="City or location" />
                </div>
                <button className="btn btn-warning fw-bold px-4">
                  Search Jobs
                </button>
              </div>

              <p className="mt-4 small">
                Popular: Java Developer · React Developer · Software Engineer
              </p>
            </div>

            <div className="col-lg-5 text-center mt-5 mt-lg-0">
              <div className="hero-card">
                <FaBriefcase className="hero-icon" />
                <h3 className="fw-bold mt-3">Your Next Opportunity</h3>
                <p>One platform. Thousands of possibilities.</p>
                <div className="hero-stats">
                  <div><h3>1K+</h3><small>Jobs</small></div>
                  <div><h3>500+</h3><small>Companies</small></div>
                  <div><h3>2K+</h3><small>Candidates</small></div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section className="py-5">
        <div className="container">
          <div className="text-center mb-5">
            <span className="section-label">EXPLORE OPPORTUNITIES</span>
            <h2 className="fw-bold mt-2">Popular Job Categories</h2>
            <p className="text-muted">Explore jobs by your area of interest</p>
          </div>

          <div className="row g-4">
            {categories.map((category, index) => (
              <div className="col-md-6 col-lg-3" key={index}>
                <div className="category-card">
                  <div className="category-icon">{category.icon}</div>
                  <h5 className="fw-bold mt-3">{category.name}</h5>
                  <p className="text-muted mb-0">{category.jobs}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="py-5 bg-light">
        <div className="container">
          <div className="d-flex justify-content-between align-items-center mb-4">
            <div>
              <span className="section-label">LATEST OPENINGS</span>
              <h2 className="fw-bold mt-2">Featured Jobs</h2>
            </div>
            <a href="/jobs" className="btn btn-outline-primary">View All Jobs</a>
          </div>

          <div className="row g-4">
            {jobs.map((job, index) => (
              <div className="col-lg-4" key={index}>
                <div className="job-card h-100">
                  <div className="d-flex justify-content-between">
                    <div className="job-company-icon">
                      <FaBuilding />
                    </div>
                    <span className="job-type">{job.type}</span>
                  </div>
                  <h5 className="fw-bold mt-4">{job.title}</h5>
                  <p className="text-muted mb-2">{job.company}</p>
                  <p className="small text-muted">
                    <FaMapMarkerAlt className="me-2" />{job.location}
                  </p>
                  <div className="d-flex justify-content-between align-items-center mt-4">
                    <strong className="text-primary">{job.salary}</strong>
                    <button className="btn btn-outline-primary btn-sm">
                      View Details
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="py-5">
        <div className="container">
          <div className="cta-section text-center">
            <h2 className="fw-bold">Ready to Find Your Dream Job?</h2>
            <p className="mt-3">Create your profile and start applying today.</p>
            <a href="/register" className="btn btn-warning fw-bold px-4 mt-2">
              Get Started
            </a>
          </div>
        </div>
      </section>

      <footer className="footer-section">
        <div className="container text-center">
          <h4 className="fw-bold">JobPortal</h4>
          <p className="mb-0">Connecting talent with opportunity.</p>
          <small>© 2026 JobPortal. All rights reserved.</small>
        </div>
      </footer>
    </>
  );
}

export default Home;
