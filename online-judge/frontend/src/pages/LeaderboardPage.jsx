import { useState, useEffect } from 'react';
import { leaderboardApi } from '../api/client';

export default function LeaderboardPage() {
  const [leaders, setLeaders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchLeaderboard = async () => {
      try {
        setLoading(true);
        const res = await leaderboardApi.getTop();
        setLeaders(res.data);
        setError(null);
      } catch (err) {
        setError('Failed to load leaderboard data.');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchLeaderboard();
  }, []);

  if (loading) {
    return (
      <div className="page-container">
        <div className="loading-container">
          <div className="spinner"></div>
          <span>Loading leaderboard...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="page-container">
      <div className="page-header">
        <h1>Global Leaderboard</h1>
        <p>See how you rank against other developers.</p>
      </div>

      {error && <div className="error-message">{error}</div>}

      <div className="card">
        {leaders.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '2rem', color: 'var(--text-secondary)' }}>
            No users on the leaderboard yet.
          </div>
        ) : (
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th style={{ width: '10%' }}>Rank</th>
                  <th style={{ width: '50%' }}>User</th>
                  <th>Score</th>
                  <th>Problems Solved</th>
                </tr>
              </thead>
              <tbody>
                {leaders.map((user, index) => (
                  <tr key={user.userId || index} className="problem-row">
                    <td>
                      {index === 0 ? '🥇 1' : index === 1 ? '🥈 2' : index === 2 ? '🥉 3' : index + 1}
                    </td>
                    <td className="problem-title">{user.username || `User ${user.userId.substring(0,6)}`}</td>
                    <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 'bold', color: 'var(--accent-green)' }}>
                      {user.score || 0}
                    </td>
                    <td>{user.problemsSolved || 0}</td>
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
