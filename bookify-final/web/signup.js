document.addEventListener('DOMContentLoaded', function() {

    // Form inputs
    const signupForm = document.querySelector('.signup-form');
    const passwordInput = document.getElementById('signupPass');
    const confirmPassInput = document.getElementById('confirmPass');

    // Add password strength indicator
    if (passwordInput) {
        const strengthIndicator = document.createElement('div');
        strengthIndicator.className = 'password-strength';
        strengthIndicator.innerHTML = '<div class="password-strength-bar"></div>';
        passwordInput.parentNode.insertBefore(strengthIndicator, passwordInput.nextSibling);

        passwordInput.addEventListener('input', function() {
            checkPasswordStrength(this.value);
        });
    }

    // Add input animations
    const inputs = document.querySelectorAll('.signup-form input, .signup-form select');
    inputs.forEach(input => {
        input.addEventListener('focus', function() {
            this.style.transform = 'translateY(-2px)';
        });

        input.addEventListener('blur', function() {
            this.style.transform = 'translateY(0)';
        });
    });

    console.log('Bookify Signup - Page loaded successfully! 📝');
});

// Check password strength
function checkPasswordStrength(password) {
    const strengthBar = document.querySelector('.password-strength-bar');
    if (!strengthBar) return;

    let strength = 0;

    if (password.length >= 8) strength++;
    if (password.match(/[a-z]/) && password.match(/[A-Z]/)) strength++;
    if (password.match(/[0-9]/)) strength++;
    if (password.match(/[^a-zA-Z0-9]/)) strength++;

    strengthBar.className = 'password-strength-bar';

    if (strength === 0) {
        strengthBar.style.width = '0';
    } else if (strength <= 2) {
        strengthBar.classList.add('strength-weak');
    } else if (strength === 3) {
        strengthBar.classList.add('strength-medium');
    } else {
        strengthBar.classList.add('strength-strong');
    }
}

// Fake signup function
function fakeSignup() {
    const fullName = document.getElementById('fullName').value.trim();
    const email = document.getElementById('signupEmail').value.trim();
    const phone = document.getElementById('phone').value.trim();
    const password = document.getElementById('signupPass').value;
    const confirmPass = document.getElementById('confirmPass').value;
    const role = document.getElementById('signupRole').value;
    const termsAccepted = document.getElementById('terms').checked;
    const submitBtn = document.querySelector('.signup-form button[type="submit"]');

    // Validate full name
    if (fullName.length < 3) {
        showNotification('Numele trebuie să aibă cel puțin 3 caractere!', 'error');
        return false;
    }

    // Validate email
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
        showNotification('Te rugăm să introduci un email valid!', 'error');
        return false;
    }

    // Validate phone (if provided)
    if (phone && phone.length < 10) {
        showNotification('Numărul de telefon trebuie să aibă cel puțin 10 cifre!', 'error');
        return false;
    }

    // Validate password length
    if (password.length < 8) {
        showNotification('Parola trebuie să aibă cel puțin 8 caractere!', 'error');
        return false;
    }

    // Validate password strength
    if (!password.match(/[a-z]/) || !password.match(/[A-Z]/) || !password.match(/[0-9]/)) {
        showNotification('Parola trebuie să conțină litere mari, mici și cifre!', 'error');
        return false;
    }

    // Validate password confirmation
    if (password !== confirmPass) {
        showNotification('Parolele nu se potrivesc!', 'error');
        return false;
    }

    // Validate terms acceptance
    if (!termsAccepted) {
        showNotification('Trebuie să accepți termenii și condițiile!', 'error');
        return false;
    }

    // Show loading state
    const originalText = submitBtn.textContent;
    submitBtn.disabled = true;
    submitBtn.textContent = 'Se creează contul...';
    submitBtn.style.opacity = '0.7';

    // Simulate API call
    setTimeout(() => {
        submitBtn.disabled = false;
        submitBtn.textContent = originalText;
        submitBtn.style.opacity = '1';

        const roleText = role === 'ADMIN' ? 'Administrator' : 'Client';

        showNotification(
            `Felicitări, ${fullName}! Contul tău de ${roleText} a fost creat cu succes! (DEMO - funcționalitate reală în aplicația Java)`,
            'success'
        );

        // Simulate redirect to login
        setTimeout(() => {
            showNotification('Redirecționare către pagina de autentificare...', 'info');
            setTimeout(() => {
                window.location.href = 'login.html';
            }, 1500);
        }, 2500);
    }, 1500);

    return false;
}

// Show terms modal
function showTerms() {
    const modal = document.getElementById('termsModal');
    if (modal) {
        modal.style.display = 'flex';
        setTimeout(() => {
            modal.querySelector('.modal-content').style.transform = 'scale(1)';
            modal.querySelector('.modal-content').style.opacity = '1';
        }, 10);
    }
}

// Close terms modal
function closeTerms() {
    const modal = document.getElementById('termsModal');
    if (modal) {
        modal.querySelector('.modal-content').style.transform = 'scale(0.9)';
        modal.querySelector('.modal-content').style.opacity = '0';

        setTimeout(() => {
            modal.style.display = 'none';
        }, 300);
    }
}

// Close modal when clicking outside
window.addEventListener('click', function(event) {
    const modal = document.getElementById('termsModal');
    if (event.target === modal) {
        closeTerms();
    }
});

// Close modal with Escape key
document.addEventListener('keydown', function(event) {
    if (event.key === 'Escape') {
        closeTerms();
    }
});

// Custom notification system
function showNotification(message, type = 'info') {
    const existing = document.querySelector('.notification');
    if (existing) existing.remove();

    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;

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