import { useState, useEffect } from 'react';
import api from '../services/api';

function Dashboard() {
  const user = JSON.parse(localStorage.getItem('user') || '{}');
  const [stats, setStats] = useState({
    clients: 0,
    documents: 0,
    pendingTasks: 0,
    upcomingFilings: 0,
  });

  useEffect(() => {
    // Fetch dashboard stats when API is ready
    api
      .get('/dashboard/stats')
      .then((res) => setStats(res.data))
      .catch(() => {
        // API not ready yet, keep defaults
      });
  }, []);

  return (
    <div className="page">
      <h1>Dashboard</h1>
      <p className="page-subtitle">Welcome back, {user.name || 'User'}!</p>

      <div className="stats-grid">
        <div className="stat-card">
          <h3>{stats.clients}</h3>
          <p>Total Clients</p>
        </div>
        <div className="stat-card">
          <h3>{stats.documents}</h3>
          <p>Documents</p>
        </div>
        <div className="stat-card">
          <h3>{stats.pendingTasks}</h3>
          <p>Pending Tasks</p>
        </div>
        <div className="stat-card">
          <h3>{stats.upcomingFilings}</h3>
          <p>Upcoming Filings</p>
        </div>
      </div>

      <section className="dashboard-section">
        <h2>Recent Activity</h2>
        <p className="placeholder-text">
          Recent activity will appear here once you start managing clients and
          tasks.
        </p>
      </section>
    </div>
  );
}

export default Dashboard;
