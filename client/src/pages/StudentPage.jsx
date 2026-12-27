import { useCallback, useState } from 'react';
import { api } from '../api.js';
import { LoanBadge } from '../components/Badge.jsx';
import DataTable from '../components/DataTable.jsx';
import { isoDate, showDate, showDateTime } from '../format.js';
import { useLoad } from '../useLoad.js';

const MAX_DAYS = 7;
const MAX_ITEMS = 3;

export default function StudentPage({ notify }) {
  const [from, setFrom] = useState(isoDate(1));
  const [to, setTo] = useState(isoDate(3));
  const [categoryId, setCategoryId] = useState('');
  const [booking, setBooking] = useState(null);

  const categories = useLoad(api.categories);
  const loans = useLoad(api.loans);
  const messages = useLoad(api.myNotifications);
  const search = useCallback(() => api.availableItems(from, to, categoryId), [from, to, categoryId]);
  const items = useLoad(search);

  const active = (loans.data ?? []).filter((loan) => loan.status === 'AWAITING_PICKUP' || loan.status === 'ON_LOAN');

  /** Also keeps the return date inside the allowed range. */
  function changeFrom(date) {
    if (!date) return;
    const latest = isoDate(MAX_DAYS, date);
    setFrom(date);
    if (to < date) setTo(date);
    if (to > latest) setTo(latest);
  }

  async function book(item) {
    setBooking(item.id);
    try {
      await api.book(item.id, from, to);
      notify(`${item.name} הוזמן. אפשר לאסוף אותו מהמחסן ב-${showDate(from)}`);
      loans.reload();
    } catch (e) {
      notify(e.message, true);
    }
    setBooking(null);
    items.reload();
  }

  return (
    <>
      <section>
        <div className="section-head">
          <h2>ציוד פנוי</h2>
          <p>השאלה עד {MAX_DAYS} ימים. יש לך {active.length} מתוך {MAX_ITEMS} פריטים.</p>
        </div>
        <div className="filters">
          <label>איסוף
            <input type="date" required min={isoDate()} value={from}
              onChange={(e) => changeFrom(e.target.value)} />
          </label>
          <label>החזרה
            <input type="date" required min={from} max={isoDate(MAX_DAYS, from)} value={to}
              onChange={(e) => e.target.value && setTo(e.target.value)} />
          </label>
          <label>קטגוריה
            <select value={categoryId} onChange={(e) => setCategoryId(e.target.value)}>
              <option value="">כל הקטגוריות</option>
              {categories.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </label>
        </div>
        {items.error && <p className="problem">{items.error}</p>}
        {items.data?.length === 0 && <p className="empty">אין ציוד פנוי בתאריכים האלה. נסו תאריכים אחרים או קטגוריה אחרת.</p>}
        <ul className="items">
          {items.data?.map((item) => (
            <li key={item.id} className="item">
              <span className="category">{item.category}</span>
              <strong>{item.name}</strong>
              <code>{item.barcode}</code>
              <button type="button" className="button primary" disabled={booking !== null} onClick={() => book(item)}>
                {booking === item.id ? 'מזמין…' : 'הזמנה'}
              </button>
            </li>
          ))}
        </ul>
      </section>

      <section>
        <h2>ההשאלות שלי</h2>
        <DataTable rows={loans.data} error={loans.error} empty="עדיין לא הזמנת ציוד."
          columns={[
            ['פריט', (l) => l.itemName],
            ['ברקוד', (l) => <code>{l.barcode}</code>],
            ['איסוף', (l) => showDate(l.pickupDate)],
            ['החזרה', (l) => showDate(l.returnDate)],
            ['מצב', (l) => <LoanBadge loan={l} />],
          ]} />
      </section>

      <section>
        <h2>הודעות</h2>
        {messages.error && <p className="problem">{messages.error}</p>}
        {messages.data?.length === 0 && <p className="empty">אין הודעות.</p>}
        <ul className="messages">
          {messages.data?.map((m) => (
            <li key={m.id} className={m.type === 'OVERDUE' ? 'late' : ''}>
              <time dateTime={m.createdAt}>{showDateTime(m.createdAt)}</time>
              {m.message}
            </li>
          ))}
        </ul>
      </section>
    </>
  );
}
