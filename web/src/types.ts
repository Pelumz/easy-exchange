export type Staff = {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
};

export type Customer = {
  id: number;
  qxUid: string;
  firstName: string;
  lastName: string;
  phone: string;
  email?: string;
  status: string;
  bvnOnFile: boolean;
  bvnLast4?: string;
  bvnPhoneMasked?: string;
  exngMinor: number;
  exngDisplay: string;
  createdAt: string;
};

export type Card = {
  id: number;
  requestRef: string;
  customerId: number;
  customerName: string;
  brand: string;
  last4: string;
  status: string;
  panMasked: string;
  expiry: string;
  cvvAvailable: boolean;
  frozen: boolean;
  issuedAt: string;
};

export type Payment = {
  id: number;
  paymentRef: string;
  customerId: number;
  customerName: string;
  amountMinor: number;
  amountDisplay: string;
  status: string;
  merchantName: string;
  otpChallenge: boolean;
  settlementStatus?: string;
  createdAt: string;
  confirmedAt?: string;
  settledAt?: string;
};

export type Partner = {
  code: string;
  label: string;
  status: string;
  detail?: string;
  checkedAt: string;
};

export type Ledger = {
  id: number;
  journalRef: string;
  customerId?: number;
  purpose: string;
  direction: string;
  amountMinor: number;
  amountDisplay: string;
  balanceAfter?: number;
  note?: string;
  createdAt: string;
};

export type Backing = {
  exngLiabilityMinor: number;
  exngLiabilityDisplay: string;
  nairaHeldMinor: number;
  nairaHeldDisplay: string;
  varianceMinor: number;
  varianceDisplay: string;
  status: string;
};

export type Dashboard = {
  customers: number;
  activeCards: number;
  openPayments: number;
  collectVolumeMinor: number;
  collectVolumeDisplay: string;
  exngLiabilityMinor: number;
  exngLiabilityDisplay: string;
  backing: Backing;
  partners: Partner[];
  recentLedger: Ledger[];
};
