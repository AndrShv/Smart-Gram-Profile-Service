import http from 'k6/http';
import { check, sleep } from 'k6';
import { randomString } from 'https://jslib.k6.io/k6-utils/1.1.0/index.js';

// ─── CONFIG ───────────────────────────────────────────────
const AUTH_URL    = 'http://localhost:8081';
const PROFILE_URL = 'http://localhost:8082'; // поменяй на свой порт

export let options = {
    stages: [
        { duration: '30s', target: 10 },
        { duration: '1m',  target: 50 },
        { duration: '30s', target: 0  },
    ],
    thresholds: {
        http_req_duration:         ['p(95)<1000'],
        'http_req_duration{op:createProfile}': ['p(95)<1500'],
        'http_req_duration{op:getProfile}':    ['p(95)<500'],
        http_req_failed:           ['rate<0.05'],
    },
};

// ─── SETUP: регистрируем одного пользователя и получаем токен ──
export function setup() {
    const email    = `setup_${randomString(8)}@example.com`;
    const password = 'password123';

    // регистрация
    http.post(`${AUTH_URL}/api/auth/register`,
        JSON.stringify({ username: `setup_${randomString(6)}`, email, password, role: 'USER' }),
        { headers: { 'Content-Type': 'application/json' } }
    );

    // логин
    const loginRes = http.post(`${AUTH_URL}/api/auth/login`,
        JSON.stringify({ email, password }),
        { headers: { 'Content-Type': 'application/json' } }
    );

    const token = loginRes.json('token');
    const userId = loginRes.json('id');
    return { token, userId };
}

// ─── MAIN ─────────────────────────────────────────────────
export default function (data) {
    const headers = {
        'Content-Type':  'application/json',
        'Authorization': `Bearer ${data.token}`,
    };

    // ── 1. Создать профиль (у каждого VU свой пользователь) ──
    const randomUser = randomString(6);
    const email      = `user_${randomUser}@example.com`;
    const password   = 'password123';

    http.post(`${AUTH_URL}/api/auth/register`,
        JSON.stringify({ username: `user_${randomUser}`, email, password, role: 'USER' }),
        { headers: { 'Content-Type': 'application/json' } }
    );

    const loginRes = http.post(`${AUTH_URL}/api/auth/login`,
        JSON.stringify({ email, password }),
        { headers: { 'Content-Type': 'application/json' } }
    );

    check(loginRes, { 'login ok': (r) => r.status === 200 });
    if (loginRes.status !== 200) return;

    const token  = loginRes.json('token');
    const userId = loginRes.json('id');
    const vuHeaders = {
        'Content-Type':  'application/json',
        'Authorization': `Bearer ${token}`,
    };

    sleep(0.5);

    // ── 2. Создать профиль ──────────────────────────────────
    const createRes = http.post(`${PROFILE_URL}/api/profiles`,
        JSON.stringify({
            name:           'Test',
            surname:        'User',
            birthDate:      '2000-01-01',
            location:       'RUSSIA',
            relationStatus: 'SINGLE',
            gender:         'MALE',
            bioDescription: 'k6 stress test user',
        }),
        { headers: vuHeaders, tags: { op: 'createProfile' } }
    );

    check(createRes, {
        'create profile 201': (r) => r.status === 201,
    });

    const profileId = createRes.json('id');
    sleep(0.5);

    if (!profileId) return;

    // ── 3. Получить профиль по ID ───────────────────────────
    const getByIdRes = http.get(
        `${PROFILE_URL}/api/profiles/${profileId}`,
        { headers: vuHeaders, tags: { op: 'getProfile' } }
    );
    check(getByIdRes, { 'get profile by id 200': (r) => r.status === 200 });

    sleep(0.5);

    // ── 4. Получить профиль по userId ───────────────────────
    if (userId) {
        const getByUserRes = http.get(
            `${PROFILE_URL}/api/profiles/user/${userId}`,
            { headers: vuHeaders, tags: { op: 'getProfile' } }
        );
        check(getByUserRes, { 'get profile by userId 200': (r) => r.status === 200 });
        sleep(0.5);
    }

    // ── 5. Поиск профилей ───────────────────────────────────
    const searchRes = http.get(
        `${PROFILE_URL}/api/profiles/search?query=Test`,
        { headers: vuHeaders, tags: { op: 'getProfile' } }
    );
    check(searchRes, { 'search profiles 200': (r) => r.status === 200 });

    sleep(0.5);

    // ── 6. Обновить профиль ─────────────────────────────────
    const updateRes = http.put(
        `${PROFILE_URL}/api/profiles/${profileId}`,
        JSON.stringify({
            name:           'Updated',
            surname:        'User',
            birthDate:      '2000-01-01',
            location:       'RUSSIA',
            relationStatus: 'IN_A_RELATIONSHIP',
            gender:         'MALE',
            bioDescription: 'updated bio',
        }),
        { headers: vuHeaders, tags: { op: 'updateProfile' } }
    );
    check(updateRes, { 'update profile 200': (r) => r.status === 200 });

    sleep(1);
}