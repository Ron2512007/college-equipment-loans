import { api } from '../../api.js';
import DataTable from '../../components/DataTable.jsx';
import { useLoad } from '../../useLoad.js';

export default function StudentsTab({ notify }) {
  const students = useLoad(api.students);

  async function toggle(student) {
    try {
      await api.setBlocked(student.id, !student.blocked);
      notify(student.blocked ? `החסימה של ${student.fullName} הוסרה` : `${student.fullName} נחסם/ה להזמנות חדשות`);
    } catch (e) {
      notify(e.message, true);
    }
    students.reload();
  }

  return (
    <section>
      <div className="section-head">
        <h2>סטודנטים</h2>
        <p>סטודנט שמאחר בהחזרה נחסם לבד עד שיחזיר. כאן חוסמים ידנית.</p>
      </div>
      <DataTable rows={students.data} error={students.error} empty="עדיין אין סטודנטים רשומים."
        columns={[
          ['שם', (s) => s.fullName],
          ['ת"ז', (s) => <code>{s.nationalId}</code>],
          ['דוא"ל', (s) => <span dir="ltr">{s.email}</span>],
          ['מצב', (s) => (s.blocked ? <span className="badge late">חסום</span> : <span className="badge item-ok">פעיל</span>)],
          ['', (s) => (
            <button type="button" className="button" onClick={() => toggle(s)}>{s.blocked ? 'הסרת חסימה' : 'חסימה'}</button>
          )],
        ]} />
    </section>
  );
}
