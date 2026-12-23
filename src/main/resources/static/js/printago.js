// Printago UI/UX Controller — Collapsible Sidebar & Nota Modal
document.addEventListener('DOMContentLoaded', function () {
    const body = document.body;
    const toggleBtn = document.getElementById('sidebarToggle');
    const mobileOverlay = document.getElementById('sidebarOverlay');

    // Restore desktop sidebar state
    if (window.innerWidth > 960 && localStorage.getItem('printago_sidebar') === 'collapsed') {
        body.classList.add('sidebar-collapsed');
    }

    if (toggleBtn) {
        toggleBtn.addEventListener('click', function () {
            if (window.innerWidth <= 960) {
                body.classList.toggle('sidebar-open');
            } else {
                body.classList.toggle('sidebar-collapsed');
                const isCollapsed = body.classList.contains('sidebar-collapsed');
                localStorage.setItem('printago_sidebar', isCollapsed ? 'collapsed' : 'expanded');
            }
        });
    }

    if (mobileOverlay) {
        mobileOverlay.addEventListener('click', function () {
            body.classList.remove('sidebar-open');
        });
    }
});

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