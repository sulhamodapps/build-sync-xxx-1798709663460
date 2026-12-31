# Setup Push Notifikasi (chat & panggilan)

## 1. google-services.json
Firebase Console → project `hearde-87636` → Project settings → tambah Android app dengan package `com.sync.xxx`. Download `google-services.json`, lalu:
- Lokal: taruh di `android/app/google-services.json`
- CI: simpan isinya sebagai secret GitHub `GOOGLE_SERVICES_JSON`

## 2. Deploy Cloud Functions
    cd server/functions
    npm install
    firebase deploy --only functions

Function yang dibuat:
- `onChatPush` : kirim notif saat ada `pushQueue/{id}` baru
- `onCallPush` : kirim notif panggilan saat ada `callInbox/{uid}/{callId}` baru

Kalau project Functions sudah ada, salin dua fungsi itu ke `index.js` yang ada.

## 3. Rules Realtime Database
Tambahkan/pastikan aturan ini (gabung dengan rules yang sudah ada):

    "pushQueue": {
      "$id": {
        ".write": "auth != null",
        ".read": false
      }
    }

Dan pastikan user boleh menulis token miliknya sendiri:

    "users": {
      "$uid": {
        ".write": "auth != null && auth.uid === $uid"
      }
    }

## 4. Catatan
- Notif panggilan pakai full-screen intent. Di Android 14+ user perlu mengizinkan sekali (app akan membuka pengaturannya).
- Isi pesan (preview) ikut dikirim lewat FCM. Kalau mau privat, kosongkan `body` di `queuePush`.
- `pushQueue` dihapus otomatis setelah dikirim.

## 5. Aturan untuk panggilan (wajib agar pop-up panggilan muncul)
Pastikan aturan Realtime Database mengizinkan user membaca inbox panggilannya sendiri dan status panggilan:

    "callInbox": {
      "$uid": {
        ".read": "auth != null && auth.uid === $uid",
        "$callId": { ".write": "auth != null" }
      }
    },
    "calls": {
      "$callId": {
        ".read": "auth != null",
        ".write": "auth != null"
      }
    }

Gabungkan dengan aturan yang sudah ada. Kalau ada error "Gagal memantau panggilan masuk", biasanya aturan `callInbox` belum sesuai.
