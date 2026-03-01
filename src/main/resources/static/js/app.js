// ===== КОНФИГУРАЦИЯ =====
const CONFIG = {
    baseUrl: window.location.origin,
    endpoints: [
        // 1. Добавить задачу
        {
            method: 'POST',
            path: '/api/tasks/addTask',
            label: '➕ Добавить задачу',
            dtoName: 'AddingTaskDto',
            fields: [
                { name: 'title', label: 'Название задачи', type: 'text', required: true },
                { name: 'deadline', label: 'Срок выполнения', type: 'datetime-local', required: true },
                { name: 'importantInfo', label: 'Важная задача?', type: 'checkbox' },
                { name: 'stepsAmount', label: 'Количество шагов', type: 'number', min: 1, required: true },
                { name: 'x', label: 'Сколько процентов от фрагмента задачи будет сделано через 15 мин?', type: 'array-number', required: true,
                    description: 'Введите числа через запятую, например: 25, 30, 15' },
                { name: 'complexValue', label: 'Сложность шагов (1-5)', type: 'array-number', required: true,
                    description: 'Введите числа 1-5 через запятую, например: 3, 4, 2' }
            ]
        },
        // 2. Процесс планирования
        {
            method: 'POST',
            path: '/api/tasks/process',
            label: '⚙️ Запустить процесс планирования',
            dtoName: 'AddingTimeDto',
            fields: [
                { name: 'startDate', label: 'Дата начала', type: 'date', required: true },
                { name: 'sleepMinutes', label: 'Часов сна в день', type: 'number', step: 0.1, min: 0, required: true },
                { name: 'eatMinutes', label: 'Часов приёма пищи в день', type: 'number', step: 0.1, min: 0, required: true },
                { name: 'busyHoursGeneral', label: 'Рабочих часов в день', type: 'number', step: 0.1, min: 0, required: true },
                {
                    name: 'excludedDays',
                    label: 'Исключения (дни с особым расписанием)',
                    type: 'array-object',
                    itemFields: [
                        { name: 'day', label: 'Дата', type: 'date', required: true },
                        { name: 'sleepHours', label: 'Часов сна', type: 'number', step: 0.1, required: true },
                        { name: 'busyHours', label: 'Рабочих часов', type: 'number', step: 0.1, required: true },
                        { name: 'eatHours', label: 'Часов приёма пищи', type: 'number', step: 0.1, required: true }
                    ]
                }
            ]
        },
        // 3. Показать результат (GET с параметром)
        {
            method: 'GET',
            path: '/api/tasks/showResult',
            label: '📅 Показать результат',
            hasParam: true,
            paramName: 'localDate',
            paramType: 'date'
        },
        // 4. Ручное обновление задач
        {
            method: 'POST',
            path: '/api/tasks/updateManual',
            label: '✏️ Ручное обновление задач',
            dtoName: 'PlannedTaskDto',
            fields: [
                {
                    name: 'plannedTasks',
                    label: 'Список задач',
                    type: 'array-object',
                    itemFields: [
                        { name: 'title', label: 'Название', type: 'text', required: true },
                        { name: 'deadline', label: 'Срок', type: 'datetime-local', required: true },
                        { name: 'duration', label: 'Длительность (ч)', type: 'number', step: 0.1, min: 0, required: true },
                        { name: 'urgentInfo', label: 'Срочная?', type: 'checkbox' },
                        { name: 'importantInfo', label: 'Важная?', type: 'checkbox' }
                    ]
                }
            ]
        },
        // 5. Автообновление
        {
            method: 'POST',
            path: '/api/tasks/updateAuto',
            label: '🤖 Автообновление',
            dtoName: 'AddingTimeDto',
            fields: [
                { name: 'startDate', label: 'Дата начала', type: 'date', required: true },
                { name: 'sleepMinutes', label: 'Часов сна в день', type: 'number', step: 0.1, min: 0, required: true },
                { name: 'eatMinutes', label: 'Часов приёма пищи в день', type: 'number', step: 0.1, min: 0, required: true },
                { name: 'busyHoursGeneral', label: 'Рабочих часов в день', type: 'number', step: 0.1, min: 0, required: true },
                {
                    name: 'excludedDays',
                    label: 'Исключения',
                    type: 'array-object',
                    itemFields: [
                        { name: 'day', label: 'Дата', type: 'date', required: true },
                        { name: 'sleepHours', label: 'Часов сна', type: 'number', step: 0.1, required: true },
                        { name: 'busyHours', label: 'Рабочих часов', type: 'number', step: 0.1, required: true },
                        { name: 'eatHours', label: 'Часов приёма пищи', type: 'number', step: 0.1, required: true }
                    ]
                }
            ]
        },
        // 6. Удалить задачу
        {
            method: 'DELETE',
            path: '/api/tasks/delete',
            label: '🗑️ Удалить задачу',
            dtoName: 'DeleteTaskDto',
            fields: [
                { name: 'localDate', label: 'Дата', type: 'date', required: true },
                { name: 'title', label: 'Название задачи', type: 'text', required: true }
            ]
        },
        // 7. Проблемные задачи (GET)
        {
            method: 'GET',
            path: '/api/tasks/getProblemTasks',
            label: '⚠️ Проблемные задачи',
            noBody: true
        },
        // 8. Очистить БД (DELETE)
        {
            method: 'DELETE',
            path: '/api/tasks/deleteAllSchemas',
            label: '💥 Очистить БД',
            dangerous: true,
            noBody: true
        },
        // 9. Shoutdown
        {
            method: 'POST',
            path: '/api/tasks/shoutdown',
            label: '🛑 Безопасное завершение программы',
            dangerous: true,
            noBody: true,
            confirmMessage: 'Вы уверены, что хотите завершить программу? Это остановит сервер!'
        }
    ]
};

// ===== ОСНОВНЫЕ ОБЪЕКТЫ UI И API =====
const ui = {};
const api = {};

// ===== МЕТОДЫ ДЛЯ РАБОТЫ С ДИНАМИЧЕСКИМИ МАССИВАМИ =====
// Эти методы будут вызываться через делегирование событий
ui.addArrayItem = function(containerId, itemFields, parentIndex, arrayName) {
    const container = document.getElementById(containerId);
    if (!container) return;

    const itemCount = container.children.length;
    const itemDiv = document.createElement('div');
    itemDiv.className = 'array-item';
    itemDiv.setAttribute('data-array-item', '');
    itemDiv.style.border = '1px solid #ccc';
    itemDiv.style.padding = '10px';
    itemDiv.style.marginBottom = '10px';
    itemDiv.style.borderRadius = '8px';
    itemDiv.style.position = 'relative';

    // Создаём поля для элемента
    let itemHtml = '';
    itemFields.forEach(field => {
        const fieldId = `array_${parentIndex}_${arrayName}_${itemCount}_${field.name}`;
        // Используем ту же функцию renderField, но с учётом префикса
        itemHtml += ui.renderField(field, parentIndex, `array_${parentIndex}_${arrayName}_${itemCount}`);
    });
    // Кнопка удаления
    itemHtml += `<button type="button" class="btn-remove-item" style="position: absolute; top: 5px; right: 5px; background: #e74c3c; color: white; border: none; border-radius: 4px; padding: 4px 8px; cursor: pointer;">Удалить</button>`;

    itemDiv.innerHTML = itemHtml;

    // Добавляем обработчик удаления
    const removeBtn = itemDiv.querySelector('.btn-remove-item');
    removeBtn.addEventListener('click', function(e) {
        e.stopPropagation();
        itemDiv.remove();
    });

    container.appendChild(itemDiv);
};

// Универсальный рендер поля с учётом префикса (для вложенных)
ui.renderField = function(field, parentIndex, prefix = '') {
    const fieldId = prefix ? `${prefix}_${field.name}` : `field_${parentIndex}_${field.name}`;
    let label = field.label || field.name;
    let requiredAttr = field.required ? 'required' : '';
    let valueAttr = field.defaultValue ? `value="${field.defaultValue}"` : '';
    let placeholderAttr = field.placeholder ? `placeholder="${field.placeholder}"` : '';
    let stepAttr = field.step ? `step="${field.step}"` : '';
    let minAttr = field.min !== undefined ? `min="${field.min}"` : '';
    let maxAttr = field.max !== undefined ? `max="${field.max}"` : '';

    switch (field.type) {
        case 'text':
            return `
                <div class="param-group">
                    <label>${label} ${field.required ? '*' : ''}</label>
                    <input type="text" id="${fieldId}" name="${field.name}" ${valueAttr} ${placeholderAttr} ${requiredAttr}>
                </div>
            `;
        case 'number':
            return `
                <div class="param-group">
                    <label>${label} ${field.required ? '*' : ''}</label>
                    <input type="number" id="${fieldId}" name="${field.name}" ${stepAttr} ${minAttr} ${maxAttr} ${requiredAttr}>
                </div>
            `;
        case 'date':
            return `
                <div class="param-group">
                    <label>${label} ${field.required ? '*' : ''}</label>
                    <input type="date" id="${fieldId}" name="${field.name}" ${requiredAttr}>
                </div>
            `;
        case 'datetime-local':
            return `
                <div class="param-group">
                    <label>${label} ${field.required ? '*' : ''}</label>
                    <input type="datetime-local" id="${fieldId}" name="${field.name}" ${requiredAttr}>
                </div>
            `;
        case 'checkbox':
            return `
                <div class="param-group" style="display: flex; align-items: center;">
                    <input type="checkbox" id="${fieldId}" name="${field.name}" style="width: auto; margin-right: 10px;">
                    <label>${label}</label>
                </div>
            `;
        case 'array-number':
            return `
                <div class="param-group">
                    <label>${label} ${field.required ? '*' : ''}</label>
                    <input type="text" id="${fieldId}" name="${field.name}" ${valueAttr} ${placeholderAttr} ${requiredAttr}>
                    <small style="display: block; color: #666;">${field.description || 'Введите числа через запятую'}</small>
                </div>
            `;
        default:
            return '';
    }
};

// Рендер карточек
ui.renderCards = function() {
    const container = document.getElementById('cardsContainer');
    if (!container) return;
    container.innerHTML = '';
    CONFIG.endpoints.forEach((ep, index) => {
        const card = ui.createCard(ep, index);
        container.appendChild(card);
    });
};

ui.createCard = function(ep, index) {
    const card = document.createElement('div');
    card.className = 'card';

    let html = `
        <div class="card-header">
            <span class="method-badge ${ep.method.toLowerCase()}">${ep.method}</span>
            <h3>${ep.label}</h3>
        </div>
        <div class="endpoint">${ep.path}</div>
    `;

    if (ep.hasParam) {
        html += `
            <div class="param-group">
                <label>${ep.paramName}:</label>
                <input type="${ep.paramType}" id="param_${index}" value="${ui.getDefaultDate()}">
            </div>
        `;
    } else if (ep.fields) {
        html += `<div class="dto-form" id="form_${index}">`;
        ep.fields.forEach(field => {
            if (field.type === 'array-object') {
                // Для массива объектов создаём контейнер и кнопку добавления
                const containerId = `array_${index}_${field.name}`;
                html += `
                    <div class="param-group">
                        <label>${field.label}:</label>
                        <div id="${containerId}" class="array-container"></div>
                        <button type="button" class="btn-add-array-item" data-container="${containerId}" data-fields='${JSON.stringify(field.itemFields)}' data-index="${index}" data-array-name="${field.name}" style="background: #3498db; color: white; margin-top: 5px; padding: 8px; border: none; border-radius: 4px; cursor: pointer;">+ Добавить ${field.itemLabel || 'элемент'}</button>
                    </div>
                `;
            } else {
                html += ui.renderField(field, index);
            }
        });
        html += '</div>';
    } else if (!ep.noBody) {
        html += `<div class="param-group"><textarea id="body_${index}" rows="5">${JSON.stringify(ep.dtoTemplate, null, 2)}</textarea></div>`;
    }

    html += `
        <button class="btn btn-primary ${ep.dangerous ? 'btn-danger' : ''}" data-execute-index="${index}">
            Выполнить
        </button>
    `;
    card.innerHTML = html;

    // Добавляем обработчики для кнопок "Добавить элемент" внутри карточки
    const addButtons = card.querySelectorAll('.btn-add-array-item');
    addButtons.forEach(btn => {
        btn.addEventListener('click', function(e) {
            e.preventDefault();
            const containerId = this.getAttribute('data-container');
            const fields = JSON.parse(this.getAttribute('data-fields'));
            const parentIndex = parseInt(this.getAttribute('data-index'), 10);
            const arrayName = this.getAttribute('data-array-name');
            ui.addArrayItem(containerId, fields, parentIndex, arrayName);
        });
    });

    // Обработчик для кнопки выполнения
    const execBtn = card.querySelector('[data-execute-index]');
    execBtn.addEventListener('click', function(e) {
        e.preventDefault();
        const idx = parseInt(this.getAttribute('data-execute-index'), 10);
        api.executeEndpoint(idx);
    });

    return card;
};

// Вспомогательные методы
ui.getDefaultDate = function() {
    const today = new Date();
    return today.toISOString().slice(0, 10);
};

// Сбор данных из формы с учётом вложенных массивов
ui.collectFormData = function(index, ep) {
    if (ep.hasParam) {
        const input = document.getElementById(`param_${index}`);
        return { [ep.paramName]: input ? input.value : '' };
    }
    if (!ep.fields) {
        const textarea = document.getElementById(`body_${index}`);
        return textarea ? JSON.parse(textarea.value) : {};
    }

    const data = {};
    // Сначала собираем простые поля
    ep.fields.forEach(field => {
        if (field.type === 'array-object') {
            // Собираем элементы массива
            const container = document.getElementById(`array_${index}_${field.name}`);
            if (!container) return;
            const items = [];
            const itemDivs = container.querySelectorAll('[data-array-item]');
            itemDivs.forEach((itemDiv, itemIdx) => {
                const itemData = {};
                field.itemFields.forEach(subField => {
                    const subFieldId = `array_${index}_${field.name}_${itemIdx}_${subField.name}`;
                    const subElement = document.getElementById(subFieldId);
                    if (!subElement) return;
                    let val;
                    if (subField.type === 'checkbox') {
                        val = subElement.checked;
                    } else if (subField.type === 'number') {
                        val = subElement.value ? parseFloat(subElement.value) : null;
                    } else if (subField.type === 'date' || subField.type === 'datetime-local' || subField.type === 'text') {
                        val = subElement.value || null;
                    } else if (subField.type === 'array-number') {
                        // Массив чисел из строки
                        val = subElement.value ? subElement.value.split(',').map(s => parseFloat(s.trim())).filter(n => !isNaN(n)) : [];
                    } else {
                        val = subElement.value;
                    }
                    if (val !== null && val !== '') {
                        itemData[subField.name] = val;
                    }
                });
                if (Object.keys(itemData).length > 0) {
                    items.push(itemData);
                }
            });
            if (items.length > 0) {
                data[field.name] = items;
            }
        } else {
            // Простое поле
            const element = document.getElementById(`field_${index}_${field.name}`);
            if (!element) return;
            let val;
            if (field.type === 'checkbox') {
                val = element.checked;
            } else if (field.type === 'number') {
                val = element.value ? parseFloat(element.value) : null;
            } else if (field.type === 'array-number') {
                val = element.value ? element.value.split(',').map(s => parseFloat(s.trim())).filter(n => !isNaN(n)) : [];
            } else {
                val = element.value || null;
            }
            if (val !== null && val !== '') {
                data[field.name] = val;
            }
        }
    });
    return data;
};

// ===== API ЗАПРОСЫ =====
api.executeEndpoint = async function(index) {
    const ep = CONFIG.endpoints[index];
    // Добавить этот блок для подтверждения опасных действий
    if (ep.confirmMessage) {
        if (!confirm(ep.confirmMessage)) {
            return; // пользователь отменил действие
        }
    }
    try {
        ui.setLoading(true);
        let url = CONFIG.baseUrl + ep.path;
        let options = {
            method: ep.method,
            headers: {}
        };

        if (ep.hasParam) {
            const data = ui.collectFormData(index, ep);
            const paramValue = data[ep.paramName] || '';
            url += `?${ep.paramName}=${encodeURIComponent(paramValue)}`;
        } else if (ep.fields || ep.dtoTemplate) {
            const data = ui.collectFormData(index, ep);
            // Удаляем поля, которые не нужны (например, если массив пустой)
            options.body = JSON.stringify(data);
            options.headers['Content-Type'] = 'application/json';
        }

        const response = await fetch(url, options);
        await api.handleResponse(response);
    } catch (error) {
        ui.showResponse({ error: error.message }, 0, 'Network Error');
    } finally {
        ui.setLoading(false);
    }
};

api.handleResponse = async function(response) {
    const contentType = response.headers.get('content-type') || '';
    let data;
    if (contentType.includes('application/json')) {
        data = await response.json();
    } else {
        data = await response.text();
    }
    ui.showResponse(data, response.status, response.statusText);
};

// ===== ВСПОМОГАТЕЛЬНЫЕ ФУНКЦИИ UI =====
ui.setLoading = function(loading) {
    const buttons = document.querySelectorAll('.btn-primary');
    buttons.forEach(btn => {
        btn.disabled = loading;
        btn.style.opacity = loading ? '0.6' : '1';
    });
};

ui.showResponse = function(data, status, statusText) {
    const statusDiv = document.getElementById('responseStatus');
    const bodyPre = document.getElementById('responseBody');
    if (!statusDiv || !bodyPre) return;
    statusDiv.className = 'status-badge ' + (status >= 200 && status < 300 ? 'success' : 'error');
    statusDiv.textContent = `Статус: ${status} ${statusText}`;
    if (typeof data === 'string') {
        try {
            const parsed = JSON.parse(data);
            bodyPre.textContent = JSON.stringify(parsed, null, 2);
        } catch {
            bodyPre.textContent = data;
        }
    } else {
        bodyPre.textContent = JSON.stringify(data, null, 2);
    }
};

ui.clearResponse = function() {
    document.getElementById('responseStatus').className = 'status-badge';
    document.getElementById('responseStatus').textContent = '─';
    document.getElementById('responseBody').textContent = 'Нажмите на кнопку...';
};

// ===== ИНИЦИАЛИЗАЦИЯ =====
document.addEventListener('DOMContentLoaded', () => {
    console.log('✅ Task Manager (динамический) загружен');
    ui.renderCards();
});

// Делаем ui и api глобальными (на всякий случай, но они не используются в onclick)
window.ui = ui;
window.api = api;