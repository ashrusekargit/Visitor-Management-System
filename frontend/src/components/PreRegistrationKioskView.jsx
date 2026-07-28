import React, { useState } from 'react';
import { Smartphone, CheckCircle2, User, Phone, Building, ShieldCheck } from 'lucide-react';
import { VmsApi } from '../services/api';

export default function PreRegistrationKioskView() {
  const [formData, setFormData] = useState({
    fullName: '',
    mobile: '',
    email: '',
    companyName: '',
    purpose: 'Executive Meeting',
    hostEmployeeId: 'emp-101'
  });
  const [submitted, setSubmitted] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    await VmsApi.registerVisitor(formData);
    setSubmitted(true);
  };

  return (
    <div className="max-w-3xl mx-auto py-8">
      <div className="glass-panel p-8 rounded-3xl border border-indigo-500/30 shadow-2xl bg-gradient-to-b from-slate-900 via-slate-950 to-slate-950 text-center space-y-6">
        
        {/* Kiosk Branding Header */}
        <div className="flex flex-col items-center space-y-2">
          <div className="w-16 h-16 rounded-2xl bg-gradient-to-tr from-indigo-600 to-purple-600 flex items-center justify-center shadow-xl shadow-indigo-600/30">
            <Smartphone className="w-8 h-8 text-white" />
          </div>
          <h1 className="text-2xl font-black text-white tracking-tight">WELCOME TO ENTERPRISE VMS</h1>
          <p className="text-xs text-slate-400 max-w-md">
            Self-Service Lobby Kiosk. Please enter your details below for instant visitor check-in authorization.
          </p>
        </div>

        {submitted ? (
          <div className="p-8 rounded-2xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 space-y-3 animate-in zoom-in-95">
            <CheckCircle2 className="w-12 h-12 text-emerald-400 mx-auto" />
            <h2 className="text-lg font-extrabold text-white">Check-in Request Sent!</h2>
            <p className="text-xs text-slate-300">
              Your host has been notified via email & SMS. Please take a seat in the lobby while security prepares your gate badge.
            </p>
            <button
              onClick={() => { setSubmitted(false); setFormData({ fullName: '', mobile: '', email: '', companyName: '', purpose: 'Executive Meeting', hostEmployeeId: 'emp-101' }); }}
              className="mt-4 px-6 py-2.5 rounded-xl bg-indigo-600 text-white font-bold text-xs shadow-lg"
            >
              Register Another Visitor
            </button>
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="text-left space-y-4 pt-4">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-semibold text-slate-400 mb-1">Your Full Name *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. John Doe"
                  value={formData.fullName}
                  onChange={(e) => setFormData({ ...formData, fullName: e.target.value })}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl px-4 py-3 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-400 mb-1">Mobile Phone Number *</label>
                <input
                  type="text"
                  required
                  placeholder="+1 98765 43210"
                  value={formData.mobile}
                  onChange={(e) => setFormData({ ...formData, mobile: e.target.value })}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl px-4 py-3 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-400 mb-1">Email Address</label>
                <input
                  type="email"
                  placeholder="john@example.com"
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl px-4 py-3 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-400 mb-1">Company / Organization</label>
                <input
                  type="text"
                  placeholder="Acme Corp"
                  value={formData.companyName}
                  onChange={(e) => setFormData({ ...formData, companyName: e.target.value })}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl px-4 py-3 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-400 mb-1">Purpose of Visit</label>
              <input
                type="text"
                placeholder="Meeting with Sarah Jenkins"
                value={formData.purpose}
                onChange={(e) => setFormData({ ...formData, purpose: e.target.value })}
                className="w-full bg-slate-900 border border-slate-700 rounded-xl px-4 py-3 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-indigo-500"
              />
            </div>

            <button
              type="submit"
              className="w-full py-4 rounded-2xl bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-500 hover:to-purple-500 text-white font-extrabold text-sm shadow-xl shadow-indigo-600/30 transition transform active:scale-95"
            >
              COMPLETELY SELF CHECK-IN NOW
            </button>
          </form>
        )}

      </div>
    </div>
  );
}
