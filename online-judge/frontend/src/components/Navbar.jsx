import { Link, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout, isAuthenticated } = useAuth();
  const location = useLocation();
  const isActive = (path) => location.pathname === path ? 'active' : '';

  return (
    <nav className="navbar">
      <Link to="/" className="navbar-brand">
        <span>⚡ CodeJudge</span>
      </Link>
      <div className="navbar-links">
        <Link to="/problems" className={isActive('/problems')}>Problems</Link>
        <Link to="/leaderboard" className={isActive('/leaderboard')}>Leaderboard</Link>
        {isAuthenticated ? (
          <>
            <Link to="/history" className={isActive('/history')}>History</Link>
            <Link to="/profile" className={isActive('/profile')}>Profile</Link>
            <button onClick={logout} style={{color: 'var(--accent-red)'}}>Logout</button>
          </>
        ) : (
          <>
            <Link to="/login" className={isActive('/login')}>Login</Link>
            <Link to="/register" className={`btn btn-primary btn-sm`} style={{marginLeft:'0.5rem'}}>Sign Up</Link>
          </>
        )}
      </div>
    </nav>
  );
}
