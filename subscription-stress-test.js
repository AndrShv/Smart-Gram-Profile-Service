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
        http_req_duration:                        ['p(95)<500'],
        'http_req_duration{op:subscribe}':        ['p(95)<500'],
        'http_req_duration{op:getFollowers}':     ['p(95)<300'],
        http_req_failed:                          ['rate<0.05'],
    },
};

// ─── SETUP: создаём двух пользователей — subscriber и target ──
export function setup() {
    function registerAndLogin(suffix) {
        const email    = `${suffix}_${randomString(8)}@example.com`;
        const password = 'password123';

        http.post(`${AUTH_URL}/api/auth/register`,
            JSON.stringify({ username: `${suffix}_${randomString(6)}`, email, password, role: 'USER' }),
            { headers: { 'Content-Type': 'application/json' } }
        );

        const loginRes = http.post(`${AUTH_URL}/api/auth/login`,
            JSON.stringify({ email, password }),
            { headers: { 'Content-Type': 'application/json' } }
        );

        return {
            token:  loginRes.json('token'),
            userId: loginRes.json('id'),
        };
    }

    const userA = registerAndLogin('userA'); // подписчик
    const userB = registerAndLogin('userB'); // на кого подписываются

    // создаём профили для обоих
    const profileBody = JSON.stringify({
        name: 'Test', surname: 'User', birthDate: '2000-01-01',
        location: 'RUSSIA', relationStatus: 'SINGLE', gender: 'MALE',
    });

    http.post(`${PROFILE_URL}/api/profiles`, profileBody, {
        headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${userA.token}` }
    });
    http.post(`${PROFILE_URL}/api/profiles`, profileBody, {
        headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${userB.token}` }
    });

    return { userA, userB };
}

// ─── MAIN ─────────────────────────────────────────────────
export default function (data) {
    // каждый VU создаёт своего пользователя и подписывается на userB
    const randomUser = randomString(6);
    const email      = `sub_${randomUser}@example.com`;
    const password   = 'password123';

    http.post(`${AUTH_URL}/api/auth/register`,
        JSON.stringify({ username: `sub_${randomUser}`, email, password, role: 'USER' }),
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

    const headers = {
        'Content-Type':  'application/json',
        'Authorization': `Bearer ${token}`,
    };

    const targetUserId = data.userB.userId;
    if (!targetUserId || !userId) return;

    sleep(0.5);

    // ── 1. Подписаться на userB ──────────────────────────────
    const subRes = http.post(
        `${PROFILE_URL}/api/subscriptions/${targetUserId}/subscribe`,
        null,
        { headers, tags: { op: 'subscribe' } }
    );
    check(subRes, {
        'subscribe 200': (r) => r.status === 200,
    });

    sleep(0.5);

    // ── 2. Проверить подписку ────────────────────────────────
    const isSubRes = http.get(
        `${PROFILE_URL}/api/subscriptions/${targetUserId}/is-subscribed`,
        { headers, tags: { op: 'isSubscribed' } }
    );
    check(isSubRes, {
        'is-subscribed 200': (r) => r.status === 200,
        'is subscribed true': (r) => r.json() === true,
    });

    sleep(0.5);

    // ── 3. Получить followers userB ──────────────────────────
    const followersRes = http.get(
        `${PROFILE_URL}/api/subscriptions/${targetUserId}/followers`,
        { headers, tags: { op: 'getFollowers' } }
    );
    check(followersRes, { 'get followers 200': (r) => r.status === 200 });

    sleep(0.5);

    // ── 4. Получить followings текущего пользователя ─────────
    const followingsRes = http.get(
        `${PROFILE_URL}/api/subscriptions/${userId}/followings`,
        { headers, tags: { op: 'getFollowings' } }
    );
    check(followingsRes, { 'get followings 200': (r) => r.status === 200 });

    sleep(0.5);

    // ── 5. Получить счётчик followers ────────────────────────
    const countRes = http.get(
        `${PROFILE_URL}/api/subscriptions/${targetUserId}/followers/count`,
        { headers, tags: { op: 'getFollowers' } }
    );
    check(countRes, { 'followers count 200': (r) => r.status === 200 });

    sleep(0.5);

    // ── 6. Отписаться ────────────────────────────────────────
    const unsubRes = http.del(
        `${PROFILE_URL}/api/subscriptions/${targetUserId}/unsubscribe`,
        null,
        { headers, tags: { op: 'unsubscribe' } }
    );
    check(unsubRes, { 'unsubscribe 200': (r) => r.status === 200 });

    sleep(1);
}