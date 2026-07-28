import axios from 'axios';

const API_BASE_URL = 'https://visitor-management-system-1nml.onrender.com/api/v1';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('vms_jwt_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}, (error) => Promise.reject(error));

// Mock Data Store for fallback demo mode
let mockVisitors = [
  {
    id: 'vis-101',
    visitorCode: 'VMS-2026-00001',
    fullName: 'Alexander Wright',
    mobile: '+1 98765 43210',
    email: 'alex.w@cyberdyne.io',
    companyName: 'Cyberdyne Systems',
    purpose: 'Quarterly Audit & Review',
    hostEmployeeName: 'Sarah Jenkins',
    departmentName: 'Cybersecurity',
    categoryName: 'Vendor',
    status: 'CHECKED_IN',
    badgeNumber: 'BDG-042',
    gateNumber: 'Gate 2',
    parkingSlot: 'P-14',
    checkInTime: '2026-07-27T09:30:00',
    qrCodeString: 'VMS:VMS-2026-00001:+1 98765 43210',
    visitDate: '2026-07-27',
    expectedTime: '09:30',
    visitorCount: 1,
    photoUrl: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80',
    idProofType: 'PASSPORT',
    idNumber: 'P8920194'
  },
  {
    id: 'vis-102',
    visitorCode: 'VMS-2026-00002',
    fullName: 'Elena Rostova',
    mobile: '+1 98111 22233',
    email: 'elena@biotech.com',
    companyName: 'BioTech Innovations',
    purpose: 'Executive Interview',
    hostEmployeeName: 'David Miller',
    departmentName: 'Human Resources',
    categoryName: 'Interview',
    status: 'APPROVED',
    badgeNumber: '',
    gateNumber: 'Gate 1',
    parkingSlot: '',
    visitDate: '2026-07-27',
    expectedTime: '11:00',
    visitorCount: 1,
    photoUrl: 'https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150&auto=format&fit=crop&q=80',
    idProofType: 'DRIVING_LICENSE',
    idNumber: 'DL-90812'
  },
  {
    id: 'vis-103',
    visitorCode: 'VMS-2026-00003',
    fullName: 'Marcus Aurelius',
    mobile: '+1 99999 88888',
    email: 'marcus@roman-tech.com',
    companyName: 'Roman Enterprise',
    purpose: 'Board Meeting',
    hostEmployeeName: 'CEO Office',
    departmentName: 'Executive',
    categoryName: 'VIP',
    status: 'PENDING',
    badgeNumber: '',
    gateNumber: '',
    parkingSlot: '',
    visitDate: '2026-07-27',
    expectedTime: '14:00',
    visitorCount: 3,
    photoUrl: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150&auto=format&fit=crop&q=80',
    idProofType: 'NATIONAL_ID',
    idNumber: 'NID-7721'
  },
  {
    id: 'vis-104',
    visitorCode: 'VMS-2026-00004',
    fullName: 'Sophia Martinez',
    mobile: '+1 97777 66655',
    email: 'sophia@logistics.net',
    companyName: 'Apex Logistics',
    purpose: 'Hardware Delivery',
    hostEmployeeName: 'Robert Lang',
    departmentName: 'IT Infrastructure',
    categoryName: 'Delivery',
    status: 'CHECKED_OUT',
    badgeNumber: 'BDG-011',
    gateNumber: 'Gate 3',
    parkingSlot: 'P-02',
    checkInTime: '2026-07-27T08:15:00',
    checkOutTime: '2026-07-27T10:45:00',
    visitDate: '2026-07-27',
    expectedTime: '08:15',
    visitorCount: 1,
    photoUrl: 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150&auto=format&fit=crop&q=80',
    idProofType: 'DRIVING_LICENSE',
    idNumber: 'DL-11920'
  }
];

let mockBlacklist = [
  {
    id: 'blk-1',
    fullName: 'Victor Creed',
    idNumber: 'BL-99901',
    phone: '+1 90000 00001',
    reason: 'Property Damage & Unauthorized Access Attempt',
    addedBy: 'Chief Security Officer',
    createdAt: '2026-01-15T12:00:00',
    active: true
  }
];

export const VmsApi = {
  // Auth
  login: async (credentials) => {
    try {
      const res = await apiClient.post('/auth/login', credentials);
      return res.data;
    } catch {
      // Mock Fallback
      const token = 'mock-jwt-token-' + Date.now();
      localStorage.setItem('vms_jwt_token', token);
      return {
        success: true,
        message: 'Login successful (Demo Mode)',
        data: {
          token,
          email: credentials.email,
          fullName: 'Enterprise Administrator',
          roles: ['ROLE_SUPER_ADMIN']
        }
      };
    }
  },

  // Visitors
  getVisitors: async () => {
    try {
      const res = await apiClient.get('/visitors');
      return res.data.data;
    } catch {
      return mockVisitors;
    }
  },

  registerVisitor: async (data) => {
    try {
      const res = await apiClient.post('/visitors/register', data);
      return res.data.data;
    } catch {
      const newVis = {
        id: 'vis-' + (mockVisitors.length + 101),
        visitorCode: 'VMS-2026-000' + (mockVisitors.length + 1),
        ...data,
        status: 'PENDING',
        visitDate: data.visitDate || new Date().toISOString().split('T')[0],
        qrCodeString: 'VMS:VMS-2026-000' + (mockVisitors.length + 1) + ':' + data.mobile
      };
      mockVisitors.unshift(newVis);
      return newVis;
    }
  },

  approveVisitor: async (id) => {
    try {
      const res = await apiClient.put(`/visitors/${id}/approve`);
      return res.data.data;
    } catch {
      mockVisitors = mockVisitors.map(v => v.id === id ? { ...v, status: 'APPROVED' } : v);
      return mockVisitors.find(v => v.id === id);
    }
  },

  rejectVisitor: async (id, reason) => {
    try {
      const res = await apiClient.put(`/visitors/${id}/reject?reason=${encodeURIComponent(reason)}`);
      return res.data.data;
    } catch {
      mockVisitors = mockVisitors.map(v => v.id === id ? { ...v, status: 'REJECTED', rejectionReason: reason } : v);
      return mockVisitors.find(v => v.id === id);
    }
  },

  checkIn: async (checkInData) => {
    try {
      const res = await apiClient.post('/checkin', checkInData);
      return res.data.data;
    } catch {
      mockVisitors = mockVisitors.map(v => v.id === checkInData.visitorId ? {
        ...v,
        status: 'CHECKED_IN',
        badgeNumber: checkInData.badgeNumber || 'BDG-100',
        gateNumber: checkInData.gateNumber || 'Gate 1',
        parkingSlot: checkInData.parkingSlot || 'P-05',
        checkInTime: new Date().toISOString()
      } : v);
      return mockVisitors.find(v => v.id === checkInData.visitorId);
    }
  },

  checkOut: async (checkOutData) => {
    try {
      const res = await apiClient.post('/checkin/checkout', checkOutData);
      return res.data.data;
    } catch {
      mockVisitors = mockVisitors.map(v => (v.id === checkOutData.identifier || v.visitorCode === checkOutData.identifier) ? {
        ...v,
        status: 'CHECKED_OUT',
        checkOutTime: new Date().toISOString()
      } : v);
      return mockVisitors.find(v => v.id === checkOutData.identifier || v.visitorCode === checkOutData.identifier);
    }
  },

  // Security Scanner
  scanQr: async (payload) => {
    try {
      const res = await apiClient.post(`/security/verify-qr?payload=${encodeURIComponent(payload)}`);
      return res.data.data;
    } catch {
      const matched = mockVisitors.find(v => payload.includes(v.visitorCode) || payload.includes(v.mobile));
      if (!matched) throw new Error('Visitor code or QR is invalid');
      return matched;
    }
  },

  // Blacklist
  getBlacklist: async () => {
    try {
      const res = await apiClient.get('/blacklist');
      return res.data.data;
    } catch {
      return mockBlacklist;
    }
  },

  addToBlacklist: async (data) => {
    try {
      const res = await apiClient.post('/blacklist', data);
      return res.data.data;
    } catch {
      const newB = { id: 'blk-' + (mockBlacklist.length + 1), ...data, createdAt: new Date().toISOString(), active: true };
      mockBlacklist.unshift(newB);
      return newB;
    }
  },

  // Dashboard Stats
  getDashboardStats: async () => {
    try {
      const res = await apiClient.get('/dashboard/stats');
      return res.data.data;
    } catch {
      return {
        todaysVisitors: mockVisitors.length,
        visitorsInside: mockVisitors.filter(v => v.status === 'CHECKED_IN').length,
        expectedVisitors: mockVisitors.filter(v => v.status === 'APPROVED').length,
        pendingApprovals: mockVisitors.filter(v => v.status === 'PENDING').length,
        rejectedVisitors: mockVisitors.filter(v => v.status === 'REJECTED').length,
        completedVisits: mockVisitors.filter(v => v.status === 'CHECKED_OUT').length,
        totalDepartments: 8,
        totalEmployees: 142,
        weeklyTrends: [
          { date: 'Mon', totalVisitors: 45, checkedIn: 40, checkedOut: 38 },
          { date: 'Tue', totalVisitors: 52, checkedIn: 48, checkedOut: 45 },
          { date: 'Wed', totalVisitors: 61, checkedIn: 59, checkedOut: 55 },
          { date: 'Thu', totalVisitors: 49, checkedIn: 44, checkedOut: 42 },
          { date: 'Fri', totalVisitors: 68, checkedIn: 65, checkedOut: 60 },
          { date: 'Sat', totalVisitors: 15, checkedIn: 12, checkedOut: 12 },
          { date: 'Today', totalVisitors: mockVisitors.length, checkedIn: 2, checkedOut: 1 }
        ],
        purposeBreakdown: {
          'Client Pitch': 40,
          'Interview': 25,
          'Vendor Meeting': 20,
          'Audit': 10,
          'Delivery': 5
        }
      };
    }
  }
};
