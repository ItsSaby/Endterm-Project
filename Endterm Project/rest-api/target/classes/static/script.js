const API_URL = "http://localhost:8080/api/users";

document.addEventListener("DOMContentLoaded", () => {});

let myPostsDB = [];
let currentMediaFile = null;
let currentMediaType = null;


function navigate(sectionId, element) {
    document.querySelectorAll('.nav-link').forEach(link => link.classList.remove('active'));
    element.classList.add('active');
    document.querySelectorAll('.section-view').forEach(sec => sec.classList.remove('active'));

    if (sectionId === 'home') {
        document.getElementById('home').classList.add('active');
    } else if (sectionId === 'create') {
        document.getElementById('create').classList.add('active');
    } else if (sectionId === 'profile') {
        document.getElementById('profile').classList.add('active');
        renderProfile();
    } else if (sectionId === 'admin') {
        document.getElementById('admin').classList.add('active');
        renderAdminUsers(); // <-- ТЕПЕРЬ ЗАГРУЖАЕМ ИЗ БД!
    }
}

// === 3. АДМИН ПАНЕЛЬ (СВЯЗЬ С POSTGRESQL) ===

// GET: Получить всех пользователей
async function renderAdminUsers() {
    const tbody = document.getElementById('users-table-body');
    tbody.innerHTML = '<tr><td colspan="4">Загрузка данных...</td></tr>';

    try {
        const response = await fetch(API_URL);
        const users = await response.json();

        tbody.innerHTML = '';
        users.forEach(user => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>#${user.id}</td>
                <td>
                    <div style="font-weight:bold;">${user.name}</div>
                    <div style="color:#888; font-size:12px;">${user.email}</div>
                </td>
                <td><span style="background:#eee; padding:2px 6px; border-radius:4px; font-size:12px;">${user.role}</span></td>
                <td>
                    <button class="btn-edit" onclick="editUser(${user.id}, '${user.name}', '${user.email}', '${user.role}')"><i class="fa-solid fa-pen"></i></button>
                    <button class="btn-delete" onclick="deleteUser(${user.id})"><i class="fa-solid fa-trash"></i></button>
                </td>
            `;
            tbody.appendChild(tr);
        });
    } catch (error) {
        console.error("Ошибка соединения с сервером:", error);
        tbody.innerHTML = '<tr><td colspan="4" style="color:red;">Ошибка соединения с Базой Данных. Запустите Java Server!</td></tr>';
    }
}

// POST/PUT: Сохранить пользователя
async function saveUserDB() {
    const idInput = document.getElementById('userId');
    const nameInput = document.getElementById('userName');
    const emailInput = document.getElementById('userEmail'); // ТЕПЕРЬ EMAIL
    const roleInput = document.getElementById('userRole');

    if(!nameInput.value || !emailInput.value) {
        alert("Заполните имя и email");
        return;
    }

    const userData = {
        name: nameInput.value,
        email: emailInput.value,
        role: roleInput.value
    };

    try {
        if (idInput.value) {
            // UPDATE (PUT)
            await fetch(`${API_URL}/${idInput.value}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(userData)
            });
            alert("Профиль обновлен в БД!");
        } else {
            // CREATE (POST)
            await fetch(API_URL, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(userData)
            });
            alert("Профиль добавлен в БД!");
        }
    } catch (error) {
        alert("Ошибка при сохранении!");
        console.error(error);
    }

    // Очистка и обновление
    idInput.value = ''; nameInput.value = ''; emailInput.value = '';
    renderAdminUsers();
}

// DELETE: Удалить
async function deleteUser(id) {
    if(confirm("Вы уверены? Это удалит запись из базы данных.")) {
        try {
            await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
            renderAdminUsers();
        } catch (error) {
            alert("Ошибка удаления!");
        }
    }
}

// Подготовка формы для редактирования
// Передаем данные прямо в функцию, чтобы не искать в массиве
function editUser(id, name, email, role) {
    document.getElementById('userId').value = id;
    document.getElementById('userName').value = name;
    document.getElementById('userEmail').value = email;
    document.getElementById('userRole').value = role;
}


// === 4. ОСТАЛЬНОЙ ФУНКЦИОНАЛ (ПОСТЫ, ЛАЙКИ) ===
// (Остался без изменений, работает локально в браузере)

function triggerMediaUpload(type) {
    const input = document.getElementById('media-upload');
    if(type === 'image') input.accept = "image/*";
    else input.accept = "video/*";
    input.click();
}

function handleMediaSelect(input) {
    const file = input.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = function(e) {
        currentMediaFile = e.target.result;
        currentMediaType = file.type.startsWith('video') ? 'video' : 'image';
        document.getElementById('media-preview-container').style.display = 'block';
        if (currentMediaType === 'video') document.getElementById('media-preview-content').innerHTML = `<video controls src="${currentMediaFile}"></video>`;
        else document.getElementById('media-preview-content').innerHTML = `<img src="${currentMediaFile}">`;
    };
    reader.readAsDataURL(file);
}

function clearMedia() {
    currentMediaFile = null;
    currentMediaType = null;
    document.getElementById('media-preview-container').style.display = 'none';
    document.getElementById('media-preview-content').innerHTML = '';
    document.getElementById('media-upload').value = '';
}

function publishPost() {
    const input = document.getElementById('quick-post-text');
    const text = input.value;
    if (text.trim() === "" && !currentMediaFile) { alert("Пусто!"); return; }

    const newPost = {
        text: text,
        media: currentMediaFile,
        mediaType: currentMediaType,
        date: new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})
    };
    myPostsDB.unshift(newPost);
    document.getElementById('feed-container').insertAdjacentHTML('afterbegin', createPostHTML(newPost));
    input.value = "";
    clearMedia();
    alert("Пост опубликован!");
    navigate('home', document.querySelectorAll('.nav-link')[0]);
}

function createPostHTML(postData) {
    let mediaHTML = '';
    if (postData.media) {
        mediaHTML = postData.mediaType === 'video'
            ? `<video src="${postData.media}" controls class="post-image"></video>`
            : `<img src="${postData.media}" class="post-image">`;
    }
    return `
        <article class="card">
            <div class="post-header">
                <div style="display: flex; align-items: center;">
                    <img src="https://i.pravatar.cc/150?img=12" class="avatar-small">
                    <div class="post-author-info"><h4>Вы (Admin)</h4><span>@you • ${postData.date}</span></div>
                </div>
                <i class="fa-solid fa-ellipsis" style="color:#aaa;"></i>
            </div>
            <div class="post-text">${postData.text}</div>
            ${mediaHTML}
            <div class="post-footer">
                <button class="like-btn" onclick="toggleLike(this)"><i class="fa-regular fa-heart"></i> <span>Нравится</span></button>
            </div>
        </article>`;
}

function toggleLike(btn) {
    btn.classList.toggle('liked');
    const icon = btn.querySelector('i');
    icon.className = btn.classList.contains('liked') ? 'fa-solid fa-heart' : 'fa-regular fa-heart';
}

function triggerStoryUpload() { document.getElementById('story-upload').click(); }
function handleStorySelect(input) {
    const file = input.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = function(e) {
        document.getElementById('stories-container').querySelector('.story-add').insertAdjacentHTML('afterend', `
            <div class="story-item"><div class="story-circle" style="border: 2px solid #FF754C;"><img src="${e.target.result}"></div><span class="story-name">Вы</span></div>
        `);
        navigate('home', document.querySelectorAll('.nav-link')[0]);
    };
    reader.readAsDataURL(file);
}

function renderProfile() {
    const container = document.getElementById('my-posts-container');
    document.getElementById('posts-count').innerText = myPostsDB.length + 1;
    container.innerHTML = '<h3 style="color: white; margin-bottom: 15px;">Мои публикации:</h3>';
    if (myPostsDB.length === 0) container.innerHTML += '<p style="color: #ddd;">Нет публикаций.</p>';
    myPostsDB.forEach(post => container.insertAdjacentHTML('beforeend', createPostHTML(post)));
}