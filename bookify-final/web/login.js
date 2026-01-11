document.addEventListener('DOMContentLoaded', function() {

    // Login form functionality
    const loginForm = document.querySelector('.login-form');
    if (loginForm) {
        const emailInput = document.getElementById('email');
        const passInput = document.getElementById('pass');
        const roleSelect = document.getElementById('role');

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

    console.log('Bookify Login - Page loaded successfully! 🔐');
});

// Fake login function
function fakeLogin() {
    const emailInput = document.getElementById('email');
    const passInput = document.getElementById('pass');
    const roleSelect = document.getElementById('role');
    const submitBtn = document.querySelector('.login-form button[type="submit"]');

    // Validate inputs
    if (!emailInput.value || !passInput.value) {
        showNotification('Te rugăm să completezi toate câmpurile!', 'error');
        return false;
    }

    // Email validation
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(emailInput.value)) {
        showNotification('Te rugăm să introduci un email valid!', 'error');
        return false;
    }

    // Show loading state
    const originalText = submitBtn.textContent;
    submitBtn.disabled = true;
    submitBtn.textContent = 'Se încarcă...';
    submitBtn.style.opacity = '0.7';

    // Simulate login delay
    setTimeout(() => {
        submitBtn.disabled = false;
        submitBtn.textContent = originalText;
        submitBtn.style.opacity = '1';

        const role = roleSelect.value;
        const roleText = role === 'ADMIN' ? 'Administrator' : 'Client';

        showNotification(
            `Bine ai venit, ${roleText}! Acesta este un demo. Autentificarea reală se face în aplicația Java.`,
            'success'
        );

        // Simulate redirect after successful login
        setTimeout(() => {
            showNotification('Redirecționare către dashboard...', 'info');
        }, 2000);

        // Reset form after delay
        setTimeout(() => {
            emailInput.value = '';
            passInput.value = '';
        }, 3000);
    }, 1200);

    return false;
}

// Open forgot password modal
function openForgotPassword() {
    const modal = document.getElementById('forgotModal');
    if (modal) {
        modal.style.display = 'flex';
        // Animate modal entrance
        setTimeout(() => {
            modal.querySelector('.modal-content').style.transform = 'scale(1)';
            modal.querySelector('.modal-content').style.opacity = '1';
        }, 10);

        // Clear previous message
        const resetMessage = document.getElementById('resetMessage');
        if (resetMessage) resetMessage.textContent = '';

        // Clear input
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
    const sendButton = event.target;

    if (!resetEmailInput || !resetMessage) return;

    const email = resetEmailInput.value.trim();

    // Validate email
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

    // Show loading state
    sendButton.disabled = true;
    sendButton.textContent = 'Se trimite...';
    sendButton.style.opacity = '0.7';
    resetMessage.textContent = '⏳ Se procesează solicitarea...';
    resetMessage.style.color = '#6366f1';

    // Simulate API call
    setTimeout(() => {
        sendButton.disabled = false;
        sendButton.textContent = 'Trimite cod';
        sendButton.style.opacity = '1';

        resetMessage.textContent = '✅ Cod de resetare trimis! (DEMO - verifică aplicația Java pentru funcționalitate reală)';
        resetMessage.style.color = '#10b981';
        resetMessage.style.fontWeight = '500';

        // Auto close modal after success
        setTimeout(() => {
            closeForgotPassword();
            showNotification('Cod de resetare trimis cu succes!', 'success');
        }, 2500);
    }, 1500);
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