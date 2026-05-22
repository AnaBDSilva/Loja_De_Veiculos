document.getElementById('btnLogout').addEventListener('click', function() {
    fetch('/auth/logout', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        credentials: 'include'
    })
    .then(response => {
        if (response.ok) {
            window.location.href = "/auth/login";
        } else {
            mostrarNotificacao("Failed to log out. Please try again.", 'error');
        }
    })
    .catch(error => {
        console.error("Logout error:", error);
        mostrarNotificacao("An error occurred during logout.", 'error');
    });
});

//deactivate account with a integer
document.getElementById('btnConfirmDeactivate').addEventListener('click', function() {
    fetch('/auth/deactivate', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        credentials: 'include'
    })
    .then(response => {
        if (response.ok) {
            window.location.href = "/auth/login";
        } else {
            mostrarNotificacao("Failed to deactivate acount. Please try again.", 'error');
        }
    })
    .catch(error => {
        console.error("Logout error:", error);
        mostrarNotificacao("An error occurred during deactivation.", 'error');
    });
});