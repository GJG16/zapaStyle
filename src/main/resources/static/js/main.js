// Funciones del carrito
function addToCart(productoId, cantidad = 1) {
    // Obtener el token CSRF
    const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

    fetch(`/carrito/add/${productoId}?cantidad=${cantidad}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            [csrfHeader]: csrfToken
        },
        credentials: 'same-origin'
    })
    .then(response => {
        if (!response.ok) {
            if(response.status === 404) {
                throw new Error('Producto no encontrado');
            } else if(response.status === 403) {
                throw new Error('No autorizado');
            }
            throw new Error('Error al agregar al carrito');
        }
        return response.json();
    })
    .then(data => {
        // Mostrar notificación de éxito
        const toast = new bootstrap.Toast(document.getElementById('cartToast'));
        const toastBody = document.querySelector('#cartToast .toast-body');
        toastBody.textContent = data.message || 'Producto agregado al carrito';
        toast.show();

        // Actualizar contador del carrito dinámicamente
        if (data.cartCount !== undefined) {
            const cartCountElement = document.getElementById('cartCount');
            if (cartCountElement) {
                cartCountElement.textContent = data.cartCount;
                // Añadir animación
                cartCountElement.classList.add('animate__animated', 'animate__bounce');
                setTimeout(() => {
                    cartCountElement.classList.remove('animate__animated', 'animate__bounce');
                }, 1000);
            }
        } else {
            // Si no viene en la respuesta, llamar al endpoint
            if (typeof updateCartCount === 'function') {
                updateCartCount();
            }
        }

        // Abrir el offcanvas del carrito
        const cartOffcanvas = new bootstrap.Offcanvas(document.getElementById('cartOffcanvas'));
        cartOffcanvas.show();
    })
    .catch(error => {
        console.error('Error:', error);
        // Mostrar notificación de error
        const toast = new bootstrap.Toast(document.getElementById('errorToast'));
        const toastBody = document.querySelector('#errorToast .toast-body');
        toastBody.textContent = error.message || 'Error al agregar el producto al carrito';
        toast.show();
    });
}

// Agregar al carrito usando el nombre de archivo de la imagen
function addToCartByImage(fileName, cantidad = 1){
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    fetch(`/carrito/add/imagen/${encodeURIComponent(fileName)}?cantidad=${cantidad}`, {
        method: 'POST',
        headers: {
            'Accept':'application/json',
            ...(csrfHeader && csrfToken ? { [csrfHeader]: csrfToken } : {})
        }
    }).then(r => {
        if(!r.ok) throw r; return r.json();
    }).then(data => {
        const toast = new bootstrap.Toast(document.getElementById('cartToast'));
        document.querySelector('#cartToast .toast-body').textContent = data.message || 'Agregado';
        toast.show();
        if (data.cartCount !== undefined) {
            const cartCountElement = document.getElementById('cartCount');
            if (cartCountElement) cartCountElement.textContent = data.cartCount;
        }
        const cartOffcanvas = document.getElementById('cartOffcanvas');
        if (cartOffcanvas) new bootstrap.Offcanvas(cartOffcanvas).show();
    }).catch(async err => {
        let msg = 'Error al agregar';
        try { if (err.json) { const d = await err.json(); if (d.message) msg = d.message; } } catch(_){ }
        const toast = new bootstrap.Toast(document.getElementById('errorToast'));
        document.querySelector('#errorToast .toast-body').textContent = msg;
        toast.show();
    });
}

function updateQuantity(productoId, cantidad) {
    if (cantidad < 1) return;
    // Obtener CSRF
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');

    // Enviar la cantidad como query param para que el controlador la lea como @RequestParam
    fetch(`/carrito/update/${productoId}?cantidad=${encodeURIComponent(cantidad)}`, {
        method: 'POST',
        headers: {
            ...(csrfHeader && csrfToken ? { [csrfHeader]: csrfToken } : {})
        },
        credentials: 'same-origin'
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Error al actualizar cantidad');
        }
        return response.json();
    })
    .then(data => {
        // Actualizar input de cantidad y totales en la vista si es necesario
        const qtyInput = document.getElementById(`qty-${productoId}`);
        if (qtyInput) qtyInput.value = cantidad;
        // actualizar contador si viene en la respuesta
        if (data.cartCount !== undefined) {
            const cartCountElement = document.getElementById('cartCount');
            if (cartCountElement) cartCountElement.textContent = data.cartCount;
        }
        // actualizar totales si vienen
        if (data.totalUSD !== undefined) {
            const totalUsdEl = document.getElementById('totalUSD');
            if (totalUsdEl) totalUsdEl.textContent = data.totalUSD.toFixed(2);
        }
        if (data.totalPEN !== undefined) {
            const totalPenEl = document.getElementById('totalPEN');
            if (totalPenEl) totalPenEl.textContent = data.totalPEN.toFixed(2);
        }
    })
    .catch(error => {
        console.error('Error:', error);
        alert('Error al actualizar la cantidad');
    });
}

function changeQty(productoId, delta) {
    const input = document.getElementById(`qty-${productoId}`);
    if (!input) return;
    let current = parseInt(input.value, 10);
    if (isNaN(current)) current = 1;
    const next = current + delta;
    if (next < 1) return; // no permitir menos de 1
    updateQuantity(productoId, next);
}

function removeFromCart(productoId) {
    if (!confirm('¿Está seguro de eliminar este producto del carrito?')) return;
    // Obtener CSRF para enviar la petición correctamente
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');

    fetch(`/carrito/remove/${productoId}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            ...(csrfHeader && csrfToken ? { [csrfHeader]: csrfToken } : {})
        },
        credentials: 'same-origin'
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Error al eliminar del carrito');
        }
        location.reload();
    })
    .catch(error => {
        console.error('Error:', error);
        alert('Error al eliminar el producto del carrito');
    });
}

// Inicialización general
document.addEventListener('DOMContentLoaded', function () {
    // La versión original intentaba manipular secciones por id; aquí dejamos la lógica mínima
    const registerBody = document.getElementById('registerBody');
    const showRegister = document.getElementById('showRegister');
    const showLogin = document.getElementById('showLogin');
    const loginForm = document.getElementById('loginForm');
    const registerForm = document.getElementById('registerForm');
    const loginBtn = document.getElementById('loginBtn');
    const logoutBtn = document.getElementById('logoutBtn');

    let users = [
        { username: 'admin', password: 'admin123', email: '', isAdmin: true }
    ];

    // Persistencia del usuario logueado
    const savedUser = localStorage.getItem('currentUser');
    if (savedUser) {
        showWelcome(savedUser);
    }

    if (showRegister) {
        showRegister.addEventListener('click', function() {
            if (loginForm) loginForm.parentElement.classList.add('d-none');
            if (registerBody) registerBody.classList.remove('d-none');
            const label = document.getElementById('loginModalLabel');
            if (label) label.textContent = 'Registrarse';
        });
    }
    if (showLogin) {
        showLogin.addEventListener('click', function() {
            if (registerBody) registerBody.classList.add('d-none');
            if (loginForm) loginForm.parentElement.classList.remove('d-none');
            const label = document.getElementById('loginModalLabel');
            if (label) label.textContent = 'Iniciar sesión';
        });
    }

    if (loginForm) {
        loginForm.addEventListener('submit', function(e) {
            e.preventDefault();
            const user = document.getElementById('loginUser').value.trim();
            const pass = document.getElementById('loginPass').value;
            const found = users.find(u => u.username === user && u.password === pass);
            if (found) {
                showWelcome(found.username);
                bootstrap.Modal.getInstance(document.getElementById('loginModal')).hide();
            } else {
                alert('Usuario o contraseña incorrectos');
            }
        });
    }

    if (registerForm) {
        registerForm.addEventListener('submit', function(e) {
            e.preventDefault();
            const user = document.getElementById('registerUser').value.trim();
            const email = document.getElementById('registerEmail').value.trim();
            const pass = document.getElementById('registerPass').value;
            if (users.some(u => u.username === user)) {
                alert('El usuario ya existe');
                return;
            }
            users.push({ username: user, password: pass, email: email, isAdmin: false });
            alert('Registro exitoso. Ahora puedes iniciar sesión.');
            if (registerBody) registerBody.classList.add('d-none');
            if (loginForm) loginForm.parentElement.classList.remove('d-none');
            const label = document.getElementById('loginModalLabel');
            if (label) label.textContent = 'Iniciar sesión';
        });
    }

    if (logoutBtn) {
        logoutBtn.addEventListener('click', function() { hideWelcome(); });
    }
});

function showWelcome(name) {
    const welcome = document.getElementById('welcomeUser');
    if (!welcome) return;
    welcome.textContent = `Bienvenido "${name}"`;
    welcome.classList.remove('d-none');
    const loginBtn = document.getElementById('loginBtn');
    const logoutBtn = document.getElementById('logoutBtn');
    if (loginBtn) loginBtn.classList.add('d-none');
    if (logoutBtn) logoutBtn.classList.remove('d-none');
    localStorage.setItem('currentUser', name);
}

function hideWelcome() {
    const welcome = document.getElementById('welcomeUser');
    if (welcome) welcome.classList.add('d-none');
    const loginBtn = document.getElementById('loginBtn');
    const logoutBtn = document.getElementById('logoutBtn');
    if (loginBtn) loginBtn.classList.remove('d-none');
    if (logoutBtn) logoutBtn.classList.add('d-none');
    localStorage.removeItem('currentUser');
}

// ==================== MODO OSCURO ====================
function toggleDarkMode() {
    const body = document.body;
    const isDark = body.classList.toggle('dark-mode');
    localStorage.setItem('darkMode', isDark ? 'enabled' : 'disabled');
    
    // Cambiar icono
    const icon = document.getElementById('darkModeIcon');
    if (icon) {
        icon.className = isDark ? 'fas fa-sun' : 'fas fa-moon';
    }
}

// Cargar preferencia de modo oscuro al iniciar
document.addEventListener('DOMContentLoaded', function() {
    const darkMode = localStorage.getItem('darkMode');
    if (darkMode === 'enabled') {
        document.body.classList.add('dark-mode');
        const icon = document.getElementById('darkModeIcon');
        if (icon) icon.className = 'fas fa-sun';
    }
});

// ==================== CAMBIO DE IDIOMA ====================
function cambiarIdioma(lang) {
    // Cambiar el parámetro de idioma en la URL
    const url = new URL(window.location.href);
    url.searchParams.set('lang', lang);
    window.location.href = url.toString();
}

// Actualizar el selector de idioma actual
document.addEventListener('DOMContentLoaded', function() {
    const params = new URLSearchParams(window.location.search);
    const currentLang = params.get('lang') || 'es';
    const langDisplay = document.getElementById('currentLang');
    if (langDisplay) {
        langDisplay.textContent = currentLang.toUpperCase();
    }
});
