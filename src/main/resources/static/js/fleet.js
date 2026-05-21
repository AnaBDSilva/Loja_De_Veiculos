document.addEventListener('DOMContentLoaded', function () {

    document.addEventListener('click', function (event) {
        //verificar se foi o botao de comprar um ddetermindado carro e se é um carro que tem id
        if (event.target && event.target.classList.contains('btn-book-now') && event.target.hasAttribute('data-id')) {
            //tirar o foco
            event.target.blur();
            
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
                .then(async response => {
                    if (response.ok) {
                        mostrarNotificacao("Product added to cart!", 'success');

                        if (typeof window.updateNavbarCart === 'function') {
                            window.updateNavbarCart();
                        }
                    } else {
                        try {
                            const errorData = await response.json();
                            
                            mostrarNotificacao(errorData.message || "Couldn't add product to cart.", 'error');
                        } catch (e) {
                            mostrarNotificacao("Couldn't add product to cart.", 'error');
                        }
                    }
                })
                .catch(error => {
                    console.error("Erro na ligação:", error);
                    mostrarNotificacao("Error in server connection", 'error');
                });
        }
    });

});

function executeFilter() {
    const selectedCategory = document.getElementById("filter-categoria").value.toLowerCase();
    const selectedBrand = document.getElementById("filter-brand").value.toLowerCase();
    const selectedModel = document.getElementById("filter-model").value.toLowerCase();  

    const products = document.querySelectorAll('.product-card');

    products.forEach(product => {
        const category = (product.getAttribute('data-category') || '').toLowerCase();
        const brand = (product.getAttribute('data-brand') || '').toLowerCase();
        const model = (product.getAttribute('data-model') || '').toLowerCase();

        const matchesCategory = selectedCategory === 'all' || category === selectedCategory;
        const matchesBrand = selectedBrand === 'all' || brand === selectedBrand;
        const matchesModel = selectedModel === 'all' || model === selectedModel;

        if (matchesBrand && matchesCategory && matchesModel) {
            product.style.display = 'block';
        } else {
            product.style.display = 'none';
        }
    });

    $('#modalFiltrar').modal('hide');
}