const API_BASE_URL = '/api';

let authToken = localStorage.getItem('authToken');
let currentUser = null;

// Инициализация
document.addEventListener('DOMContentLoaded', () => {
    if (authToken) {
        loadUserInfo();
        showApp();
    } else {
        showAuth();
    }
});

// Авторизация
function showLogin() {
    document.getElementById('login-form').style.display = 'flex';
    document.getElementById('register-form').style.display = 'none';
    document.querySelectorAll('.tab-btn')[0].classList.add('active');
    document.querySelectorAll('.tab-btn')[1].classList.remove('active');
    clearError();
}

function showRegister() {
    document.getElementById('login-form').style.display = 'none';
    document.getElementById('register-form').style.display = 'flex';
    document.querySelectorAll('.tab-btn')[0].classList.remove('active');
    document.querySelectorAll('.tab-btn')[1].classList.add('active');
    clearError();
}

async function register() {
    const username = document.getElementById('register-username').value;
    const email = document.getElementById('register-email').value;
    const password = document.getElementById('register-password').value;

    if (!username || !email || !password) {
        showError('Заполните все поля');
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, email, password })
        });

        if (response.ok) {
            const data = await response.json();
            authToken = data.token;
            localStorage.setItem('authToken', authToken);
            currentUser = { username: data.username, email: data.email };
            showApp();
        } else {
            const error = await response.json().catch(() => ({ message: 'Ошибка регистрации' }));
            showError(error.message || 'Ошибка регистрации');
        }
    } catch (error) {
        showError('Ошибка соединения с сервером');
    }
}

async function login() {
    const username = document.getElementById('login-username').value;
    const password = document.getElementById('login-password').value;

    if (!username || !password) {
        showError('Заполните все поля');
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (response.ok) {
            const data = await response.json();
            authToken = data.token;
            localStorage.setItem('authToken', authToken);
            currentUser = { username: data.username, email: data.email };
            showApp();
        } else {
            showError('Неверное имя пользователя или пароль');
        }
    } catch (error) {
        showError('Ошибка соединения с сервером');
    }
}

function logout() {
    authToken = null;
    localStorage.removeItem('authToken');
    currentUser = null;
    showAuth();
}

function showAuth() {
    document.getElementById('auth-section').style.display = 'block';
    document.getElementById('app-section').style.display = 'none';
}

function showApp() {
    document.getElementById('auth-section').style.display = 'none';
    document.getElementById('app-section').style.display = 'block';
    loadUserInfo();
    loadStatistics();
    loadPromises();
}

async function loadUserInfo() {
    if (currentUser) {
        document.getElementById('user-name').textContent = currentUser.username;
    }
}

// Обещания
async function createPromise() {
    const description = document.getElementById('promise-description').value;
    const durationMinutes = parseInt(document.getElementById('promise-duration').value);

    if (!description) {
        showError('Введите описание обещания');
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/promises`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify({ description, durationMinutes })
        });

        if (response.ok) {
            document.getElementById('promise-description').value = '';
            loadPromises();
            loadStatistics();
            showSuccess('Обещание создано!');
        } else {
            const error = await response.json().catch(() => ({ message: 'Ошибка создания обещания' }));
            showError(error.message || 'Ошибка создания обещания');
        }
    } catch (error) {
        showError('Ошибка соединения с сервером');
    }
}

async function loadPromises() {
    try {
        const response = await fetch(`${API_BASE_URL}/promises`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });

        if (response.ok) {
            const data = await response.json();
            displayPromises(data.promises);
        }
    } catch (error) {
        console.error('Ошибка загрузки обещаний:', error);
    }
}

function displayPromises(promises) {
    const list = document.getElementById('promises-list');
    
    if (promises.length === 0) {
        list.innerHTML = '<p style="color: #666; text-align: center; padding: 20px;">У вас пока нет обещаний</p>';
        return;
    }

    list.innerHTML = promises.map(promise => {
        const statusClass = promise.status.toLowerCase().replace('_', '-');
        const statusText = getStatusText(promise.status);
        const createdAt = new Date(promise.createdAt).toLocaleString('ru-RU');
        
        let actions = '';
        if (promise.status === 'PENDING') {
            actions = `<button onclick="startPromise(${promise.id})" class="btn btn-primary btn-small">Начать</button>`;
        } else if (promise.status === 'IN_PROGRESS') {
            actions = `
                <button onclick="completePromise(${promise.id})" class="btn btn-success btn-small">Выполнено</button>
                <button onclick="failPromise(${promise.id})" class="btn btn-danger btn-small">Не выполнено</button>
            `;
        }

        return `
            <div class="promise-card ${statusClass}">
                <div class="promise-header">
                    <div>
                        <div class="promise-description">${escapeHtml(promise.description)}</div>
                        <div class="promise-info">
                            <span>⏱️ ${promise.durationMinutes} мин</span>
                            <span>📅 ${createdAt}</span>
                        </div>
                    </div>
                    <span class="promise-status status-${statusClass}">${statusText}</span>
                </div>
                ${actions ? `<div class="promise-actions">${actions}</div>` : ''}
            </div>
        `;
    }).join('');
}

async function startPromise(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/promises/${id}/start`, {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${authToken}` }
        });

        if (response.ok) {
            loadPromises();
            showSuccess('Обещание начато!');
        }
    } catch (error) {
        showError('Ошибка');
    }
}

async function completePromise(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/promises/${id}/complete`, {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${authToken}` }
        });

        if (response.ok) {
            loadPromises();
            loadStatistics();
            showSuccess('Обещание выполнено! 🎉');
        }
    } catch (error) {
        showError('Ошибка');
    }
}

async function failPromise(id) {
    if (!confirm('Вы уверены, что хотите отметить это обещание как невыполненное?')) {
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/promises/${id}/fail`, {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${authToken}` }
        });

        if (response.ok) {
            loadPromises();
            loadStatistics();
            showSuccess('Обещание отмечено как невыполненное');
        }
    } catch (error) {
        showError('Ошибка');
    }
}

// Статистика
async function loadStatistics() {
    try {
        const response = await fetch(`${API_BASE_URL}/statistics`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });

        if (response.ok) {
            const data = await response.json();
            displayStatistics(data);
        }
    } catch (error) {
        console.error('Ошибка загрузки статистики:', error);
    }
}

function displayStatistics(stats) {
    document.getElementById('completion-rate').textContent = `${stats.completionRate.toFixed(1)}%`;
    document.getElementById('current-streak').textContent = `${stats.currentStreak} дней`;
    document.getElementById('total-promises').textContent = stats.totalPromises;

    // Частые провалы
    const failuresList = document.getElementById('failures-list');
    if (stats.mostCommonFailures && stats.mostCommonFailures.length > 0) {
        failuresList.innerHTML = stats.mostCommonFailures.map(failure => `
            <div class="failure-item">
                <span class="failure-description">${escapeHtml(failure.description)}</span>
                <span class="failure-count">${failure.count} раз</span>
            </div>
        `).join('');
    } else {
        failuresList.innerHTML = '<p style="color: #666; text-align: center; padding: 20px;">Нет данных о провалах</p>';
    }
}

function getStatusText(status) {
    const statusMap = {
        'PENDING': 'Ожидает',
        'IN_PROGRESS': 'В процессе',
        'COMPLETED': 'Выполнено',
        'FAILED': 'Не выполнено',
        'EXPIRED': 'Просрочено'
    };
    return statusMap[status] || status;
}

// Утилиты
function showError(message) {
    const errorDiv = document.getElementById('auth-error');
    errorDiv.textContent = message;
    errorDiv.classList.add('show');
    setTimeout(() => errorDiv.classList.remove('show'), 5000);
}

function showSuccess(message) {
    alert(message);
}

function clearError() {
    document.getElementById('auth-error').classList.remove('show');
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Автообновление каждые 30 секунд
setInterval(() => {
    if (authToken) {
        loadPromises();
        loadStatistics();
    }
}, 30000);

