// auth.js - Manejo de autenticación real con Spring Security
document.addEventListener('DOMContentLoaded', function() {
    // Elementos del DOM
    const registerBody = document.getElementById('registerBody');
    const showRegister = document.getElementById('showRegister');
    const showLogin = document.getElementById('showLogin');
    const loginForm = document.getElementById('loginForm');
    const registerForm = document.getElementById('registerForm');
    const loginModalLabel = document.getElementById('loginModalLabel');
    const welcomeUser = document.getElementById('welcomeUser');
    const logoutForm = document.getElementById('logoutForm');
    const loginBtn = document.getElementById('loginBtn');

    // Mostrar elementos según autenticación (Thymeleaf ya maneja esto con sec:authorize)
    // Pero podemos actualizar dinámicamente si es necesario
    function updateUIAfterAuth() {
        // Esta función se puede usar si necesitamos actualizar la UI después del login
        if (welcomeUser && !welcomeUser.classList.contains('d-none')) {
            // Usuario autenticado
            if (loginBtn) loginBtn.style.display = 'none';
            if (logoutForm) logoutForm.classList.remove('d-none');
        } else {
            // Usuario no autenticado
            if (loginBtn) loginBtn.style.display = 'inline-block';
            if (logoutForm) logoutForm.classList.add('d-none');
        }
    }

    // Alternar entre formulario de login y registro
    if (showRegister) {
        showRegister.addEventListener('click', function() {
            if (loginForm && loginForm.parentElement) {
                loginForm.parentElement.classList.add('d-none');
            }
            if (registerBody) {
                registerBody.classList.remove('d-none');
            }
            if (loginModalLabel) {
                loginModalLabel.textContent = 'Registrarse';
            }
        });
    }

    if (showLogin) {
        showLogin.addEventListener('click', function() {
            if (registerBody) {
                registerBody.classList.add('d-none');
            }
            if (loginForm && loginForm.parentElement) {
                loginForm.parentElement.classList.remove('d-none');
            }
            if (loginModalLabel) {
                loginModalLabel.textContent = 'Iniciar sesión';
            }
        });
    }

    // Manejo de parámetros URL (error, showLogin, registered)
    const urlParams = new URLSearchParams(window.location.search);
    const loginModal = document.getElementById('loginModal');
    
    if (urlParams.has('error') || urlParams.has('showLogin')) {
        // Mostrar modal de login automáticamente
        if (loginModal) {
            const modal = new bootstrap.Modal(loginModal);
            modal.show();
            
            // Mostrar mensaje de error solo si hay error
            if (urlParams.has('error')) {
                let errorDiv = document.querySelector('#loginForm .alert-danger');
                if (!errorDiv) {
                    errorDiv = document.createElement('div');
                    errorDiv.className = 'alert alert-danger mt-2 py-2';
                    errorDiv.textContent = 'Credenciales inválidas. Intenta nuevamente.';
                    if (loginForm) {
                        loginForm.appendChild(errorDiv);
                    }
                }
            }
        }
    }
    
    if (urlParams.has('registered')) {
        // Mostrar mensaje de registro exitoso
        if (loginModal) {
            const modal = new bootstrap.Modal(loginModal);
            modal.show();
            
            let successDiv = document.querySelector('#loginForm .alert-success');
            if (!successDiv) {
                successDiv = document.createElement('div');
                successDiv.className = 'alert alert-success mt-2 py-2';
                successDiv.textContent = '¡Registro exitoso! Ahora puedes iniciar sesión.';
                if (loginForm) {
                    loginForm.appendChild(successDiv);
                }
            }
        }
    }
    
    // Limpiar URL después de mostrar mensajes
    if (urlParams.has('error') || urlParams.has('showLogin') || urlParams.has('registered')) {
        // Limpiar parámetros de la URL sin recargar la página
        const newURL = window.location.protocol + "//" + window.location.host + window.location.pathname;
        window.history.replaceState({path: newURL}, '', newURL);
    }

    // Limpiar errores al cambiar entre formularios
    function clearErrors() {
        const errors = document.querySelectorAll('.alert-danger');
        errors.forEach(error => error.remove());
    }

    if (showRegister) {
        showRegister.addEventListener('click', clearErrors);
    }
    if (showLogin) {
        showLogin.addEventListener('click', clearErrors);
    }

    // Actualizar UI inicial
    updateUIAfterAuth();
});

// Funciones del carrito (mantenidas del main.js original)
function addToCart(productoId, cantidad = 1) {
    // Obtener el token CSRF
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');

    if (!csrfToken || !csrfHeader) {
        console.error('CSRF token not found');
        return;
    }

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
                throw new Error('No autorizado - Debes iniciar sesión');
            }
            throw new Error('Error al agregar al carrito');
        }
        return response.json();
    })
    .then(data => {
        // Mostrar notificación de éxito
        const toast = document.getElementById('cartToast');
        if (toast) {
            const bsToast = new bootstrap.Toast(toast);
            const toastBody = toast.querySelector('.toast-body');
            if (toastBody) {
                toastBody.textContent = data.message || 'Producto agregado al carrito';
            }
            bsToast.show();
        }

        // Actualizar contador del carrito
        if (data.cartCount !== undefined) {
            const cartCountElement = document.getElementById('cartCount');
            if (cartCountElement) {
                cartCountElement.textContent = data.cartCount;
            }
        }

        // Abrir el offcanvas del carrito si existe
        const cartOffcanvas = document.getElementById('cartOffcanvas');
        if (cartOffcanvas) {
            const bsOffcanvas = new bootstrap.Offcanvas(cartOffcanvas);
            bsOffcanvas.show();
        }
    })
    .catch(error => {
        console.error('Error:', error);
        // Mostrar notificación de error
        const errorToast = document.getElementById('errorToast');
        if (errorToast) {
            const bsToast = new bootstrap.Toast(errorToast);
            const toastBody = errorToast.querySelector('.toast-body');
            if (toastBody) {
                toastBody.textContent = error.message || 'Error al agregar el producto al carrito';
            }
            bsToast.show();
        } else {
            alert(error.message || 'Error al agregar el producto al carrito');
        }
    });
}

function updateQuantity(productoId, cantidad) {
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');

    if (!csrfToken || !csrfHeader) {
        console.error('CSRF token not found');
        return;
    }

    fetch(`/carrito/update/${productoId}?cantidad=${cantidad}`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            [csrfHeader]: csrfToken
        },
        credentials: 'same-origin'
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Error al actualizar cantidad');
        }
        location.reload();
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