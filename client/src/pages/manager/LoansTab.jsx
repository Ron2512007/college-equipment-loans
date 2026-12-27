import { useState } from 'react';
import { api } from '../../api.js';
import { LoanBadge } from '../../components/Badge.jsx';
import DataTable from '../../components/DataTable.jsx';
import { LOAN_STATUS, showDate, showDateTime } from '../../format.js';
import { useLoad } from '../../useLoad.js';

export default function LoansTab() {
  const loans = useLoad(api.loans);
  const [status, setStatus] = useState('');
  const rows = loans.data?.filter((l) => !status || l.status === status);

  return (
    <section>
      <div className="section-head">
        <h2>כל ההשאלות</h2>
        <label className="inline">מצב
          <select value={status} onChange={(e) => setStatus(e.target.value)}>
            <option value="">הכול</option>
            {Object.entries(LOAN_STATUS).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
          </select>
        </label>
      </div>
      <DataTable rows={rows} error={loans.error} empty="אין השאלות במצב הזה."
        columns={[
          ['סטודנט', (l) => l.studentName],
          ['פריט', (l) => <>{l.itemName} <code>{l.barcode}</code></>],
          ['איסוף', (l) => showDate(l.pickupDate)],
          ['החזרה', (l) => showDate(l.returnDate)],
          ['נמסר על ידי', (l) => (l.pickedUpBy ? `${l.pickedUpBy}, ${showDateTime(l.pickedUpAt)}` : '–')],
          ['מצב', (l) => <LoanBadge loan={l} />],
        ]} />
    </section>
  );
}
