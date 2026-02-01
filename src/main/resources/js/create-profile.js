document.addEventListener('DOMContentLoaded', function() {
    // Элементы формы
    const createProfileForm = document.getElementById('createProfileForm');
    const avatarFile = document.getElementById('avatarFile');
    const avatarPreview = document.getElementById('avatarPreview');
    const avatarImage = document.getElementById('avatarImage');
    const removeAvatarBtn = document.getElementById('removeAvatar');
    const bioDescription = document.getElementById('bioDescription');
    const bioCounter = document.getElementById('bioCounter');
    const loading = document.getElementById('loading');
    const errorAlert = document.getElementById('errorAlert');
    const successAlert = document.getElementById('successAlert');

    // Получаем userId из localStorage или другого источника
    const userData = JSON.parse(localStorage.getItem('user') || '{}');
    const userId = userData.id;

    // Создание дополнительных комет
    createComets();

    // Переменные для аватара
    let selectedAvatarFile = null;
    let uploadedAvatarUrl = null;

    // === ЗАГРУЗКА АВАТАРА ===
    avatarFile.addEventListener('change', function(e) {
        const file = e.target.files[0];
        if (!file) return;

        // Проверка типа файла
        if (!file.type.match('image/png') && !file.type.match('image/jpeg')) {
            showError('Пожалуйста, загрузите изображение в формате PNG или JPG');
            return;
        }

        // Проверка размера файла (5MB)
        if (file.size > 5 * 1024 * 1024) {
            showError('Размер файла не должен превышать 5MB');
            return;
        }

        selectedAvatarFile = file;

        // Предпросмотр
        const reader = new FileReader();
        reader.onload = function(e) {
            avatarImage.src = e.target.result;
            avatarImage.style.display = 'block';
            avatarPreview.querySelector('.default-avatar').style.display = 'none';
            removeAvatarBtn.style.display = 'inline-flex';
        };
        reader.readAsDataURL(file);
    });

    // Удаление аватара
    removeAvatarBtn.addEventListener('click', function() {
        selectedAvatarFile = null;
        uploadedAvatarUrl = null;
        avatarImage.style.display = 'none';
        avatarImage.src = '';
        avatarPreview.querySelector('.default-avatar').style.display = 'block';
        removeAvatarBtn.style.display = 'none';
        avatarFile.value = '';
    });

    // === СЧЁТЧИК СИМВОЛОВ БИО ===
    bioDescription.addEventListener('input', function() {
        const length = this.value.length;
        bioCounter.textContent = length;

        if (length > 450) {
            bioCounter.style.color = '#ff6b6b';
        } else {
            bioCounter.style.color = 'rgba(255, 255, 255, 0.5)';
        }
    });

    // === ВАЛИДАЦИЯ ПОЛЕЙ ===
    function validateField(field, errorElement, message) {
        if (!field.value.trim()) {
            field.classList.add('error');
            if (errorElement) {
                errorElement.textContent = message;
                errorElement.classList.add('show');
            }
            return false;
        } else {
            field.classList.remove('error');
            if (errorElement) {
                errorElement.classList.remove('show');
            }
            return true;
        }
    }

    // Валидация при потере фокуса
    const nameField = document.getElementById('name');
    const surnameField = document.getElementById('surname');
    const genderField = document.getElementById('gender');
    const relationStatusField = document.getElementById('relationStatus');

    nameField.addEventListener('blur', () => {
        validateField(nameField, document.getElementById('nameError'), 'Имя обязательно');
    });

    surnameField.addEventListener('blur', () => {
        validateField(surnameField, document.getElementById('surnameError'), 'Фамилия обязательна');
    });

    genderField.addEventListener('change', () => {
        validateField(genderField, document.getElementById('genderError'), 'Выберите пол');
    });

    // Убрать ошибки при вводе
    [nameField, surnameField, genderField, relationStatusField].forEach(field => {
        field.addEventListener('input', () => {
            field.classList.remove('error');
            const errorElement = document.getElementById(field.id + 'Error');
            if (errorElement) {
                errorElement.classList.remove('show');
            }
        });
    });

    // === ОТПРАВКА ФОРМЫ ===
    createProfileForm.addEventListener('submit', async function(e) {
        e.preventDefault();

        // Валидация обязательных полей
        const isNameValid = validateField(nameField, document.getElementById('nameError'), 'Имя обязательно');
        const isSurnameValid = validateField(surnameField, document.getElementById('surnameError'), 'Фамилия обязательна');
        const isGenderValid = validateField(genderField, document.getElementById('genderError'), 'Выберите пол');

        if (!isNameValid || !isSurnameValid || !isGenderValid) {
            showError('Пожалуйста, заполните все обязательные поля');
            return;
        }

        // Показать загрузку
        loading.classList.add('show');
        createProfileForm.style.display = 'none';

        try {
            // 1. Загружаем аватар, если он выбран
            if (selectedAvatarFile && userId) {
                uploadedAvatarUrl = await uploadAvatar(selectedAvatarFile, userId);
            }

            // 2. Создаём объект профиля
            const profileData = {
                userId: userId,
                name: nameField.value.trim(),
                surname: surnameField.value.trim(),
                bioDescription: bioDescription.value.trim() || null,
                location: document.getElementById('location').value || null,
                birthDate: document.getElementById('birthDate').value || null,
                relationStatus: document.getElementById('relationStatus').value || 'SINGLE',
                avatarUrl: uploadedAvatarUrl || null,
                gender: genderField.value,
                followersIds: 0,
                followingIds: 0,
                postsIds: 0
            };

            console.log('Отправка данных профиля:', profileData);

            // 3. Отправляем данные профиля на сервер
            const response = await fetch('/api/profiles', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': 'Bearer ' + localStorage.getItem('token')
                },
                body: JSON.stringify(profileData)
            });

            if (!response.ok) {
                const errorData = await response.json();
                throw new Error(errorData.message || 'Ошибка создания профиля');
            }

            const createdProfile = await response.json();
            console.log('Профиль создан:', createdProfile);

            // Успех
            showSuccess('✅ Профиль успешно создан! Перенаправление...');

            // Очистка формы
            createProfileForm.reset();
            removeAvatarBtn.click();

            // Перенаправление через 2 секунды
            setTimeout(() => {
                window.location.href = '/dashboard';
            }, 2000);

        } catch (error) {
            console.error('Ошибка:', error);
            showError(error.message || 'Произошла ошибка при создании профиля');
            loading.classList.remove('show');
            createProfileForm.style.display = 'block';
        }
    });

    // === ЗАГРУЗКА АВАТАРА НА СЕРВЕР (MinIO) ===
    async function uploadAvatar(file, userId) {
        const formData = new FormData();
        formData.append('file', file);

        // Создаём временный профиль для получения ID
        // Или используем userId напрямую
        const uploadUrl = `/api/profiles/${userId}/avatar`;

        const response = await fetch(uploadUrl, {
            method: 'POST',
            headers: {
                'Authorization': 'Bearer ' + localStorage.getItem('token')
            },
            body: formData
        });

        if (!response.ok) {
            throw new Error('Ошибка загрузки аватара');
        }

        const data = await response.json();
        return data.avatarUrl;
    }

    // === ПОКАЗ ОШИБОК И УСПЕХА ===
    function showError(message) {
        errorAlert.textContent = message;
        errorAlert.classList.add('show');
        successAlert.classList.remove('show');
        setTimeout(() => {
            errorAlert.classList.remove('show');
        }, 5000);
    }

    function showSuccess(message) {
        successAlert.textContent = message;
        successAlert.classList.add('show');
        errorAlert.classList.remove('show');
    }

    // === СОЗДАНИЕ КОМЕТ ===
    function createComets() {
        const cometsContainer = document.querySelector('.comets');
        if (!cometsContainer) return;

        const cometCount = 5;

        for (let i = 0; i < cometCount; i++) {
            const comet = document.createElement('div');
            comet.className = 'comet-trail';
            comet.style.cssText = `
                position: absolute;
                width: 2px;
                height: 2px;
                background: #fff;
                border-radius: 50%;
                box-shadow: 0 0 10px 2px rgba(255, 255, 255, 0.8);
                top: ${Math.random() * 100}%;
                left: ${Math.random() * 100}%;
                animation: comet ${8 + Math.random() * 4}s linear infinite;
                animation-delay: ${Math.random() * 8}s;
            `;
            cometsContainer.appendChild(comet);
        }
    }
});