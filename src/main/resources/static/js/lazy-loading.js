/**
 * Lazy Loading Optimizado para Imágenes
 * Mejora el rendimiento cargando imágenes solo cuando son visibles
 */

(function() {
    'use strict';
    
    // Configuración del observer
    const imageObserverConfig = {
        root: null,
        rootMargin: '50px',
        threshold: 0.01
    };
    
    // Crear el intersection observer
    const imageObserver = new IntersectionObserver((entries, observer) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const img = entry.target;
                loadImage(img);
                observer.unobserve(img);
            }
        });
    }, imageObserverConfig);
    
    // Función para cargar imagen
    function loadImage(img) {
        const src = img.dataset.src;
        if (!src) return;
        
        // Crear una nueva imagen para precargar
        const tempImg = new Image();
        
        tempImg.onload = () => {
            img.src = src;
            img.classList.remove('lazy-loading');
            img.classList.add('lazy-loaded');
        };
        
        tempImg.onerror = () => {
            img.src = '/img/placeholder.svg';
            img.classList.remove('lazy-loading');
            img.classList.add('lazy-error');
        };
        
        tempImg.src = src;
    }
    
    // Inicializar lazy loading cuando el DOM esté listo
    function initLazyLoading() {
        const lazyImages = document.querySelectorAll('img[data-src]');
        
        if ('IntersectionObserver' in window) {
            // Usar Intersection Observer para navegadores modernos
            lazyImages.forEach(img => {
                img.classList.add('lazy-loading');
                imageObserver.observe(img);
            });
        } else {
            // Fallback para navegadores antiguos
            lazyImages.forEach(img => {
                loadImage(img);
            });
        }
    }
    
    // Ejecutar cuando el DOM esté listo
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initLazyLoading);
    } else {
        initLazyLoading();
    }
    
    // Exponer función global para reinicializar después de cargas dinámicas
    window.reinitLazyLoading = initLazyLoading;
    
})();

/**
 * Optimización de Tarjetas de Productos
 * Carga progresiva de contenido
 */
(function() {
    'use strict';
    
    const cardObserverConfig = {
        root: null,
        rootMargin: '100px',
        threshold: 0.1
    };
    
    const cardObserver = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('card-visible');
                cardObserver.unobserve(entry.target);
            }
        });
    }, cardObserverConfig);
    
    function initCardAnimation() {
        const cards = document.querySelectorAll('.producto-card, .categoria-card, .card');
        cards.forEach(card => {
            card.classList.add('card-hidden');
            cardObserver.observe(card);
        });
    }
    
    // Ejecutar cuando el DOM esté listo
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initCardAnimation);
    } else {
        initCardAnimation();
    }
    
})();

/**
 * Prefetch de enlaces críticos
 * Precarga páginas importantes en segundo plano
 */
(function() {
    'use strict';
    
    function prefetchLink(url) {
        const link = document.createElement('link');
        link.rel = 'prefetch';
        link.href = url;
        document.head.appendChild(link);
    }
    
    function initPrefetch() {
        // Prefetch de páginas importantes
        const criticalPages = [
            '/productos',
            '/carrito',
            '/css/style.css',
            '/js/app-mejorado.js'
        ];
        
        // Esperar 2 segundos antes de hacer prefetch
        setTimeout(() => {
            criticalPages.forEach(url => prefetchLink(url));
        }, 2000);
    }
    
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initPrefetch);
    } else {
        initPrefetch();
    }
    
})();

/**
 * Debounce para eventos de scroll/resize
 */
window.debounce = function(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
};

/**
 * CSS para lazy loading
 */
const style = document.createElement('style');
style.textContent = `
    img.lazy-loading {
        background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
        background-size: 200% 100%;
        animation: loading 1.5s ease-in-out infinite;
        min-height: 200px;
    }
    
    @keyframes loading {
        0% { background-position: 200% 0; }
        100% { background-position: -200% 0; }
    }
    
    img.lazy-loaded {
        animation: fadeIn 0.5s ease-in;
    }
    
    @keyframes fadeIn {
        from { opacity: 0; }
        to { opacity: 1; }
    }
    
    .card-hidden {
        opacity: 0;
        transform: translateY(20px);
        transition: opacity 0.6s ease, transform 0.6s ease;
    }
    
    .card-visible {
        opacity: 1;
        transform: translateY(0);
    }
`;
document.head.appendChild(style);
