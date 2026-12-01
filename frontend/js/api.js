/**
 * FitFair Unified API Client & Utilities
 */

const API_BASE = 'http://localhost:8080';

// Reusable Fetch Wrapper
async function request(endpoint, options = {}) {
    const defaultHeaders = {
        'Content-Type': 'application/json',
        'Accept': 'application/json'
    };

    const config = {
        ...options,
        headers: {
            ...defaultHeaders,
            ...options.headers
        },
        credentials: 'include'
    };

    if (config.body && typeof config.body !== 'string') {
        config.body = JSON.stringify(config.body);
    }

    try {
        const response = await fetch(`${API_BASE}${endpoint}`, config);
        const data = await response.json().catch(() => null);

        if (!response.ok) {
            const errorMessage = (data && data.message) || `HTTP error ${response.status}: ${response.statusText}`;
            if (response.status === 401 && !endpoint.includes('/api/auth/me') && !endpoint.includes('/api/auth/login')) {
                showToast('Session expired. Redirecting to login...', 'danger');
                setTimeout(() => { window.location.href = '/login.html'; }, 1000);
            }
            throw new Error(errorMessage);
        }

        return data;
    } catch (err) {
        console.error(`API Error [${endpoint}]:`, err);
        throw err;
    }
}

// API Endpoints Object
const api = {
    auth: {
        login: (username, password) => request('/api/auth/login', { method: 'POST', body: { username, password } }),
        register: (data) => request('/api/auth/register', { method: 'POST', body: data }),
        logout: () => request('/api/auth/logout', { method: 'POST' }),
        me: () => request('/api/auth/me')
    },
    memberships: {
        me: () => request('/api/memberships/me'),
        all: () => request('/api/memberships/my-all'),
        get: (id) => request(`/api/memberships/${id}`),
        history: (id) => request(`/api/memberships/${id}/history`)
    },
    freezes: {
        create: (data) => request('/api/freezes', { method: 'POST', body: data }),
        mine: () => request('/api/freezes/my-requests'),
        get: (id) => request(`/api/freezes/${id}`),
        cancel: (id) => request(`/api/freezes/${id}/cancel`, { method: 'POST' }),
        policy: () => request('/api/freezes/policy')
    },
    staff: {
        pendingFreezes: () => request('/api/staff/freezes/pending'),
        allFreezes: () => request('/api/staff/freezes'),
        getFreeze: (id) => request(`/api/staff/freezes/${id}`),
        approveFreeze: (id, remarks) => request(`/api/staff/freezes/${id}/approve`, { method: 'POST', body: { remarks } }),
        rejectFreeze: (id, remarks) => request(`/api/staff/freezes/${id}/reject`, { method: 'POST', body: { remarks } }),
        disputes: () => request('/api/staff/disputes'),
        assignDispute: (id) => request(`/api/staff/disputes/${id}/assign`, { method: 'POST' }),
        resolveDispute: (id, status, remarks) => request(`/api/staff/disputes/${id}/resolve`, { method: 'POST', body: { status, resolutionRemarks: remarks } }),
        dashboard: () => request('/api/staff/dashboard')
    },
    admin: {
        dashboard: () => request('/api/admin/dashboard'),
        users: () => request('/api/admin/users'),
        createStaff: (data) => request('/api/admin/staff', { method: 'POST', body: data }),
        toggleActive: (userId) => request(`/api/admin/users/${userId}/toggle-active`, { method: 'POST' }),
        memberships: () => request('/api/admin/memberships'),
        policies: () => request('/api/admin/policies'),
        updatePolicy: (data) => request('/api/admin/policies', { method: 'PUT', body: data }),
        auditHistory: () => request('/api/admin/audit-history')
    },
    disputes: {
        create: (data) => request('/api/disputes', { method: 'POST', body: data }),
        mine: () => request('/api/disputes/mine'),
        get: (id) => request(`/api/disputes/${id}`)
    }
};

// UI Toast Utility
function showToast(message, type = 'info') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        document.body.appendChild(container);
    }

    const toastId = 'toast_' + Date.now();
    const bgClass = type === 'success' ? 'bg-success text-white' :
                    type === 'danger' ? 'bg-danger text-white' :
                    type === 'warning' ? 'bg-warning text-dark' : 'bg-primary text-white';

    const toastHtml = `
        <div id="${toastId}" class="toast align-items-center ${bgClass} border-0 shadow mb-2" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body fw-medium">
                    ${message}
                </div>
                <button type="button" class="btn-close ${type !== 'warning' ? 'btn-close-white' : ''} me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        </div>
    `;

    container.insertAdjacentHTML('beforeend', toastHtml);
    const toastEl = document.getElementById(toastId);
    if (window.bootstrap && window.bootstrap.Toast) {
        const toast = new bootstrap.Toast(toastEl, { delay: 4000 });
        toast.show();
        toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
    } else {
        setTimeout(() => toastEl.remove(), 4000);
    }
}

// Formatting Helpers
function formatDate(dateStr) {
    if (!dateStr) return '—';
    const d = new Date(dateStr + 'T00:00:00');
    return d.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
}

function formatDateTime(dateTimeStr) {
    if (!dateTimeStr) return '—';
    const d = new Date(dateTimeStr);
    return d.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' }) + ' ' +
           d.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
}

function statusBadge(status) {
    if (!status) return '';
    const s = status.toUpperCase();
    let badgeClass = 'status-pending';
    if (s === 'ACTIVE') badgeClass = 'status-active';
    else if (s === 'FROZEN') badgeClass = 'status-frozen';
    else if (s === 'APPROVED') badgeClass = 'status-approved';
    else if (s === 'REJECTED') badgeClass = 'status-rejected';
    else if (s === 'CANCELLED') badgeClass = 'status-cancelled';
    else if (s === 'OPEN') badgeClass = 'status-open';
    else if (s === 'UNDER_REVIEW') badgeClass = 'status-under-review';
    else if (s === 'RESOLVED') badgeClass = 'status-resolved';

    return `<span class="status-badge ${badgeClass}">${s.replace('_', ' ')}</span>`;
}
