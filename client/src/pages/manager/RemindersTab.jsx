import { api } from '../../api.js';
import DataTable from '../../components/DataTable.jsx';
import { showDate } from '../../format.js';
import { useLoad } from '../../useLoad.js';

export default function RemindersTab({ notify }) {
  const due = useLoad(api.dueLoans);

  async function cancelUncollected() {
    try {
      const { cancelledCount } = await api.cancelUncollected();
      notify(cancelledCount === 0 ? 'אין הזמנות לביטול' : `בוטלו ${cancelledCount} הזמנות שלא נאספו`);
    } catch (e) {
      notify(e.message, true);
    }
  }

  return (
    <>
      <section>
        <div className="section-head">
          <h2>מחזירים מחר או מאחרים</h2>
          <p>המערכת שולחת לסטודנטים האלה הודעה בכל בוקר ב-08:00.</p>
        </div>
        <DataTable rows={due.data} error={due.error} empty="אין החזרות למחר ואין איחורים."
          columns={[
            ['סוג', (d) => (d.type === 'OVERDUE'
              ? <span className="badge late">באיחור</span>
              : <span className="badge on_loan">מחזיר מחר</span>)],
            ['סטודנט', (d) => d.studentName],
            ['דוא"ל', (d) => <a href={`mailto:${d.email}`} dir="ltr">{d.email}</a>],
            ['פריט', (d) => <>{d.itemName} <code>{d.barcode}</code></>],
            ['תאריך החזרה', (d) => showDate(d.returnDate)],
          ]} />
      </section>
      <section>
        <div className="section-head">
          <h2>הזמנות שלא נאספו</h2>
          <p>מתבטלות לבד בימים א'–ה' ב-20:05. הזמנות של היום מתבטלות רק אחרי שעת הסגירה, 20:00.</p>
        </div>
        <button type="button" className="button" onClick={cancelUncollected}>ביטול עכשיו</button>
      </section>
    </>
  );
}
