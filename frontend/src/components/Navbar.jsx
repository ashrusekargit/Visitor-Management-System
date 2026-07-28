import React from 'react';
import { 
  ShieldCheck, 
  Users, 
  Building2, 
  QrCode, 
  UserX, 
  BarChart3, 
  Calendar, 
  LogOut, 
  Bell, 
  Smartphone,
  ChevronDown
} from 'lucide-react';

export default function Navbar({ currentRole, setCurrentRole, activeTab, setActiveTab, currentUser, onLogout }) {
  const roles = [
    { id: 'SUPER_ADMIN', label: 'Super Admin', color: 'bg-purple-500/20 text-purple-400 border-purple-500/30' },
    { id: 'ADMIN', label: 'Admin / Receptionist', color: 'bg-blue-500/20 text-blue-400 border-blue-500/30' },
    { id: 'SECURITY', label: 'Security Guard', color: 'bg-amber-500/20 text-amber-400 border-amber-500/30' },
    { id: 'EMPLOYEE', label: 'Host Employee', color: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/30' },
    { id: 'KIOSK', label: 'Self Check-in Kiosk', color: 'bg-pink-500/20 text-pink-400 border-pink-500/30' }
  ];

  const navItems = [
    { id: 'dashboard', label: 'Dashboard', icon: BarChart3, roles: ['SUPER_ADMIN', 'ADMIN', 'SECURITY', 'EMPLOYEE'] },
    { id: 'visitors', label: 'Visitors Hub', icon: Users, roles: ['SUPER_ADMIN', 'ADMIN', 'SECURITY', 'EMPLOYEE'] },
    { id: 'security', label: 'Security Console', icon: QrCode, roles: ['SUPER_ADMIN', 'ADMIN', 'SECURITY'] },
    { id: 'kiosk', label: 'Self Kiosk Mode', icon: Smartphone, roles: ['SUPER_ADMIN', 'ADMIN', 'KIOSK'] },
    { id: 'meetings', label: 'Meetings', icon: Calendar, roles: ['SUPER_ADMIN', 'ADMIN', 'EMPLOYEE'] },
    { id: 'blacklist', label: 'Blacklist Directory', icon: UserX, roles: ['SUPER_ADMIN', 'ADMIN', 'SECURITY'] },
    { id: 'reports', label: 'Analytics & Reports', icon: Building2, roles: ['SUPER_ADMIN', 'ADMIN'] }
  ];

  const visibleNavItems = navItems.filter(item => item.roles.includes(currentRole));

  return (
    <header className="sticky top-0 z-40 glass-panel border-b border-slate-800">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          
          {/* Logo & Brand */}
          <div className="flex items-center space-x-3">
            <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-indigo-600 via-indigo-500 to-purple-500 flex items-center justify-center shadow-lg shadow-indigo-500/30">
              <ShieldCheck className="w-6 h-6 text-white" />
            </div>
            <div>
              <span className="font-extrabold text-lg text-white tracking-tight flex items-center gap-1.5">
                ENTERPRISE <span className="text-indigo-400">VMS</span>
              </span>
              <span className="text-[10px] text-slate-400 block -mt-1 font-semibold uppercase tracking-wider">
                Visitor Management System v1.0
              </span>
            </div>
          </div>

          {/* Navigation Links */}
          <nav className="hidden md:flex items-center space-x-1">
            {visibleNavItems.map(item => {
              const Icon = item.icon;
              const isActive = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => setActiveTab(item.id)}
                  className={`flex items-center space-x-2 px-3.5 py-2 rounded-lg text-xs font-semibold transition-all duration-200 ${
                    isActive 
                      ? 'bg-indigo-600/30 text-indigo-300 border border-indigo-500/40 shadow-sm' 
                      : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
                  }`}
                >
                  <Icon className={`w-4 h-4 ${isActive ? 'text-indigo-400' : 'text-slate-400'}`} />
                  <span>{item.label}</span>
                </button>
              );
            })}
          </nav>

          {/* Role Switcher, Profile & Logout */}
          <div className="flex items-center space-x-3">
            <div className="relative group">
              <div className="flex items-center space-x-2 px-3 py-1.5 rounded-lg border text-xs font-medium cursor-pointer transition-all bg-slate-900/80 border-slate-700 hover:border-slate-600">
                <span className="text-slate-400">Role:</span>
                <span className={`px-2 py-0.5 rounded border text-[11px] font-bold uppercase tracking-wider ${roles.find(r => r.id === currentRole)?.color}`}>
                  {roles.find(r => r.id === currentRole)?.label}
                </span>
                <ChevronDown className="w-3.5 h-3.5 text-slate-400" />
              </div>

              {/* Role Dropdown */}
              <div className="absolute right-0 mt-1 w-56 glass-panel rounded-xl shadow-2xl border border-slate-800 hidden group-hover:block p-1.5 z-50 animate-in fade-in zoom-in-95">
                <div className="text-[10px] font-bold text-slate-500 px-3 py-1.5 uppercase tracking-wider">Switch Active Persona</div>
                {roles.map(r => (
                  <button
                    key={r.id}
                    onClick={() => {
                      setCurrentRole(r.id);
                      if (r.id === 'KIOSK') setActiveTab('kiosk');
                      else if (r.id === 'SECURITY') setActiveTab('security');
                      else setActiveTab('dashboard');
                    }}
                    className={`w-full text-left px-3 py-2 text-xs rounded-lg font-medium transition flex items-center justify-between ${
                      currentRole === r.id ? 'bg-indigo-600/20 text-indigo-300 font-bold' : 'text-slate-300 hover:bg-slate-800/80'
                    }`}
                  >
                    <span>{r.label}</span>
                    {currentRole === r.id && <span className="w-2 h-2 rounded-full bg-indigo-500 animate-pulse"></span>}
                  </button>
                ))}
              </div>
            </div>

            {/* Logout Button */}
            <button
              onClick={onLogout}
              className="px-3 py-1.5 rounded-lg glass-card text-xs font-semibold text-rose-400 hover:text-white hover:bg-rose-600/20 border border-rose-500/30 transition flex items-center space-x-1.5"
              title="Sign Out"
            >
              <LogOut className="w-3.5 h-3.5" />
              <span className="hidden sm:inline">Sign Out</span>
            </button>
          </div>
        </div>
      </div>
    </header>
  );
}
