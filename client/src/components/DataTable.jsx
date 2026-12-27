/** columns: [title, function that gets a row and returns what to show]. */
export default function DataTable({ rows, columns, error, empty }) {
  if (error) return <p className="problem">{error}</p>;
  if (!rows) return <p className="empty">טוען…</p>;
  if (rows.length === 0) return <p className="empty">{empty}</p>;
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>{columns.map(([title], i) => <th key={i} scope="col">{title}</th>)}</tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={row.id ?? row.loanId}>
              {columns.map(([title, cell], i) => <td key={i} data-title={title}>{cell(row)}</td>)}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
