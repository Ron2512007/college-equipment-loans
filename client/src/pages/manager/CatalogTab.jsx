import { useState } from 'react';
import { api } from '../../api.js';
import DataTable from '../../components/DataTable.jsx';
import { ITEM_STATUS } from '../../format.js';
import { useLoad } from '../../useLoad.js';

const EMPTY = { barcode: '', name: '', categoryId: '' };

export default function CatalogTab({ notify }) {
  const items = useLoad(api.catalog);
  const categories = useLoad(api.categories);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);

  const change = (event) => setForm({ ...form, [event.target.name]: event.target.value });

  function edit(item) {
    setEditingId(item.id);
    setForm({ barcode: item.barcode, name: item.name, categoryId: item.categoryId });
    window.scrollTo({ top: 0 });
  }

  function clear() {
    setEditingId(null);
    setForm(EMPTY);
  }

  async function run(action, message) {
    try {
      await action();
      notify(message);
      return true;
    } catch (e) {
      notify(e.message, true);
      return false;
    } finally {
      items.reload();
    }
  }

  async function save(event) {
    event.preventDefault();
    const saved = editingId
      ? await run(() => api.updateItem(editingId, form), 'הפריט עודכן')
      : await run(() => api.addItem(form), 'הפריט נוסף לקטלוג');
    if (saved) clear();
  }

  return (
    <>
      <section>
        <h2>{editingId ? 'עדכון פריט' : 'הוספת פריט'}</h2>
        <form className="filters" onSubmit={save}>
          <label>ברקוד
            <input name="barcode" dir="ltr" required maxLength={30} value={form.barcode} onChange={change} />
          </label>
          <label className="wide">שם הפריט
            <input name="name" required maxLength={100} value={form.name} onChange={change} />
          </label>
          <label>קטגוריה
            <select name="categoryId" required value={form.categoryId} onChange={change}>
              <option value="">בחירה</option>
              {categories.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </label>
          <button className="button primary">{editingId ? 'שמירה' : 'הוספה'}</button>
          {editingId && <button type="button" className="button" onClick={clear}>ביטול</button>}
        </form>
      </section>
      <section>
        <h2>קטלוג</h2>
        <DataTable rows={items.data} error={items.error} empty="הקטלוג ריק. הוסיפו את הפריט הראשון."
          columns={[
            ['ברקוד', (i) => <code>{i.barcode}</code>],
            ['פריט', (i) => i.name],
            ['קטגוריה', (i) => i.category],
            ['מצב', (i) => (
              <select className={`status item-${i.status.toLowerCase()}`} aria-label={`מצב של ${i.name} ${i.barcode}`}
                value={i.status}
                onChange={(e) => run(() => api.setItemStatus(i.id, e.target.value), `המצב של ${i.name} עודכן`)}>
                {Object.entries(ITEM_STATUS).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
              </select>
            )],
            ['', (i) => <button type="button" className="button" onClick={() => edit(i)}>עריכה</button>],
          ]} />
      </section>
    </>
  );
}
