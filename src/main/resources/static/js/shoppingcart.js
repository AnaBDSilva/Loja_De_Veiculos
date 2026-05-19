document.addEventListener('DOMContentLoaded', function () {
    renderShoppingCart();

    const tbody = document.getElementById('cart-items-tbody');
    const cartForm = document.querySelector('form');

    tbody.addEventListener('click', function (event) {
        const deleteButton = event.target.closest('.btn-delete-item');

        if (deleteButton) {
            event.preventDefault();

            const productId = deleteButton.dataset.id;

            fetch('/cart/delete', {
                method: 'DELETE',
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    productId: productId,
                    quantity: 1
                })
            })
                .then(response => {
                    if (response.ok) {
                        mostrarNotificacao("Product deleted from cart!", 'success');

                        //atualizar o carrinho da navbar e o carrinho grande
                        if (typeof window.updateNavbarCart === 'function') {
                            window.updateNavbarCart();
                        }

                        renderShoppingCart();
                    } else {
                        mostrarNotificacao("Couldn't delete product from cart.", 'error');
                    }
                })
                .catch(error => {
                    console.error("Erro na ligação:", error);
                    mostrarNotificacao("Error in server connection", 'error');
                });
        }
    });

    cartForm.addEventListener('submit', function () {
        event.preventDefault();

        const payInfo = getPaymentInfo();

        if (!payInfo.customerName) {
            mostrarNotificacao("Need to insert the name", 'warning');
            return;
        }

        //tecnicamente nao processamos o pagamento entao vai direto ao recibo
        fetch("/receipt/download", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(payInfo)
        })
            .then(async response => {
                if (!response.ok) {
                    //verificar s eouve um erro e mostrar
                    try {
                        const errorData = await response.json();
                        mostrarNotificacao(errorData.error || 'Error generating receipt', 'error');
                    } catch (e) {
                        mostrarNotificacao('Error generating receipt', 'error');
                    }
                    return null;
                }
                return response.blob();
            })
            .then(blob => {
                if (!blob) {
                    return;
                }

                mostrarNotificacao("Receipt generated successfully!", 'success');
                const url = window.URL.createObjectURL(blob);

                const a = document.createElement('a');
                a.style.display = 'none';
                a.href = url;

                a.download = `receipt-${Date.now()}.pdf`;

                document.body.appendChild(a);
                a.click();

                document.body.removeChild(a);
                window.URL.revokeObjectURL(url);

                window.location.reload();
            });
    });

    function getPaymentInfo() {
        const nameFull = document.querySelector('input[name="customerName"]').value;
        const cardNumber = document.querySelector('input[name="cardNumber"]').value;
        const val = document.querySelector('input[name="expiry"]').value;
        const cvc = document.querySelector('input[name="cvc"]').value;

        return {
            customerName: nameFull,
            cardNumber: cardNumber,
            expiry: val,
            cvc: cvc
        };
    }

    function renderShoppingCart() {
        fetch('/cart/items')
            .then(response => {
                if (!response.ok) {
                    mostrarNotificacao("Error while loading cart items", 'error');
                    return { 'success': false };
                }
                return response.json();
            })
            .then(data => {
                if (data.success === false) {
                    return;
                }
                const tbody = document.getElementById('cart-items-tbody');
                const subtotalSpan = document.getElementById('cart-summary-subtotal');
                const totalH3 = document.getElementById('cart-summary-total');

                tbody.innerHTML = "";

                //se o carrinho estiver vazio
                if (!data.items || data.items.length === 0) {
                    tbody.innerHTML = `
                    <tr class="empty-cart-row">
                        <td colspan="5" class="text-center" style="padding-top: 100px; border: none;">
                            Your cart is currently empty.
                        </td>
                    </tr>
                `;
                    subtotalSpan.textContent = "0.00€";
                    totalH3.textContent = "0.00€";
                    return;
                }

                //para cada produto constroi o html
                //dunno how to do the image(do later)
                data.items.forEach(item => {
                    const tr = document.createElement('tr');
                    tr.innerHTML = `
                    <td>
                        <img src="https://via.placeholder.com/60x40" class="product-img pull-left" alt="Car" style="margin-right: 10px;">
                        <div class="product-info">
                            <h5 style="margin: 0; font-size: 14px;">${item.product.name}</h5>
                        </div>
                    </td>
                    <td>${item.product.price.toLocaleString('pt-PT', { style: 'currency', currency: 'EUR' })}</td>
                    <td>
                        <input type="text" class="form-control input-sm" value="${item.quantity}" min="1" disabled>
                    </td>
                    <td>${item.totalPrice.toLocaleString('pt-PT', { style: 'currency', currency: 'EUR' })}</td>
                    <td><a href="#" class="text-danger btn-delete-item" data-id="${item.product.id}"><i class="fa fa-trash-o"></i></a></td>
                `;
                    tbody.appendChild(tr);
                });

                const formattedTotal = data.totalCartPrice.toLocaleString('pt-PT', { style: 'currency', currency: 'EUR' });
                subtotalSpan.textContent = formattedTotal;
                totalH3.textContent = formattedTotal;

                if (typeof window.updateNavbarCart === 'function') {
                    window.updateNavbarCart();
                }
            })
            .catch(error => {
                console.error("Error in the cart:", error);
            });
    }
})