const apiBase = '/api';
const panels = document.querySelectorAll('.panel');
const buttons = document.querySelectorAll('.nav button');
const pageTitle = document.getElementById('pageTitle');
const refreshBtn = document.getElementById('refreshBtn');
const mAccounts = document.getElementById('mAccounts');
const mBalance = document.getElementById('mBalance');
const mTransactions = document.getElementById('mTransactions');
const mFrozen = document.getElementById('mFrozen');
const dashboardAccounts = document.getElementById('dashboardAccounts');
const dashboardTransactions = document.getElementById('dashboardTransactions');
const accountsTable = document.getElementById('accountsTable');
const transactionsTable = document.getElementById('transactionsTable');

buttons.forEach(button => {
  button.addEventListener('click', () => {
    buttons.forEach(btn => btn.classList.remove('active'));
    button.classList.add('active');
    panels.forEach(panel => panel.classList.add('hidden'));
    document.getElementById(button.dataset.panel).classList.remove('hidden');
    pageTitle.textContent = button.textContent;
  });
});

const toast = (message, error = false) => {
  const node = document.createElement('div');
  node.className = `toast ${error ? 'error' : ''} show`;
  node.textContent = message;
  document.body.appendChild(node);
  setTimeout(() => node.remove(), 3200);
};

const fetchJson = async (url, options = {}) => {
  try {
    const res = await fetch(url, options);
    if (!res.ok) throw new Error(await res.text());
    return res.json();
  } catch (err) {
    toast(err.message || 'Request failed', true);
    return null;
  }
};

const renderDashboard = data => {
  mAccounts.textContent = data.totalAccounts || 0;
  mBalance.textContent = `Rs. ${data.totalBalance || 0}`;
  mTransactions.textContent = data.transactionCount || 0;
  mFrozen.textContent = data.frozenAccounts || 0;
};

const renderAccounts = accounts => {
  accountsTable.innerHTML = accounts.map(acc => `
    <tr>
      <td>${acc.accountNumber}</td>
      <td>${acc.accountHolder}</td>
      <td>${acc.accountType}</td>
      <td class="credit">Rs. ${acc.balance.toFixed(2)}</td>
      <td><span class="badge ${acc.active ? 'active-badge' : 'frozen-badge'}">${acc.active ? 'Active' : 'Frozen'}</span></td>
      <td><button class="btn" onclick="toast('Feature coming soon')">Details</button></td>
    </tr>`).join('');
};

const renderTransactions = txs => {
  transactionsTable.innerHTML = txs.map(tx => `
    <tr>
      <td>${tx.transactionId || tx.id}</td>
      <td>${tx.accountNumber || (tx.account && tx.account.accountNumber)}</td>
      <td>${tx.type}</td>
      <td class="${tx.amount >= 0 ? 'credit' : 'debit'}">Rs. ${tx.amount.toFixed(2)}</td>
      <td>Rs. ${tx.balanceAfter.toFixed(2)}</td>
      <td>${tx.description || ''}</td>
    </tr>`).join('');
};

const loadData = async () => {
  const summary = await fetchJson(`${apiBase}/summary`);
  if (summary) renderDashboard(summary);
  const accounts = await fetchJson(`${apiBase}/accounts`);
  if (accounts) renderAccounts(accounts);
  const transactions = await fetchJson(`${apiBase}/transactions`);
  if (transactions) renderTransactions(transactions);
};

refreshBtn.addEventListener('click', loadData);
loadData();
