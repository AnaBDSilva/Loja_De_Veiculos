document.addEventListener('DOMContentLoaded', function () {

    document.addEventListener('click', function () {
        //verificar se foi o botao de comprar um ddetermindado carro e se é um carro que tem id
        if (event.target && event.target.classList.contains('btn-book-now') && event.target.hasAttribute('data-id')) {
            //buscar o id que vem
            const produtoId = event.target.dataset.id;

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
                        alert("Veículo adicionado ao carrinho com sucesso!");
                    } else {
                        alert("Erro ao adicionar ao carrinho. Verifica se o produto existe na BD.");
                    }
                })
                .catch(error => {
                    console.error("Erro na ligação:", error);
                    alert("Erro de rede ao tentar contactar o servidor.");
                });


        }
    });

});