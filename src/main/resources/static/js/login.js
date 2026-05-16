url = "http://localhost:8080"

document.addEventListener("DOMContentLoaded", () => {
    hideLogin(false);
});

//ato de fazer login quando se seleciona o botao de login
document.getElementById('loginform').addEventListener("submit", function (e) {
    e.preventDefault();

    const inputs = document.getElementById("loginform").elements;
    const username = inputs["username"].value;
    const password = inputs["password"].value;
    const rememberMe = document.getElementById("rememberMe");
    let timeToken = false;

    if (!username || !password) {
        mostrarNotificacao('Insert email and password.', 'warning');
        return;
    }

    //so o remember me for selecionado avisar para dar um token com mairo duracao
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

                //o login foi um sucesso entao redirecionamos para o menu principal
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

//campos necessarios
const TLsign = document.getElementById('SignInTL');
const TLreset = document.getElementById('ResetPassTL');
const FormLogin = document.getElementById('loginform');
const FormReset = document.getElementById('forgotPassForm');
const LoginExtras = document.getElementById('loginExtras');

//mostrar os campos necessarios para fazer o reset da password
document.getElementById('forgotPassword').addEventListener("click", (e) => {
    e.preventDefault();
    hideLogin(true);
})

//voltar a mostrar o login normal
document.getElementById('toLogin').addEventListener("click", (e) => {
    e.preventDefault();
    hideLogin(false);
})

function hideLogin(shouldHide){
    TLsign.hidden = shouldHide;
    FormLogin.hidden = shouldHide;
    LoginExtras.hidden = shouldHide;
    
    TLreset.hidden = !shouldHide;
    FormReset.hidden = !shouldHide;
}

document.getElementById('forgotPassForm').addEventListener("submit", function (e) {
    e.preventDefault();
    
    const userEmail = this.elements["Email"].value;

    fetch('/auth/send-reset-email', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ Email: userEmail })
    })
    .then(res => res.json())
    .then(data => {
        if (data.success) {
            mostrarNotificacao(data.message, 'success');
        } else {
            mostrarNotificacao(data.message, 'error');
        }
    })
    .catch(err => console.error("Error on reset", err));
});