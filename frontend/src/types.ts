export type Category = 'RECHNUNG' | 'VERTRAG' | 'SONSTIGES'

export interface Document {
  id: number
  title: string
  description?: string
  category: Category
  tags: string[]
  expiryDate?: string
  fileName?: string
  fileSize?: number
  hasFile: boolean
  createdAt: string
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export interface ValidationError {
  field: string
  message: string
}