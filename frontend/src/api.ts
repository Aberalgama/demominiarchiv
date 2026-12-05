import axios from 'axios'
import type { Document, PageResponse } from './types'

export const api = axios.create({
  baseURL: '/api'
})

export async function fetchDocuments(params: { search?: string; category?: string; tag?: string; page?: number }) {
  const res = await api.get<PageResponse<Document>>('/documents', {
    params: { ...params, size: 20, sort: 'createdAt,desc' }
  })
  return res.data
}

export async function fetchDocument(id: number) {
  const res = await api.get<Document>(`/documents/${id}`)
  return res.data
}

export async function createDocument(data: any, file?: File | null) {
  const form = new FormData()
  form.append('data', new Blob([JSON.stringify(data)], { type: 'application/json' }))
  if (file) form.append('file', file)
  const res = await api.post<Document>('/documents', form)
  return res.data
}

export async function updateDocument(id: number, data: any) {
  const res = await api.put<Document>(`/documents/${id}`, data)
  return res.data
}

export async function deleteDocument(id: number) {
  await api.delete(`/documents/${id}`)
}