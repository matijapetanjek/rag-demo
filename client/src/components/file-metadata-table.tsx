import { useCallback, useEffect, useState } from "react"
import { RotateCw, Trash2 } from "lucide-react"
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
import { Badge } from "@/components/ui/badge"
import { Button } from "@/components/ui/button"
import { Spinner } from "@/components/ui/spinner"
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
  vectorizationStatus: VectorizationStatus
}

type VectorizationStatus = "IN_PROGRESS" | "SUCCESS" | "FAILED"

const POLL_INTERVAL_MS = 3000

function StatusBadge({ status }: { status: VectorizationStatus }) {
  if (status === "IN_PROGRESS") {
    return (
      <Badge>
        <Spinner className="size-3" aria-hidden /> Processing
      </Badge>
    )
  }
  if (status === "FAILED") return <Badge variant="destructive">Failed</Badge>
  return <Badge className="bg-green-600 text-white dark:bg-green-600/60">Completed</Badge>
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
  const [retryingId, setRetryingId] = useState<number | null>(null)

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

  const hasPending = page?.content.some((item) => item.vectorizationStatus === "IN_PROGRESS") ?? false

  useEffect(() => {
    if (!hasPending) return
    const timer = setInterval(fetchPage, POLL_INTERVAL_MS)
    return () => clearInterval(timer)
  }, [hasPending, fetchPage])

  const handleRetry = useCallback(async (id: number) => {
    setRetryingId(id)
    try {
      const response = await fetch(`/api/documents/${id}/vectorize`, { method: "POST" })
      if (!response.ok) {
        throw new Error(`Failed to retry vectorization (${response.status})`)
      }
      setPage((current) =>
        current
          ? {
              ...current,
              content: current.content.map((item) =>
                item.id === id ? { ...item, vectorizationStatus: "IN_PROGRESS" } : item
              ),
            }
          : current
      )
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "Failed to retry vectorization")
    } finally {
      setRetryingId(null)
    }
  }, [])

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
          <TableHead>Indexing</TableHead>
          <TableHead className="w-20" />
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
              <StatusBadge status={item.vectorizationStatus} />
            </TableCell>
            <TableCell className="text-right">
              {item.vectorizationStatus === "FAILED" && (
                <Button
                  variant="ghost"
                  size="icon"
                  className="size-7"
                  disabled={retryingId === item.id}
                  onClick={() => handleRetry(item.id)}
                  aria-label={`Retry processing ${item.originalFilename}`}
                >
                  <RotateCw className="size-4" />
                </Button>
              )}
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