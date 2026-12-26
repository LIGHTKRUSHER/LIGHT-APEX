#!/usr/bin/env python3
"""Post a Telegram catalog with the latest APK release of every LIGHT app.

The message is short: a one-line list of each app's latest release (tag) and
two inline buttons per app — Download (direct APK asset via GitHub Releases,
falls back to the release page) and Release Notes (GitHub release page with
the full description/features/changelog). A final "Update Catalog" button
opens this workflow's manual run page.

Manual only (workflow_dispatch): the catalog is kept as ONE Telegram message.
The bot saves the message_id in STATE_FILE (GitHub Actions cache) and:
  * always edits the saved catalog message in place (no new notification),
  * sends a new message only when there is no saved message or FORCE_NEW=1,
  * falls back to a new message if the saved one was deleted.

Set EDIT_MESSAGE_ID to target a specific message, FORCE_NEW=1 to post a new
one. Use DRY_RUN=1 to preview without touching Telegram or the state file.
"""
import datetime
import hashlib
import html
import json
import os
import sys
import time

OWNER = "LIGHTKRUSHER"

DEFAULT_REPOS = [
    "LIGHT-APEX",
    "LIGHT-Zenith",
    "LIGHT-VANGUARD",
    "LIGHT-Multitool",
    "EphemeralRootManager",
    "LIGHT-ARMOURY",
]

DISPLAY_NAMES = {
    "LIGHT-APEX": "LIGHT APEX",
    "LIGHT-Zenith": "LIGHT Zenith",
    "LIGHT-VANGUARD": "LIGHT Vanguard",
    "LIGHT-Multitool": "LIGHT Multitool",
    "LIGHT-ARMOURY": "LIGHT ARMOURY",
    "EphemeralRootManager": "Ephemeral Root Manager",
    "LIGHT-MOBA": "LIGHT MOBA",
}

MAX_TEXT = 4000
MAX_BUTTON = 60


def need(name):
    return os.environ.get(name, "").strip()


def ensure_requests():
    try:
        import requests  # noqa: F401
        return __import__("requests")
    except ImportError:
        os.system(f'"{sys.executable}" -m pip install --quiet requests')
        import requests
        return requests


requests = ensure_requests()

TOKEN = need("TELEGRAM_BOT_TOKEN")
CHAT_ID = need("TELEGRAM_CHAT_ID")
THREAD_ID = need("TELEGRAM_THREAD_ID")
GH_TOKEN = need("GH_TOKEN")
EDIT_MESSAGE_ID = need("EDIT_MESSAGE_ID")
FORCE_NEW = need("FORCE_NEW").lower() in ("1", "true", "yes")
DRY_RUN = need("DRY_RUN").lower() in ("1", "true", "yes")
STATE_FILE = need("STATE_FILE") or ".telegram-catalog-state.json"


def load_state():
    try:
        with open(STATE_FILE, encoding="utf-8") as fh:
            data = json.load(fh)
        return data if isinstance(data, dict) else {}
    except Exception:
        return {}


def save_state(message_id, fingerprint, updated):
    try:
        with open(STATE_FILE, "w", encoding="utf-8") as fh:
            json.dump(
                {
                    "message_id": message_id,
                    "fingerprint": fingerprint,
                    "updated": updated,
                },
                fh,
            )
    except Exception as error:
        print("Could not save catalog state:", error)

repos_env = need("REPOS")
REPOS = (
    [r.strip() for r in repos_env.split(",") if r.strip()]
    if repos_env
    else DEFAULT_REPOS
)


def api_headers():
    headers = {"Accept": "application/vnd.github+json"}
    if GH_TOKEN:
        headers["Authorization"] = f"Bearer {GH_TOKEN}"
    return headers


def fetch_latest(repo):
    try:
        resp = requests.get(
            f"https://api.github.com/repos/{OWNER}/{repo}/releases/latest",
            headers=api_headers(),
            timeout=30,
        )
        if resp.status_code == 404:
            print(f"{repo}: no published release, skipping")
            return None
        if not resp.ok:
            print(f"{repo}: release fetch failed", resp.status_code, resp.text[:160])
            return None
        return resp.json()
    except Exception as error:
        print(f"{repo}: release fetch failed", error)
        return None


def apk_download_url(release):
    """Return the direct download URL of the release's first APK asset."""
    for asset in release.get("assets") or []:
        name = (asset.get("name") or "").lower()
        url = (asset.get("browser_download_url") or "").strip()
        if name.endswith(".apk") and url:
            return url
    return ""


def short_date(value):
    try:
        parsed = datetime.datetime.strptime(value[:10], "%Y-%m-%d")
        return parsed.strftime("%d %b %Y")
    except Exception:
        return value[:10]


apps = []
for repo in REPOS:
    release = fetch_latest(repo)
    if not release:
        continue
    tag = (release.get("tag_name") or "").strip()
    if not tag:
        continue
    release_url = release.get("html_url") or (
        f"https://github.com/{OWNER}/{repo}/releases/tag/{tag}"
    )
    apps.append(
        {
            "repo": repo,
            "name": DISPLAY_NAMES.get(repo, repo.replace("LIGHT-", "LIGHT ").replace("-", " ")),
            "tag": tag,
            "published": release.get("published_at") or "",
            "date": short_date(release.get("published_at") or ""),
            "url": apk_download_url(release) or release_url,
            "notes": release_url,
        }
    )

if not apps:
    print("No releases found for any repo; nothing to post.")
    sys.exit(0)

apps.sort(key=lambda a: a["published"], reverse=True)

# Fingerprint of everything shown in the catalog; ignores the date stamp so
# day-to-day runs with no new release are treated as unchanged.
fingerprint = hashlib.sha256(
    json.dumps(apps, sort_keys=True, ensure_ascii=False).encode("utf-8")
).hexdigest()

stamp = datetime.datetime.now(datetime.timezone.utc).strftime("%d %b %Y")
CATALOG_UPDATE_URL = (
    f"https://github.com/{OWNER}/LIGHT-APEX/actions/workflows/telegram-catalog.yml"
)

header = (
    "<b>📱 LIGHT Apps — Latest APKs</b>\n"
    f"<i>Download my latest APK &amp; updates below 👇 · Updated {stamp}</i>"
)
lines = [header, ""]
for app in apps:
    lines.append(
        f"• <b>{html.escape(app['name'])}</b> — {html.escape(app['tag'])}"
        f" <i>({app['date']})</i>"
    )
text = "\n".join(lines)
if len(text) > MAX_TEXT:
    text = text[: MAX_TEXT - 1] + "…"


def button_label(label):
    if len(label) > MAX_BUTTON:
        return label[: MAX_BUTTON - 1].rstrip() + "…"
    return label


keyboard = {"inline_keyboard": []}
for app in apps:
    name = app["name"]
    keyboard["inline_keyboard"].append(
        [
            {
                "text": button_label(f"⬇️ Download APK {name} {app['tag']}"),
                "url": app["url"],
            },
            {
                "text": button_label(f"📝 Release Notes {name}"),
                "url": app["notes"],
            },
        ]
    )
keyboard["inline_keyboard"].append(
    [{"text": "🔄 Update Catalog", "url": CATALOG_UPDATE_URL}]
)

if DRY_RUN:
    print("=== DRY RUN (not sent) ===")
    print(text)
    print("=== length:", len(text), "/", MAX_TEXT, "===")
    print("=== buttons ===")
    for row in keyboard["inline_keyboard"]:
        for button in row:
            print(f"- {button['text']} -> {button['url']}")
    sys.exit(0)

if not TOKEN or not CHAT_ID:
    print("::warning::TELEGRAM_BOT_TOKEN / TELEGRAM_CHAT_ID missing; nothing sent.")
    sys.exit(0)

extra = {"message_thread_id": int(THREAD_ID)} if THREAD_ID.isdigit() else {}
api = f"https://api.telegram.org/bot{TOKEN}"


def call(method, body):
    last_payload = {"ok": False, "description": "request failed"}
    for attempt in range(1, 4):
        try:
            resp = requests.post(f"{api}/{method}", json=body, timeout=30)
        except Exception as error:
            last_payload = {"ok": False, "description": str(error)}
            print(f"{method} network error (attempt {attempt}/3): {error}")
            time.sleep(2 * attempt)
            continue
        try:
            payload = resp.json()
        except Exception:
            payload = {"ok": False, "description": resp.text[:300]}
        if resp.ok and payload.get("ok"):
            return True, payload
        last_payload = payload
        if resp.status_code < 500:
            return False, payload
        print(
            f"{method} HTTP {resp.status_code} (attempt {attempt}/3):",
            payload.get("description", ""),
        )
        time.sleep(2 * attempt)
    return False, last_payload


def emit(message_id, state_changed):
    if not message_id:
        return
    output = os.environ.get("GITHUB_OUTPUT")
    if output:
        with open(output, "a", encoding="utf-8") as fh:
            fh.write(f"message_id={message_id}\n")
            fh.write(
                f"state_changed={'true' if state_changed else 'false'}\n"
            )
    print(f"CATALOG_MESSAGE_ID={message_id}")


state = load_state()
saved_message_id = str(state.get("message_id") or "").strip()
target_message_id = EDIT_MESSAGE_ID or saved_message_id

message_id = None
if target_message_id and not FORCE_NEW:
    ok, payload = call(
        "editMessageText",
        {
            "chat_id": CHAT_ID,
            "message_id": int(target_message_id),
            "parse_mode": "HTML",
            "text": text,
            "reply_markup": keyboard,
            "disable_web_page_preview": True,
        },
    )
    if ok:
        message_id = target_message_id
        print("Catalog message updated:", message_id)
    elif "not modified" in str(payload.get("description", "")).lower():
        message_id = target_message_id
        print("Catalog message already up to date:", message_id)
    else:
        print("editMessageText failed, sending a new message:", payload)

if not message_id:
    ok, payload = call(
        "sendMessage",
        {
            "chat_id": CHAT_ID,
            "parse_mode": "HTML",
            "text": text,
            "reply_markup": keyboard,
            "disable_web_page_preview": True,
            **extra,
        },
    )
    if not ok:
        print(f"::warning::Failed to post catalog to Telegram: {payload}")
        sys.exit(0)
    message_id = payload.get("result", {}).get("message_id")
    print("Catalog message sent:", message_id)

stamp_iso = datetime.datetime.now(datetime.timezone.utc).isoformat()
save_state(message_id, fingerprint, stamp_iso)
emit(message_id, state_changed=True)
