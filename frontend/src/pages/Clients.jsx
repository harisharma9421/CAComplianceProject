import { useState, useEffect } from 'react';
import api from '../services/api';

function Clients() {
  const [clients, setClients] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api
      .get('/clients')
      .then((res) => setClients(res.data))
      .catch(() => {
        // API not ready yet
      })
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="page">
      <div className="page-header">
        <h1>Clients</h1>
        <button className="btn btn-primary">+ Add Client</button>
      </div>

      {loading ? (
        <p>Loading clients...</p>
      ) : clients.length > 0 ? (
        <table className="data-table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Email</th>
              <th>Phone</th>
              <th>PAN</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {clients.map((client) => (
              <tr key={client.id || client._id}>
                <td>{client.name}</td>
                <td>{client.email}</td>
                <td>{client.phone}</td>
                <td>{client.pan}</td>
                <td>
                  <span className={`badge badge-${client.status?.toLowerCase()}`}>
                    {client.status || 'Active'}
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
          <h3>No clients yet</h3>
          <p>Add your first client to get started.</p>
        </div>
      )}
    </div>
  );
}

export default Clients;
