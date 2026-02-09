/**
 * Funciones globales que deben estar disponibles antes de cargar cualquier contenido
 * para evitar errores de "function is not defined" en onclick handlers
 */

// Función global para cambiar idioma (recarga con ?lang=)
window.cambiarIdioma = function(lang) {
    const url = new URL(window.location.href);
    url.searchParams.set('lang', lang);
    window.location.href = url.toString();
};

// Función global para toggle del modo oscuro
window.toggleDarkMode = function() {
    const body = document.body;
    const html = document.documentElement;
    const current = body.getAttribute('data-theme') || 'light';
    const next = current === 'dark' ? 'light' : 'dark';
    
    body.setAttribute('data-theme', next);
    html.setAttribute('data-theme', next);
    
    if (next === 'dark') {
        body.classList.add('dark-mode');
        html.classList.add('dark-mode');
    } else {
        body.classList.remove('dark-mode');
        html.classList.remove('dark-mode');
    }
    
    try { 
        localStorage.setItem('theme', next);
        localStorage.setItem('darkMode', next === 'dark' ? 'enabled' : 'disabled');
    } catch(e) {
        console.error('Error guardando tema:', e);
    }
    
    const icon = document.getElementById('darkModeIcon');
    if (icon) { 
        icon.className = next === 'dark' ? 'fas fa-sun' : 'fas fa-moon'; 
    }
    
    // Actualizar navbar si la función existe
    if (typeof window.updateNavbarTheme === 'function') {
        setTimeout(() => window.updateNavbarTheme(), 10);
    }
};

// Aplicar tema guardado al cargar la página (antes de que se renderice)
(function() {
    try { 
        const saved = localStorage.getItem('theme') || 'light'; 
        const html = document.documentElement;
        
        html.setAttribute('data-theme', saved);
        
        // Actualizar clase dark-mode para compatibilidad
        if (saved === 'dark') {
            html.classList.add('dark-mode');
        } else {
            html.classList.remove('dark-mode');
        }
    } catch(e) {
        console.error('Error aplicando tema:', e);
    }
})();

// Detectar y mostrar el idioma actual en el selector
document.addEventListener('DOMContentLoaded', function() {
    try {
        // Actualizar selector de idioma actual
        const langParam = new URLSearchParams(window.location.search).get('lang');
        const currentLangEl = document.getElementById('currentLang');
        
        if (currentLangEl) {
            // Intentar obtener idioma de varios lugares
            let currentLang = langParam;
            
            // Si no hay parámetro lang, buscar en cookies
            if (!currentLang) {
                const cookies = document.cookie.split(';');
                for (let cookie of cookies) {
                    const [name, value] = cookie.trim().split('=');
                    if (name === 'LOCALE') {
                        currentLang = value;
                        break;
                    }
                }
            }
            
            // Si no hay cookie, verificar el tag <html lang="">
            if (!currentLang) {
                currentLang = document.documentElement.lang || 'es';
            }
            
            // Actualizar el texto del selector
            if (currentLang) {
                currentLangEl.textContent = currentLang.toUpperCase();
            }
        }
        
        // Actualizar icono de modo oscuro
        const saved = localStorage.getItem('theme') || 'light';
        const icon = document.getElementById('darkModeIcon'); 
        if (icon) { 
            icon.className = saved === 'dark' ? 'fas fa-sun' : 'fas fa-moon'; 
        }
        
        // Aplicar tema al body también
        const html = document.documentElement;
        if (saved === 'dark') {
            document.body.classList.add('dark-mode');
            document.body.setAttribute('data-theme', 'dark');
            html.classList.add('dark-mode');
            html.setAttribute('data-theme', 'dark');
        } else {
            document.body.classList.remove('dark-mode');
            document.body.setAttribute('data-theme', 'light');
            html.classList.remove('dark-mode');
            html.setAttribute('data-theme', 'light');
        }
    } catch(e) {
        console.error('Error al detectar idioma:', e);
    }
});

// Función global para actualizar el contador del carrito
window.updateCartCount = function() {
    fetch('/api/carrito/count', {
        method: 'GET',
        headers: {
            'Content-Type': 'application/json',
            'X-Requested-With': 'XMLHttpRequest'
        },
        credentials: 'same-origin'
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Error al obtener contador del carrito');
        }
        return response.json();
    })
    .then(data => {
        // Actualizar todos los badges de carrito (cartCount y cartBadge)
        const countElements = [
            document.getElementById('cartCount'),
            document.getElementById('cartBadge')
        ];
        
        countElements.forEach(countElement => {
            if (countElement) {
                countElement.textContent = data.count || 0;
                
                // Añadir animación
                countElement.classList.add('animate__animated', 'animate__bounce');
                setTimeout(() => {
                    countElement.classList.remove('animate__animated', 'animate__bounce');
                }, 1000);
            }
        });
    })
    .catch(error => {
        console.error('Error actualizando contador del carrito:', error);
    });
};
