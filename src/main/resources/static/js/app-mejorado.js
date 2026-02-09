// ZapaStyle - JavaScript Principal con todas las mejoras
// ================================================

// 1. CONFIGURACIÓN GLOBAL Y JWT
// ================================================
const API_BASE_URL = '/api';
let authToken = localStorage.getItem('authToken');
let refreshToken = localStorage.getItem('refreshToken');
let currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');
let isDarkMode = localStorage.getItem('darkMode') === 'true';
let currentLanguage = localStorage.getItem('language') || 'es';

// 2. AUTENTICACIÓN Y JWT
// ================================================
function setAuthToken(token, refresh) {
    authToken = token;
    refreshToken = refresh;
    localStorage.setItem('authToken', token);
    localStorage.setItem('refreshToken', refresh);
}

function clearAuthToken() {
    authToken = null;
    refreshToken = null;
    localStorage.removeItem('authToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('currentUser');
}

async function refreshAuthToken() {
    try {
        const response = await fetch(`${API_BASE_URL}/auth/refresh`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ refreshToken })
        });
        
        if (response.ok) {
            const data = await response.json();
            setAuthToken(data.accessToken, data.refreshToken);
            return data.accessToken;
        } else {
            clearAuthToken();
            window.location.href = '/login';
        }
    } catch (error) {
        console.error('Error refreshing token:', error);
        clearAuthToken();
        window.location.href = '/login';
    }
}

async function fetchWithAuth(url, options = {}) {
    if (!options.headers) {
        options.headers = {};
    }
    
    if (authToken) {
        options.headers['Authorization'] = `Bearer ${authToken}`;
    }
    
    let response = await fetch(url, options);
    
    if (response.status === 401 && refreshToken) {
        await refreshAuthToken();
        if (authToken) {
            options.headers['Authorization'] = `Bearer ${authToken}`;
            response = await fetch(url, options);
        }
    }
    
    return response;
}

// 3. MODO OSCURO
// ================================================
function initDarkMode() {
    if (isDarkMode) {
        document.body.classList.add('dark-mode');
    }
    
    const toggle = document.getElementById('darkModeToggle');
    if (toggle) {
        toggle.checked = isDarkMode;
        toggle.addEventListener('change', toggleDarkMode);
    }
}

function toggleDarkMode() {
    isDarkMode = !isDarkMode;
    document.body.classList.toggle('dark-mode');
    localStorage.setItem('darkMode', isDarkMode);
    
    // Transición suave
    document.body.style.transition = 'background-color 0.3s, color 0.3s';
}

// 4. INTERNACIONALIZACIÓN (i18n)
// ================================================
const translations = {
    es: {
        welcome: 'Bienvenido',
        login: 'Iniciar Sesión',
        logout: 'Cerrar Sesión',
        cart: 'Carrito',
        wishlist: 'Lista de Deseos',
        notifications: 'Notificaciones',
        products: 'Productos',
        price: 'Precio',
        addToCart: 'Agregar al Carrito',
        addToWishlist: 'Agregar a Favoritos',
        reviews: 'Reseñas',
        rating: 'Calificación',
        search: 'Buscar',
        filter: 'Filtrar',
        sortBy: 'Ordenar por'
    },
    en: {
        welcome: 'Welcome',
        login: 'Login',
        logout: 'Logout',
        cart: 'Cart',
        wishlist: 'Wishlist',
        notifications: 'Notifications',
        products: 'Products',
        price: 'Price',
        addToCart: 'Add to Cart',
        addToWishlist: 'Add to Wishlist',
        reviews: 'Reviews',
        rating: 'Rating',
        search: 'Search',
        filter: 'Filter',
        sortBy: 'Sort by'
    },
    pt: {
        welcome: 'Bem-vindo',
        login: 'Entrar',
        logout: 'Sair',
        cart: 'Carrinho',
        wishlist: 'Lista de Desejos',
        notifications: 'Notificações',
        products: 'Produtos',
        price: 'Preço',
        addToCart: 'Adicionar ao Carrinho',
        addToWishlist: 'Adicionar aos Favoritos',
        reviews: 'Avaliações',
        rating: 'Classificação',
        search: 'Procurar',
        filter: 'Filtrar',
        sortBy: 'Ordenar por'
    }
};

function t(key) {
    return translations[currentLanguage][key] || key;
}

function changeLanguage(lang) {
    currentLanguage = lang;
    localStorage.setItem('language', lang);
    // Redirige para que Thymeleaf cargue mensajes del backend
    const url = new URL(window.location.href);
    url.searchParams.set('lang', lang);
    window.location.href = url.toString();
}

function updateUILanguage() {
    document.querySelectorAll('[data-i18n]').forEach(element => {
        const key = element.getAttribute('data-i18n');
        element.textContent = t(key);
    });
}

// 5. NOTIFICACIONES EN TIEMPO REAL (WebSocket)
// ================================================
let stompClient = null;

function connectWebSocket() {
    if (!currentUser.email) return;
    
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    
    stompClient.connect({}, function(frame) {
        console.log('Connected: ' + frame);
        
        stompClient.subscribe('/user/queue/notifications', function(notification) {
            const notif = JSON.parse(notification.body);
            showNotification(notif);
            updateNotificationBadge();
        });
    });
}

function showNotification(notif) {
    // Notificación del navegador
    if ('Notification' in window && Notification.permission === 'granted') {
        new Notification(notif.titulo, {
            body: notif.mensaje,
            icon: '/img/logo.png'
        });
    }
    
    // Notificación in-app
    const toast = document.createElement('div');
    toast.className = 'toast show';
    toast.innerHTML = `
        <div class="toast-header">
            <strong class="me-auto">${notif.titulo}</strong>
            <button type="button" class="btn-close" data-bs-dismiss="toast"></button>
        </div>
        <div class="toast-body">${notif.mensaje}</div>
    `;
    document.body.appendChild(toast);
    
    setTimeout(() => toast.remove(), 5000);
}

async function updateNotificationBadge() {
    try {
        const response = await fetchWithAuth(`${API_BASE_URL}/notificaciones/count-no-leidas`);
        const count = await response.json();
        
        const badge = document.getElementById('notificationBadge');
        if (badge) {
            badge.textContent = count;
            badge.style.display = count > 0 ? 'inline-block' : 'none';
        }
    } catch (error) {
        console.error('Error updating notification badge:', error);
    }
}

// 6. WISHLIST (LISTA DE DESEOS)
// ================================================
async function toggleWishlist(productoId) {
    console.log('🔄 Toggle wishlist para producto:', productoId);
    
    try {
        // Verificar si el usuario está autenticado
        const authResponse = await fetch('/api/usuario/actual');
        if (!authResponse.ok) {
            showToast('Debes iniciar sesión para agregar favoritos', 'warning');
            window.location.href = '/login';
            return;
        }
        
        // Verificar si existe en wishlist
        const existeResponse = await fetchWithAuth(`${API_BASE_URL}/wishlist/existe/${productoId}`);
        const existe = await existeResponse.json();
        
        console.log('¿Existe en wishlist?:', existe);
        
        if (existe) {
            // Eliminar de wishlist
            const deleteResponse = await fetchWithAuth(`${API_BASE_URL}/wishlist/eliminar/${productoId}`, {
                method: 'DELETE'
            });
            
            if (deleteResponse.ok) {
                console.log('✅ Producto eliminado de favoritos');
                showToast('❌ Eliminado de favoritos', 'info');
                updateWishlistIcon(productoId, false);
            }
        } else {
            // Agregar a wishlist
            const addResponse = await fetchWithAuth(`${API_BASE_URL}/wishlist/agregar/${productoId}`, {
                method: 'POST'
            });
            
            if (addResponse.ok) {
                console.log('✅ Producto agregado a favoritos');
                showToast('💖 Agregado a favoritos', 'success');
                updateWishlistIcon(productoId, true);
            }
        }
        
    } catch (error) {
        console.error('❌ Error toggling wishlist:', error);
        showToast('Error al actualizar favoritos', 'error');
    }
}

function updateWishlistIcon(productoId, inWishlist) {
    console.log('Actualizando icono wishlist:', productoId, inWishlist);
    
    // Buscar todos los botones de wishlist para este producto
    const buttons = document.querySelectorAll(`[onclick*="toggleWishlist(${productoId})"]`);
    
    buttons.forEach(button => {
        const icon = button.querySelector('i');
        if (icon) {
            if (inWishlist) {
                icon.classList.remove('far');
                icon.classList.add('fas');
                icon.style.color = '#ff6b6b';
            } else {
                icon.classList.remove('fas');
                icon.classList.add('far');
                icon.style.color = '#ff6b6b';
            }
        }
    });
}

// Cargar estado de wishlist al iniciar
async function cargarEstadoWishlist() {
    try {
        const authResponse = await fetch('/api/usuario/actual');
        if (!authResponse.ok) return;
        
        const itemsResponse = await fetchWithAuth(`${API_BASE_URL}/wishlist/items`);
        if (!itemsResponse.ok) return;
        
        const items = await itemsResponse.json();
        console.log('📋 Wishlist cargada:', items);
        
        // Actualizar iconos para todos los productos en wishlist
        items.forEach(item => {
            if (item.producto && item.producto.id) {
                updateWishlistIcon(item.producto.id, true);
            }
        });
        
    } catch (error) {
        console.log('No se pudo cargar wishlist:', error);
    }
}

// Ejecutar al cargar la página
document.addEventListener('DOMContentLoaded', function() {
    cargarEstadoWishlist();
});

// 7. REVIEWS Y RATINGS
// ================================================
async function loadReviews(productoId) {
    try {
        const response = await fetch(`${API_BASE_URL}/reviews/producto/${productoId}`);
        const reviews = await response.json();
        
        const statsResponse = await fetch(`${API_BASE_URL}/reviews/producto/${productoId}/stats`);
        const stats = await statsResponse.json();
        
        displayReviews(reviews, stats);
    } catch (error) {
        console.error('Error loading reviews:', error);
    }
}

function displayReviews(reviews, stats) {
    const container = document.getElementById('reviewsContainer');
    if (!container) return;
    
    let html = `
        <div class="review-stats mb-4">
            <h3>Calificación promedio: ${stats.averageRating.toFixed(1)} 
            <span class="text-warning">${'★'.repeat(Math.round(stats.averageRating))}</span></h3>
            <p>${stats.totalReviews} reseñas</p>
        </div>
        <div class="reviews-list">
    `;
    
    reviews.forEach(review => {
        html += `
            <div class="review-item mb-3 p-3 border rounded">
                <div class="d-flex justify-content-between">
                    <strong>${review.usuario.nombre}</strong>
                    <span class="text-warning">${'★'.repeat(review.rating)}</span>
                </div>
                <p class="mt-2">${review.comentario}</p>
                <small class="text-muted">${formatDate(review.fechaCreacion)}</small>
                ${review.respuestaAdmin ? `
                    <div class="admin-response mt-2 p-2 bg-light rounded">
                        <strong>Respuesta del vendedor:</strong>
                        <p>${review.respuestaAdmin}</p>
                    </div>
                ` : ''}
            </div>
        `;
    });
    
    html += '</div>';
    container.innerHTML = html;
}

async function submitReview(productoId, rating, comentario) {
    try {
        const response = await fetchWithAuth(`${API_BASE_URL}/reviews`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: new URLSearchParams({
                productoId,
                rating,
                comentario
            })
        });
        
        if (response.ok) {
            showToast('Reseña enviada para moderación', 'success');
            document.getElementById('reviewForm').reset();
        }
    } catch (error) {
        console.error('Error submitting review:', error);
        showToast('Error al enviar reseña', 'error');
    }
}

// 8. CUPONES DE DESCUENTO
// ================================================
async function aplicarCupon(codigo, montoCompra) {
    try {
        const response = await fetch(`${API_BASE_URL}/cupones/validar?codigo=${codigo}&monto=${montoCompra}`);
        const data = await response.json();
        
        if (data.valido) {
            showToast(`¡Cupón aplicado! Descuento: $${data.descuento}`, 'success');
            updateCarritoTotal(data.montoFinal);
            return data;
        } else {
            showToast('Cupón inválido o expirado', 'error');
            return null;
        }
    } catch (error) {
        console.error('Error applying coupon:', error);
        showToast('Error al aplicar cupón', 'error');
        return null;
    }
}

// 9. BÚSQUEDA Y FILTROS AVANZADOS
// ================================================
let currentFilters = {
    categoria: null,
    precioMin: null,
    precioMax: null,
    ordenar: 'nombre',
    busqueda: ''
};

async function buscarProductos() {
    const searchInput = document.getElementById('searchInput');
    if (searchInput) {
        currentFilters.busqueda = searchInput.value;
        await cargarProductos();
    }
}

async function aplicarFiltros() {
    const categoria = document.getElementById('filtroCategoria')?.value;
    const precioMin = document.getElementById('filtroPrecioMin')?.value;
    const precioMax = document.getElementById('filtroPrecioMax')?.value;
    const ordenar = document.getElementById('filtroOrdenar')?.value;
    
    currentFilters = {
        ...currentFilters,
        categoria: categoria || null,
        precioMin: precioMin || null,
        precioMax: precioMax || null,
        ordenar: ordenar || 'nombre'
    };
    
    await cargarProductos();
}

async function cargarProductos(page = 0, size = 12) {
    try {
        const params = new URLSearchParams({
            page,
            size,
            sort: currentFilters.ordenar
        });
        
        if (currentFilters.busqueda) params.append('search', currentFilters.busqueda);
        if (currentFilters.categoria) params.append('categoria', currentFilters.categoria);
        if (currentFilters.precioMin) params.append('precioMin', currentFilters.precioMin);
        if (currentFilters.precioMax) params.append('precioMax', currentFilters.precioMax);
        
        const response = await fetch(`${API_BASE_URL}/productos?${params}`);
        const data = await response.json();
        
        displayProductos(data.content);
        displayPagination(data);
    } catch (error) {
        console.error('Error loading products:', error);
    }
}

// 10. PAGINACIÓN
// ================================================
function displayPagination(data) {
    const container = document.getElementById('paginationContainer');
    if (!container) return;
    
    let html = '<nav><ul class="pagination">';
    
    // Botón anterior
    html += `
        <li class="page-item ${data.first ? 'disabled' : ''}">
            <a class="page-link" href="#" onclick="cargarProductos(${data.number - 1})">Anterior</a>
        </li>
    `;
    
    // Números de página
    for (let i = 0; i < data.totalPages; i++) {
        html += `
            <li class="page-item ${i === data.number ? 'active' : ''}">
                <a class="page-link" href="#" onclick="cargarProductos(${i})">${i + 1}</a>
            </li>
        `;
    }
    
    // Botón siguiente
    html += `
        <li class="page-item ${data.last ? 'disabled' : ''}">
            <a class="page-link" href="#" onclick="cargarProductos(${data.number + 1})">Siguiente</a>
        </li>
    `;
    
    html += '</ul></nav>';
    container.innerHTML = html;
}

// 11. SKELETON LOADERS
// ================================================
function showSkeletonLoader(containerId) {
    const container = document.getElementById(containerId);
    if (!container) return;
    
    const skeletons = Array(6).fill(0).map(() => `
        <div class="col-md-4 mb-4">
            <div class="card skeleton">
                <div class="skeleton-image"></div>
                <div class="card-body">
                    <div class="skeleton-text"></div>
                    <div class="skeleton-text short"></div>
                </div>
            </div>
        </div>
    `).join('');
    
    container.innerHTML = skeletons;
}

// 12. LAZY LOADING DE IMÁGENES
// ================================================
function initLazyLoading() {
    const imageObserver = new IntersectionObserver((entries, observer) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const img = entry.target;
                img.src = img.dataset.src;
                img.classList.add('loaded');
                observer.unobserve(img);
            }
        });
    });
    
    document.querySelectorAll('img[data-src]').forEach(img => {
        imageObserver.observe(img);
    });
}

// 13. UTILIDADES
// ================================================
function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast-notification ${type}`;
    toast.textContent = message;
    document.body.appendChild(toast);
    
    setTimeout(() => {
        toast.classList.add('show');
    }, 100);
    
    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString(currentLanguage, {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
    });
}

function formatCurrency(amount) {
    return new Intl.NumberFormat(currentLanguage, {
        style: 'currency',
        currency: currentLanguage === 'en' ? 'USD' : currentLanguage === 'pt' ? 'BRL' : 'MXN'
    }).format(amount);
}

// 14. INICIALIZACIÓN
// ================================================
document.addEventListener('DOMContentLoaded', function() {
    initDarkMode();
    updateUILanguage();
    initLazyLoading();
    
    if (currentUser.email) {
        connectWebSocket();
        updateNotificationBadge();
    }
    
    // Solicitar permiso para notificaciones
    if ('Notification' in window && Notification.permission === 'default') {
        Notification.requestPermission();
    }
    
    // Inicializar búsqueda con autocompletado
    const searchInput = document.getElementById('searchInput');
    if (searchInput) {
        searchInput.addEventListener('input', debounce(buscarProductos, 500));
    }
});

// Función debounce para búsqueda
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

// ================================================
// FUNCIONES ADICIONALES CRÍTICAS
// ================================================

// 15. BUSCAR PRODUCTOS (navbar-mejorado.html)
// ================================================
function buscarProductos() {
    const searchInput = document.getElementById('searchInput');
    if (!searchInput) return;
    
    const query = searchInput.value.trim();
    
    if (query.length === 0) {
        return;
    }
    
    // Redirigir a página de productos con query
    window.location.href = `/productos?buscar=${encodeURIComponent(query)}`;
}

// 15.5 AGREGAR AL CARRITO (función principal)
// ================================================
async function agregarAlCarrito(productoId, cantidad = 1, talla = null) {
    try {
        const csrfToken = getCsrfToken();
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content') || 'X-CSRF-TOKEN';
        
        // Construir URL con parámetros
        let url = `/carrito/add/${productoId}?cantidad=${cantidad}`;
        if (talla) {
            url += `&talla=${encodeURIComponent(talla)}`;
        }
        
        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                [csrfHeader]: csrfToken
            },
            credentials: 'same-origin'
        });
        
        if (response.ok) {
            const data = await response.json();
            showToast(data.message || 'Producto agregado al carrito', 'success');
            await actualizarBadgeCarrito();
        } else if (response.status === 401 || response.status === 403) {
            showToast('Debes iniciar sesión para agregar productos al carrito', 'warning');
            setTimeout(() => {
                window.location.href = '/login';
            }, 2000);
        } else {
            const error = await response.json();
            showToast(error.message || 'Error al agregar al carrito', 'error');
        }
    } catch (error) {
        console.error('Error adding to cart:', error);
        showToast('Error de conexión', 'error');
    }
}

// 16. AGREGAR AL CARRITO POR IMAGEN (ofertas.html)
// ================================================
async function addToCartByImage(imageName) {
    try {
        // Fallback: agregar por imagen directamente al carrito
        const csrfToken = getCsrfToken();
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content') || 'X-CSRF-TOKEN';
        
        const cartResponse = await fetch(`/carrito/add/imagen/${encodeURIComponent(imageName)}?cantidad=1`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                [csrfHeader]: csrfToken
            },
            credentials: 'same-origin'
        });
        
        if (cartResponse.ok) {
            const data = await cartResponse.json();
            showToast(data.message || 'Producto agregado al carrito', 'success');
            await actualizarBadgeCarrito();
        } else if (cartResponse.status === 401 || cartResponse.status === 403) {
            showToast('Debes iniciar sesión para agregar productos al carrito', 'warning');
            setTimeout(() => {
                window.location.href = '/login';
            }, 2000);
        } else {
            showToast('Error al agregar producto', 'error');
        }
    } catch (error) {
        console.error('Error adding product by image:', error);
        showToast('Error de conexión', 'error');
    }
}

// 17. APLICAR FILTROS (productos.html)
// ================================================
function aplicarFiltros() {
    const categoria = document.getElementById('filtroCategoria')?.value || '';
    const precioMin = document.getElementById('precioMin')?.value || '';
    const precioMax = document.getElementById('precioMax')?.value || '';
    const ordenar = document.getElementById('ordenar')?.value || '';
    const buscar = document.getElementById('buscarInput')?.value || '';
    
    // Construir URL con parámetros
    const params = new URLSearchParams();
    
    if (categoria) params.append('cat', categoria);
    if (precioMin) params.append('minPrecio', precioMin);
    if (precioMax) params.append('maxPrecio', precioMax);
    if (ordenar) params.append('orden', ordenar);
    if (buscar) params.append('buscar', buscar);
    
    // Redirigir con filtros
    window.location.href = `/productos?${params.toString()}`;
}

// 18. APLICAR CUPÓN (carrito.html)
// ================================================
async function aplicarCupon() {
    const codigoCupon = document.getElementById('cuponCodigo')?.value;
    
    if (!codigoCupon) {
        showToast('Ingresa un código de cupón', 'warning');
        return;
    }
    
    try {
        const response = await fetchWithAuth(`${API_BASE_URL}/cupones/validar`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ codigo: codigoCupon })
        });
        
        if (response.ok) {
            const cupon = await response.json();
            
            // Mostrar cupón aplicado
            showToast(`Cupón aplicado: ${cupon.descuento}% de descuento`, 'success');
            
            // Actualizar UI del carrito
            document.getElementById('cuponAplicado')?.classList.remove('d-none');
            document.getElementById('cuponNombre').textContent = cupon.codigo;
            document.getElementById('cuponDescuento').textContent = `${cupon.descuento}%`;
            
            // Recalcular total
            recalcularTotal(cupon.descuento);
            
        } else {
            const error = await response.json();
            showToast(error.mensaje || 'Cupón inválido o expirado', 'error');
        }
    } catch (error) {
        console.error('Error applying coupon:', error);
        showToast('Error al aplicar cupón', 'error');
    }
}

// 19. ELIMINAR CUPÓN (carrito.html)
// ================================================
function eliminarCupon() {
    document.getElementById('cuponAplicado')?.classList.add('d-none');
    document.getElementById('cuponCodigo').value = '';
    recalcularTotal(0);
    showToast('Cupón eliminado', 'info');
}

// 20. RECALCULAR TOTAL CON DESCUENTO
// ================================================
function recalcularTotal(descuento) {
    const subtotalElement = document.getElementById('subtotal');
    if (!subtotalElement) return;
    
    const subtotal = parseFloat(subtotalElement.textContent.replace(/[^0-9.]/g, ''));
    const descuentoMonto = (subtotal * descuento) / 100;
    const total = subtotal - descuentoMonto;
    
    document.getElementById('descuentoMonto').textContent = formatCurrency(descuentoMonto);
    document.getElementById('total').textContent = formatCurrency(total);
}

// 21. OBTENER TOKEN CSRF
// ================================================
function getCsrfToken() {
    const metaTag = document.querySelector('meta[name="_csrf"]');
    return metaTag ? metaTag.getAttribute('content') : '';
}

// 22. ACTUALIZAR BADGE DEL CARRITO
// ================================================
async function actualizarBadgeCarrito() {
    try {
        const response = await fetch('/carrito/api/carrito/count', {
            credentials: 'same-origin'
        });
        
        // Si no está autenticado o hay error, ocultar badge
        if (!response.ok) {
            const badge = document.querySelector('#cartBadge');
            if (badge) {
                badge.textContent = '0';
                badge.style.display = 'none';
            }
            return;
        }
        
        const contentType = response.headers.get('content-type');
        if (!contentType || !contentType.includes('application/json')) {
            // Respuesta no es JSON, probablemente es una redirección a login
            const badge = document.querySelector('#cartBadge');
            if (badge) {
                badge.textContent = '0';
                badge.style.display = 'none';
            }
            return;
        }
        
        const data = await response.json();
        const badge = document.querySelector('#cartBadge');
        if (badge) {
            badge.textContent = data.count || 0;
            badge.style.display = data.count > 0 ? 'inline-block' : 'none';
        }
    } catch (error) {
        // Silenciar error si no está autenticado
        console.debug('Cart badge not updated (user may not be authenticated):', error.message);
        const badge = document.querySelector('#cartBadge');
        if (badge) {
            badge.textContent = '0';
            badge.style.display = 'none';
        }
    }
}

// 23. CAMBIAR CANTIDAD EN CARRITO
// ================================================
async function changeQty(productoId, delta) {
    try {
        const quantityInput = document.getElementById(`qty-${productoId}`);
        if (!quantityInput) {
            console.error('Input de cantidad no encontrado para producto:', productoId);
            return;
        }
        
        const currentQty = parseInt(quantityInput.value);
        const newQty = currentQty + delta;
        
        if (newQty < 1) {
            await removeFromCart(productoId);
            return;
        }
        
        const csrfToken = getCsrfToken();
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content') || 'X-CSRF-TOKEN';
        
        const formData = new FormData();
        formData.append('cantidad', newQty);
        formData.append('_csrf', csrfToken);
        
        const response = await fetch(`/carrito/update/${productoId}`, {
            method: 'POST',
            headers: {
                [csrfHeader]: csrfToken
            },
            body: formData
        });
        
        if (response.ok) {
            showToast('Cantidad actualizada', 'success');
            location.reload(); // Recargar para actualizar totales
        } else {
            const error = await response.json();
            showToast(error.message || 'Error al actualizar cantidad', 'error');
        }
    } catch (error) {
        console.error('Error changing quantity:', error);
        showToast('Error al actualizar cantidad', 'error');
    }
}

// 24. ELIMINAR DEL CARRITO
// ================================================
async function removeFromCart(productoId) {
    if (!confirm('¿Eliminar este producto del carrito?')) {
        return;
    }
    
    try {
        const csrfToken = getCsrfToken();
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content') || 'X-CSRF-TOKEN';
        
        const formData = new FormData();
        formData.append('_csrf', csrfToken);
        
        const response = await fetch(`/carrito/remove/${productoId}`, {
            method: 'POST',
            headers: {
                [csrfHeader]: csrfToken
            },
            body: formData
        });
        
        if (response.ok) {
            const data = await response.json();
            showToast(data.message || 'Producto eliminado del carrito', 'success');
            await actualizarBadgeCarrito();
            location.reload();
        } else {
            const error = await response.json();
            showToast(error.message || 'Error al eliminar producto', 'error');
        }
    } catch (error) {
        console.error('Error removing from cart:', error);
        showToast('Error al eliminar producto', 'error');
    }
}

// ================================================
// WRAPPERS Y UTILIDADES QUE USAN LAS VISTAS (ES)
// ================================================
// Algunas vistas invocan funciones con nombres en español. Aquí
// añadimos implementaciones livianas o aliases a las existentes
// para evitar errores en consola y mantener compatibilidad.

// Aplica el tema guardado (modo claro/oscuro) leyendo localStorage
function aplicarTemaGuardado() {
    try {
        const saved = localStorage.getItem('darkMode') === 'true';
        isDarkMode = saved;
        document.body.classList.toggle('dark-mode', saved);
    } catch (e) {
        console.warn('No se pudo aplicar el tema guardado:', e);
    }
}

// Aplica el idioma guardado y refresca los textos con data-i18n
function aplicarIdiomaGuardado() {
    try {
        const savedLang = localStorage.getItem('language') || currentLanguage || 'es';
        currentLanguage = savedLang;
        updateUILanguage();
    } catch (e) {
        console.warn('No se pudo aplicar el idioma guardado:', e);
    }
}

// Determina si el usuario está autenticado en el cliente
function isUserAuthenticated() {
    try {
        // Si existe un meta con el estado, úsalo
        const metaAuth = document.querySelector('meta[name="authenticated"]');
        if (metaAuth) {
            return metaAuth.getAttribute('content') === 'true';
        }
        // Fallback a información local (JWT o currentUser)
        return !!(currentUser && currentUser.email) || !!authToken;
    } catch (e) {
        return false;
    }
}

// Alias en español a la conexión de WebSocket
function conectarWebSocket() {
    try {
        if (typeof connectWebSocket === 'function') {
            connectWebSocket();
        }
    } catch (e) {
        console.warn('No se pudo conectar WebSocket:', e);
    }
}

// Carga/actualiza el contador de notificaciones (badge)
async function cargarNotificaciones() {
    try {
        if (typeof updateNotificationBadge === 'function') {
            await updateNotificationBadge();
        }
    } catch (e) {
        console.warn('No se pudieron cargar notificaciones:', e);
    }
}

// Carga/actualiza el contador de wishlist si hay endpoint disponible
async function cargarContadorWishlist() {
    try {
        const badge = document.getElementById('wishlistCount');
        if (!badge) return; // si no hay badge, no hacemos nada

        const resp = await fetch('/api/wishlist/count', { headers: authToken ? { 'Authorization': `Bearer ${authToken}` } : {} });
        if (resp.ok) {
            const data = await resp.json();
            const count = data.count ?? data ?? 0;
            badge.textContent = count;
            badge.style.display = count > 0 ? 'inline-block' : 'none';
        }
    } catch (e) {
        // Silencioso para no romper la UI si el endpoint no existe
        console.warn('No se pudo actualizar el contador de wishlist:', e);
    }
}

// Alias a la función existente para el carrito
async function actualizarContadorCarrito() {
    try {
        if (typeof actualizarBadgeCarrito === 'function') {
            await actualizarBadgeCarrito();
        }
    } catch (e) {
        console.warn('No se pudo actualizar el contador de carrito:', e);
    }
}
