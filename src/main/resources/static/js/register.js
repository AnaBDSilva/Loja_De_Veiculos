const url = "http://localhost:8080";

document.getElementById('registryform').addEventListener("submit", function (e) {

    e.preventDefault();

    const inputs = document.getElementById("registryform").elements;
    const username = inputs["username"].value;
    const email = inputs["email"].value;
    const password = inputs["password"].value;
    const confirmpassword = inputs["confirmpassword"].value;

    if (!password || !email || !username || !confirmpassword) {
        mostrarNotificacao('Please fill in all fields', 'error');
        return;
    }

    if (password !== confirmpassword) {
        mostrarNotificacao('Passwords do not match.', 'error');
        return;
    }

    const registerData = {
        username: username,
        email: email,
        password: password,
    };

    console.log("MY BROWSER IS SENDING THIS:", JSON.stringify(registerData));

    fetch(url + '/auth/register', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(registerData)
    })
        .then(async response => {
            const data = await response.json();

            if (!response.ok) {
                if (response.status === 400) {
                    if (data.message) {
                        mostrarNotificacao(data.message, 'error');
                    } else {
                        Object.values(data).forEach(message => {
                            mostrarNotificacao(message, 'error');
                        });

                    }
                }
                return {"success":false};
            }
            return data;
        })
        .then(data => {
            if (data.success) {
                mostrarNotificacao('Account created successfully!', 'success');;

                setTimeout(() => {
                    window.location.href = "/auth/login";
                }, 1500);
            }
        })
        .catch(error => {
            console.dir(error);
            console.error("Error in registration", error);
            mostrarNotificacao('There was a network error, please try again later.', 'error');
        });


});