document.getElementById('changePassForm').addEventListener('submit', function(e) {
    e.preventDefault();

    const novaPassword = document.getElementById('password').value;
    const confirmarPassword = document.getElementById('confirmPassword').value;

    // 1. Validação básica no frontend
    if (novaPassword !== confirmarPassword) {
        mostrarNotificacao("The password must be the same!", 'error');
        return;
    }

    const urlParams = new URLSearchParams(window.location.search);
    const token = urlParams.get('token');

    if (!token) {
        mostrarNotificacao("Missing or invalid token.", 'error');
        return;
    }

    fetch('http://localhost:8080/auth/reset-password', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            token: token,
            novaPassword: novaPassword
        })
    })
    .then(res => res.json())
    .then(data => {
        if (data.success) {
            mostrarNotificacao('Password was changed!', 'success');
            setTimeout(() => {
                    window.location.href = "/login";
                }, 1500);
        } else {
            mostrarNotificacao(data.message || 'Error redefining the password','error');
        }
    })
    .catch(err => {
        console.error(err);
        mostrarNotificacao("Error connecting to the server", 'error');
    });
});