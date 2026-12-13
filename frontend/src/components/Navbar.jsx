import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Bell, Menu, Search } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { getInitials } from '../utils/constants';

export default function Navbar({ onMenuClick }) {
  const { user } = useAuth();
  const [query, setQuery] = useState('');
  const navigate = useNavigate();

  const handleSearch = (e) => {
    e.preventDefault();
    navigate(`/documents?search=${encodeURIComponent(query.trim())}`);
  };

  return (
    <header className="topbar">
      <div className="topbar-left">
        <button type="button" className="mobile-menu-btn" onClick={onMenuClick} aria-label="Toggle menu">
          <Menu size={20} />
        </button>
        <form className="topbar-search" onSubmit={handleSearch}>
          <Search size={16} />
          <input
            type="text"
            placeholder="Search documents..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
        </form>
      </div>

      <div className="topbar-right">
        <button type="button" className="icon-btn" onClick={() => navigate('/reminders')} aria-label="Reminders">
          <Bell size={19} />
        </button>
        <div className="user-pill">
          <div className="user-avatar">{getInitials(user?.name)}</div>
          <span className="user-name">{user?.name || 'User'}</span>
        </div>
      </div>
    </header>
  );
}
