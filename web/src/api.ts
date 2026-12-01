import type { Backing, Card, Customer, Dashboard, Ledger, Partner, Payment, Staff } from './types';

const BASE = (import.meta.env.VITE_API_BASE || 'http://127.0.0.1:8088').replace(/\/$/, '');

let token: string | null = localStorage.getItem('ee_token');

export function setToken(next: string | null) {
  token = next;
  if (next) localStorage.setItem('ee_token', next);
  else localStorage.removeItem('ee_token');
}

export function getToken() {
  return token;
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers || {});
  headers.set('Content-Type', 'application/json');
  if (token) headers.set('Authorization', `Bearer ${token}`);
  const res = await fetch(`${BASE}${path}`, { ...init, headers });
  const text = await res.text();
  const body = text ? JSON.parse(text) : null;
  if (!res.ok) {
    throw new Error(body?.error || `Request failed (${res.status})`);
  }
  return body as T;
}

export const api = {
  login: (email: string, password: string) =>
    request<{ requiresOtp: boolean; email: string; message: string }>('/api/v1/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),
  verifyOtp: (email: string, otp: string) =>
    request<{ accessToken: string; expiresIn: number; staff: Staff }>('/api/v1/auth/verify-otp', {
      method: 'POST',
      body: JSON.stringify({ email, otp }),
    }),
  dashboard: () => request<Dashboard>('/api/v1/dashboard'),
  backing: () => request<Backing>('/api/v1/backing'),
  customers: () => request<Customer[]>('/api/v1/customers'),
  customer: (id: number) => request<Customer>(`/api/v1/customers/${id}`),
  createCustomer: (body: {
    firstName: string;
    lastName: string;
    phone: string;
    email?: string;
    bvnOnFile: boolean;
  }) => request<Customer>('/api/v1/customers', { method: 'POST', body: JSON.stringify(body) }),
  fund: (id: number, amountMinor: number, note?: string) =>
    request<Customer>(`/api/v1/customers/${id}/fund`, {
      method: 'POST',
      body: JSON.stringify({ amountMinor, note }),
    }),
  ledger: (id: number) => request<Ledger[]>(`/api/v1/customers/${id}/ledger`),
  customerCards: (id: number) => request<Card[]>(`/api/v1/customers/${id}/cards`),
  requestCard: (id: number) => request<Card>(`/api/v1/customers/${id}/cards`, { method: 'POST' }),
  cards: () => request<Card[]>('/api/v1/cards'),
  reveal: (id: number) =>
    request<{ pan: string; expiry: string; cvv: string; brand: string; holder: string }>(
      `/api/v1/cards/${id}/reveal`,
      { method: 'POST' },
    ),
  freeze: (id: number, frozen: boolean) =>
    request<Card>(`/api/v1/cards/${id}/freeze?frozen=${frozen}`, { method: 'POST' }),
  spendAuth: (id: number, amountMinor: number) =>
    request<Record<string, string | number>>(`/api/v1/cards/${id}/spend-auth`, {
      method: 'POST',
      body: JSON.stringify({ amountMinor }),
    }),
  payments: () => request<Payment[]>('/api/v1/collect/payments'),
  createPayment: (customerId: number, amountMinor: number, merchantName: string) =>
    request<Payment>('/api/v1/collect/payments', {
      method: 'POST',
      body: JSON.stringify({ customerId, amountMinor, merchantName }),
    }),
  verifyPayment: (ref: string, otp: string) =>
    request<Payment>(`/api/v1/collect/payments/${ref}/verify-otp`, {
      method: 'POST',
      body: JSON.stringify({ otp }),
    }),
  confirmPayment: (ref: string) =>
    request<Payment>(`/api/v1/collect/payments/${ref}/confirm`, { method: 'POST' }),
  partners: () => request<Partner[]>('/api/v1/partners'),
  runPartners: () => request<Partner[]>('/api/v1/partners/run', { method: 'POST' }),
};
