// =============================================================================
// Printago UI/UX Controller — Collapsible Sidebar, SweetAlert2 Logout & ExcelJS
// =============================================================================

const _scriptPromises = {};
function loadScriptOnce(src) {
    if (_scriptPromises[src]) {
        return _scriptPromises[src];
    }
    _scriptPromises[src] = new Promise((resolve, reject) => {
        const existing = document.querySelector('script[src="' + src + '"]');
        if (existing && existing.dataset.loaded === 'true') {
            resolve();
            return;
        }
        const s = existing || document.createElement('script');
        s.src = src;
        s.addEventListener('load', () => {
            s.dataset.loaded = 'true';
            resolve();
        });
        s.addEventListener('error', () => {
            delete _scriptPromises[src];
            reject(new Error('Gagal memuat library: ' + src));
        });
        if (!existing) {
            document.head.appendChild(s);
        }
    });
    return _scriptPromises[src];
}

async function ensureSwal() {
    if (typeof window.Swal === 'undefined') {
        await loadScriptOnce('https://cdn.jsdelivr.net/npm/sweetalert2@11');
    }
    return window.Swal;
}

async function ensureExcelJS() {
    if (typeof window.ExcelJS === 'undefined') {
        await loadScriptOnce('https://cdn.jsdelivr.net/npm/exceljs@4.4.0/dist/exceljs.min.js');
    }
    return window.ExcelJS;
}

document.addEventListener('DOMContentLoaded', function () {
    const body = document.body;
    const toggleBtn = document.getElementById('sidebarToggle');
    const mobileOverlay = document.getElementById('sidebarOverlay');

    // Preload SweetAlert2 di background agar instan saat tombol logout diklik
    ensureSwal().catch(() => {});

    const root = document.documentElement;
    // Restore desktop sidebar state (backup jika inline head script belum jalan)
    if (window.innerWidth > 960 && localStorage.getItem('printago_sidebar') === 'collapsed') {
        root.classList.add('sidebar-collapsed');
    }
    // Aktifkan kembali animasi halus setelah halaman selesai paint pertama
    requestAnimationFrame(() => {
        requestAnimationFrame(() => {
            root.classList.remove('sidebar-no-anim');
        });
    });

    if (toggleBtn) {
        toggleBtn.addEventListener('click', function () {
            if (window.innerWidth <= 960) {
                body.classList.toggle('sidebar-open');
            } else {
                root.classList.toggle('sidebar-collapsed');
                const isCollapsed = root.classList.contains('sidebar-collapsed');
                localStorage.setItem('printago_sidebar', isCollapsed ? 'collapsed' : 'expanded');
            }
        });
    }

    if (mobileOverlay) {
        mobileOverlay.addEventListener('click', function () {
            body.classList.remove('sidebar-open');
        });
    }

    // SweetAlert2 Konfirmasi Logout pada semua tombol .btn-logout
    document.querySelectorAll('.btn-logout').forEach(function (btn) {
        btn.addEventListener('click', async function (e) {
            e.preventDefault();
            const targetUrl = btn.getAttribute('href') || '/logout';
            try {
                const Swal = await ensureSwal();
                const result = await Swal.fire({
                    title: 'Yakin ingin logout?',
                    text: 'Anda akan keluar dari sesi Percetakan Printago. Pastikan pekerjaan Anda sudah tersimpan.',
                    icon: 'warning',
                    showCancelButton: true,
                    confirmButtonColor: '#e11d48',
                    cancelButtonColor: '#64748b',
                    confirmButtonText: 'Ya, Logout Sekarang',
                    cancelButtonText: 'Batal',
                    reverseButtons: true,
                    focusCancel: true
                });
                if (result.isConfirmed) {
                    window.location.href = targetUrl;
                }
            } catch (err) {
                if (confirm('Apakah Anda yakin ingin logout?')) {
                    window.location.href = targetUrl;
                }
            }
        });
    });
});

// =============================================================================
// MODAL NOTA
// =============================================================================
function bukaNota(btn) {
    document.getElementById('nId').innerText = '#' + btn.dataset.id;
    document.getElementById('nTanggal').innerText = btn.dataset.tanggal;
    document.getElementById('nPelanggan').innerText = btn.dataset.pelanggan;
    document.getElementById('nHp').innerText = btn.dataset.hp;
    document.getElementById('nKategori').innerText = btn.dataset.kategori;
    document.getElementById('nLayanan').innerText = btn.dataset.layanan;
    document.getElementById('nRingkasan').innerText = btn.dataset.ringkasan;
    document.getElementById('nStatus').innerText = btn.dataset.status;
    document.getElementById('nBayar').innerText = btn.dataset.metode + ' (' + btn.dataset.bayar + ')';
    document.getElementById('nCatatan').innerText = btn.dataset.catatan || '-';
    const total = parseFloat(btn.dataset.total) || 0;
    document.getElementById('nTotal').innerText = 'Rp ' + total.toLocaleString('id-ID');
    document.getElementById('modalNota').classList.add('show');
}

function tutupNota() {
    const modal = document.getElementById('modalNota');
    if (modal) modal.classList.remove('show');
}

// =============================================================================
// EXPORT EXCEL RAPI & BERWARNA (EXCELJS - NATIVE .XLSX)
// =============================================================================
function getTanggalCetak() {
    const d = new Date();
    const pad = n => String(n).padStart(2, '0');
    return {
        label: `${pad(d.getDate())}/${pad(d.getMonth() + 1)}/${d.getFullYear()} ${pad(d.getHours())}:${pad(d.getMinutes())}`,
        file: `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
    };
}

function applyStatusStyle(cell, val) {
    const v = String(val || '').toLowerCase();
    if (v === 'lunas' || v === 'selesai' || v.startsWith('terdaftar')) {
        cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFD1FAE5' } };
        cell.font = { name: 'Calibri', size: 10.5, bold: true, color: { argb: 'FF065F46' } };
    } else if (v === 'diproses' || v === 'menunggu verifikasi') {
        cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFFEF3C7' } };
        cell.font = { name: 'Calibri', size: 10.5, bold: true, color: { argb: 'FF92400E' } };
    } else if (v === 'belum bayar' || v === 'menunggu') {
        cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFFEE2E2' } };
        cell.font = { name: 'Calibri', size: 10.5, bold: true, color: { argb: 'FFB91C1C' } };
    } else if (v === 'cetak') {
        cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFDBEAFE' } };
        cell.font = { name: 'Calibri', size: 10.5, bold: true, color: { argb: 'FF1D4ED8' } };
    } else if (v === 'desain') {
        cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFFCE7F3' } };
        cell.font = { name: 'Calibri', size: 10.5, bold: true, color: { argb: 'FFBE185D' } };
    } else if (v.startsWith('walk-in')) {
        cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFF1F5F9' } };
        cell.font = { name: 'Calibri', size: 10.5, bold: true, color: { argb: 'FF475569' } };
    }
}

function buildStyledSheet(workbook, sheetName, title, subtitle, columns, dataRows, totalColKey) {
    const ws = workbook.addWorksheet(sheetName, {
        views: [{ state: 'frozen', ySplit: 4 }]
    });

    const colCount = columns.length;
    const thinBorder = {
        top: { style: 'thin', color: { argb: 'FFCBD5E1' } },
        left: { style: 'thin', color: { argb: 'FFCBD5E1' } },
        bottom: { style: 'thin', color: { argb: 'FFCBD5E1' } },
        right: { style: 'thin', color: { argb: 'FFCBD5E1' } }
    };

    // Set column widths
    ws.columns = columns.map(c => ({ key: c.key, width: c.width || 18 }));

    // Row 1: Title Banner (Merged)
    ws.mergeCells(1, 1, 1, colCount);
    const titleCell = ws.getCell(1, 1);
    titleCell.value = 'PERCETAKAN PRINTAGO — ' + title.toUpperCase();
    titleCell.font = { name: 'Calibri', size: 15, bold: true, color: { argb: 'FFFFFFFF' } };
    titleCell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF2E1065' } };
    titleCell.alignment = { vertical: 'middle', horizontal: 'center' };
    ws.getRow(1).height = 34;

    // Row 2: Subtitle & Print Date (Merged)
    ws.mergeCells(2, 1, 2, colCount);
    const subCell = ws.getCell(2, 1);
    subCell.value = subtitle;
    subCell.font = { name: 'Calibri', size: 10.5, italic: true, color: { argb: 'FF4C1D95' } };
    subCell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFEDE9FE' } };
    subCell.alignment = { vertical: 'middle', horizontal: 'center' };
    ws.getRow(2).height = 22;

    // Row 3: Spacer
    ws.getRow(3).height = 8;

    // Row 4: Table Headers
    const headerRow = ws.getRow(4);
    headerRow.height = 28;
    columns.forEach((col, idx) => {
        const cell = headerRow.getCell(idx + 1);
        cell.value = col.header;
        cell.font = { name: 'Calibri', size: 11, bold: true, color: { argb: 'FFFFFFFF' } };
        cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF6D28D9' } };
        cell.alignment = { vertical: 'middle', horizontal: 'center', wrapText: true };
        cell.border = thinBorder;
    });

    // Data Rows
    let totalAmount = 0;
    dataRows.forEach((item, rIdx) => {
        const row = ws.getRow(5 + rIdx);
        row.height = 24;
        const isEven = rIdx % 2 === 1;

        columns.forEach((col, cIdx) => {
            const cell = row.getCell(cIdx + 1);
            const val = col.key === '_no' ? (rIdx + 1) : item[col.key];
            cell.value = val;
            cell.font = { name: 'Calibri', size: 10.5, color: { argb: 'FF0F172A' } };
            cell.border = thinBorder;
            cell.alignment = {
                vertical: 'middle',
                horizontal: col.align || 'left',
                wrapText: true
            };

            if (isEven) {
                cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFF8FAFC' } };
            }
            if (col.currency) {
                const num = Number(val) || 0;
                cell.value = num;
                cell.numFmt = '"Rp "#,##0';
                cell.alignment = { vertical: 'middle', horizontal: 'right' };
                if (col.key === totalColKey) totalAmount += num;
            }
            if (col.badge) {
                cell.alignment = { vertical: 'middle', horizontal: 'center' };
                applyStatusStyle(cell, val);
            }
        });
    });

    // Total Row (if applicable)
    if (totalColKey) {
        const totalRowIdx = 5 + dataRows.length;
        const totalRow = ws.getRow(totalRowIdx);
        totalRow.height = 28;
        const totalColIndex = columns.findIndex(c => c.key === totalColKey) + 1;

        for (let i = 1; i <= colCount; i++) {
            const c = totalRow.getCell(i);
            c.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FFEDE9FE' } };
            c.border = thinBorder;
            c.font = { name: 'Calibri', size: 11, bold: true, color: { argb: 'FF2E1065' } };
        }
        if (totalColIndex > 1) {
            ws.mergeCells(totalRowIdx, 1, totalRowIdx, totalColIndex - 1);
            const lbl = totalRow.getCell(1);
            lbl.value = 'TOTAL KESELURUHAN (' + dataRows.length + ' DATA)';
            lbl.alignment = { vertical: 'middle', horizontal: 'right' };
        }
        const valCell = totalRow.getCell(totalColIndex);
        valCell.value = totalAmount;
        valCell.numFmt = '"Rp "#,##0';
        valCell.alignment = { vertical: 'middle', horizontal: 'right' };
    }
}

async function downloadWorkbook(workbook, filename) {
    const buffer = await workbook.xlsx.writeBuffer();
    const blob = new Blob([buffer], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
}

const COLS_PESANAN = [
    { header: 'No', key: '_no', width: 6, align: 'center' },
    { header: 'ID Pesanan', key: 'id', width: 12, align: 'center' },
    { header: 'Tanggal Pesan', key: 'tanggal', width: 18, align: 'center' },
    { header: 'Nama Pelanggan', key: 'pelanggan', width: 22 },
    { header: 'No. HP', key: 'noHp', width: 16, align: 'center' },
    { header: 'Kategori', key: 'kategori', width: 12, badge: true },
    { header: 'Nama Layanan', key: 'layanan', width: 28 },
    { header: 'Ringkasan Detail', key: 'ringkasan', width: 34 },
    { header: 'Total Biaya', key: 'totalBiaya', width: 18, currency: true },
    { header: 'Status Pesanan', key: 'statusPesanan', width: 16, badge: true },
    { header: 'Metode Bayar', key: 'metodeBayar', width: 15, align: 'center' },
    { header: 'Status Bayar', key: 'statusBayar', width: 20, badge: true },
    { header: 'Catatan', key: 'catatan', width: 26 }
];

const COLS_PEMBAYARAN = [
    { header: 'No', key: '_no', width: 6, align: 'center' },
    { header: 'ID Pembayaran', key: 'idBayar', width: 15, align: 'center' },
    { header: 'ID Pesanan', key: 'idPesanan', width: 12, align: 'center' },
    { header: 'Pelanggan', key: 'pelanggan', width: 22 },
    { header: 'Layanan', key: 'layanan', width: 28 },
    { header: 'Metode Bayar', key: 'metodeBayar', width: 16, align: 'center' },
    { header: 'Jumlah Bayar', key: 'jumlahBayar', width: 18, currency: true },
    { header: 'Status Bayar', key: 'statusBayar', width: 20, badge: true },
    { header: 'Tanggal Bayar', key: 'tanggalBayar', width: 18, align: 'center' }
];

const COLS_PELANGGAN = [
    { header: 'No', key: '_no', width: 6, align: 'center' },
    { header: 'Nama Pelanggan', key: 'nama', width: 25 },
    { header: 'No. HP / WhatsApp', key: 'noHp', width: 18, align: 'center' },
    { header: 'Alamat', key: 'alamat', width: 36 },
    { header: 'Status Akun', key: 'statusAkun', width: 24, badge: true }
];

async function notifyExcelDone(Swal, filename) {
    Swal.fire({
        toast: true,
        position: 'top-end',
        icon: 'success',
        title: 'Export Excel berhasil!',
        text: filename,
        showConfirmButton: false,
        timer: 3000,
        timerProgressBar: true
    });
}

async function exportExcelPesanan() {
    const Swal = await ensureSwal();
    try {
        const ExcelJS = await ensureExcelJS();
        const params = new URLSearchParams();
        const qInput = document.querySelector('input[name="q"]');
        const stSelect = document.querySelector('select[name="status"]');
        const katSelect = document.querySelector('select[name="kategori"]');
        if (qInput && qInput.value.trim()) params.set('q', qInput.value.trim());
        if (stSelect && stSelect.value) params.set('status', stSelect.value);
        if (katSelect && katSelect.value) params.set('kategori', katSelect.value);
        const qs = params.toString() ? '?' + params.toString() : '';
        const res = await fetch('/admin/api/export/pesanan' + qs);
        const data = await res.json();
        const tgl = getTanggalCetak();

        const wb = new ExcelJS.Workbook();
        wb.creator = 'Percetakan Printago';
        buildStyledSheet(
            wb, 'Laporan Pesanan', 'Laporan Data Pesanan',
            `Dicetak pada: ${tgl.label} | Total: ${data.length} Pesanan`,
            COLS_PESANAN, data, 'totalBiaya'
        );
        const filename = `Laporan_Pesanan_Printago_${tgl.file}.xlsx`;
        await downloadWorkbook(wb, filename);
        notifyExcelDone(Swal, filename);
    } catch (e) {
        Swal.fire('Gagal Export', 'Terjadi kesalahan saat membuat file Excel: ' + e.message, 'error');
    }
}

async function exportExcelPembayaran() {
    const Swal = await ensureSwal();
    try {
        const ExcelJS = await ensureExcelJS();
        const res = await fetch('/admin/api/export/pembayaran');
        const data = await res.json();
        const tgl = getTanggalCetak();

        const wb = new ExcelJS.Workbook();
        wb.creator = 'Percetakan Printago';
        buildStyledSheet(
            wb, 'Laporan Pembayaran', 'Laporan Data Pembayaran',
            `Dicetak pada: ${tgl.label} | Total: ${data.length} Transaksi`,
            COLS_PEMBAYARAN, data, 'jumlahBayar'
        );
        const filename = `Laporan_Pembayaran_Printago_${tgl.file}.xlsx`;
        await downloadWorkbook(wb, filename);
        notifyExcelDone(Swal, filename);
    } catch (e) {
        Swal.fire('Gagal Export', 'Terjadi kesalahan saat membuat file Excel: ' + e.message, 'error');
    }
}

async function exportExcelPelanggan() {
    const Swal = await ensureSwal();
    try {
        const ExcelJS = await ensureExcelJS();
        const res = await fetch('/admin/api/export/pelanggan');
        const data = await res.json();
        const tgl = getTanggalCetak();

        const wb = new ExcelJS.Workbook();
        wb.creator = 'Percetakan Printago';
        buildStyledSheet(
            wb, 'Data Pelanggan', 'Direktori Data Pelanggan',
            `Dicetak pada: ${tgl.label} | Total: ${data.length} Pelanggan`,
            COLS_PELANGGAN, data, null
        );
        const filename = `Data_Pelanggan_Printago_${tgl.file}.xlsx`;
        await downloadWorkbook(wb, filename);
        notifyExcelDone(Swal, filename);
    } catch (e) {
        Swal.fire('Gagal Export', 'Terjadi kesalahan saat membuat file Excel: ' + e.message, 'error');
    }
}

async function exportExcelLengkap() {
    const Swal = await ensureSwal();
    try {
        const ExcelJS = await ensureExcelJS();
        const [rPesanan, rBayar, rPelanggan] = await Promise.all([
            fetch('/admin/api/export/pesanan').then(r => r.json()),
            fetch('/admin/api/export/pembayaran').then(r => r.json()),
            fetch('/admin/api/export/pelanggan').then(r => r.json())
        ]);
        const tgl = getTanggalCetak();

        const wb = new ExcelJS.Workbook();
        wb.creator = 'Percetakan Printago';
        buildStyledSheet(
            wb, 'Laporan Pesanan', 'Laporan Data Pesanan',
            `Dicetak pada: ${tgl.label} | Total: ${rPesanan.length} Pesanan`,
            COLS_PESANAN, rPesanan, 'totalBiaya'
        );
        buildStyledSheet(
            wb, 'Laporan Pembayaran', 'Laporan Data Pembayaran',
            `Dicetak pada: ${tgl.label} | Total: ${rBayar.length} Transaksi`,
            COLS_PEMBAYARAN, rBayar, 'jumlahBayar'
        );
        buildStyledSheet(
            wb, 'Data Pelanggan', 'Direktori Data Pelanggan',
            `Dicetak pada: ${tgl.label} | Total: ${rPelanggan.length} Pelanggan`,
            COLS_PELANGGAN, rPelanggan, null
        );

        const filename = `Laporan_Lengkap_Printago_${tgl.file}.xlsx`;
        await downloadWorkbook(wb, filename);
        notifyExcelDone(Swal, filename);
    } catch (e) {
        Swal.fire('Gagal Export', 'Terjadi kesalahan saat membuat file Excel: ' + e.message, 'error');
    }
}
// =============================================================================
// IMPORT EXCEL (.XLSX) — TEMPLATE & UPLOAD PARSER (EXCELJS)
// =============================================================================
async function downloadTemplateImportExcel() {
    const Swal = await ensureSwal();
    try {
        const ExcelJS = await ensureExcelJS();
        const wb = new ExcelJS.Workbook();
        const ws = wb.addWorksheet('Template Import Pesanan');
        const cols = [
            { header: 'Nama Pelanggan', key: 'namaPelanggan', width: 22 },
            { header: 'No HP', key: 'noHp', width: 16 },
            { header: 'Alamat', key: 'alamat', width: 26 },
            { header: 'Kategori (Cetak/Desain)', key: 'kategori', width: 22 },
            { header: 'Nama Layanan', key: 'namaLayanan', width: 28 },
            { header: 'Jumlah / Revisi', key: 'jumlah', width: 16 },
            { header: 'Harga Satuan / Tarif', key: 'harga', width: 20 },
            { header: 'Kertas / Format File', key: 'spesifikasi', width: 22 },
            { header: 'Ukuran', key: 'ukuran', width: 14 },
            { header: 'Diskon (%)', key: 'diskon', width: 12 },
            { header: 'Metode Bayar', key: 'metodeBayar', width: 16 },
            { header: 'Status Bayar', key: 'statusBayar', width: 16 },
            { header: 'Catatan', key: 'catatan', width: 24 }
        ];
        ws.columns = cols;
        const headerRow = ws.getRow(1);
        headerRow.height = 26;
        cols.forEach((c, idx) => {
            const cell = headerRow.getCell(idx + 1);
            cell.font = { name: 'Calibri', size: 11, bold: true, color: { argb: 'FFFFFFFF' } };
            cell.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: 'FF6D28D9' } };
            cell.alignment = { vertical: 'middle', horizontal: 'center' };
        });

        ws.addRow({
            namaPelanggan: 'Andi Wijaya', noHp: '081299887766', alamat: 'Jl. Asia Afrika No. 5',
            kategori: 'Cetak', namaLayanan: 'Cetak Brosur Promo A5', jumlah: 200, harga: 1500,
            spesifikasi: 'Art Paper 150gr', ukuran: 'A5', diskon: 10, metodeBayar: 'Transfer Bank',
            statusBayar: 'Lunas', catatan: 'Contoh baris Cetak'
        });
        ws.addRow({
            namaPelanggan: 'Rina Marlina', noHp: '085611223344', alamat: 'Jl. Braga No. 12',
            kategori: 'Desain', namaLayanan: 'Desain Logo Kemasan', jumlah: 3, harga: 150000,
            spesifikasi: 'AI, PNG, PDF', ukuran: '-', diskon: 0, metodeBayar: 'QRIS',
            statusBayar: 'Belum Bayar', catatan: 'Contoh baris Desain (3x revisi)'
        });

        await downloadWorkbook(wb, 'Template_Import_Pesanan_Printago.xlsx');
        notifyExcelDone(Swal, 'Template_Import_Pesanan_Printago.xlsx');
    } catch (e) {
        Swal.fire('Gagal', 'Tidak dapat membuat template Excel: ' + e.message, 'error');
    }
}

async function bukaModalImportExcel() {
    const Swal = await ensureSwal();
    const { value: file } = await Swal.fire({
        title: 'Import Pesanan dari Excel (.xlsx)',
        html: '<p style="font-size:13px; color:#475569; margin:0 0 12px;">Upload file <b>.xlsx</b> sesuai format template Printago untuk memasukkan banyak pesanan sekaligus.</p>' +
              '<button type="button" onclick="downloadTemplateImportExcel()" style="background:#ede9fe; color:#5b21b6; border:1px solid #c4b5fd; padding:7px 14px; border-radius:8px; font-weight:700; font-size:12.5px; cursor:pointer; margin-bottom:10px;">Download Template Excel (.xlsx)</button>',
        input: 'file',
        inputAttributes: { accept: '.xlsx', 'aria-label': 'Upload file Excel' },
        showCancelButton: true,
        confirmButtonText: 'Import Sekarang',
        cancelButtonText: 'Batal',
        confirmButtonColor: '#6d28d9'
    });

    if (!file) return;

    try {
        Swal.fire({ title: 'Memproses file Excel...', allowOutsideClick: false, didOpen: () => Swal.showLoading() });
        const ExcelJS = await ensureExcelJS();
        const arrayBuffer = await file.arrayBuffer();
        const wb = new ExcelJS.Workbook();
        await wb.xlsx.load(arrayBuffer);
        const ws = wb.worksheets[0];
        if (!ws) throw new Error('Worksheet tidak ditemukan dalam file Excel.');

        // Cari baris header (yang mengandung "Nama Pelanggan")
        let startRow = 2;
        for (let r = 1; r <= Math.min(10, ws.rowCount); r++) {
            const v1 = String(ws.getRow(r).getCell(1).text || '').toLowerCase();
            if (v1.includes('nama pelanggan')) {
                startRow = r + 1;
                break;
            }
        }

        const payload = [];
        for (let r = startRow; r <= ws.rowCount; r++) {
            const row = ws.getRow(r);
            const namaPelanggan = String(row.getCell(1).text || '').trim();
            const noHp = String(row.getCell(2).text || '').trim();
            const namaLayanan = String(row.getCell(5).text || '').trim();
            if (!namaPelanggan || !noHp || !namaLayanan) continue;

            payload.push({
                namaPelanggan,
                noHp,
                alamat: String(row.getCell(3).text || '').trim(),
                kategori: String(row.getCell(4).text || 'Cetak').trim(),
                namaLayanan,
                jumlah: Number(row.getCell(6).value) || 1,
                harga: Number(row.getCell(7).value) || 0,
                spesifikasi: String(row.getCell(8).text || '').trim(),
                ukuran: String(row.getCell(9).text || 'A4').trim(),
                diskon: Number(row.getCell(10).value) || 0,
                metodeBayar: String(row.getCell(11).text || 'Tunai').trim(),
                statusBayar: String(row.getCell(12).text || 'Belum Bayar').trim(),
                catatan: String(row.getCell(13).text || '').trim()
            });
        }

        if (payload.length === 0) {
            Swal.fire('Data Kosong', 'Tidak ada baris pesanan valid yang ditemukan. Pastikan format sesuai Template Excel.', 'warning');
            return;
        }

        const resp = await fetch('/admin/api/import/pesanan', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const result = await resp.json();
        if (!resp.ok || !result.success) {
            throw new Error(result.error || 'Gagal menyimpan data import.');
        }

        await Swal.fire('Import Berhasil!', `Sebanyak <b>${result.imported} pesanan</b> berhasil di-import dari Excel ke database.`, 'success');
        window.location.reload();
    } catch (err) {
        Swal.fire('Gagal Import', err.message, 'error');
    }
}
async function konfirmasiHapus(e, url) {
    e.preventDefault();
    try {
        const Swal = await ensureSwal();
        const res = await Swal.fire({
            title: 'Hapus pesanan ini?',
            text: 'Pesanan dan data pembayarannya akan dihapus. Data pelanggan tetap aman tersimpan.',
            icon: 'warning',
            showCancelButton: true,
            confirmButtonColor: '#ef4444',
            cancelButtonColor: '#64748b',
            confirmButtonText: 'Ya, Hapus',
            cancelButtonText: 'Batal',
            reverseButtons: true,
            focusCancel: true
        });
        if (res.isConfirmed) {
            window.location.href = url;
        }
    } catch (err) {
        if (confirm('Hapus pesanan ini? Data pelanggan tetap aman tidak ikut terhapus.')) {
            window.location.href = url;
        }
    }
}