import { NavLink, useNavigate } from 'react-router-dom';
import { Bell, CalendarCheck2, FileText, Home, LogOut, PlusCircle } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Sidebar({ open, onClose }) {
  const { logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <aside className={`sidebar ${open ? 'open' : ''}`}>
      <div>
        <div className="sidebar-brand">
          <div className="brand-icon">
            <CalendarCheck2 size={20} />
          </div>
          <div>
            <div className="brand-title">TithiTrack</div>
            <div className="brand-tagline">Never miss a date. Never miss a renewal.</div>
          </div>
        </div>

        <nav className="sidebar-nav">
          <NavLink to="/dashboard" onClick={onClose} className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <Home size={18} />
            <span>Dashboard</span>
          </NavLink>
          <NavLink to="/documents" end onClick={onClose} className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <FileText size={18} />
            <span>Documents</span>
          </NavLink>
          <NavLink to="/documents/new" onClick={onClose} className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <PlusCircle size={18} />
            <span>Add Document</span>
          </NavLink>
          <NavLink to="/reminders" onClick={onClose} className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <Bell size={18} />
            <span>Reminders</span>
          </NavLink>
        </nav>
      </div>

      <div>
        <button type="button" className="nav-item" onClick={handleLogout}>
          <LogOut size={18} />
          <span>Logout</span>
        </button>
      </div>
    </aside>
  );
}
