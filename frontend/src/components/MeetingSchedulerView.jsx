import React, { useState } from 'react';
import { 
  Calendar, 
  Clock, 
  MapPin, 
  Users, 
  Plus, 
  CheckCircle2, 
  XCircle, 
  AlertCircle,
  X,
  Building,
  User
} from 'lucide-react';

export default function MeetingSchedulerView() {
  const [meetings, setMeetings] = useState([
    {
      id: 'mtg-101',
      title: 'Q3 Enterprise Architecture & Cybersecurity Audit',
      description: 'Review system compliance, penetration testing results, and MongoDB Atlas replication policies.',
      hostEmployeeName: 'Sarah Jenkins',
      departmentName: 'Cybersecurity & IT Infrastructure',
      meetingRoom: 'Boardroom A (5th Floor)',
      scheduledTime: '2026-07-28T10:00:00',
      durationMinutes: 90,
      visitorNames: ['Alexander Wright (Cyberdyne Systems)', 'Dr. Marcus Vance (TechAudit)'],
      status: 'SCHEDULED',
      notes: 'Visitor passes pre-approved. Projector & AV equipment required.'
    },
    {
      id: 'mtg-102',
      title: 'Biotech Vendor Product Pitch & Technical Demo',
      description: 'Demonstration of next-generation bio-sensor hardware integration.',
      hostEmployeeName: 'David Miller',
      departmentName: 'Research & Development',
      meetingRoom: 'Conference Room 2B',
      scheduledTime: '2026-07-28T14:30:00',
      durationMinutes: 60,
      visitorNames: ['Elena Rostova (BioTech Innovations)'],
      status: 'SCHEDULED',
      notes: 'Visitor NDA required prior to entry.'
    },
    {
      id: 'mtg-103',
      title: 'Executive Board Strategy & Annual Review',
      description: 'Quarterly financial performance review and operational expansion plans.',
      hostEmployeeName: 'CEO Office / Executive Team',
      departmentName: 'Executive',
      meetingRoom: 'Executive Suite 4',
      scheduledTime: '2026-07-27T11:00:00',
      durationMinutes: 120,
      visitorNames: ['Marcus Aurelius (Roman Enterprise)', 'Lady Eleanor Vance'],
      status: 'COMPLETED',
      notes: 'Catering and VIP badges assigned.'
    }
  ]);

  const [selectedFilter, setSelectedFilter] = useState('ALL');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    hostEmployeeName: 'Sarah Jenkins',
    departmentName: 'Cybersecurity',
    meetingRoom: 'Boardroom A (5th Floor)',
    date: new Date().toISOString().split('T')[0],
    time: '11:00',
    durationMinutes: 60,
    visitorNames: '',
    notes: ''
  });

  const filteredMeetings = meetings.filter(m => {
    if (selectedFilter === 'ALL') return true;
    return m.status === selectedFilter;
  });

  const handleCreateMeeting = (e) => {
    e.preventDefault();
    const newMtg = {
      id: 'mtg-' + (meetings.length + 101),
      title: formData.title,
      description: formData.description,
      hostEmployeeName: formData.hostEmployeeName,
      departmentName: formData.departmentName,
      meetingRoom: formData.meetingRoom,
      scheduledTime: `${formData.date}T${formData.time}:00`,
      durationMinutes: parseInt(formData.durationMinutes),
      visitorNames: formData.visitorNames ? formData.visitorNames.split(',').map(s => s.trim()) : ['Guest Visitor'],
      status: 'SCHEDULED',
      notes: formData.notes
    };
    setMeetings([newMtg, ...meetings]);
    setIsModalOpen(false);
    setFormData({
      title: '',
      description: '',
      hostEmployeeName: 'Sarah Jenkins',
      departmentName: 'Cybersecurity',
      meetingRoom: 'Boardroom A (5th Floor)',
      date: new Date().toISOString().split('T')[0],
      time: '11:00',
      durationMinutes: 60,
      visitorNames: '',
      notes: ''
    });
  };

  const getStatusBadge = (status) => {
    switch (status) {
      case 'SCHEDULED':
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-indigo-500/20 text-indigo-300 border border-indigo-500/30 flex items-center gap-1"><Clock className="w-3 h-3" /> Scheduled</span>;
      case 'IN_PROGRESS':
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 flex items-center gap-1"><span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-ping"></span> In Progress</span>;
      case 'COMPLETED':
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-slate-800 text-slate-400 flex items-center gap-1"><CheckCircle2 className="w-3 h-3" /> Completed</span>;
      case 'CANCELLED':
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-rose-500/20 text-rose-400 border border-rose-500/30 flex items-center gap-1"><XCircle className="w-3 h-3" /> Cancelled</span>;
      default:
        return <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-slate-800 text-slate-400">{status}</span>;
    }
  };

  return (
    <div className="space-y-6">
      
      {/* Header Banner */}
      <div className="p-6 glass-panel rounded-2xl border border-indigo-500/20 bg-gradient-to-r from-indigo-950/40 via-slate-900 to-purple-950/40 shadow-xl flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
        <div>
          <h1 className="text-xl font-extrabold text-white flex items-center gap-2">
            <Calendar className="w-6 h-6 text-indigo-400" />
            Enterprise Meeting Management
          </h1>
          <p className="text-xs text-slate-400 mt-1">
            Schedule meetings with multiple visitors, allocate meeting rooms, and send automated host notifications.
          </p>
        </div>
        <button
          onClick={() => setIsModalOpen(true)}
          className="px-4 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white font-bold text-xs shadow-lg shadow-indigo-600/30 flex items-center space-x-2 transition"
        >
          <Plus className="w-4 h-4" />
          <span>+ Schedule New Meeting</span>
        </button>
      </div>

      {/* Filter Tabs */}
      <div className="flex items-center space-x-2">
        {['ALL', 'SCHEDULED', 'IN_PROGRESS', 'COMPLETED'].map(st => (
          <button
            key={st}
            onClick={() => setSelectedFilter(st)}
            className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition ${
              selectedFilter === st 
                ? 'bg-indigo-600 text-white shadow' 
                : 'bg-slate-900 text-slate-400 hover:bg-slate-800 border border-slate-800'
            }`}
          >
            {st === 'ALL' ? 'All Meetings' : st.replace('_', ' ')}
          </button>
        ))}
      </div>

      {/* Meetings Grid List */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {filteredMeetings.map(mtg => (
          <div key={mtg.id} className="glass-panel p-6 rounded-2xl border border-slate-800 space-y-4 hover:border-slate-700 transition">
            
            <div className="flex items-start justify-between gap-2">
              <div>
                <h3 className="text-base font-extrabold text-white leading-tight">{mtg.title}</h3>
                <p className="text-xs text-slate-400 mt-1">{mtg.description}</p>
              </div>
              {getStatusBadge(mtg.status)}
            </div>

            {/* Room & Time Details */}
            <div className="grid grid-cols-2 gap-3 text-xs bg-slate-900/60 p-3 rounded-xl border border-slate-800/80">
              <div className="flex items-center space-x-2 text-indigo-300">
                <MapPin className="w-4 h-4 text-indigo-400 shrink-0" />
                <span className="font-semibold">{mtg.meetingRoom}</span>
              </div>
              <div className="flex items-center space-x-2 text-purple-300">
                <Clock className="w-4 h-4 text-purple-400 shrink-0" />
                <span className="font-semibold">{mtg.scheduledTime.replace('T', ' @ ')} ({mtg.durationMinutes}m)</span>
              </div>
              <div className="flex items-center space-x-2 text-slate-300 col-span-2">
                <User className="w-4 h-4 text-slate-400 shrink-0" />
                <span>Host: <strong>{mtg.hostEmployeeName}</strong> ({mtg.departmentName})</span>
              </div>
            </div>

            {/* Invited Visitors List */}
            <div>
              <span className="text-[10px] font-extrabold uppercase tracking-wider text-slate-400 block mb-1.5">
                Invited Visitors ({mtg.visitorNames.length})
              </span>
              <div className="flex flex-wrap gap-1.5">
                {mtg.visitorNames.map((vName, idx) => (
                  <span key={idx} className="px-2.5 py-1 rounded-lg bg-slate-800 text-slate-200 text-xs font-medium border border-slate-700">
                    {vName}
                  </span>
                ))}
              </div>
            </div>

            {mtg.notes && (
              <div className="text-[11px] text-slate-400 italic pt-1 border-t border-slate-800">
                Note: {mtg.notes}
              </div>
            )}

          </div>
        ))}
      </div>

      {/* Schedule Meeting Modal */}
      {isModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/80 backdrop-blur-sm animate-in fade-in">
          <div className="glass-panel w-full max-w-lg p-6 rounded-2xl border border-slate-700 space-y-4">
            
            <div className="flex items-center justify-between pb-3 border-b border-slate-800">
              <h2 className="text-base font-bold text-white flex items-center gap-2">
                <Calendar className="w-5 h-5 text-indigo-400" />
                Schedule New Meeting
              </h2>
              <button onClick={() => setIsModalOpen(false)} className="text-slate-400 hover:text-white">
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleCreateMeeting} className="space-y-3 text-xs">
              <div>
                <label className="block text-slate-400 font-semibold mb-1">Meeting Title *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Q3 Vendor Strategy Review"
                  value={formData.title}
                  onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                />
              </div>

              <div>
                <label className="block text-slate-400 font-semibold mb-1">Description</label>
                <input
                  type="text"
                  placeholder="Brief agenda or summary..."
                  value={formData.description}
                  onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-slate-400 font-semibold mb-1">Meeting Room *</label>
                  <select
                    value={formData.meetingRoom}
                    onChange={(e) => setFormData({ ...formData, meetingRoom: e.target.value })}
                    className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                  >
                    <option value="Boardroom A (5th Floor)">Boardroom A (5th Floor)</option>
                    <option value="Conference Room 2B">Conference Room 2B</option>
                    <option value="Executive Suite 4">Executive Suite 4</option>
                    <option value="Auditorium">Auditorium</option>
                  </select>
                </div>

                <div>
                  <label className="block text-slate-400 font-semibold mb-1">Host Employee</label>
                  <input
                    type="text"
                    value={formData.hostEmployeeName}
                    onChange={(e) => setFormData({ ...formData, hostEmployeeName: e.target.value })}
                    className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                  />
                </div>
              </div>

              <div className="grid grid-cols-3 gap-3">
                <div>
                  <label className="block text-slate-400 font-semibold mb-1">Date</label>
                  <input
                    type="date"
                    value={formData.date}
                    onChange={(e) => setFormData({ ...formData, date: e.target.value })}
                    className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                  />
                </div>
                <div>
                  <label className="block text-slate-400 font-semibold mb-1">Time</label>
                  <input
                    type="time"
                    value={formData.time}
                    onChange={(e) => setFormData({ ...formData, time: e.target.value })}
                    className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                  />
                </div>
                <div>
                  <label className="block text-slate-400 font-semibold mb-1">Duration (Mins)</label>
                  <input
                    type="number"
                    value={formData.durationMinutes}
                    onChange={(e) => setFormData({ ...formData, durationMinutes: e.target.value })}
                    className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                  />
                </div>
              </div>

              <div>
                <label className="block text-slate-400 font-semibold mb-1">Invited Visitors (Comma Separated)</label>
                <input
                  type="text"
                  placeholder="e.g. Alexander Wright, Elena Rostova"
                  value={formData.visitorNames}
                  onChange={(e) => setFormData({ ...formData, visitorNames: e.target.value })}
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
                />
              </div>

              <div className="flex justify-end space-x-2 pt-3 border-t border-slate-800">
                <button
                  type="button"
                  onClick={() => setIsModalOpen(false)}
                  className="px-4 py-2 rounded-xl bg-slate-800 text-slate-300 font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-5 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white font-bold"
                >
                  Confirm Schedule
                </button>
              </div>

            </form>
          </div>
        </div>
      )}

    </div>
  );
}
