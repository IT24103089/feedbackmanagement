/* WasteWise API Integration - uses relative /api when served from Spring Boot */
const API_BASE = '/api';

const CATEGORY_MAP = {
  'operational': 'OPERATIONAL',
  'environmental': 'ENVIRONMENTAL',
  'infrastructure': 'INFRASTRUCTURE',
  'service': 'SERVICE_QUALITY',
  'general': 'GENERAL_FEEDBACK'
};

const STATUS_MAP = {
  'SUBMITTED': 'pending',
  'UNDER_REVIEW': 'review',
  'IN_PROGRESS': 'progress',
  'RESOLVED': 'resolved',
  'CLOSED': 'closed'
};

const CAT_ICONS = {
  'OPERATIONAL': { icon: '⚙️', bg: '#fef9ee' },
  'ENVIRONMENTAL': { icon: '🌿', bg: '#f0fdf4' },
  'INFRASTRUCTURE': { icon: '🏗️', bg: '#f0f9ff' },
  'SERVICE_QUALITY': { icon: '🌟', bg: '#fdf4ff' },
  'GENERAL_FEEDBACK': { icon: '💬', bg: '#fff7ed' }
};

function severityToUrgency(sev) {
  if (!sev) return 'MEDIUM';
  const s = (sev + '').toLowerCase();
  if (s.includes('low') || s.includes('minor')) return 'LOW';
  if (s.includes('high') || s.includes('severe') || s.includes('critical') || s.includes('unusable')) return 'HIGH';
  return 'MEDIUM';
}

async function submitComplaint(payload) {
  const res = await fetch(API_BASE + '/complaints', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || 'Failed to submit complaint');
  }
  return res.json();
}

async function fetchComplaints() {
  const res = await fetch(API_BASE + '/complaints');
  if (!res.ok) throw new Error('Failed to fetch complaints');
  return res.json();
}

function buildPayload(category, formData) {
  const cat = CATEGORY_MAP[category];
  const payload = {
    category: cat,
    citizenName: formData.citizenName || '',
    citizenEmail: formData.citizenEmail || '',
    citizenPhone: formData.citizenPhone || '',
    description: formData.desc || '',
    location: formData.location || '',
    issueDate: formData.issueDate || new Date().toISOString().split('T')[0],
    urgencyLevel: severityToUrgency(formData.severity) || 'MEDIUM'
  };
  if (formData.subCategory) payload.subCategory = formData.subCategory;
  if (cat === 'INFRASTRUCTURE' && formData.infrastructureType) payload.infrastructureType = formData.infrastructureType;
  if (cat === 'ENVIRONMENTAL' && formData.environmentalRiskLevel) payload.environmentalRiskLevel = formData.environmentalRiskLevel;
  if ((cat === 'SERVICE_QUALITY' || cat === 'GENERAL_FEEDBACK') && formData.satisfactionRating) payload.satisfactionRating = formData.satisfactionRating;
  if (cat === 'SERVICE_QUALITY' && !payload.satisfactionRating) payload.satisfactionRating = 3;
  return payload;
}

function transformComplaint(c) {
  const info = CAT_ICONS[c.category] || { icon: '📋', bg: '#f3f4f6' };
  return {
    id: c.id,
    ref: c.complaintRef || ('WW-' + String(c.id).padStart(6, '0')),
    title: c.subCategory || c.category,
    description: c.description,
    location: c.location,
    status: STATUS_MAP[c.status] || c.status?.toLowerCase() || 'pending',
    date: c.issueDate || (c.createdAt && c.createdAt.split('T')[0]),
    icon: info.icon,
    iconBg: info.bg
  };
}

