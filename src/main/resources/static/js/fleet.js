document.addEventListener('DOMContentLoaded', function () {

    document.addEventListener('click', function (event) {
        //verificar se foi o botao de comprar um ddetermindado carro e se é um carro que tem id
        if (event.target && event.target.classList.contains('btn-book-now') && event.target.hasAttribute('data-id')) {
            //buscar o id que vem
            const produtoId = event.target.dataset.id;

            //fazer post do produto para o carrinho
            fetch('/cart/add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    productId: produtoId,
                    quantity: 1
                })
            })
                .then(response => {
                    if (response.ok) {
                        mostrarNotificacao("Product added to cart!", 'success');

                        if (typeof window.updateNavbarCart === 'function') {
                            window.updateNavbarCart();
                        }
                    } else {
                        mostrarNotificacao("Couldn't add product to cart.", 'error');
                    }
                })
                .catch(error => {
                    console.error("Erro na ligação:", error);
                    mostrarNotificacao("Error in server connection", 'error');
                });
        }
    });

});