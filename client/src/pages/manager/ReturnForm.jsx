import { useState } from 'react';
import { CONDITION } from '../../format.js';

export default function ReturnForm({ loan, onSave, onCancel }) {
  const [condition, setCondition] = useState('OK');
  const [description, setDescription] = useState('');
  const [photoUrl, setPhotoUrl] = useState('');
  const needsDescription = condition !== 'OK';

  function submit(event) {
    event.preventDefault();
    onSave({ condition, description, photoUrl });
  }

  return (
    <form className="return-form" onSubmit={submit}>
      <p><strong>{loan.itemName}</strong> <code>{loan.barcode}</code> מ{loan.studentName}</p>
      <fieldset>
        <legend>מצב הפריט</legend>
        {Object.entries(CONDITION).map(([value, label]) => (
          <label key={value} className="choice">
            <input type="radio" name="condition" value={value} checked={condition === value}
              onChange={() => setCondition(value)} />
            {label}
          </label>
        ))}
      </fieldset>
      <label>
        {needsDescription ? 'תיאור (חובה)' : 'תיאור'}
        <textarea rows={3} maxLength={500} required={needsDescription} value={description}
          onChange={(e) => setDescription(e.target.value)} />
      </label>
      <label>
        קישור לתמונה (לא חובה)
        <input type="url" dir="ltr" maxLength={300} placeholder="https://" value={photoUrl}
          onChange={(e) => setPhotoUrl(e.target.value)} />
      </label>
      <div className="actions">
        <button className="button primary">רישום החזרה</button>
        <button type="button" className="button" onClick={onCancel}>ביטול</button>
      </div>
    </form>
  );
}
