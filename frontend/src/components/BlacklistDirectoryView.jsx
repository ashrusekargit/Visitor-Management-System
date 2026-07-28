import React, { useEffect, useState } from 'react';
import { VmsApi } from '../services/api';
import { UserX, ShieldAlert, Plus, Trash2 } from 'lucide-react';

export default function BlacklistDirectoryView() {
  const [blacklist, setBlacklist] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [newRecord, setNewRecord] = useState({
    fullName: '',
    idNumber: '',
    phone: '',
    reason: ''
  });

  useEffect(() => {
    loadBlacklist();
  }, []);

  const loadBlacklist = async () => {
    const data = await VmsApi.getBlacklist();
    setBlacklist(data);
  };

  const handleAdd = async (e) => {
    e.preventDefault();
    await VmsApi.addToBlacklist(newRecord);
    setShowModal(false);
    setNewRecord({ fullName: '', idNumber: '', phone: '', reason: '' });
    loadBlacklist();
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between glass-panel p-6 rounded-2xl border border-rose-500/20 bg-gradient-to-r from-rose-950/30 to-slate-900">
        <div>
          <h1 className="text-xl font-extrabold text-white flex items-center gap-2">
            <UserX className="w-6 h-6 text-rose-400" />
            Security Blacklist Directory
          </h1>
          <p className="text-xs text-slate-400 mt-1">Maintain prohibited individual records and automatically block gate check-ins.</p>
        </div>
        <button
          onClick={() => setShowModal(true)}
          className="px-4 py-2.5 rounded-xl bg-rose-600 hover:bg-rose-500 text-white font-bold text-xs shadow-lg shadow-rose-600/30 flex items-center space-x-2"
        >
          <Plus className="w-4 h-4" />
          <span>Add to Blacklist</span>
        </button>
      </div>

      <div className="glass-panel rounded-2xl overflow-hidden border border-slate-800">
        <table className="w-full text-left text-xs">
          <thead className="bg-slate-900 text-slate-400 uppercase font-extrabold tracking-wider border-b border-slate-800">
            <tr>
              <th className="p-4">Individual Name</th>
              <th className="p-4">ID Number / Phone</th>
              <th className="p-4">Ban Reason</th>
              <th className="p-4">Added By</th>
              <th className="p-4">Status</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-800 text-slate-300">
            {blacklist.map(b => (
              <tr key={b.id} className="hover:bg-slate-900/50">
                <td className="p-4 font-bold text-white">{b.fullName}</td>
                <td className="p-4 font-mono text-slate-300">{b.idNumber || b.phone}</td>
                <td className="p-4 text-rose-300 font-medium">{b.reason}</td>
                <td className="p-4 text-slate-400">{b.addedBy || 'Security Admin'}</td>
                <td className="p-4">
                  <span className="px-2.5 py-1 rounded-full text-[10px] font-bold bg-rose-500/20 text-rose-400 border border-rose-500/30">
                    ACTIVE BAN
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/80 backdrop-blur-sm">
          <div className="glass-panel w-full max-w-md p-6 rounded-2xl border border-slate-700 space-y-4">
            <h2 className="text-base font-bold text-white flex items-center gap-2">
              <ShieldAlert className="w-5 h-5 text-rose-400" />
              Add Individual to Blacklist
            </h2>

            <form onSubmit={handleAdd} className="space-y-3 text-xs">
              <div>
                <label className="block text-slate-400 font-semibold mb-1">Full Name *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Victor Creed"
                  value={newRecord.fullName}
                  onChange={(e) => setNewRecord({ ...newRecord, fullName: e.target.value })}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                />
              </div>

              <div>
                <label className="block text-slate-400 font-semibold mb-1">ID Number *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. BL-99901"
                  value={newRecord.idNumber}
                  onChange={(e) => setNewRecord({ ...newRecord, idNumber: e.target.value })}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                />
              </div>

              <div>
                <label className="block text-slate-400 font-semibold mb-1">Ban Reason *</label>
                <textarea
                  required
                  rows="3"
                  placeholder="Reason for blacklisting..."
                  value={newRecord.reason}
                  onChange={(e) => setNewRecord({ ...newRecord, reason: e.target.value })}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                ></textarea>
              </div>

              <div className="flex items-center justify-end space-x-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowModal(false)}
                  className="px-4 py-2 rounded-xl bg-slate-800 text-slate-300 font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 rounded-xl bg-rose-600 hover:bg-rose-500 text-white font-bold"
                >
                  Confirm Ban
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
