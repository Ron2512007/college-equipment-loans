import { useState } from 'react';
import { api } from '../../api.js';
import { LoanBadge } from '../../components/Badge.jsx';
import DataTable from '../../components/DataTable.jsx';
import { isoDate, showDate } from '../../format.js';
import { useLoad } from '../../useLoad.js';
import ReturnForm from './ReturnForm.jsx';

/** The work at the counter: hand over an item (S2.1) and take it back (S2.2). */
export default function DeskTab({ notify }) {
  const loans = useLoad(api.loans);
  const [barcode, setBarcode] = useState('');
  const [nationalId, setNationalId] = useState('');
  const [returnBarcode, setReturnBarcode] = useState('');
  const [returning, setReturning] = useState(null);

  const today = isoDate();
  const forToday = loans.data?.filter((l) => l.status === 'AWAITING_PICKUP' && l.pickupDate === today);
  const outside = loans.data?.filter((l) => l.status === 'ON_LOAN');

  async function pickup(event) {
    event.preventDefault();
    try {
      const loan = await api.pickup(barcode, nationalId);
      notify(`${loan.itemName} נמסר ל${loan.studentName}. החזרה עד ${showDate(loan.returnDate)}`);
      setBarcode('');
      setNationalId('');
      loans.reload();
    } catch (e) {
      notify(e.message, true);
    }
  }

  function findReturn(event) {
    event.preventDefault();
    const wanted = returnBarcode.trim().toUpperCase();
    const loan = outside?.find((l) => l.barcode.toUpperCase() === wanted);
    if (loan) setReturning(loan);
    else notify(`הפריט ${wanted} לא מושאל כרגע`, true);
  }

  async function giveBack(details) {
    try {
      const loan = await api.giveBack(returning.id, details);
      notify(`ההחזרה של ${loan.itemName} נרשמה, ונשלחה הודעה ל${loan.studentName}`);
      setReturning(null);
      setReturnBarcode('');
      loans.reload();
    } catch (e) {
      notify(e.message, true);
    }
  }

  return (
    <div className="desk">
      <section>
        <h2>מסירה</h2>
        <form className="filters" onSubmit={pickup}>
          <label>ברקוד
            <input dir="ltr" required value={barcode} onChange={(e) => setBarcode(e.target.value)} />
          </label>
          <label>תעודת זהות
            <input dir="ltr" inputMode="numeric" required maxLength={9} value={nationalId}
              onChange={(e) => setNationalId(e.target.value)} />
          </label>
          <button className="button primary">אישור מסירה</button>
        </form>
        <h3>מחכים לאיסוף היום</h3>
        <DataTable rows={forToday} error={loans.error} empty="אין הזמנות שמחכות לאיסוף היום."
          columns={[
            ['פריט', (l) => <>{l.itemName} <code>{l.barcode}</code></>],
            ['סטודנט', (l) => l.studentName],
            ['ת"ז', (l) => <code>{l.nationalId}</code>],
          ]} />
      </section>

      <section>
        <h2>החזרה</h2>
        {returning ? (
          <ReturnForm key={returning.id} loan={returning} onSave={giveBack} onCancel={() => setReturning(null)} />
        ) : (
          <form className="filters" onSubmit={findReturn}>
            <label>ברקוד
              <input dir="ltr" required value={returnBarcode} onChange={(e) => setReturnBarcode(e.target.value)} />
            </label>
            <button className="button primary">קבלת פריט</button>
          </form>
        )}
        <h3>נמצאים אצל סטודנטים</h3>
        <DataTable rows={outside} error={loans.error} empty="כל הציוד במחסן."
          columns={[
            ['פריט', (l) => <>{l.itemName} <code>{l.barcode}</code></>],
            ['סטודנט', (l) => l.studentName],
            ['החזרה עד', (l) => showDate(l.returnDate)],
            ['מצב', (l) => <LoanBadge loan={l} />],
            ['', (l) => <button type="button" className="button" onClick={() => setReturning(l)}>החזרה</button>],
          ]} />
      </section>
    </div>
  );
}
