# Rencana Rust untuk pecel launcher

Dokumen ini mencatat hasil audit kode native di repo dan rencana (bersyarat)
seandainya suatu hari Rust diperkenalkan. Ditulis 2026-11-30.

## Hasil audit: tidak ada C++ di repo ini

Pemeriksaan menyeluruh pada pohon sumber (di luar `.git`):

| Yang dicari | Hasil |
| --- | --- |
| File `.cpp`, `.cc`, `.cxx`, `.c`, `.h`, `.hpp` | 0 |
| Folder `jni/`, `CMakeLists.txt`, `externalNativeBuild`/NDK di Gradle | tidak ada |
| File `.so` yang disertakan | 0 |
| File `.rs` (Rust) | 0 |
| File Kotlin/Java | 2.657 |
| File AIDL (antarmuka binder ke sistem) | 44 |

Kesimpulan: **tidak ada C++ milik sendiri yang bisa "diganti ke Rust".**
pecel launcher murni aplikasi JVM (Kotlin/Java di atas Launcher3/Lawnchair).
Kode native yang berjalan saat runtime — rendering, SQLite, binder, codec —
adalah milik sistem Android dan framework, bukan kode repo ini, jadi tidak
bisa dan tidak perlu diubah.

## Kalau Rust diperkenalkan nanti: prinsipnya

1. **Hanya logika murni.** Rust hanya untuk komputasi yang terisolasi dan
   tidak menyentuh API Android (tanpa UI, tanpa `View`, tanpa database
   launcher). Semua yang terikat framework tetap Kotlin.
2. **Harus ada untung terukur.** Masuk Rust hanya jika ada masalah performa
   atau kebutuhan konkret yang terbukti lewat profiling, bukan sekadar
   preferensi bahasa. Filosofi pecel launcher adalah simpel ala Pixel;
   lapisan JNI menambah biaya perawatan permanen.
3. **Selalu ada jalan pulang.** Setiap modul Rust dipanggil lewat satu
   antarmuka Kotlin yang tipis, dengan fallback implementasi Kotlin, supaya
   modulnya bisa dicabut tanpa mengubah pemanggil.

## Kandidat (peringkat)

1. **Ranking & penyaringan pencarian** — logika pencocokan judul aplikasi
   di app list/pencarian (`LawnchairAlphabeticalAppsList`, algoritma search)
   adalah komputasi murni atas string; kandidat pilot yang paling aman.
2. **Parsing data cuaca Open-Meteo** — parsing JSON kecil dan terisolasi di
   `OpenMeteoWeatherProvider`. Untungnya kecil; cocok hanya sebagai latihan
   integrasi, bukan target utama.
3. Bukan kandidat: pemuatan ikon (berbasis `Bitmap` framework), model &
   database workspace, widget host, animasi, dan gestur — semuanya terikat
   API Android.

## Langkah integrasi (kalau jadi)

1. Tambahkan toolchain Rust + `cargo-ndk` ke lingkungan build dan CI
   (workflow `build.yml` perlu langkah install target Android).
2. Buat modul Rust terpisah (mis. `rust/pecel-core`) yang menghasilkan
   `.so` per ABI yang didukung aplikasi (arm64-v8a, armeabi-v7a, x86_64)
   dan dibundel lewat Gradle (`jniLibs`/task Cargo), menggantikan tidak
   adanya konfigurasi NDK saat ini.
3. Definisikan antarmuka JNI seminimal mungkin: data primitif/string
   masuk-keluar, tanpa objek Kotlin yang kompleks menyeberang batas.
4. Ukur dampaknya: ukuran APK (perkiraan naik beberapa ratus KB sampai
   beberapa MB tergantung modul), waktu build CI, dan hasil benchmark
   sebelum/sesudah di titik integrasi.

## Fase rencana

- **Fase 0 — gerbang keputusan.** Ada masalah performa terukur di kandidat
  nomor 1? Jika tidak, berhenti di sini; dokumen ini cukup sebagai catatan.
- **Fase 1 — spike.** Integrasikan toolchain dan satu fungsi Rust trivial
  yang dipanggil dari Kotlin di build debug, hanya untuk membuktikan
  rantai build CI + APK bekerja di semua ABI.
- **Fase 2 — pilot.** Pindahkan ranking pencarian ke Rust di belakang
  antarmuka Kotlin dengan fallback; bandingkan hasil dan kecepatannya
  dengan implementasi Kotlin pada data yang sama.
- **Fase 3 — evaluasi.** Jika pilot tidak memberi untung nyata, cabut
  modulnya dan catat hasilnya di dokumen ini. Jika memberi untung, baru
  pertimbangkan kandidat berikutnya — satu per satu, tidak sekaligus.

## Risiko & biaya yang disadari

- Build lebih lambat dan CI lebih rumit (toolchain tambahan).
- Ukuran APK naik; ada `.so` per ABI yang harus dirawat.
- Debugging lintas bahasa (Kotlin ↔ JNI ↔ Rust) lebih sulit daripada
  murni Kotlin.
- Kontributor harus menguasai dua bahasa untuk menyentuh modul terkait.
