export const LOAN_STATUS = {
  AWAITING_PICKUP: 'ממתינה לאיסוף',
  ON_LOAN: 'מושאל',
  RETURNED: 'הוחזר',
  CANCELLED_NOT_COLLECTED: 'בוטלה – לא נאסף',
};

export const ITEM_STATUS = { OK: 'תקין', IN_INSPECTION: 'בבדיקה', RETIRED: 'הוצא משימוש' };

export const CONDITION = { OK: 'תקין', MINOR_DEFECT: 'פגם קל', DAMAGED: 'נזק', MISSING_ACCESSORY: 'חסר אביזר' };

export const ROLE = { STUDENT: 'סטודנט/ית', WAREHOUSE_MANAGER: 'מנהל/ת מחסן', ADMIN: 'מנהל/ת מערכת' };

/** Today (or some days from a date) as yyyy-mm-dd, the format of the server and of <input type="date">. */
export function isoDate(daysFromBase = 0, base) {
  const date = base ? new Date(`${base}T12:00`) : new Date();
  date.setDate(date.getDate() + daysFromBase);
  return date.toLocaleDateString('en-CA');
}

export function showDate(iso) {
  return new Date(`${iso}T12:00`).toLocaleDateString('he-IL', { day: '2-digit', month: '2-digit', year: 'numeric' });
}

export function showDateTime(iso) {
  return new Date(iso).toLocaleString('he-IL', { day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' });
}
