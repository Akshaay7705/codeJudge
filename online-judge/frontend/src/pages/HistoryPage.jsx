import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { submissionApi } from '../api/client';
import { Link } from 'react-router-dom';

export default function HistoryPage() {
  const { user } = useAuth();
  const [submissions, setSubmissions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (!user) return;
    
    const fetchHistory = async () => {
      try {
        setLoading(true);
        const res = await submissionApi.getByUser(user.id);
        setSubmissions(res.data);
        setError(null);
      } catch (err) {
        setError('Failed to load submission history.');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchHistory();
  }, [user]);

  const getStatusBadge = (status) => {
    switch (status) {
      case 'ACCEPTED': return <span className="badge badge-accepted">Accepted</span>;
      case 'WRONG_ANSWER': return <span className="badge badge-wrong">Wrong Answer</span>;
      case 'TIME_LIMIT_EXCEEDED': return <span className="badge badge-tle">Time Limit</span>;
      case 'RUNTIME_ERROR':
      case 'COMPILATION_ERROR': return <span className="badge badge-error">Error</span>;
      default: return <span className="badge badge-pending">Pending</span>;
    }
  };

  if (loading) {
    return (
      <div className="page-container">
        <div className="loading-container">
          <div className="spinner"></div>
          <span>Loading your history...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="page-container">
      <div className="page-header">
        <h1>Submission History</h1>
        <p>Review your past code submissions and results.</p>
      </div>

      {error && <div className="error-message">{error}</div>}

      <div className="card">
        {submissions.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '2rem', color: 'var(--text-secondary)' }}>
            You haven't made any submissions yet.
          </div>
        ) : (
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>Submission ID</th>
                  <th>Problem ID</th>
                  <th>Language</th>
                  <th>Status</th>
                  <th>Execution Time</th>
                  <th>Submitted At</th>
                </tr>
              </thead>
              <tbody>
                {submissions.map((sub) => (
                  <tr key={sub.id} className="problem-row">
                    <td style={{ fontFamily: 'var(--font-mono)' }}>#{sub.id.substring(0, 8)}</td>
                    <td>
                      <Link to={`/problems/${sub.problemId}`} className="problem-title">
                        {sub.problemId}
                      </Link>
                    </td>
                    <td style={{ textTransform: 'capitalize' }}>{sub.language.toLowerCase()}</td>
                    <td>{getStatusBadge(sub.status)}</td>
                    <td style={{ fontFamily: 'var(--font-mono)' }}>
                      {sub.executionTimeMs != null ? `${sub.executionTimeMs}ms` : '-'}
                    </td>
                    <td>{new Date(sub.submittedAt).toLocaleString()}</td>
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
