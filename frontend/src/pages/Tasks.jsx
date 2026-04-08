import { useState, useEffect } from 'react';
import api from '../services/api';

function Tasks() {
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api
      .get('/tasks')
      .then((res) => setTasks(res.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const columns = ['PENDING', 'IN_PROGRESS', 'COMPLETED'];
  const columnLabels = { PENDING: 'Pending', IN_PROGRESS: 'In Progress', COMPLETED: 'Completed' };

  const grouped = columns.reduce((acc, col) => {
    acc[col] = tasks.filter((t) => t.status === col);
    return acc;
  }, {});

  return (
    <div className="page">
      <div className="page-header">
        <h1>Compliance Tasks</h1>
        <button className="btn btn-primary">+ Add Task</button>
      </div>

      {loading ? (
        <p>Loading tasks...</p>
      ) : tasks.length > 0 ? (
        <div className="task-board">
          {columns.map((col) => (
            <div key={col} className="task-column">
              <h3>{columnLabels[col]} ({grouped[col].length})</h3>
              {grouped[col].map((task) => (
                <div key={task.id || task._id} className="task-card">
                  <h4>{task.title}</h4>
                  <p>{task.description}</p>
                  <span className="task-due">
                    Due: {new Date(task.dueDate).toLocaleDateString()}
                  </span>
                </div>
              ))}
            </div>
          ))}
        </div>
      ) : (
        <div className="empty-state">
          <h3>No tasks yet</h3>
          <p>Create your first compliance task to get started.</p>
        </div>
      )}
    </div>
  );
}

export default Tasks;
