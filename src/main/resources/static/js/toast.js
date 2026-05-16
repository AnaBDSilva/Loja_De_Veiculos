if (!document.getElementById('meu-toast-style')) {
    const style = document.createElement('style');
    style.id = 'meu-toast-style';
    style.textContent = `
        .minha-notificacao-container {
            position: fixed !important;
            top: 20px !important;
            right: 20px !important;
            z-index: 999999 !important;
            display: flex !important;
            flex-direction: column;
            gap: 10px;
        }
        
        .notificacao-card {
            background: #333;
            color: white !important;
            padding: 15px 25px;
            border-radius: 8px;
            min-width: 250px;
            box-shadow: 0 5px 15px rgba(0,0,0,0.3);
            display: block !important; /* Força o display */
            animation: entrar 0.4s ease-out forwards;
            font-family: sans-serif;
        }
        
        .notificacao-card.error { background-color: #ef4444 !important; }
        .notificacao-card.success { background-color: #10b981 !important; }
        .notificacao-card.warning { background-color: #f2ff00 !important; }
        
        @keyframes entrar {
            from { transform: translateX(100%); opacity: 0; }
            to { transform: translateX(0); opacity: 1; }
        }
        
        @keyframes sair {
            from { transform: translateX(0); opacity: 1; }
            to { transform: translateX(100%); opacity: 0; }
        }
    `;
    document.head.appendChild(style);
}

function mostrarNotificacao(mensagem, tipo = 'success') {
    let container = document.querySelector('.minha-notificacao-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'minha-notificacao-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `notificacao-card ${tipo}`;
    toast.textContent = mensagem;

    container.appendChild(toast);

    setTimeout(() => {
        toast.style.animation = 'sair 0.4s ease-in forwards';
        toast.addEventListener('animationend', () => {
            toast.remove();
        });
    }, 4000);
}