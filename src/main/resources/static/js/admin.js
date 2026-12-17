async function initAdmin() {
    const res = await fetch('/api/auth/me');
    if (!res.ok) { window.location.href = 'login.html'; return; }
    const user = await res.json();
    if (user.role !== 'ADMIN') { window.location.href = 'member-dashboard.html'; return; }
    document.getElementById('adminName').textContent = user.fullName;

    loadStats();
    loadBooks();
    loadMembers();
    loadTransactions();
}

function switchTab(tab, btn) {
    document.querySelectorAll('.tab-section').forEach(s => s.classList.remove('active'));
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.getElementById(`tab-${tab}`).classList.add('active');
    btn.classList.add('active');
}

async function loadStats() {
    const res = await fetch('/api/admin/stats');
    if (!res.ok) return;
    const stats = await res.json();
    document.getElementById('statBooks').textContent = stats.totalBooks;
    document.getElementById('statMembers').textContent = stats.totalMembers;
    document.getElementById('statIssues').textContent = stats.activeIssues;
}

async function loadBooks() {
    const q = document.getElementById('searchInput').value.trim();
    const url = q ? `/api/books/search?q=${encodeURIComponent(q)}` : '/api/books';
    const res = await fetch(url);
    const books = await res.json();
    const tbody = document.getElementById('booksTableBody');
    tbody.innerHTML = books.map(b => `
        <tr>
            <td>${b.isbn}</td>
            <td>${b.title}</td>
            <td>${b.author}</td>
            <td>${b.category}</td>
            <td>${b.totalCopies}</td>
            <td>${b.availableCopies}</td>
            <td>
                <button class="btn btn-primary btn-sm" onclick='editBook(${JSON.stringify(b)})'>Edit</button>
                <button class="btn btn-danger btn-sm" onclick="deleteBook(${b.id})">Delete</button>
            </td>
        </tr>
    `).join('');
}

document.getElementById('bookForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('bookId').value;
    const payload = {
        isbn: document.getElementById('isbn').value.trim(),
        title: document.getElementById('title').value.trim(),
        author: document.getElementById('author').value.trim(),
        category: document.getElementById('category').value.trim(),
        totalCopies: parseInt(document.getElementById('totalCopies').value, 10)
    };

    const res = await fetch(id ? `/api/books/${id}` : '/api/books', {
        method: id ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });
    const data = await res.json();
    if (!res.ok) { showAlert(data.error || 'Failed to save book.'); return; }

    showAlert(id ? 'Book updated!' : 'Book added!', 'success');
    resetBookForm();
    loadBooks();
    loadStats();
});

function editBook(book) {
    document.getElementById('bookId').value = book.id;
    document.getElementById('isbn').value = book.isbn;
    document.getElementById('title').value = book.title;
    document.getElementById('author').value = book.author;
    document.getElementById('category').value = book.category;
    document.getElementById('totalCopies').value = book.totalCopies;
    document.getElementById('saveBookBtn').textContent = 'Update Book';
}

function resetBookForm() {
    document.getElementById('bookForm').reset();
    document.getElementById('bookId').value = '';
    document.getElementById('saveBookBtn').textContent = 'Add Book';
}

async function deleteBook(id) {
    if (!confirm('Delete this book?')) return;
    const res = await fetch(`/api/books/${id}`, { method: 'DELETE' });
    const data = await res.json();
    if (!res.ok) { showAlert(data.error || 'Could not delete book.'); return; }
    showAlert('Book deleted.', 'success');
    loadBooks();
    loadStats();
}

async function loadMembers() {
    const res = await fetch('/api/admin/members');
    const members = await res.json();
    document.getElementById('membersTableBody').innerHTML = members.map(m => `
        <tr>
            <td>${m.id}</td>
            <td>${m.fullName}</td>
            <td>${m.email}</td>
            <td><span class="badge ${m.active ? 'badge-active' : 'badge-inactive'}">${m.active ? 'Active' : 'Inactive'}</span></td>
            <td>
                <button class="btn ${m.active ? 'btn-danger' : 'btn-success'} btn-sm" onclick="toggleMember(${m.id})">
                    ${m.active ? 'Deactivate' : 'Activate'}
                </button>
            </td>
        </tr>
    `).join('');
}

async function toggleMember(id) {
    const res = await fetch(`/api/admin/members/${id}/toggle-status`, { method: 'PATCH' });
    if (!res.ok) { showAlert('Failed to update member status.'); return; }
    loadMembers();
    loadStats();
}

async function loadTransactions() {
    const res = await fetch('/api/admin/transactions');
    const list = await res.json();
    document.getElementById('transactionsTableBody').innerHTML = list.map(t => `
        <tr>
            <td>${t.id}</td>
            <td>${t.memberName}</td>
            <td>${t.bookTitle}</td>
            <td>${t.issueDate}</td>
            <td>${t.dueDate}</td>
            <td>${t.returnDate || '-'}</td>
            <td>${t.fineAmount}</td>
            <td><span class="badge badge-${t.status.toLowerCase()}">${t.status}</span></td>
            <td>
                ${t.status === 'ISSUED'
                    ? `<button class="btn btn-success btn-sm" onclick="adminReturnBook(${t.id})">Mark Returned</button>`
                    : '-'}
            </td>
        </tr>
    `).join('');
}

async function adminReturnBook(txId) {
    const res = await fetch(`/api/transactions/return/${txId}`, { method: 'POST' });
    const data = await res.json();
    if (!res.ok) { showAlert(data.error || 'Return failed.'); return; }
    showAlert(`Book returned. Fine: ₹${data.fineAmount}`, 'success');
    loadTransactions();
    loadBooks();
    loadStats();
}

initAdmin();