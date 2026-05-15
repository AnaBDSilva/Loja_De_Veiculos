url = "http://localhost:8080"

document.getElementById('loginform').addEventListener("submit", function (e) {
    e.preventDefault();

    const inputs = document.getElementById("loginform").elements;
    const username = inputs["username"].value;
    const password = inputs["password"].value;
    const rememberMe = document.getElementById("rememberMe");
    let timeToken = false;

    if (!username || !password) {
        alert('Insert email and password.');
        return;
    }

    if (rememberMe.checked){
        timeToken = true;
    }

    const loginData = {
        username: username,
        password: password,
        rememberMe: timeToken
    };

    fetch(url + '/auth/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify(loginData)
    })
        .then(async response => {
            return response.json().catch(() => {
                return { success: false, message: "Authentication error." };
            });
        })
        .then(data => {
            if (data.success) {
                mostrarNotificacao('Successful Login!', 'success');

                setTimeout(() => {
                    window.location.href = "/index";
                }, 1500);
            } else {
                const mensagem = data.message || data.error || 'Invalid Values.';
                mostrarNotificacao(mensagem, 'error');
            }
        })
        .catch(error => {
            console.dir(error);
            console.error('Error in login:', error);
            alert('There was an error in login. Please try again later.');
        });


});