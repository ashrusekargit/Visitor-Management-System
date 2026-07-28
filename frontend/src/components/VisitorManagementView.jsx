import React, { useState } from 'react';
import { 
  Search, 
  Filter, 
  UserCheck, 
  UserX, 
  QrCode, 
  Printer, 
  CheckCircle2, 
  Clock, 
  AlertTriangle,
  Building,
  Phone,
  Mail,
  ShieldAlert
} from 'lucide-react';

export default function VisitorManagementView({ 
  visitors, 
  onApprove, 
  onReject, 
  onCheckIn, 
  onCheckOut, 
  onPrintPass,
  onOpenRegister 
}) {
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedStatus, setSelectedStatus] = useState('ALL');

  const filteredVisitors = visitors.filter(v => {
    const matchesSearch = 
      v.fullName.toLowerCase().includes(searchTerm.toLowerCase()) ||
      v.mobile.includes(searchTerm) ||
      (v.companyName && v.companyName.toLowerCase().includes(searchTerm.toLowerCase())) ||
      (v.purpose && v.purpose.toLowerCase().includes(searchTerm.toLowerCase()));

    const matchesStatus = selectedStatus === 'ALL' || v.status === selectedStatus;
    return matchesSearch && matchesStatus;
  });

  const getStatusBadge = (status) => {
    switch (status) {
      case 'CHECKED_IN':
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 flex items-center gap-1"><span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-ping"></span>Checked In</span>;
      case 'APPROVED':
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-blue-500/20 text-blue-400 border border-blue-500/30">Approved</span>;
      case 'PENDING':
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-amber-500/20 text-amber-400 border border-amber-500/30">Pending Host</span>;
      case 'CHECKED_OUT':
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-slate-700/50 text-slate-400 border border-slate-700">Checked Out</span>;
      case 'REJECTED':
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-rose-500/20 text-rose-400 border border-rose-500/30">Rejected</span>;
      default:
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-slate-800 text-slate-400">{status}</span>;
    }
  };

  return (
    <div className="space-y-6">
      
      {/* Header Controls */}
      <div className="flex flex-col md:flex-row items-stretch md:items-center justify-between gap-4 glass-panel p-4 rounded-2xl border border-slate-800">
        
        {/* Search */}
        <div className="relative flex-1 max-w-md">
          <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-3" />
          <input
            type="text"
            placeholder="Search visitor by name, phone, company, or purpose..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full bg-slate-900 border border-slate-700/70 rounded-xl pl-10 pr-4 py-2 text-xs text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500 transition"
          />
        </div>

        {/* Filters */}
        <div className="flex items-center space-x-2 overflow-x-auto pb-1 md:pb-0">
          {['ALL', 'PENDING', 'APPROVED', 'CHECKED_IN', 'CHECKED_OUT', 'REJECTED'].map(st => (
            <button
              key={st}
              onClick={() => setSelectedStatus(st)}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold whitespace-nowrap transition ${
                selectedStatus === st 
                  ? 'bg-indigo-600 text-white shadow-md shadow-indigo-600/30' 
                  : 'bg-slate-900/80 text-slate-400 hover:bg-slate-800 border border-slate-800'
              }`}
            >
              {st === 'ALL' ? 'All Visitors' : st.replace('_', ' ')}
            </button>
          ))}
        </div>

        <button
          onClick={onOpenRegister}
          className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-xs rounded-xl shadow-lg shadow-indigo-600/20 whitespace-nowrap"
        >
          + New Visitor
        </button>
      </div>

      {/* Visitor List Table */}
      <div className="glass-panel rounded-2xl overflow-hidden border border-slate-800">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-900/90 text-slate-400 uppercase font-extrabold tracking-wider border-b border-slate-800">
              <tr>
                <th className="p-4">Visitor</th>
                <th className="p-4">Host & Dept</th>
                <th className="p-4">Purpose & Time</th>
                <th className="p-4">Gate & Badge</th>
                <th className="p-4">Status</th>
                <th className="p-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60 text-slate-300">
              {filteredVisitors.map(v => (
                <tr key={v.id} className="hover:bg-slate-900/40 transition">
                  <td className="p-4">
                    <div className="flex items-center space-x-3">
                      <img 
                        src={v.photoUrl || 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80'} 
                        alt={v.fullName}
                        className="w-10 h-10 rounded-xl object-cover border border-slate-700" 
                      />
                      <div>
                        <div className="font-bold text-white text-sm">{v.fullName}</div>
                        <div className="text-[11px] text-slate-400 flex items-center gap-2 mt-0.5">
                          <span>{v.visitorCode}</span>
                          <span>•</span>
                          <span>{v.companyName || 'External Visitor'}</span>
                        </div>
                      </div>
                    </div>
                  </td>

                  <td className="p-4">
                    <div className="font-medium text-slate-200">{v.hostEmployeeName || 'Host Employee'}</div>
                    <div className="text-[11px] text-slate-400">{v.departmentName || 'General'}</div>
                  </td>

                  <td className="p-4">
                    <div className="font-medium text-indigo-300">{v.purpose}</div>
                    <div className="text-[11px] text-slate-400 flex items-center gap-1 mt-0.5">
                      <Clock className="w-3 h-3 text-slate-500" />
                      <span>{v.visitDate} @ {v.expectedTime}</span>
                    </div>
                  </td>

                  <td className="p-4">
                    <div className="font-medium text-slate-300">{v.gateNumber || 'Gate 1'}</div>
                    <div className="text-[11px] text-slate-400">
                      {v.badgeNumber ? <span className="text-emerald-400 font-bold">{v.badgeNumber}</span> : 'No Badge'}
                    </div>
                  </td>

                  <td className="p-4">
                    {getStatusBadge(v.status)}
                  </td>

                  <td className="p-4 text-right">
                    <div className="flex items-center justify-end space-x-2">
                      {v.status === 'PENDING' && (
                        <>
                          <button
                            onClick={() => onApprove(v.id)}
                            className="px-2.5 py-1 rounded bg-emerald-600/20 text-emerald-400 hover:bg-emerald-600/30 border border-emerald-500/30 text-[11px] font-bold flex items-center gap-1"
                          >
                            <UserCheck className="w-3 h-3" /> Approve
                          </button>
                          <button
                            onClick={() => onReject(v.id)}
                            className="px-2.5 py-1 rounded bg-rose-600/20 text-rose-400 hover:bg-rose-600/30 border border-rose-500/30 text-[11px] font-bold flex items-center gap-1"
                          >
                            <UserX className="w-3 h-3" /> Reject
                          </button>
                        </>
                      )}

                      {v.status === 'APPROVED' && (
                        <button
                          onClick={() => onCheckIn(v)}
                          className="px-3 py-1 rounded bg-indigo-600 text-white hover:bg-indigo-500 text-[11px] font-bold shadow flex items-center gap-1"
                        >
                          <QrCode className="w-3 h-3" /> Gate Check-in
                        </button>
                      )}

                      {v.status === 'CHECKED_IN' && (
                        <button
                          onClick={() => onCheckOut(v.id)}
                          className="px-3 py-1 rounded bg-amber-600/20 text-amber-300 hover:bg-amber-600/30 border border-amber-500/30 text-[11px] font-bold flex items-center gap-1"
                        >
                          Check Out
                        </button>
                      )}

                      <button
                        onClick={() => onPrintPass(v)}
                        className="p-1.5 rounded glass-card text-slate-400 hover:text-white transition"
                        title="Print Digital Badge"
                      >
                        <Printer className="w-4 h-4" />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
