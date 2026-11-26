import { useCallback, useState } from "react"
import { Upload, X } from "lucide-react"
import { toast } from "sonner"
import { Button } from "@/components/ui/button"
import { FileMetadataTable } from "@/components/file-metadata-table"
import {
  FileUpload,
  FileUploadDropzone,
  FileUploadItem,
  FileUploadItemDelete,
  FileUploadItemMetadata,
  FileUploadItemPreview,
  FileUploadItemProgress,
  FileUploadList,
  FileUploadTrigger,
} from "@/components/ui/file-upload"

const ACCEPTED_TYPES = ".pdf,.txt,.md,.doc,.docx,.png,.jpg,.jpeg,.gif,.webp"
const MAX_FILES = 10
const MAX_FILE_SIZE = 20 * 1024 * 1024

interface DocumentUploadResponse {
  uploaded: { originalFilename: string }[]
  rejected: { originalFilename: string; reason: string }[]
}

type UploadCallbacks = {
  onProgress: (file: File, progress: number) => void
  onSuccess: (file: File) => void
  onError: (file: File, error: Error) => void
}

function uploadFiles(files: File[], { onProgress, onSuccess, onError }: UploadCallbacks) {
  const formData = new FormData()
  for (const file of files) {
    formData.append("files", file)
  }

  return new Promise<void>((resolve) => {
    const xhr = new XMLHttpRequest()

    xhr.upload.addEventListener("progress", (event) => {
      if (!event.lengthComputable) return
      const progress = Math.round((event.loaded / event.total) * 100)
      for (const file of files) {
        onProgress(file, progress)
      }
    })

    xhr.addEventListener("load", () => {
      if (xhr.status < 200 || xhr.status >= 300) {
        for (const file of files) {
          onError(file, new Error(`Upload failed (${xhr.status})`))
        }
        resolve()
        return
      }

      const response: DocumentUploadResponse = JSON.parse(xhr.responseText)
      const rejectionReasonByName = new Map(
        response.rejected.map((rejected) => [rejected.originalFilename, rejected.reason])
      )

      for (const file of files) {
        const reason = rejectionReasonByName.get(file.name)
        if (reason) {
          onError(file, new Error(reason))
        } else {
          onSuccess(file)
        }
      }
      resolve()
    })

    xhr.addEventListener("error", () => {
      for (const file of files) {
        onError(file, new Error("Network error during upload"))
      }
      resolve()
    })

    xhr.open("POST", "/api/documents")
    xhr.send(formData)
  })
}

export function ManageKnowledgePage() {
  const [files, setFiles] = useState<File[]>([])
  const [refreshKey, setRefreshKey] = useState(0)

  const onFileReject = useCallback((file: File, message: string) => {
    toast(message, {
      description: `"${file.name.length > 20 ? `${file.name.slice(0, 20)}...` : file.name}" has been rejected`,
    })
  }, [])

  const handleUpload = useCallback((files: File[], callbacks: UploadCallbacks) => {
    const uploadedFiles = new Set<File>()
    return uploadFiles(files, {
      ...callbacks,
      onSuccess: (file) => {
        uploadedFiles.add(file)
        callbacks.onSuccess(file)
      },
    }).then(() => {
      setFiles((files) => files.filter((file) => !uploadedFiles.has(file)))
      setRefreshKey((key) => key + 1)
    })
  }, [])

  return (
    <div className="mx-auto max-w-2xl px-4 py-16 sm:px-6">
      <h1 className="text-2xl font-semibold tracking-tight text-foreground">
        Manage Knowledge
      </h1>
      <p className="mt-2 text-sm text-muted-foreground">
        Upload documents to add them to the knowledge base.
      </p>

      <FileUpload
        accept={ACCEPTED_TYPES}
        maxFiles={MAX_FILES}
        maxSize={MAX_FILE_SIZE}
        multiple
        className="mt-8 w-full"
        value={files}
        onValueChange={setFiles}
        onFileReject={onFileReject}
        onUpload={handleUpload}
      >
        <FileUploadDropzone>
          <div className="flex flex-col items-center gap-1 text-center">
            <div className="flex items-center justify-center rounded-full border p-2.5">
              <Upload className="size-6 text-muted-foreground" />
            </div>
            <p className="text-sm font-medium">Drag & drop files here</p>
            <p className="text-xs text-muted-foreground">
              PDF, TXT, MD, DOC(X) or images. Up to {MAX_FILES} files, 20MB each.
            </p>
          </div>
          <FileUploadTrigger
            render={
              <Button variant="outline" size="sm" className="mt-2 w-fit">
                Browse files
              </Button>
            }
          />
        </FileUploadDropzone>
        <FileUploadList>
          {files.map((file, index) => (
            <FileUploadItem key={index} value={file}>
              <FileUploadItemPreview />
              <FileUploadItemMetadata />
              <FileUploadItemProgress />
              <FileUploadItemDelete
                render={
                  <Button variant="ghost" size="icon" className="size-7">
                    <X className="size-4" />
                  </Button>
                }
              />
            </FileUploadItem>
          ))}
        </FileUploadList>
      </FileUpload>

      <FileMetadataTable refreshKey={refreshKey} />
    </div>
  )
}