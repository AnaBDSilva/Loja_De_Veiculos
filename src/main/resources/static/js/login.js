document.getElementById('loginform').addEventListener("submit", function (e) {
    const inputs = document.getElementById("loginform").elements;
    const username = inputs["username"];
    const password = inputs["password"];

    if(!username || !password){
        alert('Insert email and password.');
        return;
    }

    fetch()
    
    
});