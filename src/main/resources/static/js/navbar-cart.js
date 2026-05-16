document.addEventListener('DOMContentLoaded', function() {
    window.updateNavbarCart();
});

//window para poder ser chamado por outros
window.updateNavbarCart = function() {
    fetch('/cart/items')
        .then(response => {
            if (!response.ok) {
                mostrarNotificacao("Error while loading cart items in nav", 'error');
                return { success: false }; 
            }
            return response.json();
        })
        .then(data => {
            if (data.success === false) {
                return; 
            }
            const countBadge = document.getElementById('nav-cart-count');
            const container = document.getElementById('mini-cart-container');

            if (!countBadge || !container) return;

            countBadge.textContent = data.totalItemsCount || 0;

            if (!data.items || data.items.length === 0) {
                container.innerHTML = `<h4 class="text-center" style="margin: 15px 0;">Your cart is empty</h4>`;
                return;
            }

            let itemsHtml = '<ul class="mini-cart-list">';
            data.items.forEach(item => {
                itemsHtml += `
                    <li class="mini-item" style="display: flex; align-items: center; margin-bottom: 10px;">
                        <img src="images/vw-scirocco.png" alt="car" style="width: 50px; height: 35px; object-fit: cover; margin-right: 10px;">
                        <div class="mini-item-info" style="flex-grow: 1;">
                            <span class="name" style="display: block; font-size: 13px; font-weight: bold;">${item.product.name} (x${item.quantity})</span>
                            <span class="price" style="font-size: 12px; color: #2ecc71;">${item.totalPrice.toLocaleString('pt-PT', { style: 'currency', currency: 'EUR' })}</span>
                        </div>
                    </li>
                `;
            });
            itemsHtml += '</ul>';

            const footerHtml = `
                <div class="mini-cart-footer" style="margin-top: 15px; border-top: 1px solid #eee; padding-top: 10px;">
                    <div class="total" style="display: flex; justify-content: space-between; font-weight: bold; margin-bottom: 10px;">
                        <span>Total:</span>
                        <span>${data.totalCartPrice.toLocaleString('pt-PT', { style: 'currency', currency: 'EUR' })}</span>
                    </div>
                    <a href="/shoppingcart" class="btn btn-xs btn-success btn-block">VIEW FULL CART</a>
                </div>
            `;

            container.innerHTML = itemsHtml + footerHtml;
        })
        .catch(error => console.error("Error while updating navbar:", error));
};

window.updateNavbarCart();