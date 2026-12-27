import { useState } from 'react';
import AuditTab from './manager/AuditTab.jsx';
import CatalogTab from './manager/CatalogTab.jsx';
import DeskTab from './manager/DeskTab.jsx';
import LoansTab from './manager/LoansTab.jsx';
import RemindersTab from './manager/RemindersTab.jsx';
import StudentsTab from './manager/StudentsTab.jsx';

const TABS = [
  ['מסירה והחזרה', DeskTab],
  ['כל ההשאלות', LoansTab],
  ['תזכורות ואיחורים', RemindersTab],
  ['קטלוג', CatalogTab],
  ['סטודנטים', StudentsTab],
  ['יומן פעולות', AuditTab, 'admin'],
];

export default function ManagerPage({ isAdmin, notify }) {
  const [selected, setSelected] = useState(0);
  const tabs = TABS.filter(([, , only]) => only !== 'admin' || isAdmin);
  const Tab = tabs[selected][1];

  return (
    <>
      <nav className="tabs" aria-label="מסכי המחסן">
        {tabs.map(([title], i) => (
          <button key={title} type="button" aria-current={i === selected ? 'page' : undefined}
            onClick={() => setSelected(i)}>{title}</button>
        ))}
      </nav>
      <Tab notify={notify} />
    </>
  );
}
