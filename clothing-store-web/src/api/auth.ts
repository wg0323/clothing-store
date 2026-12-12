import { request } from './http'

export interface User {
  id: string
  username: string
  nickname: string
  avatarUrl: string | null
}

export interface QrSessionCreated {
  ticket: string
  secret: string
  qrContent: string
  expiresIn: number
  pollIntervalMs: number
}

export type QrStatusCode = 'WAITING' | 'SCANNED' | 'CONFIRMED' | 'CANCELED'

export interface QrStatus {
  status: QrStatusCode
  expiresIn: number
  scannedDevice: string | null
  nickname: string | null
}

export interface QrExchange {
  user: User
  accessToken: string
  expiresIn: number
}

export function createQrSession(): Promise<QrSessionCreated> {
  return request<QrSessionCreated>({ url: '/auth/qr/sessions', method: 'post' })
}

export function getQrStatus(ticket: string, secret: string): Promise<QrStatus> {
  return request<QrStatus>({
    url: `/auth/qr/sessions/${encodeURIComponent(ticket)}`,
    method: 'get',
    headers: { 'X-QR-Secret': secret }
  })
}

export function exchangeQrSession(ticket: string, secret: string): Promise<QrExchange> {
  return request<QrExchange>({
    url: `/auth/qr/sessions/${encodeURIComponent(ticket)}/exchange`,
    method: 'post',
    headers: { 'X-QR-Secret': secret }
  })
}
