import { Link } from 'react-router-dom';

function Home() {
  return (
    <div className="page home-page">
      <section className="hero">
        <h1>Smart CA, Tax & Compliance Automation Portal</h1>
        <p className="hero-subtitle">
          The all-in-one platform for Chartered Accountants to manage clients,
          documents, compliance tasks, and filings — efficiently and securely.
        </p>
        <div className="hero-actions">
          <Link to="/register" className="btn btn-primary">
            Get Started
          </Link>
          <Link to="/login" className="btn btn-outline">
            Sign In
          </Link>
        </div>
      </section>

      <section className="features">
        <h2>Key Features</h2>
        <div className="features-grid">
          <div className="feature-card">
            <h3>Client Management</h3>
            <p>
              Organize and manage all your clients in one place. Track contact
              details, documents, and compliance status.
            </p>
          </div>
          <div className="feature-card">
            <h3>Document Management</h3>
            <p>
              Securely upload, store, and share documents with clients. Supports
              all common file formats.
            </p>
          </div>
          <div className="feature-card">
            <h3>Compliance Tasks</h3>
            <p>
              Stay on top of deadlines with automated task tracking. Never miss a
              compliance due date again.
            </p>
          </div>
          <div className="feature-card">
            <h3>Filing Tracker</h3>
            <p>
              Track GST, ITR, TDS, and other filings with real-time status
              updates and deadline reminders.
            </p>
          </div>
        </div>
      </section>
    </div>
  );
}

export default Home;
