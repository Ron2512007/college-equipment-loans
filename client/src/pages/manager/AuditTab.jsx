import { api } from '../../api.js';
import DataTable from '../../components/DataTable.jsx';
import { showDateTime } from '../../format.js';
import { useLoad } from '../../useLoad.js';

export default function AuditTab() {
  const entries = useLoad(api.auditLog);

  return (
    <section>
      <div className="section-head">
        <h2>יומן פעולות</h2>
        <p>200 הפעולות האחרונות. אי אפשר לשנות או למחוק שורות ביומן.</p>
      </div>
      <DataTable rows={entries.data} error={entries.error} empty="עדיין לא נרשמו פעולות."
        columns={[
          ['מתי', (a) => showDateTime(a.loggedAt)],
          ['מי', (a) => <span dir="ltr">{a.performedBy}</span>],
          ['טבלה', (a) => <code>{a.tableName} #{a.recordId}</code>],
          ['פעולה', (a) => <code>{a.action}</code>],
          ['פרטים', (a) => <span dir="ltr">{a.details}</span>],
        ]} />
    </section>
  );
}
