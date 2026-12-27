// Every request to the server goes through this file.

let onSessionEnded = () => {};

/** App.jsx uses this to go back to the login screen when the session is over. */
export function setSessionEndedHandler(handler) {
  onSessionEnded = handler;
}

function csrfToken() {
  const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
  return match ? decodeURIComponent(match[1]) : '';
}

async function request(method, path, body) {
  const headers = {};
  if (method !== 'GET') headers['X-XSRF-TOKEN'] = csrfToken();
  // The login is a form (URLSearchParams). Everything else is JSON.
  const isForm = body instanceof URLSearchParams;
  if (body && !isForm) headers['Content-Type'] = 'application/json';

  let response;
  try {
    response = await fetch(path, { method, headers, body: body && !isForm ? JSON.stringify(body) : body });
  } catch {
    throw new Error('אין חיבור לשרת. בדקו שהשרת פועל ונסו שוב');
  }

  const text = await response.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    // Not JSON: the message below is used instead.
  }

  if (!response.ok) {
    if (response.status === 401 && path !== '/api/auth/login') onSessionEnded();
    throw new Error(data?.error ?? (response.status >= 500 ? 'השרת לא זמין כרגע' : `הבקשה נכשלה (${response.status})`));
  }
  return data;
}

export const api = {
  me: () => request('GET', '/api/auth/me'),
  login: (email, password) => request('POST', '/api/auth/login', new URLSearchParams({ email, password })),
  logout: () => request('POST', '/api/auth/logout'),
  register: (form) => request('POST', '/api/auth/register', form),

  categories: () => request('GET', '/api/categories'),
  availableItems: (from, to, categoryId) => {
    const query = new URLSearchParams({ from, to });
    if (categoryId) query.set('categoryId', categoryId);
    return request('GET', `/api/items/available?${query}`);
  },
  catalog: () => request('GET', '/api/items'),
  addItem: (item) => request('POST', '/api/items', item),
  updateItem: (id, item) => request('PUT', `/api/items/${id}`, item),
  setItemStatus: (id, status) => request('PATCH', `/api/items/${id}/status`, { status }),

  loans: () => request('GET', '/api/loans'),
  book: (itemId, pickupDate, returnDate) => request('POST', '/api/loans', { itemId, pickupDate, returnDate }),
  pickup: (barcode, nationalId) => request('POST', '/api/loans/pickup', { barcode, nationalId }),
  giveBack: (loanId, details) => request('POST', `/api/loans/${loanId}/return`, details),
  cancelUncollected: () => request('POST', '/api/loans/cancel-uncollected'),

  myNotifications: () => request('GET', '/api/notifications/mine'),
  dueLoans: () => request('GET', '/api/notifications/due'),
  students: () => request('GET', '/api/students'),
  setBlocked: (id, blocked) => request('PATCH', `/api/students/${id}/blocked`, { blocked }),
  auditLog: () => request('GET', '/api/audit-log'),
};
