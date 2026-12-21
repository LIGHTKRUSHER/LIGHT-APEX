#!/usr/bin/env node
// Kirim notifikasi FCM "update tersedia" ke topic LIGHT APEX setelah release jadi.
// Butuh env: FIREBASE_SERVICE_ACCOUNT (JSON service account Firebase) dan TAG (mis. v7.4).
// Set FCM_DRY_RUN=1 untuk validasi payload tanpa benar-benar mengirim.
import crypto from 'node:crypto';

const TOPIC = 'light_apex_updates';
const REPO = 'LIGHTKRUSHER/LIGHT-APEX';

function fail(message) {
  console.error(message);
  process.exit(1);
}

function extractChangelog(body) {
  const startMarker = '<!-- CHANGELOG_START -->';
  const endMarker = '<!-- CHANGELOG_END -->';
  const start = body.indexOf(startMarker);
  const end = body.indexOf(endMarker);
  if (start !== -1 && end > start) {
    return body.slice(start + startMarker.length, end).trim();
  }
  return body.trim();
}

async function fetchReleaseNotes(tag) {
  try {
    const res = await fetch(
      `https://api.github.com/repos/${REPO}/releases/tags/${encodeURIComponent(tag)}`,
      {
        headers: {
          Accept: 'application/vnd.github+json',
          'User-Agent': 'LIGHT-APEX-Release-Bot',
        },
      }
    );
    if (!res.ok) return '';
    const data = await res.json();
    return typeof data.body === 'string' ? extractChangelog(data.body) : '';
  } catch {
    return '';
  }
}

async function main() {
  const raw = (process.env.FIREBASE_SERVICE_ACCOUNT || '').trim();
  if (!raw) {
    console.log('FIREBASE_SERVICE_ACCOUNT secret belum diisi; lewati push FCM.');
    return;
  }

  const tag = (process.env.TAG || '').trim();
  if (!tag) fail('TAG kosong.');

  let sa;
  try {
    const json = raw.startsWith('{') ? raw : Buffer.from(raw, 'base64').toString('utf8');
    sa = JSON.parse(json);
  } catch {
    fail('FIREBASE_SERVICE_ACCOUNT bukan JSON/base64 JSON yang valid.');
  }
  if (!sa.client_email || !sa.private_key || !sa.project_id) {
    fail('Service account harus punya field client_email, private_key, dan project_id.');
  }

  const now = Math.floor(Date.now() / 1000);
  const encode = (obj) => Buffer.from(JSON.stringify(obj)).toString('base64url');
  const unsigned = `${encode({ alg: 'RS256', typ: 'JWT' })}.${encode({
    iss: sa.client_email,
    scope: 'https://www.googleapis.com/auth/firebase.messaging',
    aud: 'https://oauth2.googleapis.com/token',
    iat: now,
    exp: now + 3600,
  })}`;
  const signature = crypto
    .createSign('RSA-SHA256')
    .update(unsigned)
    .sign(sa.private_key)
    .toString('base64url');

  const tokenRes = await fetch('https://oauth2.googleapis.com/token', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({
      grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer',
      assertion: `${unsigned}.${signature}`,
    }),
  });
  const tokenText = await tokenRes.text();
  if (!tokenRes.ok) fail(`Gagal ambil access token (${tokenRes.status}): ${tokenText}`);
  const accessToken = JSON.parse(tokenText).access_token;

  const data = {
    type: 'update',
    title: 'LIGHT APEX Update Available',
    body: `LIGHT APEX ${tag} is now available. Tap to download and install.`,
    version: tag,
    url: `https://github.com/${REPO}/releases/download/${tag}/LIGHT-APEX.apk`,
  };
  // FCM data payload dibatasi 4KB; cukup potong changelog biar tetap aman.
  const releaseNotes = await fetchReleaseNotes(tag);
  if (releaseNotes) data.changelog = releaseNotes.slice(0, 1200);

  const request = {
    message: {
      topic: TOPIC,
      data,
      android: { priority: 'high' },
    },
  };
  const dryRun = process.env.FCM_DRY_RUN === '1';
  if (dryRun) request.validate_only = true;

  const sendRes = await fetch(
    `https://fcm.googleapis.com/v1/projects/${sa.project_id}/messages:send`,
    {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${accessToken}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(request),
    }
  );
  const sendText = await sendRes.text();
  if (!sendRes.ok) fail(`Gagal kirim FCM (${sendRes.status}): ${sendText}`);

  console.log(
    `Push update ${tag} ${dryRun ? 'valid (dry-run)' : 'terkirim'} ke topic ${TOPIC}: ${sendText}`
  );
}

main().catch((err) => fail(err?.stack || String(err)));
