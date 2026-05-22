document.addEventListener('DOMContentLoaded', function () {
    loadProfile();

    document.getElementById('btnLogout').addEventListener('click', function () {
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

    //deactivate account with a boolean
    document.getElementById('btnConfirmDeactivate').addEventListener('click', function () {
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
                    mostrarNotificacao("Account deactivated successfully!", 'success');
                } else {
                    mostrarNotificacao("Failed to deactivate acount. Please try again.", 'error');
                }
            })
            .catch(error => {
                console.error("Logout error:", error);
                mostrarNotificacao("An error occurred during deactivation.", 'error');
            });
    });
});


function loadProfile() {
    fetch('/auth/profile', {
        method: 'GET',
        headers: {
            'Content-Type': 'application/json'
        },
        credentials: 'include'
    })
        .then(response => {
            if (!response.ok) throw new Error("Could not load profile data.");
            return response.json();
        })
        .then(data => {
            const profileTitle = document.querySelector('.profile-title');
            const emailSpan = document.querySelector('.profile-email span');

            if (profileTitle) profileTitle.textContent = data.username;
            if (emailSpan) emailSpan.textContent = data.email;

            const historyList = document.querySelector('.purchase-history-list');
            if (historyList) {
                historyList.innerHTML = '';

                if (!data.orders || data.orders.length === 0) {
                    const emptyMessage = document.createElement('li');
                    emptyMessage.className = 'purchase-history-item';
                    emptyMessage.style.justifyContent = 'center';
                    emptyMessage.style.color = '#777';
                    emptyMessage.style.fontStyle = 'italic';
                    emptyMessage.textContent = "You haven't made a purchase yet.";
                    historyList.appendChild(emptyMessage);
                } else {
                    data.orders.forEach(order => {
                        const li = document.createElement('li');
                        li.className = 'purchase-history-item';

                        const textoItens = order.totalItems === 1 ? '1 item' : `${order.totalItems} items`;

                        li.innerHTML = `
                            <span class="purchase-history-date">${order.date}</span>
                            <strong class="purchase-history-car">${textoItens}</strong>
                            <span class="purchase-history-price">${order.price}€</span>
                        `;
                        historyList.appendChild(li);
                    });
                }
            }
        })
        .catch(error => {
            console.error("Error loading profile:", error);
            mostrarNotificacao("Error loading user profile data.", 'error');
        });
}