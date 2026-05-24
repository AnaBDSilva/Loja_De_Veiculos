let emailToDeactivate = "";

document.getElementById('btnTriggerModal').addEventListener('click', function () {
    const emailInput = document.getElementById('adminTargetEmail');
    emailToDeactivate = emailInput.value.trim();
    
    if(!emailToDeactivate) {
        return mostrarNotificacao("Please enter a valid email address.", 'error');
    }

    document.getElementById('modalTargetEmailDisplay').textContent = emailToDeactivate;
    $('#adminDeactivateModal').modal('show');
});

document.getElementById('btnConfirmAdminDeactivate').addEventListener('click', function () {
    $('#adminDeactivateModal').modal('hide');

    fetch('/admin/users/deactivate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: emailToDeactivate })
    })
    .then(response => {
        if (response.ok) {
            mostrarNotificacao("User account deactivated successfully!", 'success');
            document.getElementById('adminTargetEmail').value = '';
        } else {
            mostrarNotificacao("User not found or could not be deactivated.", 'error');
        }
    })
    .catch(error => {
        console.error("Admin request error:", error);
        mostrarNotificacao("An internal error occurred while processing the request.", 'error');
    });
});
