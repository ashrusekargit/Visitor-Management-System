import React, { useState } from 'react';
import { Download, FileSpreadsheet, Calendar, Filter, CheckCircle2 } from 'lucide-react';

export default function ReportsExportView({ visitors }) {
  const [dateRange, setDateRange] = useState({
    startDate: new Date().toISOString().split('T')[0],
    endDate: new Date().toISOString().split('T')[0]
  });
  const [downloading, setDownloading] = useState(false);

  const handleExportCsv = () => {
    setDownloading(true);
    setTimeout(() => {
      const headers = ["Visitor Code,Full Name,Mobile,Email,Company,Purpose,Status,Visit Date,CheckIn,CheckOut\n"];
      const rows = visitors.map(v => 
        `"${v.visitorCode}","${v.fullName}","${v.mobile}","${v.email || ''}","${v.companyName || ''}","${v.purpose}","${v.status}","${v.visitDate}","${v.checkInTime || ''}","${v.checkOutTime || ''}"\n`
      );
      const blob = new Blob([headers.concat(rows).join('')], { type: 'text/csv' });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `VMS_Visitor_Report_${dateRange.startDate}.csv`;
      a.click();
      setDownloading(false);
    }, 600);
  };

  return (
    <div className="space-y-6">
      <div className="p-6 glass-panel rounded-2xl border border-indigo-500/20 bg-gradient-to-r from-indigo-950/40 via-slate-900 to-purple-950/40 flex items-center justify-between">
        <div>
          <h1 className="text-xl font-extrabold text-white flex items-center gap-2">
            <FileSpreadsheet className="w-6 h-6 text-indigo-400" />
            Analytics & Export Center
          </h1>
          <p className="text-xs text-slate-400 mt-1">Export detailed visitor audit logs, vehicle movement reports, and late checkout analytics.</p>
        </div>
        <button
          onClick={handleExportCsv}
          disabled={downloading}
          className="px-5 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white font-bold text-xs shadow-lg shadow-indigo-600/30 flex items-center space-x-2 transition"
        >
          <Download className="w-4 h-4" />
          <span>{downloading ? 'Generating CSV...' : 'Export CSV Report'}</span>
        </button>
      </div>

      <div className="glass-panel p-6 rounded-2xl border border-slate-800 space-y-4">
        <h2 className="text-sm font-bold text-white flex items-center gap-2">
          <Filter className="w-4 h-4 text-purple-400" />
          Filter Export Criteria
        </h2>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-xs">
          <div>
            <label className="block text-slate-400 font-semibold mb-1">Start Date</label>
            <input
              type="date"
              value={dateRange.startDate}
              onChange={(e) => setDateRange({ ...dateRange, startDate: e.target.value })}
              className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
            />
          </div>
          <div>
            <label className="block text-slate-400 font-semibold mb-1">End Date</label>
            <input
              type="date"
              value={dateRange.endDate}
              onChange={(e) => setDateRange({ ...dateRange, endDate: e.target.value })}
              className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3.5 py-2 text-white"
            />
          </div>
          <div className="flex items-end">
            <div className="p-2.5 rounded-xl bg-indigo-500/10 border border-indigo-500/30 text-indigo-300 w-full text-center font-bold">
              {visitors.length} Matching Records Ready
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
