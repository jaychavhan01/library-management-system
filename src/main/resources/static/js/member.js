async function initMember() {
    const res = await fetch('/api/auth/me');
    if (!res.ok) { window.location.href = 'login.html'; return; }
    const user = await res.json();
    document.getElementById('memberName').textContent = user.fullName;

    loadCatalog();
    loadMyTransactions();
}

function switchTab(tab, btn) {
    document.querySelectorAll('.tab-section').forEach(s => s.classList.remove('active'));
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.getElementById(`tab-${tab}`).classList.add('active');
    btn.classList.add('active');
}

async function loadCatalog() {
    const q = document.getElementById('searchInput').value.trim();
    const url = q ? `/api/books/search?q=${encodeURIComponent(q)}` : '/api/books';
    const res = await fetch(url);
    const books = await res.json();
    document.getElementById('catalogTableBody').innerHTML = books.map(b => `
        <tr>
            <td>${b.isbn}</td>
            <td>${b.title}</td>
            <td>${b.author}</td>
            <td>${b.category}</td>
            <td>${b.availableCopies} / ${b.totalCopies}</td>
            <td>
                ${b.availableCopies > 0
                    ? `<button class="btn btn-primary btn-sm" onclick="borrowBook(${b.id})">Borrow</button>`
                    : `<span class="badge badge-inactive">Out of Stock</span>`}
            </td>
        </tr>
    `).join('');
}

async function borrowBook(bookId) {
    const res = await fetch('/api/transactions/issue', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ bookId })
    });
    const data = await res.json();
    if (!res.ok) { showAlert(data.error || 'Could not borrow book.'); return; }
    showAlert(`Borrowed successfully! Due date: ${data.dueDate}`, 'success');
    loadCatalog();
    loadMyTransactions();
}

async function loadMyTransactions() {
    const res = await fetch('/api/transactions/my');
    const list = await res.json();
    document.getElementById('historyTableBody').innerHTML = list.map(t => `
        <tr>
            <td>${t.bookTitle}</td>
            <td>${t.issueDate}</td>
            <td>${t.dueDate}</td>
            <td>${t.returnDate || '-'}</td>
            <td>${t.fineAmount}</td>
            <td><span class="badge badge-${t.status.toLowerCase()}">${t.status}</span></td>
            <td>
                ${t.status === 'ISSUED'
                    ? `<button class="btn btn-success btn-sm" onclick="returnBook(${t.id})">Return</button>`
                    : '-'}
            </td>
        </tr>
    `).join('');
}

async function returnBook(txId) {
    const res = await fetch(`/api/transactions/return/${txId}`, { method: 'POST' });
    const data = await res.json();
    if (!res.ok) { showAlert(data.error || 'Could not return book.'); return; }
    showAlert(`Book returned! Fine: ₹${data.fineAmount}`, 'success');
    loadCatalog();
    loadMyTransactions();
}

initMember();