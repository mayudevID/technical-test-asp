# ANDROID TECHNICAL ASSESSMENT
## Case Study – Session Timeout & Android Lifecycle

### A. Background
Sebuah aplikasi mobile memiliki mekanisme session timeout untuk menjaga keamanan sesi pengguna.

Aplikasi memiliki struktur sederhana yang terdiri dari:
- BaseActivity
- LoginActivity
- HomeActivity
Implementasi session timeout ditempatkan pada BaseActivity sehingga seluruh Activity yang mewarisi BaseActivity dapat menggunakan mekanisme tersebut.

Ketentuan session timeout:
1. Session akan berakhir setelah 5 menit sejak aktivitas terakhir pengguna.
2. Aktivitas pengguna selama menggunakan aplikasi akan memperbarui waktu session.
3. Ketika session berakhir, pengguna harus diarahkan kembali ke halaman Login.
4. Waktu ketika aplikasi berada dalam kondisi background tetap diperhitungkan dalam perhitungan session timeout.

### B. Problem Description
Berdasarkan laporan user, ditemukan ketidaksesuaian behavior (bug) pada mekanisme session timeout.

Kronologi permasalahan:
1. Pengguna berhasil login dan masuk ke Home Screen.
2. Pengguna melakukan aktivitas pada aplikasi.
3. Pengguna meminimize aplikasi dengan menekan tombol Home.
4. Aplikasi berada dalam kondisi background selama beberapa waktu.
5. Pengguna kembali membuka aplikasi.
Ditemukan bahwa aplikasi tidak selalu melakukan session timeout sesuai ketentuan.

Berdasarkan investigasi awal, terdapat beberapa informasi tambahan:
- Pada kondisi normal, mekanisme timer dapat berjalan sesuai implementasi.
- Pada beberapa perangkat Android, terdapat fitur Smart Background Power Management yang membatasi aktivitas aplikasi ketika berada dalam kondisi background.
- Berdasarkan pengamatan awal, pada beberapa perangkat tersebut timer hanya berjalan sekitar 1 menit, meskipun aplikasi seharusnya menerapkan session timeout selama 5 menit.
- Akibatnya, terdapat ketidaksesuaian antara waktu session timeout yang diharapkan dengan behavior aktual aplikasi.

### C. Assessment Tasks
#### 1. Source Code Improvement
Lakukan perbaikan terhadap implementasi session timeout dengan ketentuan:
1. Waktu aplikasi berada dalam kondisi background tetap diperhitungkan.
2. Mampu menjaga session timer pada device yang di set Smart Background Power Control (Case pada HP VIVO)

#### 2. Root Cause Analysis (RCA)
Buat dokumen RCA berdasarkan investigasi dan perbaikan yang dilakukan.
Gunakan struktur berikut:
1. Identifikasi Masalah
2. Penyebab Masalah
3. Solusi
4. Impact

### D. Submission Requirements
Kandidat wajib mengumpulkan:
1. Android Project beserta source code hasil perbaikan.
2. Root Cause Analysis dalam format PDF.

**Assessment Duration:** Maksimal 24 jam sejak soal diterima.
Kandidat diperbolehkan menggunakan dokumentasi resmi Android dan referensi teknis lainnya.
Penggunaan AI diperbolehkan sebagai alat bantu, tetapi kandidat wajib memahami dan mampu menjelaskan seluruh implementasi yang dikumpulkan.
