import { type ColumnDef, flexRender, type RowData, useTable } from '@tanstack/react-table'
import { LoadingState } from '@/components/feedback'
import {
  Button,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui'

type Props<T extends RowData> = {
  data: T[]
  columns: ColumnDef<Record<never, never>, T>[]
  loading?: boolean
  page?: { next?: () => void; previous?: () => void }
  sort?: { key: string; descending: boolean; change: (key: string) => void }
}
export function DataTable<T extends RowData>({ data, columns, loading, page, sort }: Props<T>) {
  const table = useTable({ features: {}, columns, data })
  if (loading) return <LoadingState />
  return (
    <>
      <Table>
        <TableHeader>
          {table.getHeaderGroups().map((group) => (
            <TableRow key={group.id}>
              {group.headers.map((header) => {
                const label = flexRender(header.column.columnDef.header, header.getContext())
                return (
                  <TableHead
                    key={header.id}
                    aria-sort={
                      sort?.key === header.column.id
                        ? sort.descending
                          ? 'descending'
                          : 'ascending'
                        : undefined
                    }
                  >
                    {sort ? (
                      <button type="button" onClick={() => sort.change(header.column.id)}>
                        {label}
                      </button>
                    ) : (
                      label
                    )}
                  </TableHead>
                )
              })}
            </TableRow>
          ))}
        </TableHeader>
        <TableBody>
          {table.getRowModel().rows.map((row) => (
            <TableRow key={row.id}>
              {row.getAllCells().map((cell) => (
                <TableCell key={cell.id}>
                  {flexRender(cell.column.columnDef.cell, cell.getContext())}
                </TableCell>
              ))}
            </TableRow>
          ))}
        </TableBody>
      </Table>
      {page && (
        <div className="flex gap-2">
          <Button disabled={!page.previous} onClick={page.previous}>
            Trước
          </Button>
          <Button disabled={!page.next} onClick={page.next}>
            Sau
          </Button>
        </div>
      )}
    </>
  )
}
