// Initialize date field with today's date
document.addEventListener('DOMContentLoaded', function () {
    console.log('🚀 Page loaded - Initializing form');

    const today = new Date().toISOString().split('T')[0];
    document.getElementById('date').value = today;

    // Generate Sr No
    generateSerialNumber();

    // Verify all required elements exist
    const requiredElements = [
        'methodCash', 'methodOnline', 'submitBtn', 'qrCodeSection',
        'date', 'name', 'amount'
    ];

    let allElementsFound = true;
    requiredElements.forEach(elementId => {
        const element = document.getElementById(elementId);
        if (!element) {
            console.error(`❌ Missing element: #${elementId}`);
            allElementsFound = false;
        } else {
            console.log(`✅ Found: #${elementId}`);
        }
    });

    if (allElementsFound) {
        console.log('✅ All required elements found - Form ready!');
    } else {
        console.error('❌ Some elements missing - Check HTML structure');
    }
});

/**
 * Generate Serial Number
 */
function generateSerialNumber() {
    const timestamp = Date.now();
    const randomNum = Math.floor(Math.random() * 1000);
    const srNo = `NV${timestamp.toString().slice(-6)}${randomNum}`;
    document.getElementById('srNo').value = srNo;
}

/**
 * Global Alert System (Obsidian Pro Style)
 */
function showAlert(message, type = 'success') {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show border-0 shadow-lg position-fixed top-0 start-50 translate-middle-x mt-4`;
    alertDiv.style.zIndex = '9999';
    alertDiv.style.minWidth = '320px';
    alertDiv.style.borderRadius = '20px';
    alertDiv.style.background = type === 'success' ? 'rgba(16, 185, 129, 0.95)' : 'rgba(239, 68, 68, 0.95)';
    alertDiv.style.color = '#fff';
    alertDiv.style.backdropFilter = 'blur(15px)';
    alertDiv.style.boxShadow = '0 20px 40px rgba(0,0,0,0.4)';
    
    alertDiv.innerHTML = `
        <div class="d-flex align-items-center gap-3 pe-4 py-1">
            <div class="rounded-circle d-flex align-items-center justify-content-center" style="width:32px; height:32px; background:rgba(255,255,255,0.2)">
                <i class="fas ${type === 'success' ? 'fa-check' : 'fa-exclamation-triangle'}"></i>
            </div>
            <div class="fw-bold">${message}</div>
        </div>
        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="alert" style="padding: 1.25rem"></button>
    `;
    
    document.body.appendChild(alertDiv);
    
    // Auto-hide after 4 seconds
    setTimeout(() => {
        const bsAlert = bootstrap.Alert.getOrCreateInstance(alertDiv);
        if (bsAlert) bsAlert.close();
    }, 4000);
}

/**
 * Show Loading Spinner
 */
function showLoadingSpinner(show = true) {
    const spinner = document.getElementById('loadingSpinner');
    if (show) {
        spinner.classList.remove('d-none');
    } else {
        spinner.classList.add('d-none');
    }
}

/**
 * Validate Form Data
 */
function validateForm() {
    const date = document.getElementById('date').value;
    const name = document.getElementById('name').value.trim();
    const amount = parseFloat(document.getElementById('amount').value);
    const address = document.getElementById('address').value.trim();
    const mobileNumber = document.getElementById('mobileNumber').value.trim();
    const relation = document.getElementById('relation').value;

    // Check required fields
    if (!date) {
        showAlert('Please select a date', 'error');
        return false;
    }

    if (!name) {
        showAlert('Please enter your name', 'error');
        return false;
    }

    if (!amount || amount <= 0) {
        showAlert('Please enter a valid amount greater than 0', 'error');
        return false;
    }

    if (!address) {
        showAlert('Please enter your address', 'error');
        return false;
    }

    if (!mobileNumber) {
        showAlert('Please enter your mobile number', 'error');
        return false;
    }

    // Validate mobile number (10 digits)
    if (!/^\d{10}$/.test(mobileNumber)) {
        showAlert('Mobile number must be exactly 10 digits', 'error');
        return false;
    }

    if (!relation) {
        showAlert('Please enter a relation', 'error');
        return false;
    }

    const isOnline = document.getElementById('methodOnline').checked;
    if (isOnline && !receiptBase64) {
        showAlert('Payment receipt is mandatory for Online payments', 'error');
        return false;
    }

    return true;
}

/**
 * Collect Form Data
 */
function collectFormData() {
    return {
        date: document.getElementById('date').value,
        name: document.getElementById('name').value.trim(),
        amount: parseFloat(document.getElementById('amount').value),
        address: document.getElementById('address').value.trim(),
        mobileNumber: document.getElementById('mobileNumber').value.trim(),
        relation: document.getElementById('relation').value,
        receiptImage: receiptBase64, // Send Base64 data
        paymentMethod: document.querySelector('input[name="paymentMethod"]:checked')?.value || 'CASH',
        upiId: '876784154@ybl',
        payeeName: 'vivek ramesh gupta'
    };
}

/**
 * Update Total Amount Display
 */
function updateTotalAmount() {
    const amount = parseFloat(document.getElementById('amount').value) || 0;
    document.getElementById('totalAmount').textContent = amount.toFixed(2);
}

/**
 * Payment Method Change Handler
 */
function handlePaymentMethodChange() {
    const isOnline = document.getElementById('methodOnline').checked;
    const qrSection = document.getElementById('qrCodeSection');
    const receiptPic = document.getElementById('paymentReceiptPic');
    
    if (isOnline) {
        // Show QR Section
        if (qrSection) qrSection.classList.remove('d-none');
        // Make receipt mandatory
        if (receiptPic) receiptPic.setAttribute('required', 'required');
        
        updateTotalAmount();
        showAlert('Please scan the QR code to pay, then upload the receipt and click Submit.', 'success');
    } else {
        // Hide QR Section
        if (qrSection) qrSection.classList.add('d-none');
        // Remove receipt requirement
        if (receiptPic) receiptPic.removeAttribute('required');
        
        updateTotalAmount();
    }
}

// Add event listeners for radio buttons
document.getElementById('methodCash').addEventListener('change', handlePaymentMethodChange);
document.getElementById('methodOnline').addEventListener('change', handlePaymentMethodChange);
let receiptBase64 = ''; // Store Base64 image data

// Initialize state
document.addEventListener('DOMContentLoaded', handlePaymentMethodChange);

/**
 * Common Submit Function
 */
function submitForm() {
    if (!validateForm()) {
        return;
    }

    const formData = collectFormData();

    showLoadingSpinner(true);

    // Send data to backend API
    fetch('/api/payment-forms/save', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        },
        body: JSON.stringify(formData)
    })
    .then(response => response.json())
    .then(data => {
        showLoadingSpinner(false);

        if (data.data) { // Check if data.data exists (success from backend)
            const successModal = new bootstrap.Modal(document.getElementById('successModal'));
            successModal.show();

            document.getElementById('paymentForm').reset();
            document.getElementById('qrCodeSection').classList.add('d-none');
            document.getElementById('date').value = new Date().toISOString().split('T')[0];
            generateSerialNumber();
        } else {
            showAlert('Error: ' + (data.message || 'Failed to save form'), 'error');
        }
    })
    .catch(error => {
        showLoadingSpinner(false);
        showAlert('Error: ' + error.message, 'error');
    });
}

/**
 * Update total amount when amount or additional amount changes
 */
document.getElementById('amount').addEventListener('input', updateTotalAmount);

/**
 * Convert Image to Base64
 */
document.getElementById('paymentReceiptPic')?.addEventListener('change', function(e) {
    const file = e.target.files[0];
    if (file) {
        const reader = new FileReader();
        reader.onload = function(event) {
            receiptBase64 = event.target.result;
            // Success feedback
            const label = document.querySelector('label[for="paymentReceiptPic"]');
            if (label) {
                label.innerHTML = '<i class="fas fa-check-circle text-success"></i> Receipt Captured';
            }
        };
        reader.readAsDataURL(file);
    }
});

/**
 * Handle form submission
 */
document.getElementById('paymentForm').addEventListener('submit', function(e) {
    e.preventDefault();
    submitForm();
});

/**
 * Real-time Mobile Number Validation
 */
document.getElementById('mobileNumber').addEventListener('input', function (e) {
    this.value = this.value.replace(/[^\d]/g, '').substring(0, 10);
});

/**
 * Print Form Function
 */
function printForm() {
    window.print();
}

/**
 * Download Excel
 */
function downloadExcel() {
    showLoadingSpinner(true);

    fetch('/api/payment-forms/download/excel')
        .then(response => response.blob())
        .then(blob => {
            showLoadingSpinner(false);

            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = 'payment_forms_' + new Date().toISOString().split('T')[0] + '.xlsx';
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            document.body.removeChild(a);

            showAlert('Excel file downloaded successfully', 'success');
        })
        .catch(error => {
            showLoadingSpinner(false);
            showAlert('Error downloading Excel: ' + error.message, 'error');
        });
}

/**
 * Global Logout Function
 */
function logout() {
    fetch('/api/auth/logout', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        }
    })
    .then(response => {
        window.location.href = '/login';
    })
    .catch(error => {
        console.error('Logout failed:', error);
        window.location.href = '/login';
    });
}

// Attach logout to any element with class 'btn-nav-logout'
document.addEventListener('DOMContentLoaded', function() {
    const logoutBtns = document.querySelectorAll('.btn-nav-logout, #logoutTop');
    logoutBtns.forEach(btn => {
        btn.addEventListener('click', function(e) {
            e.preventDefault();
            logout();
        });
    });
});
