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
  Smartphone,
  User
} from 'lucide-react';

export default function Sidebar({ currentRole, activeTab, setActiveTab, currentUser, onLogout }) {
  const roleBadges = {
    'SUPER_ADMIN': { label: 'Super Admin', color: 'bg-purple-500/20 text-purple-300 border-purple-500/40' },
    'ADMIN': { label: 'Admin / Receptionist', color: 'bg-blue-500/20 text-blue-300 border-blue-500/40' },
    'SECURITY': { label: 'Security Guard', color: 'bg-amber-500/20 text-amber-300 border-amber-500/40' },
    'EMPLOYEE': { label: 'Host Employee', color: 'bg-emerald-500/20 text-emerald-300 border-emerald-500/40' },
    'KIOSK': { label: 'Lobby Kiosk', color: 'bg-pink-500/20 text-pink-300 border-pink-500/40' }
  };

  const navItems = [
    { id: 'dashboard', label: 'Dashboard', icon: BarChart3, roles: ['SUPER_ADMIN', 'ADMIN', 'SECURITY', 'EMPLOYEE'] },
    { id: 'visitors', label: 'Visitors Hub', icon: Users, roles: ['SUPER_ADMIN', 'ADMIN', 'SECURITY', 'EMPLOYEE'] },
    { id: 'security', label: 'Security Console', icon: QrCode, roles: ['SUPER_ADMIN', 'ADMIN', 'SECURITY'] },
    { id: 'kiosk', label: 'Self Kiosk Mode', icon: Smartphone, roles: ['SUPER_ADMIN', 'ADMIN', 'KIOSK'] },
    { id: 'meetings', label: 'Meetings', icon: Calendar, roles: ['SUPER_ADMIN', 'ADMIN', 'EMPLOYEE'] },
    { id: 'blacklist', label: 'Blacklist Directory', icon: UserX, roles: ['SUPER_ADMIN', 'ADMIN', 'SECURITY'] },
    { id: 'reports', label: 'Analytics & Reports', icon: Building2, roles: ['SUPER_ADMIN', 'ADMIN'] }
  ];

  // Role Normalization (strip ROLE_ prefix if present)
  const normalizeRole = (r) => {
    if (!r) return 'SUPER_ADMIN';
    const str = String(r).toUpperCase().replace('ROLE_', '');
    return roleBadges[str] ? str : 'SUPER_ADMIN';
  };

  const rawRole = (currentUser?.roles && currentUser?.roles[0]) || currentUser?.role || currentRole || 'SUPER_ADMIN';
  const userRole = normalizeRole(rawRole);
  const activeRoleBadge = roleBadges[userRole] || roleBadges['SUPER_ADMIN'];
  
  // Filter nav items based on normalized role
  const visibleNavItems = navItems.filter(item => item.roles.includes(userRole));

  return (
    <aside className="w-64 bg-slate-950/95 border-r border-slate-800 flex flex-col h-screen fixed left-0 top-0 z-40 select-none glass-panel">
      
      {/* Brand Header */}
      <div className="p-5 border-b border-slate-800/80 flex items-center space-x-3">
        <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-purple-600 via-indigo-600 to-indigo-500 flex items-center justify-center shadow-lg shadow-indigo-500/30 shrink-0">
          <ShieldCheck className="w-6 h-6 text-white" />
        </div>
        <div>
          <span className="font-black text-base text-white tracking-tight flex items-center gap-1">
            ENTERPRISE <span className="text-indigo-400">VMS</span>
          </span>
          <span className="text-[9px] text-slate-400 block -mt-0.5 font-bold uppercase tracking-wider">
            Visitor Management System
          </span>
        </div>
      </div>

      {/* Navigation Menu List */}
      <div className="flex-1 px-3 py-4 space-y-1.5 overflow-y-auto">
        <div className="text-[10px] font-extrabold uppercase tracking-wider text-slate-500 px-3 pb-1">
          Navigation Menu
        </div>
        {visibleNavItems.map(item => {
          const Icon = item.icon;
          const isActive = activeTab === item.id;
          return (
            <button
              key={item.id}
              onClick={() => setActiveTab(item.id)}
              className={`w-full flex items-center space-x-3 px-3.5 py-2.5 rounded-xl text-xs font-semibold transition-all duration-150 cursor-pointer ${
                isActive 
                  ? 'bg-gradient-to-r from-indigo-600 to-purple-600 text-white shadow-lg shadow-indigo-600/30 font-bold' 
                  : 'text-slate-400 hover:text-slate-200 hover:bg-slate-900/80'
              }`}
            >
              <Icon className={`w-4 h-4 ${isActive ? 'text-white' : 'text-slate-400'}`} />
              <span>{item.label}</span>
            </button>
          );
        })}
      </div>

      {/* Logged-In User Profile Card & Fixed Role Badge */}
      <div className="p-3 border-t border-slate-800/80 space-y-2.5 bg-slate-950/80">
        
        {/* Active Logged-In Role Badge (No Persona Switcher Dropdown) */}
        <div className="p-2 rounded-xl bg-slate-900/80 border border-slate-800 flex items-center justify-between">
          <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider">Logged Role</span>
          <span className={`px-2.5 py-0.5 rounded-md border text-[10px] font-extrabold uppercase tracking-wider ${activeRoleBadge.color}`}>
            {activeRoleBadge.label}
          </span>
        </div>

        {/* User Profile Card & Sign Out Button */}
        <div className="flex items-center justify-between p-2.5 rounded-xl bg-slate-900 border border-slate-800">
          <div className="flex items-center space-x-2.5 truncate">
            <div className="w-8 h-8 rounded-lg bg-indigo-600/30 border border-indigo-500/40 flex items-center justify-center text-indigo-300 font-bold text-xs shrink-0">
              <User className="w-4 h-4" />
            </div>
            <div className="truncate">
              <div className="text-xs font-bold text-white truncate">{currentUser?.fullName || 'Enterprise User'}</div>
              <div className="text-[10px] text-slate-400 truncate">{currentUser?.email || 'user@vms-enterprise.com'}</div>
            </div>
          </div>

          <button
            onClick={onLogout}
            className="p-1.5 rounded-lg text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 transition cursor-pointer"
            title="Sign Out"
          >
            <LogOut className="w-4 h-4" />
          </button>
        </div>

      </div>

    </aside>
  );
}
