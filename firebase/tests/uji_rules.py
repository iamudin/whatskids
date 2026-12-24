#!/usr/bin/env python3
"""Menguji Security Rules pada Firebase Emulator. Tidak menyentuh proyek Firebase sungguhan.

Dari folder firebase:
    firebase emulators:exec --project demo-whatskids "python3 tests/uji_rules.py"
"""
import base64
import json
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

PROJECT = "demo-whatskids"
ROOT = f"projects/{PROJECT}/databases/(default)/documents"
FIRESTORE = f"http://127.0.0.1:8080/v1/{ROOT}"
STORAGE = f"http://127.0.0.1:9199/v0/b/{PROJECT}.appspot.com/o"
OWNER = "owner"  # kunci khusus emulator yang melewati semua aturan, untuk menyiapkan data

failures = []


def token(uid, **claims):
    """Token tanpa tanda tangan. Hanya diterima emulator."""
    now = int(time.time())
    payload = {
        "iss": f"https://securetoken.google.com/{PROJECT}", "aud": PROJECT, "sub": uid, "user_id": uid,
        "iat": now, "auth_time": now, "exp": now + 3600,
        "firebase": {"identities": {}, "sign_in_provider": "password"}, **claims,
    }
    parts = ({"alg": "none", "typ": "JWT"}, payload)
    encoded = [base64.urlsafe_b64encode(json.dumps(p).encode()).decode().rstrip("=") for p in parts]
    return ".".join(encoded) + "."


PARENT_A = token("orangtua-a")
PARENT_B = token("orangtua-b")
ADMIN = token("admin", admin=True)
NOBODY = None


def call(method, url, who, body=None, content_type="application/json"):
    headers = {"Content-Type": content_type}
    if who:
        headers["Authorization"] = f"Bearer {who}"
    data = body if isinstance(body, bytes) or body is None else json.dumps(body).encode()
    request = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(request) as response:
            return response.status, response.read()
    except urllib.error.HTTPError as error:
        return error.code, error.read()


def value(raw):
    if isinstance(raw, bool):
        return {"booleanValue": raw}
    if isinstance(raw, int):
        return {"integerValue": str(raw)}
    if isinstance(raw, dict):
        return raw
    return {"stringValue": raw}


def fields(data):
    return {key: value(raw) for key, raw in data.items()}


def write(who, path, data, server_time=None):
    """Menulis lewat commit, supaya syncedAt bisa diisi waktu server seperti di aplikasi."""
    change = {"update": {"name": f"{ROOT}/{path}", "fields": fields(data)}}
    if server_time:
        change["updateTransforms"] = [{"fieldPath": server_time, "setToServerValue": "REQUEST_TIME"}]
    return call("POST", f"{FIRESTORE}:commit", who, {"writes": [change]})


def read(who, path):
    return call("GET", f"{FIRESTORE}/{path}", who)


def query(who, collection, **equals):
    filters = [
        {"fieldFilter": {"field": {"fieldPath": k}, "op": "EQUAL", "value": value(v)}} for k, v in equals.items()
    ]
    body = {"from": [{"collectionId": collection}]}
    if filters:
        body["where"] = {"compositeFilter": {"op": "AND", "filters": filters}}
    return call("POST", f"{FIRESTORE}:runQuery", who, {"structuredQuery": body})


def expect(name, result, allowed):
    status, body = result
    ok = status == 200 if allowed else status == 403
    print(f"{'LULUS' if ok else 'GAGAL'}  {name}  (HTTP {status})")
    if not ok:
        failures.append(name)
        print("       ", body[:300])


NOW = {"timestampValue": "2026-12-24T00:00:00Z"}


def content(content_id, **change):
    data = {
        "title": "Kereta angka", "ageMin": 2, "ageMax": 5, "contentType": "video",
        "thumbnail": f"contents/{content_id}/gambar.jpg", "mediaUrl": f"contents/{content_id}/video.mp4",
        "language": "id", "isOffline": True, "isPublished": True, "sortOrder": 1, "updatedAt": NOW,
    }
    data.update(change)
    return data


CHILD = {"nickname": "Budi", "avatar": "cat", "ageGroup": "2-3", "language": "id", "updatedAt": 1}
PROGRESS = {
    "kind": "lesson", "itemKey": "colors", "epochDay": 0, "lastIndex": 2, "seenCount": 3, "completions": 1,
    "positionMs": 0, "durationMs": 0, "isFavorite": False, "updatedAt": 5,
}


def catalog():
    write(OWNER, "contents/terbit", content("terbit"))
    write(OWNER, "contents/draf", content("draf", isPublished=False))

    expect("umum membaca konten terbit", read(NOBODY, "contents/terbit"), True)
    expect("umum tidak membaca draf", read(NOBODY, "contents/draf"), False)
    expect("orang tua tidak membaca draf", read(PARENT_A, "contents/draf"), False)
    expect("umum mendaftar konten terbit", query(NOBODY, "contents", isPublished=True, contentType="video"), True)
    expect("umum tidak mendaftar semua konten", query(NOBODY, "contents"), False)
    expect("umum tidak menulis katalog", write(NOBODY, "contents/x", content("x")), False)
    expect("orang tua tidak menulis katalog", write(PARENT_A, "contents/x", content("x")), False)
    expect("orang tua tidak mengubah katalog", write(PARENT_A, "contents/terbit", content("terbit", title="X")), False)
    expect("admin membaca draf", read(ADMIN, "contents/draf"), True)
    expect("admin menulis katalog", write(ADMIN, "contents/baru", content("baru")), True)
    expect("admin tidak memakai alamat luar",
           write(ADMIN, "contents/luar", content("luar", mediaUrl="https://contoh.com/video.mp4")), False)
    expect("orang tua tidak menulis kategori", write(PARENT_A, "categories/a", {"isPublished": True}), False)


def family():
    child = "parents/orangtua-a/children/anak1"
    progress = f"{child}/progress/lesson_colors"
    expect("orang tua membuat profil anaknya", write(PARENT_A, child, CHILD), True)
    expect("orang tua membaca profil anaknya", read(PARENT_A, child), True)
    expect("orang tua mendaftar anaknya", read(PARENT_A, "parents/orangtua-a/children"), True)
    expect("orang tua lain tidak membaca", read(PARENT_B, child), False)
    expect("orang tua lain tidak menulis", write(PARENT_B, child, CHILD), False)
    expect("umum tidak membaca profil anak", read(NOBODY, child), False)
    expect("admin tidak membaca profil anak", read(ADMIN, child), False)
    expect("data pribadi tambahan ditolak", write(PARENT_A, child, {**CHILD, "birthDate": "2023-01-01"}), False)
    expect("nama terlalu panjang ditolak", write(PARENT_A, child, {**CHILD, "nickname": "A" * 13}), False)

    expect("orang tua menyimpan kemajuan", write(PARENT_A, progress, PROGRESS, "syncedAt"), True)
    expect("orang tua membaca kemajuan", read(PARENT_A, progress), True)
    expect("orang tua lain tidak membaca kemajuan", read(PARENT_B, progress), False)
    expect("orang tua lain tidak menulis kemajuan", write(PARENT_B, progress, PROGRESS, "syncedAt"), False)
    expect("umum tidak membaca kemajuan", read(NOBODY, progress), False)
    expect("waktu server tidak bisa dipalsukan", write(PARENT_A, progress, {**PROGRESS, "syncedAt": NOW}), False)
    expect("nilai minus ditolak", write(PARENT_A, progress, {**PROGRESS, "completions": -1}, "syncedAt"), False)
    expect("orang tua menghapus kemajuan", call("DELETE", f"{FIRESTORE}/{progress}", PARENT_A), True)
    expect("orang tua menghapus profil", call("DELETE", f"{FIRESTORE}/{child}", PARENT_A), True)
    expect("koleksi lain tertutup", write(PARENT_A, "lainnya/a", {"a": 1}), False)


def files():
    def upload(who, path):
        name = urllib.parse.quote(path, safe="")
        return call("POST", f"{STORAGE}?name={name}", who, b"isi", "video/mp4")

    def download(who, path):
        return call("GET", f"{STORAGE}/{urllib.parse.quote(path, safe='')}?alt=media", who)

    expect("admin mengunggah video", upload(ADMIN, "contents/terbit/video.mp4"), True)
    expect("admin mengunggah draf", upload(ADMIN, "contents/draf/video.mp4"), True)
    expect("umum mengunduh video terbit", download(NOBODY, "contents/terbit/video.mp4"), True)
    expect("umum tidak mengunduh draf", download(NOBODY, "contents/draf/video.mp4"), False)
    expect("orang tua tidak mengunggah", upload(PARENT_A, "contents/terbit/lain.mp4"), False)
    expect("umum tidak mengunggah", upload(NOBODY, "contents/terbit/lain.mp4"), False)
    expect("folder lain tertutup", upload(PARENT_A, "foto/anak.jpg"), False)


catalog()
family()
files()
print(f"\n{len(failures)} gagal" if failures else "\nSemua aturan sesuai")
sys.exit(1 if failures else 0)
