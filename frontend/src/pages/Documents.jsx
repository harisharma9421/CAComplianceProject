import { useState, useEffect } from 'react';
import api from '../services/api';

function Documents() {
  const [documents, setDocuments] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api
      .get('/documents')
      .then((res) => setDocuments(res.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="page">
      <div className="page-header">
        <h1>Documents</h1>
        <button className="btn btn-primary">+ Upload Document</button>
      </div>

      {loading ? (
        <p>Loading documents...</p>
      ) : documents.length > 0 ? (
        <table className="data-table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Client</th>
              <th>Type</th>
              <th>Uploaded</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {documents.map((doc) => (
              <tr key={doc.id || doc._id}>
                <td>{doc.name}</td>
                <td>{doc.clientName || '—'}</td>
                <td>{doc.type}</td>
                <td>{new Date(doc.createdAt).toLocaleDateString()}</td>
                <td>
                  <button className="btn btn-sm">Download</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      ) : (
        <div className="empty-state">
          <h3>No documents yet</h3>
          <p>Upload your first document to get started.</p>
        </div>
      )}
    </div>
  );
}

export default Documents;
