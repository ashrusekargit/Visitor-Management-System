import React, { useEffect, useState } from 'react';
import Sidebar from './components/Sidebar';
import AuthView from './components/AuthView';
import DashboardView from './components/DashboardView';
import VisitorManagementView from './components/VisitorManagementView';
import SecurityGuardConsole from './components/SecurityGuardConsole';
import PreRegistrationKioskView from './components/PreRegistrationKioskView';
import MeetingSchedulerView from './components/MeetingSchedulerView';
import BlacklistDirectoryView from './components/BlacklistDirectoryView';
import ReportsExportView from './components/ReportsExportView';
import RegisterVisitorModal from './components/RegisterVisitorModal';
import PrintableBadgeModal from './components/PrintableBadgeModal';
import { VmsApi } from './services/api';

export default function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(() => {
    return !!localStorage.getItem('vms_jwt_token');
  });
  const [currentUser, setCurrentUser] = useState(() => {
    const saved = localStorage.getItem('vms_user_info');
    return saved ? JSON.parse(saved) : { fullName: 'Enterprise Administrator', email: 'admin@vms-enterprise.com', roles: ['SUPER_ADMIN'] };
  });

  const [activeTab, setActiveTab] = useState('dashboard');
  const [visitors, setVisitors] = useState([]);
  
  // Modals
  const [isRegisterOpen, setIsRegisterOpen] = useState(false);
  const [selectedVisitorForPrint, setSelectedVisitorForPrint] = useState(null);

  useEffect(() => {
    if (isAuthenticated) {
      loadVisitors();
    }
  }, [isAuthenticated]);

  const loadVisitors = async () => {
    const data = await VmsApi.getVisitors();
    setVisitors(data);
  };

  const handleLoginSuccess = (userData) => {
    setIsAuthenticated(true);
    setCurrentUser(userData);
    localStorage.setItem('vms_jwt_token', userData.token || 'demo-jwt-token');
    localStorage.setItem('vms_user_info', JSON.stringify(userData));
  };

  const handleLogout = () => {
    setIsAuthenticated(false);
    setCurrentUser(null);
    localStorage.removeItem('vms_jwt_token');
    localStorage.removeItem('vms_user_info');
  };

  const handleRegisterVisitor = async (formData) => {
    await VmsApi.registerVisitor(formData);
    loadVisitors();
  };

  const handleApproveVisitor = async (id) => {
    await VmsApi.approveVisitor(id);
    loadVisitors();
  };

  const handleRejectVisitor = async (id) => {
    await VmsApi.rejectVisitor(id, 'Security Policy Requirement');
    loadVisitors();
  };

  const handleCheckInVisitor = async (visitor) => {
    await VmsApi.checkIn({
      visitorId: visitor.id,
      badgeNumber: visitor.badgeNumber || 'BDG-' + Math.floor(100 + Math.random() * 900),
      gateNumber: visitor.gateNumber || 'Gate 1',
      parkingSlot: visitor.parkingSlot || 'P-' + Math.floor(1 + Math.random() * 20)
    });
    loadVisitors();
  };

  const handleCheckOutVisitor = async (id) => {
    await VmsApi.checkOut({ identifier: id });
    loadVisitors();
  };

  if (!isAuthenticated) {
    return <AuthView onLoginSuccess={handleLoginSuccess} />;
  }

  const currentRole = (currentUser?.roles && currentUser?.roles[0]) || currentUser?.role || 'SUPER_ADMIN';

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 flex font-sans">
      
      {/* Left Sidebar Navigation */}
      <Sidebar
        currentRole={currentRole}
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        currentUser={currentUser}
        onLogout={handleLogout}
      />

      {/* Main Content Area Shifted Left to Align with Sidebar */}
      <main className="pl-64 flex-1 w-full min-h-screen p-8">
        <div className="max-w-7xl mx-auto space-y-6">
          {activeTab === 'dashboard' && (
            <DashboardView
              onSelectVisitor={(v) => setSelectedVisitorForPrint(v)}
              onOpenCheckIn={handleCheckInVisitor}
              onOpenRegister={() => setIsRegisterOpen(true)}
            />
          )}

          {activeTab === 'visitors' && (
            <VisitorManagementView
              visitors={visitors}
              onApprove={handleApproveVisitor}
              onReject={handleRejectVisitor}
              onCheckIn={handleCheckInVisitor}
              onCheckOut={handleCheckOutVisitor}
              onPrintPass={(v) => setSelectedVisitorForPrint(v)}
              onOpenRegister={() => setIsRegisterOpen(true)}
            />
          )}

          {activeTab === 'security' && (
            <SecurityGuardConsole
              onOpenCheckIn={handleCheckInVisitor}
            />
          )}

          {activeTab === 'kiosk' && (
            <PreRegistrationKioskView />
          )}

          {activeTab === 'meetings' && (
            <MeetingSchedulerView />
          )}

          {activeTab === 'blacklist' && (
            <BlacklistDirectoryView />
          )}

          {activeTab === 'reports' && (
            <ReportsExportView visitors={visitors} />
          )}
        </div>
      </main>

      {/* Modals */}
      <RegisterVisitorModal
        isOpen={isRegisterOpen}
        onClose={() => setIsRegisterOpen(false)}
        onSubmit={handleRegisterVisitor}
      />

      <PrintableBadgeModal
        isOpen={!!selectedVisitorForPrint}
        onClose={() => setSelectedVisitorForPrint(null)}
        visitor={selectedVisitorForPrint}
      />

    </div>
  );
}
