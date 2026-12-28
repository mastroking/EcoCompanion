document.getElementById('login-form').addEventListener('submit', function (event) {
    event.preventDefault();

    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;

    // L'endpoint reale e' /api/auth/login e riceve username/password
    // come parametri form, rispondendo con il token JWT in testo semplice.
    fetch('/api/auth/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        body: new URLSearchParams({ username, password })
    })
        .then(response => {
            if (!response.ok) {
                return response.text().then(err => {
                    alert('Login failed: ' + err);
                    throw new Error(err);
                });
            }
            return response.text();
        })
        .then(token => {
            localStorage.setItem('token', token);
            localStorage.setItem('jwtToken', token);
            window.location.href = '/premi.html';
        })
        .catch(error => console.error('Error:', error));
});
