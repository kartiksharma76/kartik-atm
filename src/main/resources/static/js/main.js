// KartikATM - Main JavaScript

// Auto-dismiss alerts after 5 seconds
document.addEventListener('DOMContentLoaded', function () {
    setTimeout(() => {
        document.querySelectorAll('.alert').forEach(a => {
            a.style.transition = 'opacity .5s';
            a.style.opacity = '0';
            setTimeout(() => a.remove(), 500);
        });
    }, 5000);

    // Format all .rupee-format elements
    document.querySelectorAll('.rupee-format').forEach(el => {
        const val = parseFloat(el.textContent.replace(/[^0-9.]/g, ''));
        if (!isNaN(val)) el.textContent = '₹' + val.toLocaleString('en-IN', {minimumFractionDigits:2, maximumFractionDigits:2});
    });

    // Confirm delete actions
    document.querySelectorAll('[data-confirm]').forEach(btn => {
        btn.addEventListener('click', function (e) {
            if (!confirm(this.dataset.confirm || 'Are you sure?')) e.preventDefault();
        });
    });

    // Toggle password visibility
    document.querySelectorAll('.toggle-password').forEach(btn => {
        btn.addEventListener('click', function () {
            const input = document.querySelector(this.dataset.target);
            if (input) {
                input.type = input.type === 'password' ? 'text' : 'password';
                this.querySelector('i').className = input.type === 'password' ? 'fas fa-eye' : 'fas fa-eye-slash';
            }
        });
    });
});

// EMI Calculator
function calcEmi(principal, annualRate, months) {
    if (!principal || !months || !annualRate) return 0;
    const r = annualRate / (12 * 100);
    if (r === 0) return principal / months;
    return principal * r * Math.pow(1 + r, months) / (Math.pow(1 + r, months) - 1);
}

function formatINR(amount) {
    return '₹' + Math.round(amount).toLocaleString('en-IN');
}

// Account number masking
function maskAccount(num) {
    if (!num || num.length < 8) return num;
    return num.substring(0, 4) + '****' + num.substring(num.length - 4);
}

// Copy to clipboard
function copyText(text) {
    navigator.clipboard.writeText(text).then(() => {
        showToast('Copied: ' + text, 'success');
    });
}

// Toast notification
function showToast(msg, type = 'info') {
    const toast = document.createElement('div');
    toast.style.cssText = `position:fixed;bottom:24px;right:24px;background:${type==='success'?'rgba(0,255,136,.15)':'rgba(0,212,255,.15)'};border:1px solid ${type==='success'?'rgba(0,255,136,.4)':'rgba(0,212,255,.4)'};color:${type==='success'?'#00FF88':'#00D4FF'};padding:13px 20px;border-radius:12px;font-family:'Space Grotesk',sans-serif;font-size:14px;font-weight:500;z-index:9999;transition:all .3s`;
    toast.textContent = msg;
    document.body.appendChild(toast);
    setTimeout(() => { toast.style.opacity = '0'; setTimeout(() => toast.remove(), 300); }, 3000);
}
