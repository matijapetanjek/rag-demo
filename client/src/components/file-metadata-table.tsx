import { useCallback, useEffect, useState } from "react"
import { Trash2 } from "lucide-react"
import { toast } from "sonner"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
  AlertDialogTrigger,
} from "@/components/ui/alert-dialog"
import { Button } from "@/components/ui/button"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table"

interface FileMetadataItem {
  id: number
  originalFilename: string
  fileType: string | null
  fileSize: number | null
  createdAt: string
}

interface FileMetadataPage {
  content: FileMetadataItem[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

function formatBytes(bytes: number | null) {
  if (bytes === null) return "—"
  if (bytes === 0) return "0 B"
  const sizes = ["B", "KB", "MB", "GB"]
  const i = Math.floor(Math.log(bytes) / Math.log(1024))
  return `${(bytes / 1024 ** i).toFixed(i ? 1 : 0)} ${sizes[i]}`
}

function formatDate(iso: string) {
  return new Date(iso).toLocaleString()
}

interface FileMetadataTableProps {
  refreshKey: number
}

export function FileMetadataTable({ refreshKey }: FileMetadataTableProps) {
  const [page, setPage] = useState<FileMetadataPage | null>(null)
  const [loading, setLoading] = useState(true)
  const [deletingId, setDeletingId] = useState<number | null>(null)

  const fetchPage = useCallback(async () => {
    setLoading(true)
    try {
      const response = await fetch("/api/documents?size=50")
      if (!response.ok) {
        throw new Error(`Failed to load files (${response.status})`)
      }
      const data: FileMetadataPage = await response.json()
      setPage(data)
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "Failed to load files")
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchPage()
  }, [fetchPage, refreshKey])

  const handleDelete = useCallback(async (id: number) => {
    setDeletingId(id)
    try {
      const response = await fetch(`/api/documents/${id}`, { method: "DELETE" })
      if (!response.ok) {
        throw new Error(`Failed to delete file (${response.status})`)
      }
      setPage((current) =>
        current
          ? { ...current, content: current.content.filter((item) => item.id !== id) }
          : current
      )
      toast.success("File deleted")
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "Failed to delete file")
    } finally {
      setDeletingId(null)
    }
  }, [])

  if (loading && !page) {
    return <p className="mt-8 text-sm text-muted-foreground">Loading files…</p>
  }

  if (!page || page.content.length === 0) {
    return (
      <p className="mt-8 text-sm text-muted-foreground">No files uploaded yet.</p>
    )
  }

  return (
    <Table className="mt-8">
      <TableHeader>
        <TableRow>
          <TableHead>Name</TableHead>
          <TableHead>Size</TableHead>
          <TableHead>Uploaded</TableHead>
          <TableHead className="w-10" />
        </TableRow>
      </TableHeader>
      <TableBody>
        {page.content.map((item) => (
          <TableRow key={item.id}>
            <TableCell className="max-w-xs truncate font-medium">
              {item.originalFilename}
            </TableCell>
            <TableCell className="text-muted-foreground">
              {formatBytes(item.fileSize)}
            </TableCell>
            <TableCell className="text-muted-foreground">
              {formatDate(item.createdAt)}
            </TableCell>
            <TableCell>
              <AlertDialog>
                <AlertDialogTrigger asChild>
                  <Button
                    variant="ghost"
                    size="icon"
                    className="size-7"
                    disabled={deletingId === item.id}
                    aria-label={`Delete ${item.originalFilename}`}
                  >
                    <Trash2 className="size-4" />
                  </Button>
                </AlertDialogTrigger>
                <AlertDialogContent>
                  <AlertDialogHeader>
                    <AlertDialogTitle>Delete this file?</AlertDialogTitle>
                    <AlertDialogDescription>
                      &quot;{item.originalFilename}&quot; will be permanently removed
                      from the knowledge base. This can&apos;t be undone.
                    </AlertDialogDescription>
                  </AlertDialogHeader>
                  <AlertDialogFooter>
                    <AlertDialogCancel>Cancel</AlertDialogCancel>
                    <AlertDialogAction onClick={() => handleDelete(item.id)}>
                      Delete
                    </AlertDialogAction>
                  </AlertDialogFooter>
                </AlertDialogContent>
              </AlertDialog>
            </TableCell>
          </TableRow>
        ))}
      </TableBody>
    </Table>
  )
}
