import React, { useState } from 'react';
import { VmsApi } from '../services/api';
import { QrCode, ShieldAlert, CheckCircle2, Search, Car, UserX, AlertTriangle } from 'lucide-react';

export default function SecurityGuardConsole({ onOpenCheckIn }) {
  const [scanPayload, setScanPayload] = useState('');
  const [verifiedVisitor, setVerifiedVisitor] = useState(null);
  const [blacklistAlert, setBlacklistAlert] = useState(null);
  const [errorMsg, setErrorMsg] = useState(null);

  const handleScan = async (e) => {
    e.preventDefault();
    setVerifiedVisitor(null);
    setBlacklistAlert(null);
    setErrorMsg(null);

    try {
      const visitor = await VmsApi.scanQr(scanPayload);
      setVerifiedVisitor(visitor);
    } catch (err) {
      if (err.message.includes('BLACKLISTED')) {
        setBlacklistAlert(err.message);
      } else {
        setErrorMsg(err.message || 'Invalid QR Code or Visitor not found');
      }
    }
  };

  return (
    <div className="space-y-6">
      
      {/* Header Banner */}
      <div className="p-6 glass-panel rounded-2xl border border-amber-500/20 bg-gradient-to-r from-amber-950/30 via-slate-900 to-slate-900 shadow-xl flex items-center justify-between">
        <div>
          <h1 className="text-xl font-extrabold text-white flex items-center gap-2">
            <QrCode className="w-6 h-6 text-amber-400" />
            Security Guard Portal & Gate Scanner
          </h1>
          <p className="text-xs text-slate-400 mt-1">
            Instant QR/Barcode scanner verification, vehicle entrance logging, and blacklist prohibition enforcement.
          </p>
        </div>
        <span className="px-3 py-1 rounded-full bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 text-xs font-bold uppercase tracking-wider flex items-center gap-1.5">
          <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse"></span> Gate Active
        </span>
      </div>

      {/* Scanner Input & Verification Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        
        {/* QR Scanner Interface */}
        <div className="glass-panel p-6 rounded-2xl border border-slate-800 space-y-4">
          <h2 className="text-sm font-bold text-white flex items-center gap-2">
            <QrCode className="w-4 h-4 text-indigo-400" />
            Scan Visitor QR Code or Barcode
          </h2>

          <form onSubmit={handleScan} className="space-y-3">
            <div>
              <label className="block text-xs font-semibold text-slate-400 mb-1">Enter / Scan Payload string</label>
              <div className="relative">
                <input
                  type="text"
                  placeholder="e.g. VMS-2026-00001 or VMS:VMS-2026-00001:+19876543210"
                  value={scanPayload}
                  onChange={(e) => setScanPayload(e.target.value)}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl pl-3.5 pr-10 py-2.5 text-xs text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500"
                />
                <button type="submit" className="absolute right-2 top-2 p-1.5 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-xs">
                  <Search className="w-3.5 h-3.5" />
                </button>
              </div>
            </div>

            <div className="flex items-center space-x-2 pt-2">
              <button
                type="button"
                onClick={() => setScanPayload('VMS-2026-00001')}
                className="px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-[11px] font-semibold text-slate-300 border border-slate-700"
              >
                Sample 1 (Checked In)
              </button>
              <button
                type="button"
                onClick={() => setScanPayload('VMS-2026-00002')}
                className="px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-[11px] font-semibold text-slate-300 border border-slate-700"
              >
                Sample 2 (Approved)
              </button>
            </div>
          </form>

          {/* Blacklist Alert Indicator */}
          {blacklistAlert && (
            <div className="p-4 rounded-xl bg-rose-500/20 border border-rose-500/50 text-rose-300 flex items-start space-x-3 animate-bounce">
              <ShieldAlert className="w-6 h-6 text-rose-400 shrink-0 mt-0.5" />
              <div>
                <h3 className="font-extrabold text-sm text-white uppercase tracking-wider">CRITICAL SECURITY ALERT</h3>
                <p className="text-xs text-rose-200 mt-0.5">{blacklistAlert}</p>
                <span className="inline-block mt-2 px-3 py-1 rounded bg-rose-600 text-white font-bold text-[10px] uppercase">
                  DENY ENTRY IMMEDIATELY
                </span>
              </div>
            </div>
          )}

          {/* Error Message */}
          {errorMsg && (
            <div className="p-3 rounded-xl bg-amber-500/10 border border-amber-500/30 text-amber-300 text-xs flex items-center gap-2">
              <AlertTriangle className="w-4 h-4 text-amber-400" />
              <span>{errorMsg}</span>
            </div>
          )}
        </div>

        {/* Scan Result Card */}
        <div className="glass-panel p-6 rounded-2xl border border-slate-800 flex flex-col justify-between">
          <div>
            <h2 className="text-sm font-bold text-white mb-4 flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              Scan Verification Result
            </h2>

            {verifiedVisitor ? (
              <div className="space-y-4">
                <div className="flex items-center space-x-4 p-4 bg-slate-900/80 rounded-xl border border-slate-800">
                  <img
                    src={verifiedVisitor.photoUrl || 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80'}
                    alt={verifiedVisitor.fullName}
                    className="w-16 h-16 rounded-xl object-cover border-2 border-indigo-500"
                  />
                  <div>
                    <h3 className="text-base font-extrabold text-white">{verifiedVisitor.fullName}</h3>
                    <p className="text-xs text-indigo-400 font-semibold">{verifiedVisitor.companyName}</p>
                    <p className="text-[11px] text-slate-400 mt-0.5">Code: {verifiedVisitor.visitorCode}</p>
                  </div>
                </div>

                <div className="grid grid-cols-2 gap-3 text-xs">
                  <div className="p-3 bg-slate-900/50 rounded-lg border border-slate-800">
                    <span className="text-slate-400 block text-[10px] uppercase font-bold">Purpose</span>
                    <span className="font-semibold text-slate-200">{verifiedVisitor.purpose}</span>
                  </div>
                  <div className="p-3 bg-slate-900/50 rounded-lg border border-slate-800">
                    <span className="text-slate-400 block text-[10px] uppercase font-bold">Host Employee</span>
                    <span className="font-semibold text-slate-200">{verifiedVisitor.hostEmployeeName}</span>
                  </div>
                </div>

                <div className="pt-2">
                  {verifiedVisitor.status === 'APPROVED' && (
                    <button
                      onClick={() => onOpenCheckIn(verifiedVisitor)}
                      className="w-full py-3 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-xs shadow-lg shadow-emerald-600/30 flex items-center justify-center space-x-2"
                    >
                      <CheckCircle2 className="w-4 h-4" />
                      <span>Proceed to Gate Check-In</span>
                    </button>
                  )}
                  {verifiedVisitor.status === 'CHECKED_IN' && (
                    <div className="p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs font-bold text-center">
                      ✓ Visitor Currently Inside (Badge: {verifiedVisitor.badgeNumber})
                    </div>
                  )}
                </div>
              </div>
            ) : (
              <div className="flex flex-col items-center justify-center py-12 text-slate-500 space-y-2">
                <QrCode className="w-12 h-12 stroke-[1.5]" />
                <p className="text-xs">Scan a QR code or visitor badge to view verification status.</p>
              </div>
            )}
          </div>
        </div>

      </div>
    </div>
  );
}
