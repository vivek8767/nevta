// Global variables
let allPaymentForms = [];
let deletedPaymentForms = [];
let filteredPaymentForms = [];
let currentPage = 1;
const itemsPerPage = 5;
let viewMode = 'ACTIVE';
let deleteFormId = null;

// Initialize dashboard
document.addEventListener('DOMContentLoaded', function () {
    const urlParams = new URLSearchParams(window.location.search);
    if (urlParams.get('deleted') === 'true') {
        viewMode = 'DELETED';
        updateNavState('DELETED');
    } else {
        viewMode = 'ACTIVE';
        updateNavState('ACTIVE');
    }

    loadPaymentForms();
    setupEventListeners();
});

/**
 * Update Navigation Active State
 */
function updateNavState(mode) {
    const navActive = document.getElementById('navActiveTop');
    const navDeleted = document.getElementById('navDeletedTop');

    if (mode === 'DELETED') {
        if (navDeleted) navDeleted.classList.add('active');
        if (navActive) navActive.classList.remove('active');
    } else {
        if (navActive) navActive.classList.add('active');
        if (navDeleted) navDeleted.classList.remove('active');
    }
}

/**
 * Logout functionality
 */
function logout() {
    console.log('Terminating secure session...');
    window.location.href = '/login';
}

/**
 * Load Payment Forms
 */
function loadPaymentForms() {
    showLoadingSpinner(true);

    // API Requests
    const fetchActive = fetch('/api/payment-forms').then(res => res.json());
    const fetchDeleted = fetch('/api/payment-forms/deleted').then(res => res.json());

    Promise.all([fetchActive, fetchDeleted])
        .then(([activeRes, deletedRes]) => {
            showLoadingSpinner(false);

            allPaymentForms = activeRes.data || [];
            deletedPaymentForms = deletedRes.data || [];

            const sourceList = (viewMode === 'ACTIVE') ? allPaymentForms : deletedPaymentForms;
            filteredPaymentForms = [...sourceList];

            applyFilters();
            updateStatistics();
        })
        .catch(error => {
            showLoadingSpinner(false);
            showAlert('Synchronization Failure: ' + error.message, 'danger');
        });
}

/**
 * Dashboard Statistics Engine
 */
function updateStatistics() {
    const activeCount = allPaymentForms.length;
    let activeTotal = 0;

    allPaymentForms.forEach(form => {
        activeTotal += parseFloat(form.amount) || 0;
    });

    const deletedCount = deletedPaymentForms.length;
    let deletedTotal = 0;
    deletedPaymentForms.forEach(form => {
        deletedTotal += parseFloat(form.amount) || 0;
    });

    const grandTotal = activeCount + deletedCount;

    if (viewMode === 'DELETED') {
        // Pivot labels to Deletion context
        const label1 = document.getElementById('statLabel1');
        const label2 = document.getElementById('statLabel2');
        const label3 = document.getElementById('statLabel3');
        const label4 = document.getElementById('statLabel4');

        const downloadBtn = document.getElementById('downloadBtn');
        if (downloadBtn) {
            downloadBtn.innerHTML = `<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" class="me-1" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" /><polyline points="7 10 12 15 17 10" /><line x1="12" y1="15" x2="12" y2="3" /></svg> DELETEDATA EXPORT`;
        }

        if (label1) label1.textContent = "Grand Total";
        if (label2) label2.textContent = "Delete Form Count";
        if (label3) label3.textContent = "Delete Form Amount";
        if (label4) label4.textContent = "Active Forms";

        animateValue('totalForms', 0, grandTotal, 1200);
        animateValue('nevtaActiveCount', 0, deletedCount, 1200);
        animateValue('totalAmount', 0, deletedTotal, 1200, true);
        animateValue('deletedRecordsCount', 0, activeCount, 1200);
    } else {
        // Active data context
        const label1 = document.getElementById('statLabel1');
        const label2 = document.getElementById('statLabel2');
        const label3 = document.getElementById('statLabel3');
        const label4 = document.getElementById('statLabel4');

        if (label1) label1.textContent = "Total Forms";
        if (label2) label2.textContent = "Active Forms";
        if (label3) label3.textContent = "Total Amount";
        if (label4) label4.textContent = "Deleted Forms";

        const downloadBtn = document.getElementById('downloadBtn');
        if (downloadBtn) {
            downloadBtn.innerHTML = `<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" class="me-1" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" /><polyline points="7 10 12 15 17 10" /><line x1="12" y1="15" x2="12" y2="3" /></svg> Export Report`;
        }

        animateValue('totalForms', 0, grandTotal, 1200);
        animateValue('nevtaActiveCount', 0, activeCount, 1200);
        animateValue('totalAmount', 0, activeTotal, 1200, true);
        animateValue('deletedRecordsCount', 0, deletedCount, 1200);
    }
}

/**
 * Pro-Grade Table Renderer
 */
function displayTable() {
    const startIndex = (currentPage - 1) * itemsPerPage;
    const endIndex = startIndex + itemsPerPage;
    const pageData = filteredPaymentForms.slice(startIndex, endIndex);

    const tableBody = document.getElementById('tableBody');
    const headerReason = document.getElementById('header-reason');
    tableBody.innerHTML = '';

    // Handle header visibility
    if (headerReason) {
        headerReason.style.display = viewMode === 'ACTIVE' ? 'none' : 'table-cell';
    }

    if (pageData.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="${viewMode === 'ACTIVE' ? 8 : 9}" class="p-0 border-0">
                    <div class="d-flex flex-column align-items-center justify-content-center py-5 my-4" style="background: linear-gradient(135deg, rgba(255,255,255,0.02), rgba(0,0,0,0.1)); border-radius: 20px; border: 1px dashed rgba(255,255,255,0.1);">
                        <div class="mb-3 d-flex align-items-center justify-content-center" style="width: 70px; height: 70px; border-radius: 50%; background: rgba(212, 175, 55, 0.05); border: 1px solid rgba(212, 175, 55, 0.2); box-shadow: 0 0 30px rgba(212, 175, 55, 0.1);">
                            <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="color: var(--gold-primary); opacity: 0.8;"><path d="m21 21-6-6m6-6v6h-6m-9-6v6h-6m6-6-6-6"></path><circle cx="10" cy="10" r="7"></circle></svg>
                        </div>
                        <h5 class="fw-bold text-white mb-2" style="letter-spacing: 0.5px;">No Data Entities Found</h5>
                        <p class="text-muted small w-50 mx-auto text-center">We couldn't find any records perfectly matching your current secure filter criteria. Try expanding your search boundaries.</p>
                    </div>
                </td>
            </tr>
        `;
        return;
    }

    pageData.forEach((form) => {
        const dateStr = new Date(form.date).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
        const method = (form.paymentMethod || 'CASH').toUpperCase();
        const hasImg = form.receiptImage && form.receiptImage.length > 0;

        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td class="col-chronology ps-4">
                <span class="small text-light fw-bold">${dateStr}</span>
            </td>
            <td class="col-contributor sticky-col">
                <div class="fw-bold text-white entry-name" style="font-size: 1rem; color: #f8fafc !important; letter-spacing: 0.3px;">${form.name}</div>
            </td>
            <td class="col-kiski-sadi">
                <div class="text-white-50" style="font-size: 0.85rem;">${form.kiskiSadi || 'Unknown'}</div>
            </td>
            <td class="col-mobile">
                <div class="text-white-50 entry-mobile" style="font-size: 0.85rem; letter-spacing: 0.5px;">${form.mobileNumber}</div>
            </td>
            <td class="col-value">
                <div class="fw-bold entry-amount" style="color: #4ade80; font-size: 1.05rem; letter-spacing: 0.5px;">₹${parseFloat(form.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}</div>
            </td>
            <td class="col-channel">
                <span class="badge-modern" style="background: ${method === 'ONLINE' ? 'rgba(212,175,55,0.05)' : 'rgba(16,185,129,0.05)'}; color: ${method === 'ONLINE' ? 'var(--gold-primary)' : '#34d399'}; padding: 6px 12px; border-radius: 30px; display: inline-flex; align-items: center; gap: 6px; font-weight: 700; font-size: 0.7rem;">
                    ${method === 'ONLINE' ?
                '<svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>' :
                '<svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><rect width="20" height="14" x="2" y="5" rx="2"/><line x1="2" y1="10" x2="22" y2="10"/></svg>'}
                    ${method}
                </span>
            </td>
            <td class="col-status">
                ${method === 'CASH' ?
                '<span class="badge bg-success-subtle text-success fw-bold px-2 py-1" style="font-size: 0.65rem; letter-spacing: 0.5px; border-radius: 4px;">CASH PAID</span>' :
                (hasImg ?
                `<button class="btn btn-link btn-sm p-0 fw-bold text-decoration-none d-flex align-items-center justify-content-center" title="View Receipt" onclick="viewReceipt(${form.id})" style="width: 24px; height: 24px;">
                        <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#818cf8" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z"/><circle cx="12" cy="12" r="3"/></svg>
                    </button>` :
                '<span class="small fw-bold" style="color: #94a3b8; font-size: 0.70rem; letter-spacing: 0.5px;">NO RECEIPT</span>')}
            </td>
            <td class="col-reason" style="${viewMode === 'ACTIVE' ? 'display: none;' : ''}">
                ${form.activeStatus === 'N' ? `<div class="text-danger small fw-bold" style="font-size: 0.8rem; line-height: 1.4;">${form.deleteReason || 'No reason'}</div>` : '<span class="text-muted opacity-25">-</span>'}
            </td>
            <td class="text-end pe-3 col-mgmt" style="overflow: visible !important; min-width: 90px;">
                <div class="d-flex justify-content-end align-items-center gap-2 flex-nowrap">
                    <button class="btn btn-sm p-0 d-flex align-items-center justify-content-center" 
                            style="width: 32px; height: 32px; border-radius: 8px; background: rgba(212, 175, 55, 0.1); border: 1px solid rgba(212, 175, 55, 0.3);" 
                            onclick="viewForm(${form.id})" title="Inspect">
                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#d4af37" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M2.062 12.348a1 1 0 0 1 0-.696 10.75 10.75 0 0 1 19.876 0 1 1 0 0 1 0 .696 10.75 10.75 0 0 1-19.876 0"/><circle cx="12" cy="12" r="3"/></svg>
                    </button>
                    ${viewMode === 'ACTIVE' ?
                `<button class="btn btn-sm p-0 d-flex align-items-center justify-content-center" 
                         style="width: 32px; height: 32px; border-radius: 8px; background: rgba(239, 68, 68, 0.1); border: 1px solid rgba(239, 68, 68, 0.3);" 
                         onclick="showDeleteModal(${form.id})" title="Delete">
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#ef4444" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/><line x1="10" y1="11" x2="10" y2="17"/><line x1="14" y1="11" x2="14" y2="17"/></svg>
                        </button>` :
                `<button class="btn btn-sm p-0 d-flex align-items-center justify-content-center" 
                         style="width: 32px; height: 32px; border-radius: 8px; background: rgba(16, 185, 129, 0.1); border: 1px solid rgba(16, 185, 129, 0.3);" 
                         onclick="restoreForm(${form.id})" title="Restore">
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#10b981" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8"/><path d="M21 3v5h-5"/><path d="M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16"/><path d="M3 21v-5h5"/></svg>
                        </button>`}
                </div>
            </td>
        `;
        tableBody.appendChild(tr);
    });

    displayPagination();
}

/**
 * Display Pagination Controls
 */
function displayPagination() {
    const totalRecords = filteredPaymentForms.length;
    const totalPages = Math.ceil(totalRecords / itemsPerPage);
    const paginationNav = document.getElementById('pagination');
    const paginationInfo = document.getElementById('paginationInfo');

    paginationNav.innerHTML = '';

    // Update showing info
    if (totalRecords > 0) {
        const start = (currentPage - 1) * itemsPerPage + 1;
        const end = Math.min(currentPage * itemsPerPage, totalRecords);
        paginationInfo.textContent = `Showing ${start} to ${end} of ${totalRecords} results`;
    } else {
        paginationInfo.textContent = '';
    }

    // Previous button
    const prevLi = document.createElement('li');
    prevLi.className = `page-item ${currentPage === 1 || totalPages === 0 ? 'disabled' : ''}`;
    prevLi.innerHTML = `<a class="page-link" href="#" onclick="changePage(${currentPage - 1}); return false;">Previous</a>`;
    paginationNav.appendChild(prevLi);

    // Page numbers
    for (let i = 1; i <= totalPages; i++) {
        const li = document.createElement('li');
        li.className = `page-item ${currentPage === i ? 'active' : ''}`;
        li.innerHTML = `<a class="page-link" href="#" onclick="changePage(${i}); return false;">${i}</a>`;
        paginationNav.appendChild(li);
    }

    // Next button
    const nextLi = document.createElement('li');
    nextLi.className = `page-item ${currentPage === totalPages || totalPages === 0 ? 'disabled' : ''}`;
    nextLi.innerHTML = `<a class="page-link" href="#" onclick="changePage(${currentPage + 1}); return false;">Next</a>`;
    paginationNav.appendChild(nextLi);
}

/**
 * Change Page
 */
function changePage(page) {
    const totalPages = Math.ceil(filteredPaymentForms.length / itemsPerPage);
    if (page >= 1 && (page <= totalPages || totalPages === 0)) {
        currentPage = page;
        displayTable();
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }
}

/**
 * View Receipt Image
 */
function viewReceipt(id) {
    const sourceList = viewMode === 'ACTIVE' ? allPaymentForms : deletedPaymentForms;
    const form = sourceList.find(f => f.id === id);
    if (form && form.receiptImage) {
        const modalEl = document.getElementById('receiptModal');
        const modal = bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl);
        const img = document.getElementById('receiptViewImage');
        const downloadBtn = document.getElementById('downloadReceiptBtn');

        let imgSrc = form.receiptImage;
        // Check if it's a filename (e.g., receipt_uuid.png) or Base64 (starts with data:image)
        if (!imgSrc.startsWith('data:image')) {
            imgSrc = '/static/receipts/' + imgSrc;
        }

        img.src = imgSrc;
        downloadBtn.href = imgSrc;
        downloadBtn.download = `receipt_${id}.png`;
        modal.show();
    }
}

/**
 * View Form Details
 */
function viewForm(formId) {
    const sourceList = viewMode === 'ACTIVE' ? allPaymentForms : deletedPaymentForms;
    const form = sourceList.find(f => f.id === formId);
    if (form) {
        document.getElementById('vdId').textContent = `#${form.id}`;
        document.getElementById('vdDate').textContent = new Date(form.date).toLocaleDateString('en-IN');
        document.getElementById('vdName').textContent = form.name;
        document.getElementById('vdAmount').textContent = `₹${form.amount.toFixed(2)}`;
        document.getElementById('vdMobile').textContent = form.mobileNumber;
        document.getElementById('vdRelation').textContent = form.relation;

        const method = (form.paymentMethod || 'CASH').toUpperCase();
        document.getElementById('vdMethod').innerHTML = method === 'ONLINE' ?
            '<span class="badge bg-primary-subtle text-primary fw-bold px-3 py-1 rounded-pill d-inline-flex align-items-center gap-1"><svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><line x1="2" y1="12" x2="22" y2="12"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg> Online</span>' :
            '<span class="badge bg-success-subtle text-success fw-bold px-3 py-1 rounded-pill d-inline-flex align-items-center gap-1"><svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 12V8H6a2 2 0 0 1 0-4h12v4"/><path d="M4 6v12a2 2 0 0 0 2 2h14v-4"/><path d="M18 12a2 2 0 0 0 0 4h4v-4Z"/></svg> Offline (Cash)</span>';

        document.getElementById('vdStatus').innerHTML = form.activeStatus === 'Y' ?
            '<span class="text-success fw-bold d-inline-flex align-items-center gap-1"><svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg> Active</span>' :
            '<span class="text-danger fw-bold d-inline-flex align-items-center gap-1"><svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><polyline points="8 6 12 10 16 6"/></svg> Deleted</span>';

        document.getElementById('vdAddress').textContent = form.address;

        const reasonRow = document.getElementById('vdReasonRow');
        const reasonContent = document.getElementById('vdReason');
        if (form.activeStatus === 'N') {
            reasonRow.style.display = 'block';
            reasonContent.textContent = form.deleteReason || 'No reason provided';
        } else {
            reasonRow.style.display = 'none';
        }

        const modalEl = document.getElementById('viewDetailsModal');
        const viewModal = bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl);
        viewModal.show();
    }
}

/**
 * Show Delete Confirmation Modal
 */
function showDeleteModal(formId) {
    deleteFormId = formId;
    const reasonInput = document.getElementById('deleteReason');
    if (reasonInput) {
        reasonInput.value = '';
        reasonInput.style.borderColor = 'rgba(212, 175, 55, 0.3)';
    }
    const modalEl = document.getElementById('deleteModal');
    const deleteModal = bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl);
    deleteModal.show();
}

/**
 * Restore Form Logic
 */
function restoreForm(formId) {
    showLoadingSpinner(true);
    fetch(`/api/payment-forms/${formId}/restore`, {
        method: 'PUT'
    })
        .then(response => response.json())
        .then(data => {
            showLoadingSpinner(false);
            showAlert('Record restored successfully', 'success');
            loadPaymentForms();
        })
        .catch(error => {
            showLoadingSpinner(false);
            showAlert('Error restoring record: ' + error.message, 'danger');
        });
}

/**
 * Confirm Delete (Soft Delete)
 */
function confirmDelete() {
    if (deleteFormId === null) return;

    const reasonInput = document.getElementById('deleteReason');
    const reasonValue = reasonInput ? reasonInput.value.trim() : '';

    if (!reasonValue) {
        if (reasonInput) {
            reasonInput.style.borderColor = '#ef4444';
            reasonInput.focus();
        }
        showAlert('Deletion reason is mandatory', 'danger');
        return;
    }

    if (reasonInput) {
        reasonInput.style.borderColor = 'rgba(212, 175, 55, 0.3)';
    }

    showLoadingSpinner(true);

    fetch(`/api/payment-forms/${deleteFormId}?reason=${encodeURIComponent(reasonValue)}`, {
        method: 'DELETE',
        headers: {
            'Content-Type': 'application/json'
        }
    })
        .then(response => response.json())
        .then(data => {
            showLoadingSpinner(false);
            const deleteModal = bootstrap.Modal.getInstance(document.getElementById('deleteModal'));
            deleteModal.hide();

            showAlert('Record deleted successfully', 'success');
            loadPaymentForms();
            deleteFormId = null;
        })
        .catch(error => {
            showLoadingSpinner(false);
            showAlert('Error deleting record: ' + error.message, 'danger');
        });
}

/**
 * Download PDF File
 */
function downloadPdf() {
    if (allPaymentForms.length === 0) {
        showAlert('No data to download', 'warning');
        return;
    }

    showLoadingSpinner(true);

    fetch('/api/payment-forms/download/pdf' + (viewMode === 'DELETED' ? '?filter=deleted' : '?filter=active'))
        .then(response => response.blob())
        .then(blob => {
            showLoadingSpinner(false);

            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = (viewMode === 'DELETED' ? 'deleted_records_' : 'payment_forms_') + new Date().toISOString().split('T')[0] + '.pdf';
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            document.body.removeChild(a);

            showAlert('PDF downloaded successfully', 'success');
        })
        .catch(error => {
            showLoadingSpinner(false);
            showAlert('Error downloading PDF: ' + error.message, 'danger');
        });
}

/**
 * Print Table
 */
function printTable() {
    if (filteredPaymentForms.length === 0) {
        showAlert('No data to print', 'warning');
        return;
    }

    window.print();
}

/**
 * Setup Event Listeners
 */
function setupEventListeners() {
    document.getElementById('refreshBtn').addEventListener('click', loadPaymentForms);
    document.getElementById('downloadBtn').addEventListener('click', downloadPdf);
    document.getElementById('confirmDeleteBtn').addEventListener('click', confirmDelete);

    // Filters
    document.getElementById('nameFilterInput').addEventListener('input', applyFilters);
    document.getElementById('mobileFilterInput').addEventListener('input', applyFilters);
    document.getElementById('amountFilter').addEventListener('change', applyFilters);
    document.getElementById('methodFilter').addEventListener('change', applyFilters);
}

/**
 * Filter Engine
 */
function applyFilters() {
    const nameQuery = (document.getElementById('nameFilterInput').value || '').toLowerCase();
    const mobileQuery = (document.getElementById('mobileFilterInput').value || '').toLowerCase();
    const amountRange = document.getElementById('amountFilter').value;
    const methodQuery = document.getElementById('methodFilter').value;

    const sourceList = (viewMode === 'ACTIVE') ? allPaymentForms : deletedPaymentForms;

    filteredPaymentForms = sourceList.filter(form => {
        const matchesName = (form.name || '').toLowerCase().includes(nameQuery);
        const matchesMobile = (form.mobileNumber || '').toLowerCase().includes(mobileQuery);

        const amount = parseFloat(form.amount) || 0;
        let matchesAmount = true;
        if (amountRange === '0-100') matchesAmount = amount <= 100;
        else if (amountRange === '100-500') matchesAmount = amount > 100 && amount <= 500;
        else if (amountRange === '500-1000') matchesAmount = amount > 500 && amount < 1000;
        else if (amountRange === '1000+') matchesAmount = amount >= 1000;

        const matchesMethod = methodQuery === 'all' || form.paymentMethod === methodQuery;

        return matchesName && matchesMobile && matchesAmount && matchesMethod;
    });

    currentPage = 1;
    displayTable();
}

/**
 * Value Animation Engine
 */
function animateValue(id, start, end, duration, isCurrency = false) {
    const obj = document.getElementById(id);
    if (!obj) return;

    let startTimestamp = null;
    const step = (timestamp) => {
        if (!startTimestamp) startTimestamp = timestamp;
        const progress = Math.min((timestamp - startTimestamp) / duration, 1);
        const current = progress * (end - start) + start;

        if (isCurrency) {
            obj.innerHTML = '₹' + current.toLocaleString('en-IN', {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            });
        } else {
            obj.innerHTML = Math.floor(current).toLocaleString('en-IN');
        }

        if (progress < 1) {
            window.requestAnimationFrame(step);
        }
    };
    window.requestAnimationFrame(step);
}

/**
 * Global Alert System
 */
function showAlert(message, type) {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show border-0 shadow-lg position-fixed bottom-0 end-0 m-4`;
    alertDiv.style.zIndex = '9999';
    alertDiv.style.borderRadius = '16px';
    alertDiv.style.background = type === 'success' ? 'rgba(16, 185, 129, 0.95)' : 'rgba(239, 68, 68, 0.95)';
    alertDiv.style.color = '#fff';
    alertDiv.style.backdropFilter = 'blur(10px)';

    alertDiv.innerHTML = `
        <div class="d-flex align-items-center gap-3 pe-4">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
            <div class="fw-bold">${message}</div>
        </div>
        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="alert"></button>
    `;

    document.body.appendChild(alertDiv);
    setTimeout(() => {
        const bsAlert = new bootstrap.Alert(alertDiv);
        bsAlert.close();
    }, 4000);
}

/**
 * Loading State Controller
 */
function showLoadingSpinner(show) {
    const spinner = document.getElementById('loadingSpinner');
    if (spinner) {
        if (show) spinner.classList.remove('d-none');
        else spinner.classList.add('d-none');
    }
}

/**
 * Mobile Menu Controller
 */
function toggleMobileMenu() {
    const menu = document.getElementById('navbarActionsGroup');
    if (menu) {
        menu.classList.toggle('show');
    }
}

// Close menu when clicking outside
document.addEventListener('click', (e) => {
    const menu = document.getElementById('navbarActionsGroup');
    const toggle = document.getElementById('mobileMenuToggle');
    if (menu && toggle && !menu.contains(e.target) && !toggle.contains(e.target)) {
        menu.classList.remove('show');
    }
});
