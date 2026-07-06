import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { userApi, leaderboardApi } from '../api/client';

export default function ProfilePage() {
  const { user } = useAuth();
  const [profileData, setProfileData] = useState(null);
  const [leaderboardData, setLeaderboardData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (!user) return;

    const fetchProfile = async () => {
      try {
        setLoading(true);
        // We fetch both user profile and their leaderboard standing
        const [profileRes, leaderboardRes] = await Promise.all([
          userApi.getProfile(user.id).catch(() => ({ data: {} })),
          leaderboardApi.getUser(user.id).catch(() => ({ data: {} }))
        ]);
        
        setProfileData(profileRes.data);
        setLeaderboardData(leaderboardRes.data);
        setError(null);
      } catch (err) {
        setError('Failed to load profile data.');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchProfile();
  }, [user]);

  if (loading) {
    return (
      <div className="page-container">
        <div className="loading-container">
          <div className="spinner"></div>
          <span>Loading profile...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="page-container">
      <div className="page-header">
        <h1>My Profile</h1>
        <p>Manage your account and view your coding statistics.</p>
      </div>

      {error && <div className="error-message">{error}</div>}

      <div className="split-layout" style={{ gridTemplateColumns: '1fr' }}>
        <div className="card-glass">
          <div style={{ marginBottom: '2rem', display: 'flex', alignItems: 'center', gap: '1.5rem' }}>
            <div style={{ 
              width: '80px', height: '80px', borderRadius: '50%', 
              background: 'linear-gradient(135deg, var(--accent-purple), var(--accent-blue))',
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              fontSize: '2rem', fontWeight: 'bold', color: 'white'
            }}>
              {user?.username?.charAt(0).toUpperCase() || 'U'}
            </div>
            <div>
              <h2 style={{ fontSize: '1.5rem', fontWeight: 'bold' }}>{user?.username}</h2>
              <p style={{ color: 'var(--text-secondary)' }}>{user?.email}</p>
              <div style={{ marginTop: '0.5rem' }}>
                <span className="badge badge-pending">Developer</span>
              </div>
            </div>
          </div>

          <h3 style={{ marginBottom: '1rem', borderBottom: '1px solid var(--border-color)', paddingBottom: '0.5rem' }}>
            Coding Statistics
          </h3>
          
          <div className="stats-grid">
            <div className="stat-card">
              <div className="stat-value">{leaderboardData?.score || 0}</div>
              <div className="stat-label">Total Score</div>
            </div>
            <div className="stat-card">
              <div className="stat-value">{leaderboardData?.problemsSolved || 0}</div>
              <div className="stat-label">Problems Solved</div>
            </div>
            <div className="stat-card">
              <div className="stat-value">#{leaderboardData?.rank || '-'}</div>
              <div className="stat-label">Global Rank</div>
            </div>
          </div>
          
          <div style={{ marginTop: '2rem' }}>
            <button className="btn btn-primary" onClick={() => alert('Feature coming soon!')}>
              Edit Profile
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
