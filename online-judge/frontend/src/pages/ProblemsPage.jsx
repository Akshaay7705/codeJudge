import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { problemApi } from '../api/client';

export default function ProblemsPage() {
  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('ALL');
  const navigate = useNavigate();

  useEffect(() => {
    fetchProblems();
  }, [filter]);

  const fetchProblems = async () => {
    setLoading(true);
    try {
      const params = { page: 0, size: 50 };
      if (filter !== 'ALL') params.difficulty = filter;
      const { data } = await problemApi.getAll(params);
      setProblems(data.content || []);
    } catch (err) {
      console.error('Failed to fetch problems:', err);
    } finally {
      setLoading(false);
    }
  };

  const getDifficultyBadge = (d) => {
    const cls = d === 'EASY' ? 'badge-easy' : d === 'MEDIUM' ? 'badge-medium' : 'badge-hard';
    return <span className={`badge ${cls}`}>{d}</span>;
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <h1>Problems</h1>
        <p>Sharpen your skills with our curated programming challenges</p>
      </div>

      <div className="filters-bar">
        {['ALL', 'EASY', 'MEDIUM', 'HARD'].map(f => (
          <button key={f} className={`filter-btn ${filter === f ? 'active' : ''}`}
            onClick={() => setFilter(f)}>{f === 'ALL' ? '🔥 All' : f}</button>
        ))}
      </div>

      {loading ? (
        <div className="loading-container"><div className="spinner" /> Loading problems...</div>
      ) : (
        <div className="table-container">
          <table>
            <thead>
              <tr>
                <th>#</th>
                <th>Title</th>
                <th>Difficulty</th>
                <th>Test Cases</th>
              </tr>
            </thead>
            <tbody>
              {problems.map((p, i) => (
                <tr key={p.id} className="problem-row" onClick={() => navigate(`/problems/${p.id}`)}>
                  <td style={{color: 'var(--text-muted)', fontFamily: 'var(--font-mono)'}}>{i + 1}</td>
                  <td className="problem-title">{p.title}</td>
                  <td>{getDifficultyBadge(p.difficulty)}</td>
                  <td style={{color: 'var(--text-secondary)'}}>{p.totalTestCases}</td>
                </tr>
              ))}
              {problems.length === 0 && (
                <tr><td colSpan={4} style={{textAlign:'center',color:'var(--text-muted)',padding:'2rem'}}>No problems found</td></tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
