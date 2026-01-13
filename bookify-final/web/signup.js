// Bookify Real Signup - Connects to Backend API
const API_URL = 'http://localhost:8080/api';

document.addEventListener('DOMContentLoaded', function() {
    console.log('Bookify Signup - Page loaded successfully! ✍️');

    const form = document.querySelector('.signup-form');
    if (form) {
        const inputs = form.querySelectorAll('input');
        inputs.forEach(input => {
            input.addEventListener('focus', function() {
                this.style.transform = 'translateY(-2px)';
            });
            input.addEventListener('blur', function() {
                this.style.transform = 'translateY(0)';
            });
        });
    }
});

// Real signup function that connects to backend
function signupUser() {
    const name = document.getElementById('name').value.trim();
    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value;
    const confirmPassword = document.getElementById('confirm-password').value;

    // Validation
    if (!name || !email || !password || !confirmPassword) {
        alert('Te rugăm să completezi toate câmpurile!');
        return false;
    }

    // Email validation
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
        alert('Te rugăm să introduci un email valid!');
        return false;
    }

    // Password length check
    if (password.length < 6) {
        alert('Parola trebuie să aibă cel puțin 6 caractere!');
        return false;
    }

    // Password match check
    if (password !== confirmPassword) {
        alert('Parolele nu se potrivesc!');
        return false;
    }

    const submitBtn = document.querySelector('.signup-form button[type="submit"]');
    const originalText = submitBtn.textContent;
    submitBtn.disabled = true;
    submitBtn.textContent = 'Se înregistrează...';
    submitBtn.style.opacity = '0.7';

    // Real API call
    fetch(`${API_URL}/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, email, password })
    })
    .then(response => response.json())
    .then(result => {
        submitBtn.disabled = false;
        submitBtn.textContent = originalText;
        submitBtn.style.opacity = '1';

        if (result.success) {
            alert('✅ Cont creat cu succes! Redirecționare către login...');

            // Clear form
            document.getElementById('name').value = '';
            document.getElementById('email').value = '';
            document.getElementById('password').value = '';
            document.getElementById('confirm-password').value = '';

            // Redirect to login after 2 seconds
            setTimeout(() => {
                window.location.href = 'login.html';
            }, 2000);
        } else {
            alert('❌ ' + (result.message || 'Email-ul există deja sau eroare la înregistrare'));
        }
    })
    .catch(error => {
        submitBtn.disabled = false;
        submitBtn.textContent = originalText;
        submitBtn.style.opacity = '1';

        console.error('Signup error:', error);
        alert('❌ Eroare de conexiune. Serverul este pornit?');
    });

    return false;
}

console.log('✅ Bookify signup.js loaded!');