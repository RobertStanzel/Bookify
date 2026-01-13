// Bookify Real Login - Complete Version
const API_URL = 'http://localhost:8080/api';

document.addEventListener('DOMContentLoaded', function() {
    console.log('Bookify Login - Page loaded successfully! 🔐');

    const loginForm = document.querySelector('.login-form');
    if (loginForm) {
        const emailInput = document.getElementById('email');
        const passInput = document.getElementById('pass');

        // Add input animations
        [emailInput, passInput].forEach(input => {
            if (input) {
                input.addEventListener('focus', function() {
                    this.style.transform = 'translateY(-2px)';
                });

                input.addEventListener('blur', function() {
                    this.style.transform = 'translateY(0)';
                });
            }
        });
    }
});

// Real login function that calls the backend
function fakeLogin() {
    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('pass').value;

    // Validation
    if (!email || !password) {
        showNotification('Te rugăm să completezi toate câmpurile!', 'error');
        return false;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
        showNotification('Te rugăm să introduci un email valid!', 'error');
        return false;
    }

    const submitBtn = document.querySelector('.login-form button[type="submit"]');
    if (submitBtn) {
        submitBtn.disabled = true;
        submitBtn.textContent = 'Se încarcă...';
        submitBtn.style.opacity = '0.7';
    }

    // Real API call
    fetch(`${API_URL}/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
    })
    .then(response => response.json())
    .then(result => {
        if (submitBtn) {
            submitBtn.disabled = false;
            submitBtn.textContent = 'Login';
            submitBtn.style.opacity = '1';
        }

        if (result.success) {
            // Save user data
            localStorage.setItem('userId', result.userId);
            localStorage.setItem('userName', result.name);
            localStorage.setItem('userRole', result.role);

            showNotification(`Bine ai venit, ${result.name}!`, 'success');

            // Redirect based on role
            setTimeout(() => {
                if (result.role === 'ADMIN') {
                    window.location.href = 'admin-dashboard.html';
                } else if (result.role === 'STAFF') {
                    window.location.href = 'staff-dashboard.html';
                } else {
                    window.location.href = 'client-dashboard.html';
                }
            }, 1000);
        } else {
            showNotification('Email sau parolă incorectă!', 'error');
        }
    })
    .catch(error => {
        if (submitBtn) {
            submitBtn.disabled = false;
            submitBtn.textContent = 'Login';
            submitBtn.style.opacity = '1';
        }
        console.error('Login error:', error);
        showNotification('Eroare de conexiune. Serverul este pornit?', 'error');
    });

    return false;
}

// Open forgot password modal
function openForgotPassword() {
    const modal = document.getElementById('forgotModal');
    if (modal) {
        modal.style.display = 'flex';
        setTimeout(() => {
            modal.querySelector('.modal-content').style.transform = 'scale(1)';
            modal.querySelector('.modal-content').style.opacity = '1';
        }, 10);

        const resetMessage = document.getElementById('resetMessage');
        if (resetMessage) resetMessage.textContent = '';

        const resetEmailInput = document.getElementById('resetEmail');
        if (resetEmailInput) resetEmailInput.value = '';
    }
}

// Close forgot password modal
function closeForgotPassword() {
    const modal = document.getElementById('forgotModal');
    if (modal) {
        modal.querySelector('.modal-content').style.transform = 'scale(0.9)';
        modal.querySelector('.modal-content').style.opacity = '0';

        setTimeout(() => {
            modal.style.display = 'none';
        }, 300);
    }
}

// Send reset code
function sendResetCode() {
    const resetEmailInput = document.getElementById('resetEmail');
    const resetMessage = document.getElementById('resetMessage');

    if (!resetEmailInput || !resetMessage) return;

    const email = resetEmailInput.value.trim();

    if (!email) {
        resetMessage.textContent = '❌ Te rugăm să introduci un email!';
        resetMessage.style.color = '#ef4444';
        return;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
        resetMessage.textContent = '❌ Te rugăm să introduci un email valid!';
        resetMessage.style.color = '#ef4444';
        return;
    }

    resetMessage.textContent = '✅ Cod de resetare trimis! (DEMO - verifică aplicația Java pentru funcționalitate reală)';
    resetMessage.style.color = '#10b981';
    resetMessage.style.fontWeight = '500';

    setTimeout(() => {
        closeForgotPassword();
        showNotification('Cod de resetare trimis cu succes!', 'success');
    }, 2500);
}

// Close modal when clicking outside
window.addEventListener('click', function(event) {
    const modal = document.getElementById('forgotModal');
    if (event.target === modal) {
        closeForgotPassword();
    }
});

// Close modal with Escape key
document.addEventListener('keydown', function(event) {
    if (event.key === 'Escape') {
        closeForgotPassword();
    }
});

// Custom notification system
function showNotification(message, type = 'info') {
    // Remove existing notification
    const existing = document.querySelector('.notification');
    if (existing) existing.remove();

    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;

    // Add icon based on type
    const icons = {
        info: 'ℹ️',
        error: '❌',
        success: '✅'
    };

    notification.innerHTML = `<span>${icons[type]}</span> ${message}`;

    const colors = {
        info: 'linear-gradient(135deg, #6366f1, #8b5cf6)',
        error: 'linear-gradient(135deg, #ef4444, #dc2626)',
        success: 'linear-gradient(135deg, #10b981, #059669)'
    };

    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: ${colors[type]};
        color: white;
        padding: 16px 24px;
        border-radius: 12px;
        box-shadow: 0 10px 25px rgba(0,0,0,0.2);
        z-index: 10000;
        font-weight: 500;
        max-width: 450px;
        animation: slideInRight 0.4s ease, fadeOut 0.4s ease 3.6s;
        display: flex;
        align-items: center;
        gap: 10px;
    `;

    document.body.appendChild(notification);

    setTimeout(() => notification.remove(), 4000);
}

// Add notification animations
const notificationStyle = document.createElement('style');
notificationStyle.textContent = `
    @keyframes slideInRight {
        from {
            transform: translateX(400px);
            opacity: 0;
        }
        to {
            transform: translateX(0);
            opacity: 1;
        }
    }

    @keyframes fadeOut {
        to {
            opacity: 0;
            transform: translateX(400px);
        }
    }

    .notification span {
        font-size: 1.2em;
    }
`;
document.head.appendChild(notificationStyle);

// Check if already logged in
window.addEventListener('load', () => {
    const userId = localStorage.getItem('userId');
    const userRole = localStorage.getItem('userRole');

    if (userId && userRole) {
        if (userRole === 'ADMIN') {
            window.location.href = 'admin-dashboard.html';
        } else if (userRole === 'STAFF') {
            window.location.href = 'staff-dashboard.html';
        } else {
            window.location.href = 'client-dashboard.html';
        }
    }
});