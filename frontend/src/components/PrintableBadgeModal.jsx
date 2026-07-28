import React from 'react';
import { X, Printer, ShieldCheck, CheckCircle2 } from 'lucide-react';
import { QRCodeSVG } from 'qrcode.react';

export default function PrintableBadgeModal({ isOpen, onClose, visitor }) {
  if (!isOpen || !visitor) return null;

  const handlePrint = () => {
    window.print();
  };

  const qrValue = visitor.qrCodeString || `VMS:${visitor.visitorCode}:${visitor.mobile}`;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/85 backdrop-blur-md animate-in fade-in">
      <div className="glass-panel w-full max-w-md rounded-3xl border border-slate-700 shadow-2xl overflow-hidden p-6 flex flex-col items-center">
        
        {/* Controls Header */}
        <div className="w-full flex items-center justify-between mb-4 pb-3 border-b border-slate-800">
          <span className="text-xs font-bold text-slate-400 uppercase tracking-wider">Digital Visitor Badge</span>
          <div className="flex items-center space-x-2">
            <button
              onClick={handlePrint}
              className="px-3 py-1.5 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-xs font-bold flex items-center gap-1.5 shadow"
            >
              <Printer className="w-3.5 h-3.5" /> Print Badge
            </button>
            <button onClick={onClose} className="p-1 rounded-lg text-slate-400 hover:text-white">
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* PRINTABLE BADGE CARD */}
        <div className="w-full bg-white text-slate-900 rounded-2xl p-6 shadow-2xl border-4 border-indigo-600 relative overflow-hidden flex flex-col items-center text-center">
          
          {/* Top Brand Banner */}
          <div className="w-full bg-gradient-to-r from-indigo-900 to-indigo-700 text-white py-3 px-4 rounded-xl flex items-center justify-between mb-4">
            <div className="flex items-center space-x-2">
              <ShieldCheck className="w-5 h-5 text-indigo-300" />
              <span className="font-extrabold text-sm tracking-tight">ENTERPRISE VMS</span>
            </div>
            <span className="text-[10px] font-bold bg-indigo-500/40 px-2 py-0.5 rounded uppercase tracking-wider text-indigo-200">
              {visitor.categoryName || 'VISITOR'}
            </span>
          </div>

          {/* Visitor Photo & Code */}
          <div className="relative mb-3">
            <img
              src={visitor.photoUrl || 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80'}
              alt={visitor.fullName}
              className="w-24 h-24 rounded-2xl object-cover border-4 border-indigo-100 shadow-md"
            />
            <div className="absolute -bottom-2 right-0 bg-emerald-500 text-white p-1 rounded-full shadow">
              <CheckCircle2 className="w-4 h-4" />
            </div>
          </div>

          <h3 className="text-lg font-black text-slate-900 tracking-tight leading-tight">{visitor.fullName}</h3>
          <p className="text-xs font-bold text-indigo-600 mt-0.5">{visitor.companyName || 'External Visitor'}</p>
          <div className="text-[11px] font-mono text-slate-500 mt-1">{visitor.visitorCode}</div>

          {/* QR Code */}
          <div className="my-4 p-3 bg-slate-50 rounded-xl border border-slate-200 shadow-inner flex flex-col items-center">
            <QRCodeSVG value={qrValue} size={120} level="H" includeMargin={true} />
            <span className="text-[9px] font-mono text-slate-400 mt-1 uppercase">Scan at Gate Security</span>
          </div>

          {/* Host & Location Metadata */}
          <div className="w-full grid grid-cols-2 gap-2 text-left bg-slate-100 p-3 rounded-xl border border-slate-200 text-[11px]">
            <div>
              <span className="text-slate-400 font-bold block text-[9px] uppercase">Host Employee</span>
              <span className="font-extrabold text-slate-800">{visitor.hostEmployeeName || 'Host'}</span>
            </div>
            <div>
              <span className="text-slate-400 font-bold block text-[9px] uppercase">Department</span>
              <span className="font-extrabold text-slate-800">{visitor.departmentName || 'General'}</span>
            </div>
            <div>
              <span className="text-slate-400 font-bold block text-[9px] uppercase">Assigned Gate</span>
              <span className="font-extrabold text-slate-800">{visitor.gateNumber || 'Gate 1'}</span>
            </div>
            <div>
              <span className="text-slate-400 font-bold block text-[9px] uppercase">Badge Number</span>
              <span className="font-extrabold text-emerald-600">{visitor.badgeNumber || 'BDG-042'}</span>
            </div>
          </div>

          <div className="text-[9px] text-slate-400 mt-4 font-semibold uppercase tracking-wider">
            Valid For: {visitor.visitDate || new Date().toISOString().split('T')[0]} Only
          </div>
        </div>

      </div>
    </div>
  );
}
