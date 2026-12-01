/**
 * FitFair Frontend Authentication & Session State Manager
 */

let currentUser = null;

async function checkAuth(allowedRoles = []) {
    try {
        const response = await api.auth.me();
        if (response && response.success && response.data) {
            currentUser = response.data;
            updateNavProfile(currentUser);

            // Role check
            if (allowedRoles.length > 0 && !allowedRoles.includes(currentUser.role)) {
                showToast('Access denied: Unauthorized role for this section', 'danger');
                if (currentUser.role === 'ROLE_MEMBER') {
                    window.location.href = '/member/dashboard.html';
                } else if (currentUser.role === 'ROLE_STAFF') {
                    window.location.href = '/staff/dashboard.html';
                } else if (currentUser.role === 'ROLE_ADMIN') {
                    window.location.href = '/admin/dashboard.html';
                }
                return false;
            }
            return currentUser;
        } else {
            handleUnauthenticated();
            return null;
        }
    } catch (e) {
        handleUnauthenticated();
        return null;
    }
}

function handleUnauthenticated() {
    const path = window.location.pathname;
    const isProtected = path.includes('/member/') || path.includes('/staff/') || path.includes('/admin/');
    if (isProtected) {
        window.location.href = '/login.html?redirect=' + encodeURIComponent(path);
    }
}

function updateNavProfile(user) {
    const userDisplay = document.getElementById('navUserDisplay');
    const userRoleEl = document.getElementById('navUserRole');
    const userPill = document.getElementById('navUserPill');

    if (userDisplay && user) {
        userDisplay.textContent = user.fullName || user.username;
    }

    if (userRoleEl && user) {
        let roleName = 'Member';
        let badgeClass = 'role-badge-member';
        if (user.role === 'ROLE_ADMIN') {
            roleName = 'Admin';
            badgeClass = 'role-badge-admin';
        } else if (user.role === 'ROLE_STAFF') {
            roleName = 'Staff';
            badgeClass = 'role-badge-staff';
        }

        userRoleEl.textContent = roleName;
        userRoleEl.className = 'user-role-badge ' + badgeClass;
    }

    if (userPill) {
        userPill.style.display = user ? 'inline-flex' : 'none';
    }

    // Bind logout buttons
    const logoutBtns = document.querySelectorAll('.btn-logout');
    logoutBtns.forEach(btn => {
        btn.onclick = async (e) => {
            e.preventDefault();
            try {
                await api.auth.logout();
                showToast('Logged out successfully', 'success');
                setTimeout(() => { window.location.href = '/login.html'; }, 500);
            } catch (err) {
                window.location.href = '/login.html';
            }
        };
    });
}
