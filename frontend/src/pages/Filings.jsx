import { useState, useEffect } from 'react';
import api from '../services/api';

function Filings() {
  const [filings, setFilings] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api
      .get('/filings')
      .then((res) => setFilings(res.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="page">
      <div className="page-header">
        <h1>Filings Tracker</h1>
        <button className="btn btn-primary">+ New Filing</button>
      </div>

      {loading ? (
        <p>Loading filings...</p>
      ) : filings.length > 0 ? (
        <table className="data-table">
          <thead>
            <tr>
              <th>Filing Type</th>
              <th>Client</th>
              <th>Period</th>
              <th>Due Date</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {filings.map((filing) => (
              <tr key={filing.id || filing._id}>
                <td>{filing.type}</td>
                <td>{filing.clientName || '—'}</td>
                <td>{filing.period}</td>
                <td>{new Date(filing.dueDate).toLocaleDateString()}</td>
                <td>
                  <span className={`badge badge-${filing.status?.toLowerCase()}`}>
                    {filing.status}
                  </span>
                </td>
                <td>
                  <button className="btn btn-sm">View</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      ) : (
        <div className="empty-state">
          <h3>No filings yet</h3>
          <p>Create your first filing to start tracking compliance deadlines.</p>
        </div>
      )}
    </div>
  );
}

export default Filings;
