document.addEventListener('DOMContentLoaded', function () {
    initSidebarToggle();
    initDeleteConfirmations();
    initSearchSelects();
    initDueDateValidation();
    initModalClose();
});

function initSidebarToggle() {
    const toggle = document.getElementById('sidebarToggle');
    const sidebar = document.querySelector('.sidebar');
    const overlay = document.getElementById('sidebarOverlay');

    if (!toggle || !sidebar) return;

    function openSidebar() {
        sidebar.classList.add('open');
        if (overlay) overlay.classList.add('show');
        document.body.style.overflow = 'hidden';
    }

    function closeSidebar() {
        sidebar.classList.remove('open');
        if (overlay) overlay.classList.remove('show');
        document.body.style.overflow = '';
    }

    toggle.addEventListener('click', function (e) {
        e.stopPropagation();
        if (sidebar.classList.contains('open')) {
            closeSidebar();
        } else {
            openSidebar();
        }
    });

    if (overlay) {
        overlay.addEventListener('click', closeSidebar);
    }

    document.addEventListener('click', function (e) {
        if (window.innerWidth <= 768 && sidebar.classList.contains('open')) {
            if (!sidebar.contains(e.target) && !toggle.contains(e.target)) {
                closeSidebar();
            }
        }
    });

    window.addEventListener('resize', function () {
        if (window.innerWidth > 768) {
            closeSidebar();
        }
    });
}

function togglePassword() {
    const passwordInput = document.getElementById('password');
    const toggleIcon = document.getElementById('toggleIcon');
    if (passwordInput && toggleIcon) {
        if (passwordInput.type === 'password') {
            passwordInput.type = 'text';
            toggleIcon.classList.replace('bi-eye', 'bi-eye-slash');
        } else {
            passwordInput.type = 'password';
            toggleIcon.classList.replace('bi-eye-slash', 'bi-eye');
        }
    }
}

function showConfirmModal(title, message, actionUrl, confirmClass) {
    const modal = document.getElementById('confirmModal');
    const form = document.getElementById('confirmForm');
    const titleEl = document.getElementById('confirmTitle');
    const messageEl = document.getElementById('confirmMessage');
    const confirmBtn = document.getElementById('confirmBtn');
    if (modal && form) {
        titleEl.textContent = title;
        messageEl.textContent = message;
        form.action = actionUrl;
        if (confirmBtn) {
            confirmBtn.className = 'btn ' + (confirmClass || 'btn-danger');
        }
        modal.classList.add('show');
        document.body.style.overflow = 'hidden';
    }
}

function closeConfirmModal() {
    const modal = document.getElementById('confirmModal');
    if (modal) {
        modal.classList.remove('show');
        document.body.style.overflow = '';
    }
}

function initModalClose() {
    const modal = document.getElementById('confirmModal');
    if (modal) {
        modal.addEventListener('click', function (e) {
            if (e.target === modal) {
                closeConfirmModal();
            }
        });
    }
    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') {
            closeConfirmModal();
        }
    });
}

function initDeleteConfirmations() {
    document.querySelectorAll('[data-confirm-delete]').forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            e.preventDefault();
            const url = btn.getAttribute('data-url');
            const name = btn.getAttribute('data-name') || 'this item';
            showConfirmModal('Confirm Delete', 'Are you sure you want to delete ' + name + '? This action cannot be undone.', url, 'btn-danger');
        });
    });

    document.querySelectorAll('[data-confirm-return]').forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            e.preventDefault();
            const url = btn.getAttribute('data-url');
            showConfirmModal('Confirm Return', 'Are you sure you want to process this book return?', url, 'btn-success');
        });
    });
}

function initSearchSelects() {
    const memberSearch = document.getElementById('memberSearch');
    const memberIdInput = document.getElementById('memberId');
    const memberResults = document.getElementById('memberResults');
    const memberInfo = document.getElementById('memberInfo');

    if (memberSearch && memberResults) {
        let memberTimeout;
        memberSearch.addEventListener('input', function () {
            clearTimeout(memberTimeout);
            const q = memberSearch.value.trim();
            if (q.length < 1) {
                memberResults.classList.remove('show');
                return;
            }
            memberTimeout = setTimeout(function () {
                fetch('/loans/search-members?q=' + encodeURIComponent(q))
                    .then(function (r) { return r.json(); })
                    .then(function (data) {
                        memberResults.innerHTML = '';
                        if (data.length === 0) {
                            memberResults.innerHTML = '<div class="search-result-item">No active members found</div>';
                        } else {
                            data.forEach(function (member) {
                                const item = document.createElement('div');
                                item.className = 'search-result-item';
                                item.textContent = member.fullName + ' (' + member.membershipNumber + ')';
                                item.addEventListener('click', function () {
                                    memberIdInput.value = member.id;
                                    memberSearch.value = member.fullName + ' (' + member.membershipNumber + ')';
                                    memberResults.classList.remove('show');
                                    if (memberInfo) {
                                        memberInfo.innerHTML = '<strong>' + member.fullName + '</strong><br>' +
                                            '<span class="badge badge-success">Active</span><br>' +
                                            'Email: ' + member.email + '<br>' +
                                            'Phone: ' + member.phoneNumber;
                                        memberInfo.style.display = 'block';
                                    }
                                });
                                memberResults.appendChild(item);
                            });
                        }
                        memberResults.classList.add('show');
                    });
            }, 300);
        });
    }

    const bookSearch = document.getElementById('bookSearch');
    const bookIdInput = document.getElementById('bookId');
    const bookResults = document.getElementById('bookResults');
    const bookInfo = document.getElementById('bookInfo');

    if (bookSearch && bookResults) {
        let bookTimeout;
        bookSearch.addEventListener('input', function () {
            clearTimeout(bookTimeout);
            const q = bookSearch.value.trim();
            if (q.length < 1) {
                bookResults.classList.remove('show');
                return;
            }
            bookTimeout = setTimeout(function () {
                fetch('/loans/search-books?q=' + encodeURIComponent(q))
                    .then(function (r) { return r.json(); })
                    .then(function (data) {
                        bookResults.innerHTML = '';
                        if (data.length === 0) {
                            bookResults.innerHTML = '<div class="search-result-item">No available books found</div>';
                        } else {
                            data.forEach(function (book) {
                                const item = document.createElement('div');
                                item.className = 'search-result-item';
                                item.textContent = book.title + ' by ' + book.author + ' (' + book.availableCopies + ' available)';
                                item.addEventListener('click', function () {
                                    bookIdInput.value = book.id;
                                    bookSearch.value = book.title + ' by ' + book.author;
                                    bookResults.classList.remove('show');
                                    if (bookInfo) {
                                        bookInfo.innerHTML = '<strong>' + book.title + '</strong><br>' +
                                            'ISBN: ' + book.isbn + '<br>' +
                                            'Available copies: <strong>' + book.availableCopies + '</strong>';
                                        bookInfo.style.display = 'block';
                                        if (book.availableCopies <= 0) {
                                            bookInfo.innerHTML += '<br><span class="text-danger">No copies available</span>';
                                        }
                                    }
                                });
                                bookResults.appendChild(item);
                            });
                        }
                        bookResults.classList.add('show');
                    });
            }, 300);
        });
    }

    document.addEventListener('click', function (e) {
        if (memberResults && !memberResults.contains(e.target) && e.target !== memberSearch) {
            memberResults.classList.remove('show');
        }
        if (bookResults && !bookResults.contains(e.target) && e.target !== bookSearch) {
            bookResults.classList.remove('show');
        }
    });
}

function initDueDateValidation() {
    const borrowedDate = document.getElementById('borrowedDate');
    const dueDate = document.getElementById('dueDate');
    if (borrowedDate && dueDate) {
        borrowedDate.addEventListener('change', function () {
            if (dueDate.value && dueDate.value < borrowedDate.value) {
                dueDate.value = borrowedDate.value;
            }
            dueDate.min = borrowedDate.value;
        });
        dueDate.min = borrowedDate.value || '';
    }
}

function validateBorrowForm() {
    const memberId = document.getElementById('memberId');
    const bookId = document.getElementById('bookId');
    if (!memberId || !memberId.value) {
        alert('Please select a member');
        return false;
    }
    if (!bookId || !bookId.value) {
        alert('Please select a book');
        return false;
    }
    return true;
}

function formatCurrency(amount) {
    const value = parseFloat(amount) || 0;
    return 'Rs. ' + value.toFixed(2);
}
