import { ITEM_STATUS, LOAN_STATUS } from '../format.js';

export function LoanBadge({ loan }) {
  if (loan.overdue) return <span className="badge late">באיחור</span>;
  return <span className={`badge ${loan.status.toLowerCase()}`}>{LOAN_STATUS[loan.status]}</span>;
}

export function ItemBadge({ status }) {
  return <span className={`badge item-${status.toLowerCase()}`}>{ITEM_STATUS[status]}</span>;
}
