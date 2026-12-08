# 05 — Threading, frame pacing dan job-system clues

## storm4_part_threads()

Disassembly menunjukkan pembacaan STORM4_PART_THREADS. Nilai default 4 bila tidak ada; dibatasi maksimum 8 dan minimum 1. Ini konfigurasi worker/job-partitioner, bukan bukti semua core digunakan atau hasil benchmark.

## storm4_lote_jobs(...)

Fungsi 4,636 byte berisi jalur queue/batch: pemeriksaan thread ID, kondisi queue, penulisan buffer/vector yang dapat tumbuh, memcpy dan clock_gettime. Nama Portugis lote_jobs serta string queue konsisten dengan job batch/worker queue. Scheduling/fairness lengkap belum dibuktikan.

## storm4_espera_render(...)

Membaca CNTVCT_EL0 (ARM virtual timer), memeriksa atomic flags, memakai WFE atau YIELD pada cabang tertentu, mengakumulasi timestamp dan mencatat statistik melalui fprintf/fflush setelah ambang sampel. Ini bukti jalur wait/ukur render, bukan jaminan frame pacing stabil.

## storm4_fim_quadro_dxvk() dan storm4_render_aqui()

storm4_fim_quadro_dxvk memeriksa flag, menggunakan dlsym untuk function pointer pada jalur tertentu, lalu memanggilnya bila valid. storm4_render_aqui mengambil global function pointer dan memanggilnya, lalu mencatat TID saat thread-local initialization.

## Penilaian performa

Nama STORM4_* merujuk worker, sleep/wait, skip frame, FPS, FSR, shadow, texture dan frame generation. Nama bukan bukti fitur aktif. String DEX menyatakan frame generation masih work-in-progress dan disabled pada build ini. Tidak ada pengukuran frame-time/FPS dari perangkat fisik.
