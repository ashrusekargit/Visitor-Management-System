import React, { useEffect, useState } from 'react';
import { VmsApi } from '../services/api';
import { 
  Users, 
  UserCheck, 
  UserX, 
  Building, 
  Briefcase, 
  TrendingUp, 
  ArrowUpRight, 
  CheckCircle2, 
  XCircle,
  Clock,
  QrCode
} from 'lucide-react';

export default function DashboardView({ onSelectVisitor, onOpenCheckIn, onOpenRegister }) {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadStats();
  }, []);

  const loadStats = async () => {
    setLoading(true);
    const data = await VmsApi.getDashboardStats();
    setStats(data);
    setLoading(false);
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[400px]">
        <div className="w-10 h-10 border-4 border-indigo-500/30 border-t-indigo-500 rounded-full animate-spin"></div>
      </div>
    );
  }

  const statCards = [
    { label: "Today's Visitors", value: stats.todaysVisitors, icon: Users, color: 'from-blue-600 to-indigo-600', text: 'text-blue-400' },
    { label: 'Visitors Inside', value: stats.visitorsInside, icon: UserCheck, color: 'from-emerald-600 to-teal-600', text: 'text-emerald-400', badge: 'LIVE TRACK' },
    { label: 'Expected Visitors', value: stats.expectedVisitors, icon: Clock, color: 'from-purple-600 to-indigo-600', text: 'text-purple-400' },
    { label: 'Pending Approvals', value: stats.pendingApprovals, icon: Clock, color: 'from-amber-600 to-orange-600', text: 'text-amber-400' },
    { label: 'Rejected Visitors', value: stats.rejectedVisitors, icon: UserX, color: 'from-rose-600 to-red-600', text: 'text-rose-400' },
    { label: 'Completed Visits', value: stats.completedVisits, icon: CheckCircle2, color: 'from-cyan-600 to-blue-600', text: 'text-cyan-400' },
    { label: 'Departments', value: stats.totalDepartments, icon: Building, color: 'from-slate-700 to-slate-800', text: 'text-slate-300' },
    { label: 'Active Employees', value: stats.totalEmployees, icon: Briefcase, color: 'from-slate-700 to-slate-800', text: 'text-slate-300' }
  ];

  return (
    <div className="space-y-6">
      
      {/* Header Banner */}
      <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-4 p-6 glass-panel rounded-2xl border border-indigo-500/20 bg-gradient-to-r from-indigo-950/40 via-slate-900/80 to-purple-950/40 shadow-xl">
        <div>
          <h1 className="text-2xl font-extrabold text-white tracking-tight flex items-center gap-2">
            Enterprise Visitor Dashboard
            <span className="text-xs bg-indigo-500/20 text-indigo-300 border border-indigo-500/30 px-2.5 py-0.5 rounded-full font-bold uppercase">Real-Time</span>
          </h1>
          <p className="text-xs text-slate-400 mt-1">
            Monitor real-time visitor throughput, security check-ins, department analytics, and host approvals.
          </p>
        </div>
        <div className="flex items-center space-x-3">
          <button
            onClick={onOpenRegister}
            className="px-4 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-xs transition shadow-lg shadow-indigo-600/30 flex items-center space-x-2"
          >
            <Users className="w-4 h-4" />
            <span>+ Register Visitor</span>
          </button>
        </div>
      </div>

      {/* Metrics Grid */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        {statCards.map((card, idx) => {
          const Icon = card.icon;
          return (
            <div key={idx} className="glass-panel p-4 rounded-xl relative overflow-hidden group hover:border-slate-700 transition">
              <div className="flex items-center justify-between">
                <span className="text-xs font-semibold text-slate-400">{card.label}</span>
                <div className={`w-8 h-8 rounded-lg bg-gradient-to-tr ${card.color} flex items-center justify-center text-white shadow-md`}>
                  <Icon className="w-4 h-4" />
                </div>
              </div>
              <div className="mt-3 flex items-baseline justify-between">
                <span className="text-2xl font-black text-white tracking-tight">{card.value}</span>
                {card.badge && (
                  <span className="text-[9px] font-extrabold bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 px-1.5 py-0.5 rounded animate-pulse">
                    {card.badge}
                  </span>
                )}
              </div>
            </div>
          );
        })}
      </div>

      {/* Weekly Trends & Purpose Breakdown */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        
        {/* Weekly Visitor Trends */}
        <div className="lg:col-span-2 glass-panel p-5 rounded-2xl border border-slate-800">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-sm font-bold text-white flex items-center gap-2">
              <TrendingUp className="w-4 h-4 text-indigo-400" />
              Weekly Visitor Traffic Analysis
            </h2>
            <span className="text-xs text-slate-400">Last 7 Days</span>
          </div>

          <div className="h-56 flex items-end justify-between gap-3 pt-6 px-2">
            {stats.weeklyTrends.map((item, idx) => {
              const heightPct = Math.min(100, Math.max(15, (item.totalVisitors / 80) * 100));
              return (
                <div key={idx} className="flex-1 flex flex-col items-center gap-2 group">
                  <div className="text-[10px] text-slate-400 font-bold opacity-0 group-hover:opacity-100 transition">
                    {item.totalVisitors}
                  </div>
                  <div 
                    style={{ height: `${heightPct}%` }}
                    className="w-full max-w-[36px] bg-gradient-to-t from-indigo-900 via-indigo-600 to-indigo-400 rounded-t-lg transition-all duration-500 group-hover:brightness-125 relative shadow-lg shadow-indigo-600/20"
                  >
                  </div>
                  <span className="text-[10px] font-bold text-slate-400">{item.date}</span>
                </div>
              );
            })}
          </div>
        </div>

        {/* Purpose Breakdown */}
        <div className="glass-panel p-5 rounded-2xl border border-slate-800 flex flex-col justify-between">
          <div>
            <h2 className="text-sm font-bold text-white mb-4 flex items-center gap-2">
              <Briefcase className="w-4 h-4 text-purple-400" />
              Visit Purpose Breakdown
            </h2>
            <div className="space-y-3">
              {Object.entries(stats.purposeBreakdown || {}).map(([purpose, count], i) => (
                <div key={i} className="space-y-1">
                  <div className="flex justify-between text-xs font-semibold">
                    <span className="text-slate-300">{purpose}</span>
                    <span className="text-indigo-400 font-bold">{count}%</span>
                  </div>
                  <div className="w-full h-2 bg-slate-800 rounded-full overflow-hidden">
                    <div 
                      style={{ width: `${count}%` }}
                      className="h-full bg-gradient-to-r from-indigo-500 to-purple-500 rounded-full"
                    ></div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="mt-6 pt-4 border-t border-slate-800/80 flex items-center justify-between text-xs text-slate-400">
            <span>Security Threshold</span>
            <span className="text-emerald-400 font-semibold">100% Compliant</span>
          </div>
        </div>
      </div>

    </div>
  );
}
