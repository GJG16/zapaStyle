/**
 * Lazy Loading de Imágenes - Optimización de carga
 * Carga las imágenes solo cuando están cerca del viewport
 */

(function() {
    'use strict';
    
    // Usar Intersection Observer si está disponible
    if ('IntersectionObserver' in window) {
        const imageObserver = new IntersectionObserver((entries, observer) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    const img = entry.target;
                    
                    // Cargar imagen real
                    if (img.dataset.src) {
                        img.src = img.dataset.src;
                        img.removeAttribute('data-src');
                    }
                    
                    // Cargar srcset si existe
                    if (img.dataset.srcset) {
                        img.srcset = img.dataset.srcset;
                        img.removeAttribute('data-srcset');
                    }
                    
                    // Añadir clase de cargado
                    img.classList.add('loaded');
                    
                    // Dejar de observar esta imagen
                    observer.unobserve(img);
                }
            });
        }, {
            rootMargin: '50px 0px', // Cargar 50px antes de que entre en viewport
            threshold: 0.01
        });
        
        // Observar todas las imágenes lazy
        function observeImages() {
            const lazyImages = document.querySelectorAll('img[data-src]');
            lazyImages.forEach(img => {
                imageObserver.observe(img);
            });
        }
        
        // Ejecutar al cargar la página
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', observeImages);
        } else {
            observeImages();
        }
        
        // Re-observar cuando se añaden nuevas imágenes dinámicamente
        const mutationObserver = new MutationObserver((mutations) => {
            mutations.forEach((mutation) => {
                mutation.addedNodes.forEach((node) => {
                    if (node.nodeName === 'IMG' && node.dataset.src) {
                        imageObserver.observe(node);
                    }
                    if (node.querySelectorAll) {
                        const images = node.querySelectorAll('img[data-src]');
                        images.forEach(img => imageObserver.observe(img));
                    }
                });
            });
        });
        
        mutationObserver.observe(document.body, {
            childList: true,
            subtree: true
        });
        
    } else {
        // Fallback para navegadores antiguos
        function lazyLoadFallback() {
            const lazyImages = document.querySelectorAll('img[data-src]');
            const scrollTop = window.pageYOffset;
            
            lazyImages.forEach(img => {
                if (img.offsetTop < (window.innerHeight + scrollTop + 200)) {
                    img.src = img.dataset.src;
                    img.removeAttribute('data-src');
                    img.classList.add('loaded');
                }
            });
        }
        
        document.addEventListener('DOMContentLoaded', lazyLoadFallback);
        document.addEventListener('scroll', lazyLoadFallback);
        window.addEventListener('resize', lazyLoadFallback);
    }
})();
